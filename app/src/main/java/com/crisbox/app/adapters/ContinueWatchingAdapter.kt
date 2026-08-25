package com.crisbox.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.crisbox.app.R
import com.crisbox.app.models.WatchProgress

class ContinueWatchingAdapter(
    private var list: List<WatchProgress>,
    private val onItemClick: (WatchProgress) -> Unit
) : RecyclerView.Adapter<ContinueWatchingAdapter.CwViewHolder>() {

    fun updateList(newList: List<WatchProgress>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CwViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_continue_watching, parent, false)
        return CwViewHolder(view)
    }

    override fun onBindViewHolder(holder: CwViewHolder, position: Int) {
        holder.bind(list[position], onItemClick)
    }

    override fun getItemCount(): Int = list.size

    class CwViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivThumbnail: ImageView = itemView.findViewById(R.id.ivCwThumbnail)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvCwTitle)
        private val pbProgress: ProgressBar = itemView.findViewById(R.id.pbCwProgress)

        fun bind(progress: WatchProgress, onClick: (WatchProgress) -> Unit) {
            tvTitle.text = progress.title
            pbProgress.progress = progress.percent

            if (progress.posterUrl.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(progress.posterUrl)
                    .centerCrop()
                    .into(ivThumbnail)
            }

            itemView.setOnClickListener { onClick(progress) }
        }
    }
}
