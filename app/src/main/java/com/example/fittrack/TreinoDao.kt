package com.example.fittrack

import android.content.ContentValues
import android.content.Context

/**
 * DAO (Data Access Object): as 4 operações do CRUD na tabela "treinos".
 * O BancoHelper só cria e atualiza a estrutura do banco; quem lê e grava é esta classe.
 */
class TreinoDao(context: Context) {

    private val bancoHelper = BancoHelper(context)

    private fun valores(t: Treino) = ContentValues().apply {
        put("exercicio", t.exercicio)
        put("grupo_muscular", t.grupoMuscular)
        put("carga", t.carga)
        put("intensidade", t.intensidade)
        put("aquecimento", if (t.aquecimento) 1 else 0)
        put("concluido", if (t.concluido) 1 else 0)
        put("distancia", t.distancia)
        put("data", t.data)
    }

    /** CREATE: grava um treino novo e devolve o id gerado (-1 se falhar). */
    fun inserir(t: Treino): Long {
        val db = bancoHelper.writableDatabase
        val id = db.insert(BancoHelper.TABELA, null, valores(t))
        db.close()
        return id
    }

    /** READ: todos os treinos, do mais recente para o mais antigo, em uma List<Treino>. */
    fun listar(): List<Treino> {
        val lista = mutableListOf<Treino>()
        val db = bancoHelper.readableDatabase
        val c = db.rawQuery("SELECT * FROM ${BancoHelper.TABELA} ORDER BY data DESC, id DESC", null)
        if (c.moveToFirst()) {
            do {
                lista.add(
                    Treino(
                        id = c.getInt(c.getColumnIndexOrThrow("id")),
                        exercicio = c.getString(c.getColumnIndexOrThrow("exercicio")),
                        grupoMuscular = c.getString(c.getColumnIndexOrThrow("grupo_muscular")),
                        carga = c.getInt(c.getColumnIndexOrThrow("carga")),
                        intensidade = c.getString(c.getColumnIndexOrThrow("intensidade")),
                        aquecimento = c.getInt(c.getColumnIndexOrThrow("aquecimento")) == 1,
                        concluido = c.getInt(c.getColumnIndexOrThrow("concluido")) == 1,
                        distancia = c.getDouble(c.getColumnIndexOrThrow("distancia")),
                        data = c.getString(c.getColumnIndexOrThrow("data"))
                    )
                )
            } while (c.moveToNext())
        }
        c.close()
        db.close()
        return lista
    }

    /** UPDATE: altera só o treino com este id. */
    fun atualizar(t: Treino): Int {
        val db = bancoHelper.writableDatabase
        val linhas = db.update(BancoHelper.TABELA, valores(t), "id=?", arrayOf(t.id.toString()))
        db.close()
        return linhas
    }

    /** DELETE: remove só o treino com este id. */
    fun excluir(id: Int): Int {
        val db = bancoHelper.writableDatabase
        val linhas = db.delete(BancoHelper.TABELA, "id=?", arrayOf(id.toString()))
        db.close()
        return linhas
    }
}
