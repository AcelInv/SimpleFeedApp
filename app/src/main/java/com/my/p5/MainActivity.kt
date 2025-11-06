package com.my.p5

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.my.p5.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter
    private lateinit var db: AppDatabase
    private lateinit var repository: PostRepository

    private val posts = mutableListOf<PostModel>()
    private val stories = mutableListOf<StoryModel>()

    // Dummy posts data
    private val dummyPosts = listOf(
        PostModel(id = 1, username = "Herman", caption = "Liburan ke pantai 🌊", imageUri = "android.resource://com.my.p5/drawable/sample1"),
        PostModel(id = 2, username = "Yellow_Cat", caption = "Hari yang menyenangkan! ☀️", imageUri = "android.resource://com.my.p5/drawable/sample2")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)
        repository = PostRepository(db.postDao())

        // Story data
        stories.addAll(
            listOf(
                StoryModel("Herman", R.drawable.sample1),
                StoryModel("Yellow Cat", R.drawable.sample2),
                StoryModel("Kimi", R.drawable.sample3),
                StoryModel("Leclerc", R.drawable.sample4),
                StoryModel("Lucas", R.drawable.sample5)
            )
        )

        storyAdapter = StoryAdapter(stories)
        binding.rvStory.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStory.adapter = storyAdapter

        postAdapter = PostAdapter(this, posts, object : PostAdapter.OnPostActionListener {
            override fun onEditClicked(position: Int, post: PostModel) {
                val editSheet = EditPostBottomSheet.newInstance(
                    post.id,
                    post.username,
                    post.caption,
                    post.imageUri ?: ""
                )
                editSheet.setOnPostUpdatedListener(object :
                    EditPostBottomSheet.OnPostUpdatedListener {
                    override fun onPostUpdated(
                        id: Int,
                        newUsername: String,
                        newCaption: String,
                        newImageUri: String
                    ) {
                        CoroutineScope(Dispatchers.IO).launch {
                            val updatedPost =
                                PostEntity(id, newUsername, newCaption, newImageUri)
                            repository.update(updatedPost)
                            loadPostsFromDatabase()
                        }
                    }
                })
                editSheet.show(supportFragmentManager, "EditPostBottomSheet")
            }

            override fun onDeleteClicked(position: Int) {
                CoroutineScope(Dispatchers.IO).launch {
                    val postEntities = repository.getAllPosts()
                    if (position < postEntities.size) {
                        repository.delete(postEntities[position])
                        withContext(Dispatchers.Main) {
                            posts.removeAt(position)
                            postAdapter.notifyItemRemoved(position)
                            Snackbar.make(binding.root, "Postingan dihapus", Snackbar.LENGTH_SHORT)
                                .show()
                        }
                    }
                }
            }
        })

        binding.rvPost.layoutManager = LinearLayoutManager(this)
        binding.rvPost.adapter = postAdapter

        binding.btnAdd.setOnClickListener {
            val addSheet = AddPostBottomSheet()
            addSheet.setOnPostAddedListener(object : AddPostBottomSheet.OnPostAddedListener {
                override fun onPostAdded(username: String, caption: String, imageUri: String) {
                    if (username.isEmpty() || caption.isEmpty() || imageUri.isEmpty()) {
                        Snackbar.make(binding.root, "Semua kolom harus diisi!", Snackbar.LENGTH_SHORT)
                            .show()
                        return
                    }
                    savePostToDatabase(username, caption, imageUri)
                }
            })
            addSheet.show(supportFragmentManager, "AddPostBottomSheet")
        }

        loadPostsFromDatabase()
    }

    private fun savePostToDatabase(username: String, caption: String, imageUri: String) {
        CoroutineScope(Dispatchers.IO).launch {
            repository.insert(
                PostEntity(
                    id = 0, // auto-generate
                    username = username,
                    caption = caption,
                    imageUri = imageUri
                )
            )
            loadPostsFromDatabase()
        }
    }

    private fun loadPostsFromDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            val postEntities = repository.getAllPosts().toMutableList()

            // Periksa setiap dummy, jika tidak ada di DB, tambahkan
            for (dummy in dummyPosts) {
                if (postEntities.none { it.username == dummy.username && it.caption == dummy.caption }) {
                    repository.insert(
                        PostEntity(
                            id = 0,
                            username = dummy.username ?: "",
                            caption = dummy.caption ?: "",
                            imageUri = dummy.imageUri ?: ""
                        )
                    )
                }
            }

            // Ambil ulang semua postingan setelah penambahan dummy
            val updatedPosts = repository.getAllPosts()
            val loadedPosts = updatedPosts.map {
                PostModel(it.id, it.username, it.caption, it.imageUri)
            }

            withContext(Dispatchers.Main) {
                posts.clear()
                posts.addAll(loadedPosts)
                postAdapter.notifyDataSetChanged()
            }
        }
    }
}
