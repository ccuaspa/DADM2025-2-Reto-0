package co.edu.unal.puntosposconsumo // Reemplaza con tu nombre de paquete

import com.google.gson.annotations.SerializedName

// Esta data class representa un solo punto de combustible del dataset x6id-4v3g
data class PuntoCombustible(

    @SerializedName("estacion_de_servicio") // El nombre exacto en el JSON
    val estacionDeServicio: String, // El nombre que usaremos en nuestro código

    @SerializedName("direccion")
    val direccion: String,

    @SerializedName("producto")
    val producto: String,

    @SerializedName("precio")
    val precio: String,

    @SerializedName("departamentonombre")
    val departamentoNombre: String,

    @SerializedName("municipionombre")
    val municipioNombre: String

    // No necesitamos añadir todos los campos, solo los que vamos a usar.
)