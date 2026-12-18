package com.example.fittrack

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.snackbar.Snackbar

class HistoricoTreinoActivity : AppCompatActivity() {

    private lateinit var treinoDao: TreinoDao
    private lateinit var listView: ListView
    private var listaTreinos: List<Treino> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico_treino)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        treinoDao = TreinoDao(this)
        listView = findViewById(R.id.listViewTreinos)
        listView.emptyView = findViewById(R.id.vazio)

        findViewById<Button>(R.id.btnVazioNovo).setOnClickListener {
            startActivity(Intent(this, CadastroTreinoActivity::class.java))
        }

        // Tocar no treino também abre a edição
        listView.setOnItemClickListener { _, _, position, _ -> editar(listaTreinos[position]) }
        // Segurar o treino também exclui (atalho; o botão de lixeira é o caminho visível)
        listView.setOnItemLongClickListener { _, _, position, _ ->
            excluir(listaTreinos[position])
            true
        }
    }

    override fun onResume() {
        super.onResume()
        carregarLista()
    }

    private fun carregarLista() {
        listaTreinos = treinoDao.listar()
        listView.adapter = TreinoAdapter(this, listaTreinos, ::editar, ::excluir)
    }

    private fun editar(t: Treino) {
        startActivity(Intent(this, EditarTreinoActivity::class.java).putExtra("TREINO_OBJ", t))
    }

    private fun excluir(t: Treino) {
        confirmarExclusao(this, t) {
            carregarLista()
            Snackbar.make(listView, "Treino excluído", Snackbar.LENGTH_SHORT).show()
        }
    }
}
