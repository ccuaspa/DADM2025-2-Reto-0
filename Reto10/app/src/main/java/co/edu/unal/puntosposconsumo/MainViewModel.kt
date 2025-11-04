package co.edu.unal.puntosposconsumo // Reemplaza con tu nombre de paquete

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _puntos = MutableLiveData<List<PuntoCombustible>>()
    val puntos: LiveData<List<PuntoCombustible>> = _puntos

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun buscarPuntos(departamento: String, municipio: String) {
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // Llama al nuevo método de la API
                val resultado = RetrofitClient.instance.getPuntosCombustible(departamento, municipio)
                _puntos.value = resultado

                if (resultado.isEmpty()) {
                    _error.value = "No se encontraron resultados para esta búsqueda."
                }
            } catch (e: Exception) {
                _error.value = "Error al conectar con el servidor: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}