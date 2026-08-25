package com.crisbox.app.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.crisbox.app.R
import com.crisbox.app.models.SeasonData

class SeasonAdapter(
    private val seasons: List<SeasonData>,
    private val onSeasonSelected: (SeasonData, Int) -> Unit
) : RecyclerView.Adapter<SeasonAdapter.SeasonViewHolder>() {

    var selectedIndex = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeasonViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_season_chip, parent, false)
        return SeasonViewHolder(view)
    }

    override fun onBindViewHolder(holder: SeasonViewHolder, position: Int) {
        val season = seasons[position]
        holder.bind(season, position == selectedIndex) {
            val prev = selectedIndex
            selectedIndex = position
            notifyItemChanged(prev)
            notifyItemChanged(selectedIndex)
            onSeasonSelected(season, position)
        }
    }

    override fun getItemCount(): Int = seasons.size

    class SeasonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvSeason: TextView = itemView.findViewById(R.id.tvSeasonName)

        fun bind(season: SeasonData, isSelected: Boolean, onClick: () -> Unit) {
            val label = if (season.se == 0) "All Episodes" else "Season ${season.se}"
            tvSeason.text = label

            if (isSelected) {
                tvSeason.setBackgroundResource(R.drawable.bg_chip_selected)
                tvSeason.setTextColor(Color.WHITE)
            } else {
                tvSeason.setBackgroundResource(R.drawable.bg_chip_unselected)
                tvSeason.setTextColor(ContextCompat.getColor(itemView.context, R.color.text_secondary))
            }

            itemView.setOnClickListener { onClick() }
        }
    }
}
