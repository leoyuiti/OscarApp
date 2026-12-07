package com.trabalho.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.trabalho.oscarapp.R
import com.trabalho.oscarapp.api.RetrofitClient
import com.trabalho.oscarapp.dao.VotoDAO
import com.trabalho.oscarapp.model.Filme
import com.trabalho.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FilmesActivity : AppCompatActivity() {
    private lateinit var rvFilmes: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMensagem: TextView
    private lateinit var votoDAO: VotoDAO

    private var filmes: List<Filme> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!exigirLogin()) return
        setContentView(R.layout.activity_filmes)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        rvFilmes = findViewById(R.id.rvFilmes)
        progressBar = findViewById(R.id.progressBar)
        tvMensagem = findViewById(R.id.tvMensagem)
        votoDAO = VotoDAO(this)

        rvFilmes.layoutManager = LinearLayoutManager(this)
        rvFilmes.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))

        buscarFilmes()
    }

    override fun onResume() {
        super.onResume()
        if (!Sessao.logado) return

        if (filmes.isNotEmpty()) montarLista()
    }

    private fun buscarFilmes() {
        lifecycleScope.launch {
            try {
                showProgressBar()
                val resultado = withContext(Dispatchers.IO) {
                    RetrofitClient.academiaApi.getFilmes()
                }
                hideProgressBar()

                filmes = resultado
                if (filmes.isEmpty()) {
                    tvMensagem.text = "Nenhum filme indicado foi encontrado."
                    tvMensagem.visibility = View.VISIBLE
                } else {
                    montarLista()
                }
            } catch (e: Exception) {
                hideProgressBar()
                Log.e("FilmesActivity", "Erro ao buscar filmes", e)
                tvMensagem.text = "Erro ao carregar os filmes. Verifique sua conexão e tente novamente."
                tvMensagem.visibility = View.VISIBLE
            }
        }
    }

    private fun montarLista() {
        val votoAtual = votoDAO.getVoto(Sessao.usuarioId)
        rvFilmes.adapter = FilmesAdapter(this, filmes, votoAtual?.filmeId) { filme ->
            val intent = Intent(this, DetalheFilmeActivity::class.java)
            intent.putExtra("filme", filme)
            startActivity(intent)
        }
    }

    private fun showProgressBar() {
        progressBar.visibility = View.VISIBLE
        rvFilmes.visibility = View.GONE
        tvMensagem.visibility = View.GONE
    }

    private fun hideProgressBar() {
        progressBar.visibility = View.GONE
        rvFilmes.visibility = View.VISIBLE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
