package com.my.p5

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.my.p5.databinding.ItemStoryBinding

class StoryAdapter(private val stories: List<StoryModel>) :
    RecyclerView.Adapter<StoryAdapter.StoryViewHolder>() {

    inner class StoryViewHolder(val binding: ItemStoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val binding = ItemStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        val story = stories[position]
        with(holder.binding) {
            tvStoryUser.text = story.username

            when {
                story.imageUri != null -> imgStory.setImageURI(Uri.parse(story.imageUri))
                story.imageRes != null -> imgStory.setImageResource(story.imageRes)
                else -> imgStory.setImageResource(R.drawable.placeholder)
            }
        }
    }

    override fun getItemCount(): Int = stories.size
}
