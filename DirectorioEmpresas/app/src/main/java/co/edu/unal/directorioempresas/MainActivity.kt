package co.edu.unal.directorioempresas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import co.edu.unal.directorioempresas.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dataSource: CompanyDataSource
    private lateinit var companyAdapter: CompanyAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Inicializamos el dataSource, que es nuestra conexión a la base de datos
        dataSource = CompanyDataSource(this)

        // 2. Configuramos el RecyclerView y su adaptador
        setupRecyclerView()

        // 3. Configuramos el botón flotante para añadir nuevas empresas
        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditCompanyActivity::class.java)
            startActivity(intent)
        }

        // 4. Configuramos los campos de texto para filtrar la lista
        setupFilters()
    }

    override fun onResume() {
        super.onResume()
        // Cada vez que volvemos a esta pantalla (ej. después de añadir o editar),
        // recargamos la lista para mostrar los cambios.
        loadCompanies()
    }

    private fun setupRecyclerView() {
        companyAdapter = CompanyAdapter(
            companies = emptyList(),
            onItemClick = { company ->
                // Acción para el clic normal: Abrir la pantalla de edición
                val intent = Intent(this, AddEditCompanyActivity::class.java)
                intent.putExtra("COMPANY_ID", company.id) // Enviamos el ID de la empresa a editar
                startActivity(intent)
            },
            onItemLongClick = { company ->
                // Acción para el clic largo: Mostrar diálogo de confirmación para borrar
                showDeleteConfirmationDialog(company)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = companyAdapter
    }

    private fun setupFilters() {
        // Añadimos un listener a cada EditText para que, cuando el texto cambie,
        // se vuelva a cargar la lista con los nuevos filtros.
        binding.filterName.addTextChangedListener {
            loadCompanies()
        }
        binding.filterClassification.addTextChangedListener {
            loadCompanies()
        }
    }

    private fun loadCompanies() {
        // Obtenemos el texto actual de los filtros
        val nameFilter = binding.filterName.text.toString()
        val classificationFilter = binding.filterClassification.text.toString()

        // Leemos las empresas de la base de datos con los filtros aplicados [cite: 905]
        val companies = dataSource.getCompanies(nameFilter, classificationFilter)

        // Actualizamos los datos en el adaptador para que se muestren en la lista
        companyAdapter.updateData(companies)
    }

    private fun showDeleteConfirmationDialog(company: Company) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que quieres eliminar la empresa '${company.name}'?")
            .setPositiveButton("Eliminar") { _, _ ->
                // Si el usuario confirma, borramos la empresa de la base de datos
                dataSource.deleteCompany(company.id)
                // Y volvemos a cargar la lista para que el cambio se refleje
                loadCompanies()
                Toast.makeText(this, "Empresa eliminada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null) // No hace nada al cancelar
            .show()
    }
}