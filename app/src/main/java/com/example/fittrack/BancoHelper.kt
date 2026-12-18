package com.example.fittrack

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Cria e atualiza o banco SQLite local "fittrack.db".
 * As operações de CRUD ficam no TreinoDao.
 * Versão 2: coluna "distancia" (km) para Cardio. Versão 3: coluna "data" (dia do treino).
 */
class BancoHelper(context: Context) : SQLiteOpenHelper(context, "fittrack.db", null, 3) {

    companion object {
        const val TABELA = "treinos"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE treinos (id INTEGER PRIMARY KEY AUTOINCREMENT, exercicio TEXT NOT NULL, grupo_muscular TEXT NOT NULL, carga INTEGER NOT NULL, intensidade TEXT NOT NULL, aquecimento INTEGER NOT NULL, concluido INTEGER NOT NULL, distancia REAL NOT NULL DEFAULT 0, data TEXT NOT NULL DEFAULT '')")
    }

    // Atualiza o banco sem apagar os treinos já salvos
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE treinos ADD COLUMN distancia REAL NOT NULL DEFAULT 0")
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE treinos ADD COLUMN data TEXT NOT NULL DEFAULT ''")
            // Treinos antigos não tinham data: ficam com a data da atualização
            db.execSQL("UPDATE treinos SET data = date('now', 'localtime') WHERE data = ''")
        }
    }
}
