package com.trabalho.oscarapp.controller

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.trabalho.oscarapp.R
import com.trabalho.oscarapp.api.RetrofitClient
import com.trabalho.oscarapp.dao.VotoDAO
import com.trabalho.oscarapp.model.Diretor
import com.trabalho.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiretorActivity : AppCompatActivity() {
    private lateinit var rgDiretores: RadioGroup
    private lateinit var btnRegistrar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMensagem: TextView
    private lateinit var votoDAO: VotoDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!exigirLogin()) return
        setContentView(R.layout.activity_diretor)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        rgDiretores = findViewById(R.id.rgDiretores)
        btnRegistrar = findViewById(R.id.btnRegistrarDiretor)
        progressBar = findViewById(R.id.progressBar)
        tvMensagem = findViewById(R.id.tvMensagem)
        votoDAO = VotoDAO(this)

        buscarDiretores()
    }

    private fun buscarDiretores() {
        lifecycleScope.launch {
            try {
                showProgressBar()
                val diretores = withContext(Dispatchers.IO) {
                    RetrofitClient.academiaApi.getDiretores()
                }
                hideProgressBar()

                if (diretores.isEmpty()) {
                    tvMensagem.text = "Nenhum diretor indicado foi encontrado."
                    tvMensagem.visibility = View.VISIBLE
                    btnRegistrar.isEnabled = false
                } else {
                    montarRadioGroup(diretores)
                }
            } catch (e: Exception) {
                hideProgressBar()
                Log.e("DiretorActivity", "Erro ao buscar diretores", e)
                tvMensagem.text = "Erro ao carregar os diretores. Verifique sua conexão e tente novamente."
                tvMensagem.visibility = View.VISIBLE
                btnRegistrar.isEnabled = false
            }
        }
    }

    private fun montarRadioGroup(diretores: List<Diretor>) {
        rgDiretores.removeAllViews()
        val voto = votoDAO.getVoto(Sessao.usuarioId)
        val bloqueado = Sessao.jaVotou || voto?.confirmado == true

        for (diretor in diretores) {
            val radio = RadioButton(this)
            radio.id = View.generateViewId()
            radio.text = diretor.nome
            radio.textSize = 18f
            radio.setPadding(16, 24, 16, 24)
            radio.tag = diretor
            radio.isEnabled = !bloqueado
            rgDiretores.addView(radio)

            if (diretor.id == voto?.diretorId) {
                rgDiretores.check(radio.id)
            }
        }

        if (bloqueado) {
            btnRegistrar.isEnabled = false
            btnRegistrar.text = "Votos já confirmados"
            tvMensagem.text = "Seu voto em diretor: ${voto?.diretorNome ?: "-"}"
            tvMensagem.visibility = View.VISIBLE
        } else {
            btnRegistrar.isEnabled = true
        }
    }

    fun registrarVoto(view: View) {
        val voto = votoDAO.getVoto(Sessao.usuarioId)
        if (Sessao.jaVotou || voto?.confirmado == true) {
            Toast.makeText(this, "Seus votos já foram confirmados e não podem ser alterados", Toast.LENGTH_LONG).show()
            return
        }

        val idSelecionado = rgDiretores.checkedRadioButtonId
        if (idSelecionado == -1) {
            Toast.makeText(this, "Selecione um diretor", Toast.LENGTH_SHORT).show()
            return
        }

        val radio = findViewById<RadioButton>(idSelecionado)
        val diretor = radio.tag as Diretor
        votoDAO.salvarDiretor(Sessao.usuarioId, diretor)
        Toast.makeText(this, "Voto em \"${diretor.nome}\" registrado! Confirme na tela Confirmar Voto.", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun showProgressBar() {
        progressBar.visibility = View.VISIBLE
        btnRegistrar.isEnabled = false
        tvMensagem.visibility = View.GONE
    }

    private fun hideProgressBar() {
        progressBar.visibility = View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
