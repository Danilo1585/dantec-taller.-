package com.dantec.taller

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)
        layout.setBackgroundColor(Color.rgb(15, 25, 45))

        val logo = TextView(this)
        logo.text = "DANTEC"
        logo.textSize = 38f
        logo.setTextColor(Color.CYAN)
        logo.gravity = Gravity.CENTER

        val subtitle = TextView(this)
        subtitle.text = "GESTIÓN DE REPARACIONES"
        subtitle.textSize = 16f
        subtitle.setTextColor(Color.WHITE)
        subtitle.gravity = Gravity.CENTER

        layout.addView(logo)
        layout.addView(subtitle)

        val boton = Button(this)
        boton.text = "NUEVA REPARACIÓN"
        layout.addView(boton)

        setContentView(layout)
    }
}