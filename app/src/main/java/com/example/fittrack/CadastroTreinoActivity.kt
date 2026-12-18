package com.example.fittrack

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class CadastroTreinoActivity : AppCompatActivity() {

    private lateinit var treinoDao: TreinoDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_treino)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        treinoDao = TreinoDao(this)
        val formulario = FormularioTreino(this)

        findViewById<Button>(R.id.btnSalvarTreino).setOnClickListener {
            val t = formulario.lerTreino() ?: return@setOnClickListener
            if (treinoDao.inserir(t) > 0) {
                Toast.makeText(this, "Treino registrado", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
