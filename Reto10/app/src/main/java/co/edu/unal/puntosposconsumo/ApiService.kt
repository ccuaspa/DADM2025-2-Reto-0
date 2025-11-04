package co.edu.unal.puntosposconsumo // Reemplaza con tu nombre de paquete

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    // La URL base sigue siendo "https://www.datos.gov.co/"

    // Endpoint actualizado al nuevo dataset: x6id-4v3g
    @GET("resource/x6id-4v3g.json")
    suspend fun getPuntosCombustible(
        // Parámetros de filtro actualizados a los nombres de API correctos
        @Query("departamentonombre") departamento: String,
        @Query("municipionombre") municipio: String
    ): List<PuntoCombustible> // Devuelve una lista de la nueva data class
}