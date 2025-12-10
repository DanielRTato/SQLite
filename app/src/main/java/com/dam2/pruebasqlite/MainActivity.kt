package com.dam2.pruebasqlite

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import com.dam2.pruebasqlite.ui.theme.PruebaSQLiteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dbHelper = FeedReaderDbHelper(this)
        val db = dbHelper.writableDatabase

        // Insertar registros
        insertRecord(db, 250, "2023-10-04")
        insertRecord(db, 551, "2025-10-05")

        // Consultar y mostrar todos los registros
        getAllRecords(db)

        db.close()

        setContent {
            PruebaSQLiteTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Text("Ejemplo DB", modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

object FeedReaderContract {
    object FeedEntry {
        const val TABLE_NAME = "record"
        const val COLUMN_NAME_PUNTUACION = "puntuacion"
        const val COLUMN_NAME_FECHA = "fecha"
    }
}

private const val SQL_CREATE_ENTRIES =
    "CREATE TABLE ${FeedReaderContract.FeedEntry.TABLE_NAME} (" +
            "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "${FeedReaderContract.FeedEntry.COLUMN_NAME_PUNTUACION} INTEGER," +
            "${FeedReaderContract.FeedEntry.COLUMN_NAME_FECHA} TEXT)"

private const val SQL_DELETE_ENTRIES =
    "DROP TABLE IF EXISTS ${FeedReaderContract.FeedEntry.TABLE_NAME}"

class FeedReaderDbHelper(context: Context) :
    SQLiteOpenHelper(context, "FeedReader.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_ENTRIES)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(SQL_DELETE_ENTRIES)
        onCreate(db)
    }
}

// Función para insertar registros
fun insertRecord(db: SQLiteDatabase, puntuacion: Int, fecha: String) {
    val values = ContentValues().apply {
        put(FeedReaderContract.FeedEntry.COLUMN_NAME_PUNTUACION, puntuacion)
        put(FeedReaderContract.FeedEntry.COLUMN_NAME_FECHA, fecha)
    }
    val newRowId = db.insert(FeedReaderContract.FeedEntry.TABLE_NAME, null, values)
    Log.d("consultas", "Inserted row ID: $newRowId")
}

// Función para consultar todos los registros
fun getAllRecords(db: SQLiteDatabase) {
    val projection = arrayOf(
        "_id",
        FeedReaderContract.FeedEntry.COLUMN_NAME_PUNTUACION,
        FeedReaderContract.FeedEntry.COLUMN_NAME_FECHA
    )
    val sortOrder = "${FeedReaderContract.FeedEntry.COLUMN_NAME_FECHA} DESC"

    val cursor: Cursor = db.query(
        FeedReaderContract.FeedEntry.TABLE_NAME,
        projection,
        null,
        null,
        null,
        null,
        sortOrder
    )

    Log.d("consultas", "Resultados:")
    cursor.use { c ->
        while (c.moveToNext()) {
            val id = c.getLong(c.getColumnIndexOrThrow("_id"))
            val puntuacion =
                c.getInt(c.getColumnIndexOrThrow(FeedReaderContract.FeedEntry.COLUMN_NAME_PUNTUACION))
            val fecha =
                c.getString(c.getColumnIndexOrThrow(FeedReaderContract.FeedEntry.COLUMN_NAME_FECHA))
            Log.d("consultas", "row id=$id, puntuacion=$puntuacion, fecha=$fecha")
        }
    }
}
