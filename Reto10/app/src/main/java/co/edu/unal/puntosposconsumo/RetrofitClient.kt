package co.edu.unal.puntosposconsumo // Reemplaza con tu nombre de paquete

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // La URL base del API de datos.gov.co
    private const val BASE_URL = "https://www.datos.gov.co/"

    // Creamos una única instancia de Retrofit usando lazy initialization
    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // Le decimos que use Gson
            .build()

        retrofit.create(ApiService::class.java)
    }
}