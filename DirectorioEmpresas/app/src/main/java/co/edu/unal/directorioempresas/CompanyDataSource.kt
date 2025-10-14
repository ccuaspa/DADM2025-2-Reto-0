package co.edu.unal.directorioempresas
import android.content.ContentValues
import android.content.Context
import android.provider.BaseColumns

class CompanyDataSource(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    // CREATE
    fun addCompany(name: String, url: String, phone: String, email: String, products: String, classification: String) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(CompanyContract.CompanyEntry.COLUMN_NAME_NAME, name)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_URL, url)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_PHONE, phone)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_EMAIL, email)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_PRODUCTS, products)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_CLASSIFICATION, classification)
        }
        db.insert(CompanyContract.CompanyEntry.TABLE_NAME, null, values)
        db.close()
    }

    // RETRIEVE (Listar todas y filtrar) [cite: 918]
    fun getCompanies(filterName: String? = null, filterClassification: String? = null): List<Company> {
        val companies = mutableListOf<Company>()
        val db = dbHelper.readableDatabase

        val selectionArgs = mutableListOf<String>()
        var selection = ""

        if (!filterName.isNullOrBlank()) {
            selection += "${CompanyContract.CompanyEntry.COLUMN_NAME_NAME} LIKE ?"
            selectionArgs.add("%$filterName%")
        }
        if (!filterClassification.isNullOrBlank()) {
            if (selection.isNotEmpty()) selection += " AND "
            selection += "${CompanyContract.CompanyEntry.COLUMN_NAME_CLASSIFICATION} LIKE ?"
            selectionArgs.add("%$filterClassification%")
        }

        val cursor = db.query(
            CompanyContract.CompanyEntry.TABLE_NAME, null, selection.ifEmpty { null },
            selectionArgs.toTypedArray().ifEmpty { null }, null, null,
            "${CompanyContract.CompanyEntry.COLUMN_NAME_NAME} ASC"
        )

        with(cursor) {
            while (moveToNext()) {
                val company = Company(
                    id = getInt(getColumnIndexOrThrow(BaseColumns._ID)),
                    name = getString(getColumnIndexOrThrow(CompanyContract.CompanyEntry.COLUMN_NAME_NAME)),
                    url = getString(getColumnIndexOrThrow(CompanyContract.CompanyEntry.COLUMN_NAME_URL)),
                    phone = getString(getColumnIndexOrThrow(CompanyContract.CompanyEntry.COLUMN_NAME_PHONE)),
                    email = getString(getColumnIndexOrThrow(CompanyContract.CompanyEntry.COLUMN_NAME_EMAIL)),
                    products = getString(getColumnIndexOrThrow(CompanyContract.CompanyEntry.COLUMN_NAME_PRODUCTS)),
                    classification = getString(getColumnIndexOrThrow(CompanyContract.CompanyEntry.COLUMN_NAME_CLASSIFICATION))
                )
                companies.add(company)
            }
        }
        cursor.close()
        db.close()
        return companies
    }

    // UPDATE
    fun updateCompany(id: Int, name: String, url: String, phone: String, email: String, products: String, classification: String) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(CompanyContract.CompanyEntry.COLUMN_NAME_NAME, name)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_URL, url)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_PHONE, phone)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_EMAIL, email)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_PRODUCTS, products)
            put(CompanyContract.CompanyEntry.COLUMN_NAME_CLASSIFICATION, classification)
        }
        val selection = "${BaseColumns._ID} = ?"
        val selectionArgs = arrayOf("$id")
        db.update(CompanyContract.CompanyEntry.TABLE_NAME, values, selection, selectionArgs)
        db.close()
    }

    // DELETE
    fun deleteCompany(id: Int) {
        val db = dbHelper.writableDatabase
        val selection = "${BaseColumns._ID} = ?"
        val selectionArgs = arrayOf("$id")
        db.delete(CompanyContract.CompanyEntry.TABLE_NAME, selection, selectionArgs)
        db.close()
    }
}