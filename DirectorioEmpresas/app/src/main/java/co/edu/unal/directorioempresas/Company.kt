package co.edu.unal.directorioempresas

data class Company(
    val id: Int,
    val name: String,
    val url: String,
    val phone: String,
    val email: String,
    val products: String,
    val classification: String
)