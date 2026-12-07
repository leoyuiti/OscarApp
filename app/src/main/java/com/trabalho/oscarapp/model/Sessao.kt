package com.trabalho.oscarapp.model

object Sessao {
    var usuarioId: Int = 0
    var login: String = ""
    var nome: String = ""
    var token: Int = -1
    var jaVotou: Boolean = false

    val logado: Boolean
        get() = usuarioId > 0

    fun limpar() {
        usuarioId = 0
        login = ""
        nome = ""
        token = -1
        jaVotou = false
    }
}
