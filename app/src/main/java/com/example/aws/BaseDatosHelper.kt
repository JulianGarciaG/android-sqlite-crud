package com.example.aws

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns
import android.database.Cursor
import com.example.aws.BaseDatosHelper.FeedReaderContract.SQL_CREATE_ENTRIES
import com.example.aws.BaseDatosHelper.FeedReaderContract.SQL_DELETE_ENTRIES

class BaseDatosHelper {
    object FeedReaderContract {
        // Table contents are grouped together in an anonymous object.
        object FeedEntry : BaseColumns {
            const val TABLE_NAME = "estudiante"
            const val Id = "id"
            const val Nombre = "nombre"
            const val Edad = "edad"
            const val Genero = "genero"
        }

        const val SQL_CREATE_ENTRIES =
            "CREATE TABLE ${FeedEntry.TABLE_NAME} (" +
                    "${FeedEntry.Id} INTEGER PRIMARY KEY," +
                    "${FeedEntry.Nombre} TEXT," +
                    "${FeedEntry.Edad} INT," +
                    "${FeedEntry.Genero} TEXT)"

        const val SQL_DELETE_ENTRIES = "DROP TABLE IF EXISTS ${FeedEntry.TABLE_NAME}"
    }

    class FeedReaderDbHelper(context: Context) :
        SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(SQL_CREATE_ENTRIES)
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            // This database is only a cache for online data, so its upgrade policy is
            // to simply to discard the data and start over
            db.execSQL(SQL_DELETE_ENTRIES)
            onCreate(db)
        }

        override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            onUpgrade(db, oldVersion, newVersion)
        }

        companion object {
            // If you change the database schema, you must increment the database version.
            const val DATABASE_VERSION = 1
            const val DATABASE_NAME = "FeedReader.db"
        }

        fun insertarEstudiante( nombre: String, edad: Int, genero: String): Long {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(FeedReaderContract.FeedEntry.Nombre, nombre)
                put(FeedReaderContract.FeedEntry.Edad, edad)
                put(FeedReaderContract.FeedEntry.Genero, genero)
            }
            val newRowId = db.insert(FeedReaderContract.FeedEntry.TABLE_NAME, null, values)
            db.close()
            return newRowId
        }

        fun obtenerTodos(): Cursor {
            val db = readableDatabase
            return db.query(
                FeedReaderContract.FeedEntry.TABLE_NAME,
                null, null, null, null, null, null
            )
        }

        fun actualizarEstudiante(id: Int, nombre: String, edad: String, genero: String): Int {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(FeedReaderContract.FeedEntry.Nombre, nombre)
                put(FeedReaderContract.FeedEntry.Edad, edad)
                put(FeedReaderContract.FeedEntry.Genero, genero)
            }
            val selection = "${FeedReaderContract.FeedEntry.Id} = ?"
            val selectionArgs = arrayOf(id.toString())
            val count = db.update(
                FeedReaderContract.FeedEntry.TABLE_NAME,
                values,
                selection,
                selectionArgs
            )
            db.close()
            return count
        }

        fun eliminarEstudiante(id: Int): Int {
            val db = writableDatabase
            val selection = "${FeedReaderContract.FeedEntry.Id} = ?"
            val selectionArgs = arrayOf(id.toString())
            val deletedRows = db.delete(
                FeedReaderContract.FeedEntry.TABLE_NAME,
                selection,
                selectionArgs
            )
            db.close()
            return deletedRows
        }
    }
}



