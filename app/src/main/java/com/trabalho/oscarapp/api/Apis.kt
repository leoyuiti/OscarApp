package com.trabalho.oscarapp.api

import com.trabalho.oscarapp.model.Diretor
import com.trabalho.oscarapp.model.Filme
import com.trabalho.oscarapp.model.LoginRequest
import com.trabalho.oscarapp.model.LoginResponse
import com.trabalho.oscarapp.model.RespostaServidor
import com.trabalho.oscarapp.model.VotoRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AcademiaApi {
    @GET("filme.json")
    suspend fun getFilmes(): List<Filme>

    @GET("diretor.json")
    suspend fun getDiretores(): List<Diretor>
}

interface SistemaCentralApi {
    @POST("login.php")
    suspend fun login(@Body dados: LoginRequest): Response<LoginResponse>

    @POST("votar.php")
    suspend fun votar(@Body voto: VotoRequest): Response<RespostaServidor>
}
