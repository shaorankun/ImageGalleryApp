package com.example.imagegalleryapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.imagegalleryapp.R
import com.example.imagegalleryapp.data.model.ProcessedImage

class ImageAdapter : PagingDataAdapter<ProcessedImage, ImageAdapter.ImageViewHolder>(DIFF_CALLBACK) {

    inner class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivImage: ImageView = itemView.findViewById(R.id.ivImage)
        val tvAuthor: TextView = itemView.findViewById(R.id.tvAuthor)
        val tvTags: TextView = itemView.findViewById(R.id.tvTags)
        val tvAiTags: TextView = itemView.findViewById(R.id.tvAiTags)
        val tvLikes: TextView = itemView.findViewById(R.id.tvLikes)
        val tvDownloads: TextView = itemView.findViewById(R.id.tvDownloads)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_image, parent, false)
        return ImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val item = getItem(position)
        item?.let {
            // load ảnh từ URL dùng Coil
            holder.ivImage.load(it.imageItem.webformatURL) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_gallery) // hiện icon khi đang load
            }

            holder.tvAuthor.text = "By ${it.imageItem.user}"

            // tags từ Pixabay do người dùng đặt
            holder.tvTags.text = "Tags: ${it.imageItem.tags}"

            // AI tags từ ML Kit
            // nếu rỗng thì hiện "Analyzing..." thay vì để trống
            if (it.aiTags.isNotEmpty()) {
                holder.tvAiTags.text = "AI: ${it.aiTags.joinToString(", ")}"
            } else {
                holder.tvAiTags.text = "AI: No labels detected"
            }

            holder.tvLikes.text = "❤️ ${it.imageItem.likes}"
            holder.tvDownloads.text = "⬇️ ${it.imageItem.downloads}"
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ProcessedImage>() {
            override fun areItemsTheSame(
                oldItem: ProcessedImage,
                newItem: ProcessedImage
            ): Boolean {
                // so sánh bằng ID ảnh — mỗi ảnh Pixabay có ID duy nhất
                return oldItem.imageItem.id == newItem.imageItem.id
            }

            override fun areContentsTheSame(
                oldItem: ProcessedImage,
                newItem: ProcessedImage
            ): Boolean {
                return oldItem == newItem
            }
        }
    }
}