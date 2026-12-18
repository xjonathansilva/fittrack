package com.example.fittrack

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView

/** Adapter do Spinner de grupo muscular: selo colorido do grupo antes do nome. */
class GrupoAdapter(context: Context) :
    ArrayAdapter<String>(context, R.layout.item_grupo, R.id.txtGrupoNome, Grupos.opcoes) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
        comSelo(super.getView(position, convertView, parent), position)

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
        comSelo(super.getDropDownView(position, convertView, parent), position)

    private fun comSelo(view: View, position: Int): View {
        pintarSelo(view.findViewById<ImageView>(R.id.imgGrupo), Grupos.opcoes[position])
        return view
    }
}
