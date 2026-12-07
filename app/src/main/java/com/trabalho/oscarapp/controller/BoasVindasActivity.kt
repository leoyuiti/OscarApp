package com.trabalho.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.trabalho.oscarapp.R
import com.trabalho.oscarapp.dao.VotoDAO
import com.trabalho.oscarapp.model.Sessao

class BoasVindasActivity : AppCompatActivity() {
    private lateinit var tvBemVindo: TextView
    private lateinit var tvToken: TextView
    private lateinit var tvStatus: TextView
    private lateinit var votoDAO: VotoDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!exigirLogin()) return
        setContentView(R.layout.activity_boas_vindas)

        tvBemVindo = findViewById(R.id.tvBemVindo)
        tvToken = findViewById(R.id.tvToken)
        tvStatus = findViewById(R.id.tvStatus)
        votoDAO = VotoDAO(this)

        tvBemVindo.text = "Bem-vindo(a), ${Sessao.nome}!"
        tvToken.text = Sessao.token.toString()
    }

    override fun onResume() {
        super.onResume()
        if (!Sessao.logado) return
        val voto = votoDAO.getVoto(Sessao.usuarioId)
        tvStatus.text = when {
            Sessao.jaVotou || voto?.confirmado == true -> "✔ Seus votos já foram confirmados"
            voto?.filmeNome != null && voto.diretorNome != null -> "Votos escolhidos. Falta confirmar!"
            voto?.filmeNome != null -> "Filme escolhido. Falta votar no diretor."
            voto?.diretorNome != null -> "Diretor escolhido. Falta votar no filme."
            else -> "Você ainda não votou."
        }
    }

    fun votarFilme(view: View) {
        startActivity(Intent(this, FilmesActivity::class.java))
    }

    fun votarDiretor(view: View) {
        startActivity(Intent(this, DiretorActivity::class.java))
    }

    fun confirmarVoto(view: View) {
        startActivity(Intent(this, ConfirmarVotoActivity::class.java))
    }

    fun sair(view: View) {
        AlertDialog.Builder(this)
            .setTitle("Sair")
            .setMessage("Deseja encerrar a sessão?")
            .setPositiveButton("Sair") { _, _ ->
                Sessao.limpar()
                irParaLogin()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
