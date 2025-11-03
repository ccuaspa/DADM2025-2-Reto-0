package co.edu.unal.reto9gps // Usa tu nombre de paquete

import android.app.Application
import androidx.preference.PreferenceManager
import org.osmdroid.config.Configuration
// YA NO NECESITAS IMPORTAR BuildConfig

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val context = applicationContext
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
        // Usa packageName en lugar de BuildConfig.APPLICATION_ID
        Configuration.getInstance().userAgentValue = context.packageName
    }
}