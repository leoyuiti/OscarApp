package com.trabalho.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.trabalho.oscarapp.R
import com.trabalho.oscarapp.api.RetrofitClient
import com.trabalho.oscarapp.dao.VotoDAO
import com.trabalho.oscarapp.model.LoginRequest
import com.trabalho.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var etLogin: EditText
    private lateinit var etSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvErro: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etLogin = findViewById(R.id.etLogin)
        etSenha = findViewById(R.id.etSenha)
        btnEntrar = findViewById(R.id.btnEntrar)
        progressBar = findViewById(R.id.progressBar)
        tvErro = findViewById(R.id.tvErro)
    }

    fun entrar(view: View) {
        val login = etLogin.text.toString().trim()
        val senha = etSenha.text.toString()
        tvErro.visibility = View.GONE

        var valido = true
        if (login.isEmpty()) {
            etLogin.error = "Informe o login"
            valido = false
        }
        if (senha.isEmpty()) {
            etSenha.error = "Informe a senha"
            valido = false
        }
        if (!valido) return

        loginApi(login, senha)
    }

    private fun loginApi(login: String, senha: String) {
        lifecycleScope.launch {
            try {
                showProgressBar()
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.sistemaCentralApi.login(LoginRequest(login, senha))
                }
                hideProgressBar()

                val corpo = response.body()
                if (response.isSuccessful && corpo != null && corpo.sucesso) {
                    Sessao.usuarioId = corpo.usuarioId ?: 0
                    Sessao.login = login
                    Sessao.nome = corpo.nome ?: login
                    Sessao.token = corpo.token ?: -1
                    Sessao.jaVotou = corpo.jaVotou ?: false

                    if (Sessao.jaVotou) {
                        VotoDAO(this@MainActivity)
                            .marcarConfirmado(Sessao.usuarioId, corpo.filmeVotado, corpo.diretorVotado)
                    }

                    etSenha.text.clear()
                    startActivity(Intent(this@MainActivity, BoasVindasActivity::class.java))
                    finish()
                } else {
                    val mensagem = RetrofitClient.lerErro(response.errorBody())
                        ?: corpo?.mensagem
                        ?: "Login ou senha incorretos"
                    mostrarErro(mensagem)
                }
            } catch (e: Exception) {
                hideProgressBar()
                Log.e("MainActivity", "Erro ao autenticar", e)
                mostrarErro("Não foi possível conectar ao servidor. Verifique sua conexão.")
            }
        }
    }

    private fun mostrarErro(mensagem: String) {
        tvErro.text = mensagem
        tvErro.visibility = View.VISIBLE
    }

    private fun showProgressBar() {
        progressBar.visibility = View.VISIBLE
        btnEntrar.isEnabled = false
    }

    private fun hideProgressBar() {
        progressBar.visibility = View.GONE
        btnEntrar.isEnabled = true
    }
}
