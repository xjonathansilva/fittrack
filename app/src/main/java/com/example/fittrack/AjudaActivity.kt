package com.example.fittrack

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class AjudaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ajuda)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        // Passos na ordem em que o atleta usa o app
        val passos = listOf(
            "Defina sua meta" to
                "Na primeira vez, o app pergunta quantos dias por semana você quer treinar. Para mudar, toque em Alterar no cartão Meta da semana.",
            "Registre seus treinos" to
                "Toque em Registrar treino, diga o exercício, o grupo e o dia, e salve. Em Cardio você informa a distância em km. Se a atividade não estiver na lista, escolha Outra e escreva o nome.",
            "Edite ou exclua" to
                "Em Meus treinos, cada treino tem um lápis (editar) e uma lixeira (excluir). Na tela de edição também há o botão Excluir treino.",
            "Acompanhe seu progresso" to
                "A semana vai de segunda a domingo. Um dia conta para a meta quando você registra pelo menos um treino nele. Em Meu progresso você vê o que fez em cada dia, quais grupos treinou e a intensidade dos treinos."
        )

        val container = findViewById<LinearLayout>(R.id.containerAjuda)
        passos.forEachIndexed { i, (titulo, explicacao) ->
            val item = LayoutInflater.from(this).inflate(R.layout.item_ajuda, container, false)
            preencherPasso(item, i + 1, titulo, explicacao)
            container.addView(item)
        }
    }
}
