package com.trabalho.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.trabalho.oscarapp.R
import com.trabalho.oscarapp.api.RetrofitClient
import com.trabalho.oscarapp.dao.VotoDAO
import com.trabalho.oscarapp.model.Sessao
import com.trabalho.oscarapp.model.VotoLocal
import com.trabalho.oscarapp.model.VotoRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConfirmarVotoActivity : AppCompatActivity() {
    private lateinit var tvFilme: TextView
    private lateinit var tvDiretor: TextView
    private lateinit var tvStatus: TextView
    private lateinit var etToken: EditText
    private lateinit var btnConfirmar: Button
    private lateinit var btnTrocarFilme: Button
    private lateinit var btnTrocarDiretor: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var votoDAO: VotoDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!exigirLogin()) return
        setContentView(R.layout.activity_confirmar_voto)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        tvFilme = findViewById(R.id.tvFilmeVotado)
        tvDiretor = findViewById(R.id.tvDiretorVotado)
        tvStatus = findViewById(R.id.tvStatusVoto)
        etToken = findViewById(R.id.etToken)
        btnConfirmar = findViewById(R.id.btnConfirmar)
        btnTrocarFilme = findViewById(R.id.btnTrocarFilme)
        btnTrocarDiretor = findViewById(R.id.btnTrocarDiretor)
        progressBar = findViewById(R.id.progressBar)
        votoDAO = VotoDAO(this)
    }

    override fun onResume() {
        super.onResume()
        if (!Sessao.logado) return
        atualizarTela()
    }

    private fun atualizarTela() {
        val voto = votoDAO.getVoto(Sessao.usuarioId)
        tvFilme.text = voto?.filmeNome ?: "Nenhum filme escolhido"
        tvDiretor.text = voto?.diretorNome ?: "Nenhum diretor escolhido"

        if (bloqueado(voto)) {
            etToken.isEnabled = false
            btnConfirmar.isEnabled = false
            btnTrocarFilme.isEnabled = false
            btnTrocarDiretor.isEnabled = false
            tvStatus.text = "✔ Votos confirmados. Não é mais possível alterá-los."
            tvStatus.visibility = View.VISIBLE
        } else {
            etToken.isEnabled = true
            btnConfirmar.isEnabled = true
            btnTrocarFilme.isEnabled = true
            btnTrocarDiretor.isEnabled = true
            tvStatus.visibility = View.GONE
        }
    }

    private fun bloqueado(voto: VotoLocal?): Boolean = Sessao.jaVotou || voto?.confirmado == true

    fun trocarFilme(view: View) {
        startActivity(Intent(this, FilmesActivity::class.java))
    }

    fun trocarDiretor(view: View) {
        startActivity(Intent(this, DiretorActivity::class.java))
    }

    fun confirmar(view: View) {
        val voto = votoDAO.getVoto(Sessao.usuarioId)
        if (bloqueado(voto)) return

        val filmeId = voto?.filmeId
        val filmeNome = voto?.filmeNome
        val diretorId = voto?.diretorId
        val diretorNome = voto?.diretorNome
        if (filmeId == null || filmeNome == null) {
            mostrarAlerta("Voto incompleto", "Escolha um filme antes de confirmar.")
            return
        }
        if (diretorId == null || diretorNome == null) {
            mostrarAlerta("Voto incompleto", "Escolha um diretor antes de confirmar.")
            return
        }
        val textoToken = etToken.text.toString().trim()
        if (textoToken.isEmpty()) {
            etToken.error = "Informe o token recebido no login"
            return
        }
        val token = textoToken.toIntOrNull()
        if (token == null || token < 0 || token > 100) {
            etToken.error = "O token é um número entre 0 e 100"
            return
        }

        val request = VotoRequest(
            usuarioId = Sessao.usuarioId,
            token = token,
            filmeId = filmeId,
            filmeNome = filmeNome,
            diretorId = diretorId,
            diretorNome = diretorNome
        )
        votarApi(request)
    }

    private fun votarApi(request: VotoRequest) {
        lifecycleScope.launch {
            try {
                showProgressBar()
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.sistemaCentralApi.votar(request)
                }
                hideProgressBar()

                val corpo = response.body()
                if (response.isSuccessful && corpo != null && corpo.sucesso) {
                    votoDAO.marcarConfirmado(Sessao.usuarioId)
                    Sessao.jaVotou = true
                    etToken.text.clear()
                    atualizarTela()
                    mostrarAlerta("Sucesso!", corpo.mensagem ?: "Seus votos foram registrados. Obrigado por votar!")
                } else {
                    val mensagem = RetrofitClient.lerErro(response.errorBody())
                        ?: corpo?.mensagem
                        ?: "Não foi possível registrar o voto."

                    if (response.code() == 409) {
                        votoDAO.marcarConfirmado(Sessao.usuarioId)
                        Sessao.jaVotou = true
                        atualizarTela()
                    }
                    mostrarAlerta("Falha ao votar", mensagem)
                }
            } catch (e: Exception) {
                hideProgressBar()
                Log.e("ConfirmarVotoActivity", "Erro ao enviar voto", e)
                mostrarAlerta("Erro", "Não foi possível conectar ao servidor. Tente novamente.")
            }
        }
    }

    private fun mostrarAlerta(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showProgressBar() {
        progressBar.visibility = View.VISIBLE
        btnConfirmar.isEnabled = false
    }

    private fun hideProgressBar() {
        progressBar.visibility = View.GONE
        btnConfirmar.isEnabled = true
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
