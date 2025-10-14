package co.edu.unal.directorioempresas

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import co.edu.unal.directorioempresas.databinding.ActivityAddEditCompanyBinding

class AddEditCompanyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditCompanyBinding
    private lateinit var dataSource: CompanyDataSource
    private var companyId: Int = -1 // Variable para guardar el ID de la empresa que estamos editando

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditCompanyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Inicializamos nuestra conexión a la base de datos
        dataSource = CompanyDataSource(this)

        // 2. Revisamos si nos enviaron un ID desde MainActivity
        companyId = intent.getIntExtra("COMPANY_ID", -1)

        if (companyId != -1) {
            // Si el ID es válido, significa que estamos en modo "Editar"
            title = "Editar Empresa"
            loadCompanyData()
        } else {
            // Si no hay ID, estamos en modo "Crear"
            title = "Añadir Nueva Empresa"
        }

        // 3. Configuramos el listener del botón "Guardar"
        binding.buttonSave.setOnClickListener {
            saveCompany()
        }
    }

    private fun loadCompanyData() {
        // Buscamos en la base de datos la empresa con el ID que recibimos
        // Usamos la función getCompanies sin filtros para obtener todas y luego buscar la nuestra
        val company = dataSource.getCompanies().find { it.id == companyId }

        if (company != null) {
            // Rellenamos los campos del formulario con los datos de la empresa
            binding.editName.setText(company.name)
            binding.editUrl.setText(company.url)
            binding.editPhone.setText(company.phone)
            binding.editEmail.setText(company.email)
            binding.editProducts.setText(company.products)
            binding.editClassification.setText(company.classification)
        }
    }

    private fun saveCompany() {
        // Recogemos los datos de los campos de texto
        val name = binding.editName.text.toString()
        val url = binding.editUrl.text.toString()
        val phone = binding.editPhone.text.toString()
        val email = binding.editEmail.text.toString()
        val products = binding.editProducts.text.toString()
        val classification = binding.editClassification.text.toString()

        // Validamos que al menos el nombre no esté vacío
        if (name.isBlank()) {
            Toast.makeText(this, "El nombre de la empresa es obligatorio", Toast.LENGTH_SHORT).show()
            return
        }

        if (companyId != -1) {
            // Si teníamos un ID, llamamos a la función de ACTUALIZAR
            dataSource.updateCompany(companyId, name, url, phone, email, products, classification)
            Toast.makeText(this, "Empresa actualizada", Toast.LENGTH_SHORT).show()
        } else {
            // Si no teníamos un ID, llamamos a la función de AÑADIR
            dataSource.addCompany(name, url, phone, email, products, classification)
            Toast.makeText(this, "Empresa guardada", Toast.LENGTH_SHORT).show()
        }

        // Cerramos la actividad para volver a la lista principal
        finish()
    }
}