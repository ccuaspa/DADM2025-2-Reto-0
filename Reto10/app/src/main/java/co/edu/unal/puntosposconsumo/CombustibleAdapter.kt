package co.edu.unal.puntosposconsumo // Reemplaza con tu nombre de paquete

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class CombustibleAdapter(
    private var dataSet: List<PuntoCombustible>
) : RecyclerView.Adapter<CombustibleAdapter.PuntoViewHolder>() {

    /**
     * El ViewHolder representa una sola fila de la lista.
     * Mantiene las referencias a las vistas (TextViews) dentro del 'item_combustible.xml'.
     */
    //  LA CORRECCIÓN ESTÁ AQUÍ DENTRO:
    class PuntoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // Se usa view.findViewById(...) para buscar los IDs DENTRO de la fila
        val estacion: TextView = view.findViewById(R.id.tv_estacion)
        val producto: TextView = view.findViewById(R.id.tv_producto)
        val precio: TextView = view.findViewById(R.id.tv_precio)
        val direccion: TextView = view.findViewById(R.id.tv_direccion)
    }

    /**
     * Se llama cuando el RecyclerView necesita crear un nuevo ViewHolder (una nueva fila).
     * Infla (crea) el layout 'item_combustible.xml' y lo devuelve.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PuntoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_combustible, parent, false)
        return PuntoViewHolder(view)
    }

    /**
     * Se llama para poblar los datos en una fila específica (ViewHolder).
     * Toma el objeto 'PuntoCombustible' de la posición dada y asigna sus datos
     * a los TextViews correspondientes.
     */
    override fun onBindViewHolder(holder: PuntoViewHolder, position: Int) {
        val punto = dataSet[position]

        // Formateador para el precio
        val format = NumberFormat.getCurrencyInstance(Locale("es", "CO"))
        format.maximumFractionDigits = 0

        holder.estacion.text = punto.estacionDeServicio
        holder.producto.text = punto.producto
        holder.direccion.text = "Dirección: ${punto.direccion}"
        holder.precio.text = try {
            format.format(punto.precio.toDouble())
        } catch (e: NumberFormatException) {
            "Precio: ${punto.precio}" // fallback si el precio no es un número
        }
    }

    /**
     * Devuelve la cantidad total de elementos en la lista de datos.
     */
    override fun getItemCount() = dataSet.size

    /**
     * Función personalizada para actualizar la lista de datos del adaptador
     * desde nuestra Activity.
     */
    fun updateData(newData: List<PuntoCombustible>) {
        dataSet = newData
        notifyDataSetChanged()
    }
}