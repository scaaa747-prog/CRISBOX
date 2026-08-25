package com.crisbox.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.crisbox.app.R

class EpisodeAdapter(
    private val seasonNumber: Int,
    private val episodeCount: Int,
    private val onEpisodeClick: (episodeNumber: Int) -> Unit
) : RecyclerView.Adapter<EpisodeAdapter.EpisodeViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EpisodeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_episode_card, parent, false)
        return EpisodeViewHolder(view)
    }

    override fun onBindViewHolder(holder: EpisodeViewHolder, position: Int) {
        val epNum = position + 1
        holder.bind(seasonNumber, epNum, onEpisodeClick)
    }

    override fun getItemCount(): Int = episodeCount

    class EpisodeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvEpisodeTitle)
        private val tvMeta: TextView = itemView.findViewById(R.id.tvEpisodeMeta)

        fun bind(season: Int, episode: Int, onClick: (Int) -> Unit) {
            tvTitle.text = if (season > 0) "S$season • Episode $episode" else "Episode $episode"
            tvMeta.text = "Tap to stream in Full HD / 4K"
            itemView.setOnClickListener { onClick(episode) }
        }
    }
}
