package com.trabalho.oscarapp.api

import com.trabalho.oscarapp.model.RespostaServidor
import com.google.gson.Gson
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val URL_ACADEMIA = "http://200.236.3.97/"

    const val URL_SISTEMA_CENTRAL = "http://10.0.2.2/oscar-api/"

    val academiaApi: AcademiaApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_ACADEMIA)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AcademiaApi::class.java)
    }

    val sistemaCentralApi: SistemaCentralApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_SISTEMA_CENTRAL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SistemaCentralApi::class.java)
    }

    fun lerErro(corpo: ResponseBody?): String? {
        return try {
            Gson().fromJson(corpo?.string(), RespostaServidor::class.java)?.mensagem
        } catch (e: Exception) {
            null
        }
    }
}
