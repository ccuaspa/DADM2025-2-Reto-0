package co.edu.unal.directorioempresas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CompanyAdapter(
    // La lista de empresas que se mostrará
    private var companies: List<Company>,
    // Función que se ejecutará al hacer clic en un item (para editar)
    val onItemClick: (Company) -> Unit,
    // Función que se ejecutará con un clic largo (para borrar)
    val onItemLongClick: (Company) -> Unit
) : RecyclerView.Adapter<CompanyAdapter.ViewHolder>() {

    // Esta clase interna representa cada item individual de la lista
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(android.R.id.text1)
        val classificationTextView: TextView = view.findViewById(android.R.id.text2)
    }

    // Crea una nueva vista para un item de la lista
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Usamos un layout simple que viene con Android y tiene dos líneas de texto
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    // Conecta los datos de una empresa con la vista de un item
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val company = companies[position]
        holder.nameTextView.text = company.name
        holder.classificationTextView.text = company.classification

        // Configura los listeners para los clics
        holder.itemView.setOnClickListener { onItemClick(company) }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(company)
            true // Indica que hemos manejado el evento
        }
    }

    // Devuelve el número total de items en la lista
    override fun getItemCount() = companies.size

    // Función para actualizar la lista de empresas y refrescar el RecyclerView
    fun updateData(newCompanies: List<Company>) {
        companies = newCompanies
        notifyDataSetChanged()
    }
}