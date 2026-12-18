package com.example.fittrack

import android.view.View
import android.widget.AdapterView
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputLayout
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Campos do formulário de treino (layout activity_cadastro_treino), usados pelo
 * cadastro e pela edição. Cardio troca a carga (kg) pela distância (km);
 * "Outra" mostra um campo para digitar a atividade que não está na lista.
 */
class FormularioTreino(private val activity: AppCompatActivity) {

    private val tilExercicio = activity.findViewById<TextInputLayout>(R.id.tilExercicio)
    private val edtExercicio = activity.findViewById<EditText>(R.id.edtExercicio)
    private val spnGrupo = activity.findViewById<Spinner>(R.id.spnGrupo)
    private val tilOutra = activity.findViewById<TextInputLayout>(R.id.tilOutra)
    private val edtOutra = activity.findViewById<EditText>(R.id.edtOutra)
    private val tilCarga = activity.findViewById<TextInputLayout>(R.id.tilCarga)
    private val edtCarga = activity.findViewById<EditText>(R.id.edtCarga)
    private val tilDistancia = activity.findViewById<TextInputLayout>(R.id.tilDistancia)
    private val edtDistancia = activity.findViewById<EditText>(R.id.edtDistancia)
    private val rgIntensidade = activity.findViewById<RadioGroup>(R.id.rgIntensidade)
    private val chkAquecimento = activity.findViewById<CheckBox>(R.id.chkAquecimento)
    private val swConcluido = activity.findViewById<Switch>(R.id.swConcluido)
    private val tilData = activity.findViewById<TextInputLayout>(R.id.tilData)
    private val edtData = activity.findViewById<EditText>(R.id.edtData)
    private val txtIntensidadeDica = activity.findViewById<TextView>(R.id.txtIntensidadeDica)

    private val opcaoSelecionada: String get() = spnGrupo.selectedItem.toString()

    /** Dia do treino; começa em hoje. */
    private var data: LocalDate = LocalDate.now()

    init {
        mostrarData()
        edtData.setOnClickListener { escolherData() }
        tilData.setEndIconOnClickListener { escolherData() }
        spnGrupo.adapter = GrupoAdapter(activity)
        spnGrupo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) =
                atualizarCampos()

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        atualizarCampos()

        // Listener do RadioGroup: explica a intensidade escolhida
        rgIntensidade.setOnCheckedChangeListener { _, idMarcado -> mostrarDicaIntensidade(idMarcado) }
        mostrarDicaIntensidade(rgIntensidade.checkedRadioButtonId)

