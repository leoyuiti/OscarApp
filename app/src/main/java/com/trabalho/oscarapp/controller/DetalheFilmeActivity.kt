package com.trabalho.oscarapp.controller

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.trabalho.oscarapp.R
import com.trabalho.oscarapp.dao.VotoDAO
import com.trabalho.oscarapp.model.Filme
import com.trabalho.oscarapp.model.Sessao
import com.squareup.picasso.Picasso

class DetalheFilmeActivity : AppCompatActivity() {
    private lateinit var ivPoster: ImageView
    private lateinit var tvNome: TextView
    private lateinit var tvGenero: TextView
    private lateinit var tvAviso: TextView
    private lateinit var btnVotar: Button
    private lateinit var votoDAO: VotoDAO

    private var filme: Filme? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!exigirLogin()) return
        setContentView(R.layout.activity_detalhe_filme)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ivPoster = findViewById(R.id.ivPosterGrande)
        tvNome = findViewById(R.id.tvNomeDetalhe)
        tvGenero = findViewById(R.id.tvGeneroDetalhe)
        tvAviso = findViewById(R.id.tvAviso)
        btnVotar = findViewById(R.id.btnVotarFilme)
        votoDAO = VotoDAO(this)

        filme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("filme", Filme::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("filme") as Filme?
        }

        filme?.let {
            tvNome.text = it.nome
            tvGenero.text = it.genero
            supportActionBar?.title = it.nome
            Picasso.get()
                .load(it.foto?.trim()?.ifEmpty { null })
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .fit()
                .centerInside()
                .into(ivPoster)
        } ?: finish()
    }

    override fun onResume() {
        super.onResume()
        if (!Sessao.logado) return
        atualizarEstado()
    }

    private fun atualizarEstado() {
        val voto = votoDAO.getVoto(Sessao.usuarioId)
        val bloqueado = Sessao.jaVotou || voto?.confirmado == true

        when {
            bloqueado -> {
                btnVotar.isEnabled = false
                btnVotar.text = "Votos já confirmados"
                tvAviso.text = "Seu voto em filme: ${voto?.filmeNome ?: "-"}"
                tvAviso.visibility = View.VISIBLE
            }
            voto?.filmeId == filme?.id -> {
                btnVotar.isEnabled = false
                btnVotar.text = "Este é o seu voto"
                tvAviso.visibility = View.GONE
            }
            else -> {
                btnVotar.isEnabled = true
                btnVotar.text = "Votar"
                if (voto?.filmeNome != null) {
                    tvAviso.text = "Voto atual: ${voto.filmeNome}. Votar aqui troca sua escolha."
                    tvAviso.visibility = View.VISIBLE
                } else {
                    tvAviso.visibility = View.GONE
                }
            }
        }
    }

    fun votar(view: View) {
        val f = filme ?: return
        val voto = votoDAO.getVoto(Sessao.usuarioId)
        if (Sessao.jaVotou || voto?.confirmado == true) {
            Toast.makeText(this, "Seus votos já foram confirmados e não podem ser alterados", Toast.LENGTH_LONG).show()
            return
        }
        votoDAO.salvarFilme(Sessao.usuarioId, f)
        Toast.makeText(this, "Voto em \"${f.nome}\" registrado! Confirme na tela Confirmar Voto.", Toast.LENGTH_LONG).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
