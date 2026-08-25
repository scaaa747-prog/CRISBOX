package com.crisbox.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.crisbox.app.R
import com.crisbox.app.models.Movie

class MovieAdapter(
    private var movies: List<Movie>,
    private val isGrid: Boolean = false,
    private val onItemClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    fun updateList(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val layoutId = if (isGrid) R.layout.item_movie_grid else R.layout.item_movie_card
        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return MovieViewHolder(view, isGrid)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.bind(movie, onItemClick)
    }

    override fun getItemCount(): Int = movies.size

    class MovieViewHolder(itemView: View, private val isGrid: Boolean) : RecyclerView.ViewHolder(itemView) {
        private val ivPoster: ImageView = itemView.findViewById(if (isGrid) R.id.ivGridPoster else R.id.ivPoster)
        private val tvTitle: TextView = itemView.findViewById(if (isGrid) R.id.tvGridTitle else R.id.tvMovieTitle)
        private val tvRating: TextView = itemView.findViewById(if (isGrid) R.id.tvGridRating else R.id.tvRating)
        private val tvSubtitle: TextView = itemView.findViewById(if (isGrid) R.id.tvGridSubtitle else R.id.tvYearGenre)

        fun bind(movie: Movie, onClick: (Movie) -> Unit) {
            tvTitle.text = movie.title
            tvRating.text = movie.displayRating
            tvSubtitle.text = "${movie.displayYear} • ${if (movie.isSeries) "Series" else "Movie"}"

            val imageUrl = movie.posterUrl.ifEmpty { movie.backdropUrl }
            if (imageUrl.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(imageUrl)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .centerCrop()
                    .into(ivPoster)
            } else {
                ivPoster.setImageResource(R.drawable.ic_movie)
            }

            itemView.setOnClickListener {
                onClick(movie)
            }
        }
    }
}
