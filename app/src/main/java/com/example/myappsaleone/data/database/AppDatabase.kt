package com.example.myappsaleone.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myappsaleone.data.database.dao.*
import com.example.myappsaleone.data.database.entities.*

@Database(
    entities = [
        Venda::class,
        Parcela::class,
        Produto::class,
        Comprador::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vendaDao(): VendaDao
    abstract fun parcelaDao(): ParcelaDao
    abstract fun produtoDao(): ProdutoDao
    abstract fun compradorDao(): CompradorDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "myapp_database"
                )
                    .fallbackToDestructiveMigration() // 🔥 importante durante desenvolvimento
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}