        // Listener do Switch: o texto acompanha o estado
        swConcluido.setOnCheckedChangeListener { _, ligado -> mostrarTextoConcluido(ligado) }
        mostrarTextoConcluido(swConcluido.isChecked)
    }

    private fun mostrarDicaIntensidade(idMarcado: Int) {
        txtIntensidadeDica.text = when (idMarcado) {
            R.id.rbLeve -> "Leve: dá para conversar tranquilo durante o exercício."
            R.id.rbIntensa -> "Intensa: esforço alto, fica difícil falar."
            else -> "Moderada: a respiração acelera, mas ainda dá para falar."
        }
    }

    private fun mostrarTextoConcluido(ligado: Boolean) {
        swConcluido.text = if (ligado) "Terminei o treino" else "Ainda não terminei"
    }

    private fun mostrarData() {
        val rotulo = Semana.rotulo(data)
        edtData.setText(
            if (rotulo == "Hoje" || rotulo == "Ontem") "$rotulo, ${Semana.dataCompleta(data)}"
            else Semana.dataCompleta(data)
        )
    }

    /** Calendário (Material 3) para escolher o dia; não deixa escolher dias futuros. */
    private fun escolherData() {
        val calendario = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Dia do treino")
            .setSelection(data.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
            .setCalendarConstraints(
                CalendarConstraints.Builder().setValidator(DateValidatorPointBackward.now()).build()
            )
            .build()
        calendario.addOnPositiveButtonClickListener { millis ->
            data = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            mostrarData()
        }
        calendario.show(activity.supportFragmentManager, "calendario")
    }

    /** Mostra só os campos que fazem sentido para o grupo escolhido. */
    private fun atualizarCampos() {
        val opcao = opcaoSelecionada
        val cardio = Grupos.ehCardio(opcao)
        tilCarga.visibility = if (cardio) View.GONE else View.VISIBLE
        tilDistancia.visibility = if (cardio) View.VISIBLE else View.GONE
        tilOutra.visibility = if (opcao == Grupos.OUTRA) View.VISIBLE else View.GONE
        // Numa atividade livre (ex.: natação) a carga pode não existir
        tilCarga.hint = if (opcao == Grupos.OUTRA) "Carga (opcional)" else "Carga"
    }

    /** Preenche o formulário com um treino salvo (edição). */
    fun preencher(t: Treino) {
        edtExercicio.setText(t.exercicio)
        data = Semana.dataDe(t) ?: LocalDate.now()
        mostrarData()
        if (t.grupoMuscular in Grupos.nomes) {
            spnGrupo.setSelection(Grupos.opcoes.indexOf(t.grupoMuscular))
        } else {
            spnGrupo.setSelection(Grupos.opcoes.indexOf(Grupos.OUTRA))
            edtOutra.setText(t.grupoMuscular)
        }
        if (Grupos.ehCardio(t.grupoMuscular)) {
            edtDistancia.setText(formatarKm(t.distancia))
        } else if (t.carga > 0 || t.grupoMuscular in Grupos.nomes) {
            edtCarga.setText(t.carga.toString())
        }
        rgIntensidade.check(
            when (t.intensidade) {
                "Leve" -> R.id.rbLeve
                "Intensa" -> R.id.rbIntensa
                else -> R.id.rbModerada
            }
        )
        chkAquecimento.isChecked = t.aquecimento
        swConcluido.isChecked = t.concluido
        atualizarCampos()
    }

    /** Valida os campos e monta o Treino. Se faltar algo, mostra o erro no campo e devolve null. */
    fun lerTreino(id: Int = 0): Treino? {
        val opcao = opcaoSelecionada
        val cardio = Grupos.ehCardio(opcao)
        val outra = opcao == Grupos.OUTRA
        val exercicio = edtExercicio.text.toString().trim()
        val nomeOutra = edtOutra.text.toString().trim()
        val textoCarga = edtCarga.text.toString().trim()
        val carga = textoCarga.toIntOrNull()
        val distancia = edtDistancia.text.toString().trim().replace(',', '.').toDoubleOrNull()

        tilExercicio.error = if (exercicio.isEmpty()) "Informe o exercício" else null
        tilOutra.error = if (outra && nomeOutra.isEmpty()) "Informe a atividade" else null
        tilCarga.error = when {
            cardio -> null
            outra && textoCarga.isEmpty() -> null
            carga == null -> "Informe a carga em kg"
            else -> null
        }
        tilDistancia.error =
            if (cardio && (distancia == null || distancia <= 0.0)) "Informe a distância em km" else null

        if (listOf(tilExercicio, tilOutra, tilCarga, tilDistancia).any { it.error != null }) return null

        val rbSel = activity.findViewById<RadioButton>(rgIntensidade.checkedRadioButtonId)
        return Treino(
            id = id,
            exercicio = exercicio,
            grupoMuscular = if (outra) nomeOutra else opcao,
            carga = if (cardio) 0 else (carga ?: 0),
            intensidade = rbSel?.text?.toString() ?: "Moderada",
            aquecimento = chkAquecimento.isChecked,
            concluido = swConcluido.isChecked,
            distancia = if (cardio) distancia ?: 0.0 else 0.0,
            data = data.toString()
        )
    }
}
