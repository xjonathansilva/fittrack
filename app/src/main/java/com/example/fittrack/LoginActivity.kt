package com.example.fittrack

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val tilUsuario = findViewById<TextInputLayout>(R.id.tilUsuario)
        val tilSenha = findViewById<TextInputLayout>(R.id.tilSenha)
        val edtUsuario = findViewById<EditText>(R.id.edtUsuario)
        val edtSenha = findViewById<EditText>(R.id.edtSenha)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val usuario = edtUsuario.text.toString().trim()
            val senha = edtSenha.text.toString().trim()

            // 1) Impede campos vazios
            tilUsuario.error = if (usuario.isEmpty()) "Informe o usuário" else null
            tilSenha.error = if (senha.isEmpty()) "Informe a senha" else null
            if (usuario.isEmpty() || senha.isEmpty()) return@setOnClickListener

            // 2) Confere a credencial de teste; 3) mensagem se for inválida
            if (!Credenciais.valida(usuario, senha)) {
                tilSenha.error = "Usuário ou senha incorretos"
                return@setOnClickListener
            }

            // 4) Entrada válida: vai para o menu levando o nome pela Intent
            val intent = Intent(this, MenuActivity::class.java).apply {
                putExtra("NOME_USUARIO", Credenciais.nomeParaExibir(usuario))
            }
            startActivity(intent)
            finish()
        }
    }
}
