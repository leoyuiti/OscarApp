package com.trabalho.oscarapp.model

import java.io.Serializable

data class Filme(
    val id: String,
    val nome: String,
    val genero: String?,
    val foto: String?
) : Serializable

data class Diretor(
    val id: String,
    val nome: String
) : Serializable

data class LoginRequest(
    val login: String,
    val senha: String
)

data class LoginResponse(
    val sucesso: Boolean,
    val mensagem: String?,
    val usuarioId: Int?,
    val nome: String?,
    val token: Int?,
    val jaVotou: Boolean?,
    val filmeVotado: String?,
    val diretorVotado: String?
)

data class VotoRequest(
    val usuarioId: Int,
    val token: Int,
    val filmeId: String,
    val filmeNome: String,
    val diretorId: String,
    val diretorNome: String
)

data class RespostaServidor(
    val sucesso: Boolean,
    val mensagem: String?
)

data class VotoLocal(
    val usuarioId: Int,
    val filmeId: String?,
    val filmeNome: String?,
    val diretorId: String?,
    val diretorNome: String?,
    val confirmado: Boolean
)
