package co.edu.unal.directorioempresas

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns

// Se define el "Contrato" de la base de datos para evitar errores de tipeo
object CompanyContract {
    object CompanyEntry : BaseColumns {
        const val TABLE_NAME = "companies"
        const val COLUMN_NAME_NAME = "name"
        const val COLUMN_NAME_URL = "url"
        const val COLUMN_NAME_PHONE = "phone"
        const val COLUMN_NAME_EMAIL = "email"
        const val COLUMN_NAME_PRODUCTS = "products"
        const val COLUMN_NAME_CLASSIFICATION = "classification"
    }
}

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME = "Companies.db"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val sqlCreateTable = """
            CREATE TABLE ${CompanyContract.CompanyEntry.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${CompanyContract.CompanyEntry.COLUMN_NAME_NAME} TEXT,
                ${CompanyContract.CompanyEntry.COLUMN_NAME_URL} TEXT,
                ${CompanyContract.CompanyEntry.COLUMN_NAME_PHONE} TEXT,
                ${CompanyContract.CompanyEntry.COLUMN_NAME_EMAIL} TEXT,
                ${CompanyContract.CompanyEntry.COLUMN_NAME_PRODUCTS} TEXT,
                ${CompanyContract.CompanyEntry.COLUMN_NAME_CLASSIFICATION} TEXT
            )
        """
        db.execSQL(sqlCreateTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Para este ejemplo simple, si actualizamos la base de datos, borramos la tabla y la volvemos a crear.
        db.execSQL("DROP TABLE IF EXISTS ${CompanyContract.CompanyEntry.TABLE_NAME}")
        onCreate(db)
    }
}