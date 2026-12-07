package com.trabalho.oscarapp.controller

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.trabalho.oscarapp.R
import com.trabalho.oscarapp.model.Filme
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso

class FilmesAdapter(
    private val context: Context,
    private val filmes: List<Filme>,
    private val filmeVotadoId: String?,
    private val click: (Filme) -> Unit
) : RecyclerView.Adapter<FilmesAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_filme, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = filmes.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(filmes[position])
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        private val tvNome: TextView = itemView.findViewById(R.id.tvNomeFilme)
        private val tvGenero: TextView = itemView.findViewById(R.id.tvGeneroFilme)
        private val tvSeuVoto: TextView = itemView.findViewById(R.id.tvSeuVoto)

        fun bind(filme: Filme) {
            tvNome.text = filme.nome
            tvGenero.text = filme.genero
            tvSeuVoto.visibility = if (filme.id == filmeVotadoId) View.VISIBLE else View.GONE

            Picasso.get()
                .load(filme.foto?.trim()?.ifEmpty { null })
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .fit()
                .centerCrop()
                .into(ivPoster, object : Callback {
                    override fun onSuccess() {}
                    override fun onError(e: Exception?) {
                        Log.e("Poster", "Falha ao carregar ${filme.nome}: ${filme.foto}", e)
                    }
                })

            itemView.setOnClickListener { click(filme) }
        }
    }
}
