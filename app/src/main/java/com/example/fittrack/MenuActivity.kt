package com.example.fittrack

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

class MenuActivity : AppCompatActivity() {

    private lateinit var treinoDao: TreinoDao
    private var metaJaPerguntada = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        treinoDao = TreinoDao(this)
        metaJaPerguntada = savedInstanceState?.getBoolean("metaJaPerguntada") ?: false

        // Nome do atleta recebido do login pela Intent
        val nomeUsuario = intent.getStringExtra("NOME_USUARIO") ?: "Atleta"
        findViewById<TextView>(R.id.txtSaudacao).text = "Olá, $nomeUsuario"

        findViewById<Button>(R.id.btnNovoTreino).setOnClickListener {
            startActivity(Intent(this, CadastroTreinoActivity::class.java))
        }
        findViewById<Button>(R.id.btnHistorico).setOnClickListener {
            startActivity(Intent(this, HistoricoTreinoActivity::class.java))
        }
        findViewById<Button>(R.id.btnVerTodos).setOnClickListener {
            startActivity(Intent(this, HistoricoTreinoActivity::class.java))
        }
        findViewById<Button>(R.id.btnProgresso).setOnClickListener {
            startActivity(Intent(this, ProgressoActivity::class.java))
        }
        findViewById<Button>(R.id.btnAjuda).setOnClickListener {
            startActivity(Intent(this, AjudaActivity::class.java))
        }
        findViewById<Button>(R.id.btnSair).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("metaJaPerguntada", metaJaPerguntada)
    }

    // Atualiza tudo sempre que o atleta volta para o menu
    override fun onResume() {
        super.onResume()
        atualizar()
        // Na primeira vez, pergunta a meta de dias por semana
        if (Meta.dias(this) == 0 && !metaJaPerguntada) {
            metaJaPerguntada = true
            Meta.pedir(this) { atualizar() }
        }
    }

    private fun atualizar() {
        val treinos = treinoDao.listar()
        preencherCartaoMeta(this, treinos) { atualizar() }

        // Últimos 3 treinos, com editar e excluir
        val container = findViewById<LinearLayout>(R.id.containerUltimos)
        container.removeAllViews()
        val adapter = TreinoAdapter(this, treinos, ::editar, ::excluir)
        for (i in 0 until minOf(3, treinos.size)) {
            container.addView(adapter.getView(i, null, container))
        }
        findViewById<View>(R.id.cartaoSemTreinos).visibility = if (treinos.isEmpty()) View.VISIBLE else View.GONE
        findViewById<View>(R.id.btnVerTodos).visibility = if (treinos.size > 3) View.VISIBLE else View.GONE
    }

    private fun editar(t: Treino) {
        startActivity(Intent(this, EditarTreinoActivity::class.java).putExtra("TREINO_OBJ", t))
    }

    private fun excluir(t: Treino) {
        confirmarExclusao(this, t) {
            atualizar()
            Snackbar.make(findViewById(R.id.containerUltimos), "Treino excluído", Snackbar.LENGTH_SHORT).show()
        }
    }
}
