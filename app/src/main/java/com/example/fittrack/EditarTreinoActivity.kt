package com.example.fittrack

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import com.google.android.material.appbar.MaterialToolbar

class EditarTreinoActivity : AppCompatActivity() {

    private lateinit var treinoDao: TreinoDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_treino)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }
        toolbar.title = "Editar treino"

        treinoDao = TreinoDao(this)
        // Treino recebido pela Intent (do histórico ou do menu)
        val treino = IntentCompat.getSerializableExtra(intent, "TREINO_OBJ", Treino::class.java)
        if (treino == null) {
            finish()
            return
        }

        val formulario = FormularioTreino(this)
        formulario.preencher(treino)

        val btnSalvar = findViewById<Button>(R.id.btnSalvarTreino)
        btnSalvar.text = "Salvar alterações"
        btnSalvar.setOnClickListener {
            val t = formulario.lerTreino(id = treino.id) ?: return@setOnClickListener
            treinoDao.atualizar(t)
            Toast.makeText(this, "Treino atualizado", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Excluir direto da tela de edição
        findViewById<Button>(R.id.btnExcluirTreino).apply {
            visibility = View.VISIBLE
            setOnClickListener {
                confirmarExclusao(this@EditarTreinoActivity, treino) {
                    Toast.makeText(this@EditarTreinoActivity, "Treino excluído", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}
