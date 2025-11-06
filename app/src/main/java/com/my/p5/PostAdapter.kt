package com.my.p5

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PostAdapter(
    private val context: Context,
    private val posts: MutableList<PostModel>,
    private val listener: OnPostActionListener
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    interface OnPostActionListener {
        fun onEditClicked(position: Int, post: PostModel)
        fun onDeleteClicked(position: Int)
    }

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPost: ImageView = itemView.findViewById(R.id.imgPost)
        val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        val tvCaption: TextView = itemView.findViewById(R.id.tvCaption)
        val btnMore: ImageView = itemView.findViewById(R.id.btnMore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun getItemCount(): Int = posts.size

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.tvUsername.text = post.username
        holder.tvCaption.text = post.caption

        // Load image dengan Glide + placeholder
        val imageUri = post.imageUri
        if (!imageUri.isNullOrEmpty()) {
            Glide.with(context)
                .load(Uri.parse(imageUri))
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(holder.imgPost)
        } else if (post.imageRes != null) {
            holder.imgPost.setImageResource(post.imageRes)
        } else {
            holder.imgPost.setImageResource(R.drawable.ic_placeholder)
        }

        // Menu edit/delete
        holder.btnMore.setOnClickListener {
            val popup = PopupMenu(context, holder.btnMore)
            popup.menuInflater.inflate(R.menu.menu_post, popup.menu)
            popup.setOnMenuItemClickListener { item: MenuItem ->
                when (item.itemId) {
                    R.id.menu_edit -> {
                        listener.onEditClicked(position, post)
                        true
                    }
                    R.id.menu_delete -> {
                        listener.onDeleteClicked(position)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }
}
