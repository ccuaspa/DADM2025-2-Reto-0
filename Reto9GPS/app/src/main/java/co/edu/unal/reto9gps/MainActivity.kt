package co.edu.unal.reto9gps // Asegúrate de que este sea tu paquete exacto

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope // Import para Coroutines
import androidx.preference.PreferenceManager
import co.edu.unal.reto9gps.databinding.ActivityMainBinding
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import org.json.JSONException
import org.json.JSONObject
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.ItemizedIconOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.OverlayItem
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers // Import para hilos
import kotlinx.coroutines.launch // Import para coroutines
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var map: MapView
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var userMarker: Marker? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                getLocation()
            } else {
                Toast.makeText(this, "Permiso de ubicación necesario.", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)

        // --- Mover la configuración de osmdroid a un hilo secundario ---
        lifecycleScope.launch(Dispatchers.IO) { // Hilo de I/O (para disco)
            val context = applicationContext
            Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
            Configuration.getInstance().userAgentValue = context.packageName
        }
        // --- Fin de la configuración ---

        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        map = binding.map
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.controller.setZoom(15.0)
        map.setMultiTouchControls(true)

        checkLocationPermission()
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getLocation()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                Toast.makeText(this, "Se necesita permiso de ubicación.", Toast.LENGTH_LONG).show()
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    // --- Función getLocation MODIFICADA ---
    @SuppressLint("MissingPermission")
    private fun getLocation() {
        // Usamos getCurrentLocation en lugar de lastLocation para forzar una nueva lectura
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val userLocation = GeoPoint(location.latitude, location.longitude)
                    Log.d("MAP_DEBUG", "Ubicación actual obtenida: ${userLocation.latitude}, ${userLocation.longitude}")
                    map.controller.setCenter(userLocation)
                    map.controller.animateTo(userLocation)
                    addUserMarker(userLocation)

                    val radius = getRadiusPreference()
                    findNearbyPOIs(userLocation, radius)

                } else {
                    Log.d("MAP_DEBUG", "getCurrentLocation() devolvió null.")
                    Toast.makeText(this, "No se pudo obtener la ubicación. Activa el GPS.", Toast.LENGTH_LONG).show()
                    map.controller.setCenter(GeoPoint(4.60971, -74.08175))
                }
            }
            .addOnFailureListener { e ->
                Log.e("MAP_DEBUG", "Error getting location", e)
                Toast.makeText(this, "Error al obtener ubicación: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
    // --- Fin de la modificación ---

    private fun addUserMarker(location: GeoPoint) {
        Log.d("MAP_DEBUG", "Intentando añadir marcador de usuario en: ${location.latitude}, ${location.longitude}")
        userMarker?.let {
            Log.d("MAP_DEBUG", "Eliminando marcador de usuario anterior.")
            map.overlays.remove(it)
        }
        userMarker = Marker(map)
        userMarker?.position = location
        userMarker?.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        userMarker?.title = "Tu ubicación"
        userMarker?.icon = ContextCompat.getDrawable(this, org.osmdroid.library.R.drawable.person)
        userMarker?.let {
            map.overlays.add(it)
            Log.d("MAP_DEBUG", "Marcador de usuario añadido. Overlays totales: ${map.overlays.size}")
        }
        map.invalidate()
        Log.d("MAP_DEBUG", "Mapa invalidado (marcador usuario).")
    }

    private fun findNearbyPOIs(location: GeoPoint, radiusKm: Float) {
        val radiusMeters = radiusKm * 1000
        val requestQueue = Volley.newRequestQueue(this)
        val query = """
            [out:json][timeout:25];
            (
              node["amenity"~"hospital|restaurant|cafe"](around:${radiusMeters},${location.latitude},${location.longitude});
              way["amenity"~"hospital|restaurant|cafe"](around:${radiusMeters},${location.latitude},${location.longitude});
              relation["amenity"~"hospital|restaurant|cafe"](around:${radiusMeters},${location.latitude},${location.longitude});
              node["tourism"~"museum|hotel|attraction"](around:${radiusMeters},${location.latitude},${location.longitude});
              way["tourism"~"museum|hotel|attraction"](around:${radiusMeters},${location.latitude},${location.longitude});
              relation["tourism"~"museum|hotel|attraction"](around:${radiusMeters},${location.latitude},${location.longitude});
            );
            out center;
            """.trimIndent()

        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val url = "https://overpass-api.de/api/interpreter?data=$encodedQuery"
            Log.d("MAP_DEBUG", "URL de consulta Overpass: $url")

            val stringRequest = StringRequest(Request.Method.GET, url,
                { response ->
                    Log.d("MAP_DEBUG", "Respuesta de Overpass recibida.")
                    parseOverpassResponse(response)
                },
                { error ->
                    Log.e("MAP_DEBUG", "Error de red buscando POIs", error)
                    Toast.makeText(this, "Error de red al buscar POIs: ${error.message}", Toast.LENGTH_LONG).show()
                })

            requestQueue.add(stringRequest)
            Toast.makeText(this, "Buscando POIs cercanos...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("MAP_DEBUG", "Error codificando consulta", e)
            Toast.makeText(this, "Error al codificar la consulta: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun parseOverpassResponse(response: String) {
        val poiOverlays = mutableListOf<OverlayItem>()
        try {
            Log.d("MAP_DEBUG", "Procesando respuesta de Overpass...")
            val jsonResponse = JSONObject(response)
            val elements = jsonResponse.getJSONArray("elements")
            Log.d("MAP_DEBUG", "Se encontraron ${elements.length()} elementos.")

            for (i in 0 until elements.length()) {
                val element = elements.getJSONObject(i)
                val tags = element.optJSONObject("tags")
                val name = tags?.optString("name", "POI sin nombre") ?: "POI sin nombre"
                val amenity = tags?.optString("amenity")
                val tourism = tags?.optString("tourism")
                var poiType = when {
                    !amenity.isNullOrEmpty() -> amenity.replaceFirstChar { it.titlecase() }
                    !tourism.isNullOrEmpty() -> tourism.replaceFirstChar { it.titlecase() }
                    else -> "Desconocido"
                }

                var lat = element.optDouble("lat", Double.NaN)
                var lon = element.optDouble("lon", Double.NaN)
                if (lat.isNaN() || lon.isNaN()) {
                    val center = element.optJSONObject("center")
                    if (center != null) {
                        lat = center.optDouble("lat", Double.NaN)
                        lon = center.optDouble("lon", Double.NaN)
                    }
                }

                if (!lat.isNaN() && !lon.isNaN()) {
                    val poiPoint = GeoPoint(lat, lon)
                    val overlayItem = OverlayItem(name, "Tipo: $poiType", poiPoint)
                    overlayItem.setMarker(ContextCompat.getDrawable(this, org.osmdroid.library.R.drawable.marker_default))
                    poiOverlays.add(overlayItem)
                } else {
                    Log.w("MAP_DEBUG", "POI '$name' omitido, faltan coordenadas.")
                }
            }
            Log.d("MAP_DEBUG", "Procesamiento completo. ${poiOverlays.size} POIs preparados.")
            addPOIsToMap(poiOverlays)

        } catch (e: JSONException) {
            Log.e("MAP_DEBUG", "Error procesando JSON", e)
            Toast.makeText(this, "Error al procesar POIs: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun addPOIsToMap(poiItems: List<OverlayItem>) {
        Log.d("MAP_DEBUG", "Añadiendo POIs al mapa. Overlays actuales: ${map.overlays.size}")
        val overlaysToRemove = map.overlays.filterIsInstance<ItemizedIconOverlay<OverlayItem>>()
        if (overlaysToRemove.isNotEmpty()) {
            Log.d("MAP_DEBUG", "Eliminando ${overlaysToRemove.size} capas de POI anteriores.")
            map.overlays.removeAll(overlaysToRemove.toSet())
        }

        if (poiItems.isNotEmpty()) {
            Log.d("MAP_DEBUG", "Creando nueva capa ItemizedIconOverlay con ${poiItems.size} POIs.")
            val poiOverlay = ItemizedIconOverlay<OverlayItem>(
                poiItems,
                object : ItemizedIconOverlay.OnItemGestureListener<OverlayItem> {
                    override fun onItemSingleTapUp(index: Int, item: OverlayItem): Boolean {
                        Toast.makeText(this@MainActivity, "${item.title}\n${item.snippet}", Toast.LENGTH_LONG).show()
                        return true
                    }
                    override fun onItemLongPress(index: Int, item: OverlayItem): Boolean {
                        return false
                    }
                },
                applicationContext
            )
            map.overlays.add(poiOverlay)
            Log.d("MAP_DEBUG", "Capa de POIs añadida. Overlays totales ahora: ${map.overlays.size}")
            Toast.makeText(this, "Se encontraron ${poiItems.size} POIs.", Toast.LENGTH_SHORT).show()
        } else {
            Log.d("MAP_DEBUG", "No se encontraron POIs para mostrar.")
            Toast.makeText(this, "No se encontraron POIs cercanos.", Toast.LENGTH_SHORT).show()
        }
        map.invalidate()
        Log.d("MAP_DEBUG", "Mapa invalidado (POIs).")
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun getRadiusPreference(): Float {
        val sharedPreferences: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        return sharedPreferences.getString("radius_preference_key", "5")?.toFloatOrNull() ?: 5.0f
    }
}