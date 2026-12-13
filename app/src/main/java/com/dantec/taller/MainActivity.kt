package com.dantec.taller

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

class MainActivity : Activity() {

    private val prefsName = "dantec_data"
    private val repairs = mutableListOf<JSONObject>()
    private lateinit var listContainer: LinearLayout
    private lateinit var nameInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var modelInput: EditText
    private lateinit var faultInput: EditText
    private lateinit var priceInput: EditText
    private lateinit var advanceInput: EditText
    private lateinit var statusSpinner: Spinner

    private val statuses = arrayOf("Recibido", "En reparación", "Listo para entregar", "Entregado")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadRepairs()
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 25, 45))
            setPadding(18, 18, 18, 18)
        }

        val header = TextView(this).apply {
            text = "DANTEC\nGESTIÓN DE REPARACIONES"
            textSize = 25f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 18)
        }
        root.addView(header)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(sectionTitle("Nueva reparación"))
        nameInput = field("Nombre del cliente")
        phoneInput = field("Teléfono de contacto")
        modelInput = field("Marca y modelo del celular")
        faultInput = field("Avería o trabajo solicitado", true)
        priceInput = field("Precio de reparación")
        advanceInput = field("Anticipo recibido")

        content.addView(nameInput)
        content.addView(phoneInput)
        content.addView(modelInput)
        content.addView(faultInput)
        content.addView(priceInput)
        content.addView(advanceInput)

        statusSpinner = Spinner(this)
        statusSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statuses)
        content.addView(statusSpinner)

        val saveButton = Button(this).apply {
            text = "GUARDAR REPARACIÓN"
            setOnClickListener { saveRepair() }
        }
        content.addView(saveButton)

        content.addView(sectionTitle("Reparaciones guardadas"))
        listContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(listContainer)

        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
        refreshRepairList()
    }

    private fun sectionTitle(textValue: String): TextView = TextView(this).apply {
        text = textValue
        textSize = 19f
        setTextColor(Color.CYAN)
        setPadding(4, 18, 4, 10)
    }

    private fun field(hintText: String, multiLine: Boolean = false): EditText {
        return EditText(this).apply {
            hint = hintText
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(14, 8, 14, 8)
            setSingleLine(!multiLine)
            if (multiLine) minLines = 2
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.CYAN)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 8
            layoutParams = params
        }
    }

    private fun saveRepair() {
        val client = nameInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val model = modelInput.text.toString().trim()
        val fault = faultInput.text.toString().trim()
        val price = priceInput.text.toString().toString().replace(",", ".").toDoubleOrNull() ?: 0.0
        val advance = advanceInput.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0

        if (client.isEmpty() || model.isEmpty() || fault.isEmpty()) {
            Toast.makeText(this, "Completa cliente, modelo y avería.", Toast.LENGTH_LONG).show()
            return
        }
        if (price < 0 || advance < 0) {
            Toast.makeText(this, "Los importes no pueden ser negativos.", Toast.LENGTH_LONG).show()
            return
        }

        val repair = JSONObject().apply {
            put("id", System.currentTimeMillis())
            put("client", client)
            put("phone", phone)
            put("model", model)
            put("fault", fault)
            put("price", price)
            put("advance", advance)
            put("status", statusSpinner.selectedItem.toString())
        }
        repairs.add(0, repair)
        persistRepairs()
        nameInput.text.clear()
        phoneInput.text.clear()
        modelInput.text.clear()
        faultInput.text.clear()
        priceInput.text.clear()
        advanceInput.text.clear()
        statusSpinner.setSelection(0)
        refreshRepairList()
        Toast.makeText(this, "Reparación guardada en este teléfono.", Toast.LENGTH_LONG).show()
    }

    private fun loadRepairs() {
        val raw = getSharedPreferences(prefsName, MODE_PRIVATE).getString("repairs", "[]") ?: "[]"
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) repairs.add(array.getJSONObject(i))
        } catch (_: Exception) {
            repairs.clear()
        }
    }

    private fun persistRepairs() {
        val array = JSONArray()
        repairs.forEach { array.put(it) }
        getSharedPreferences(prefsName, MODE_PRIVATE)
            .edit().putString("repairs", array.toString()).apply()
    }

    private fun refreshRepairList() {
        listContainer.removeAllViews()
        if (repairs.isEmpty()) {
            listContainer.addView(TextView(this).apply {
                text = "Todavía no hay reparaciones registradas."
                setTextColor(Color.WHITE)
                textSize = 15f
                setPadding(4, 8, 4, 18)
            })
            return
        }

        repairs.forEach { repair ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 10, 14, 10)
                setBackgroundColor(Color.rgb(31, 46, 70))
            }
            val balance = (repair.optDouble("price") - repair.optDouble("advance")).coerceAtLeast(0.0)
            val details = TextView(this).apply {
                text = "Cliente: ${repair.optString("client")}\n" +
                    "Teléfono: ${repair.optString("phone")}\n" +
                    "Equipo: ${repair.optString("model")}\n" +
                    "Avería: ${repair.optString("fault")}\n" +
                    "Precio: ${money(repair.optDouble("price"))}   Anticipo: ${money(repair.optDouble("advance"))}\n" +
                    "Pendiente: ${money(balance)}"
                setTextColor(Color.WHITE)
                textSize = 15f
            }
            card.addView(details)

            val statusLabel = TextView(this).apply {
                text = "Estado de la reparación"
                setTextColor(Color.CYAN)
                setPadding(0, 8, 0, 0)
            }
            card.addView(statusLabel)

            val spinner = Spinner(this)
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statuses)
            val current = statuses.indexOf(repair.optString("status")).let { if (it < 0) 0 else it }
            spinner.setSelection(current)
            spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (repair.optString("status") != statuses[position]) {
                        repair.put("status", statuses[position])
                        persistRepairs()
                    }
                }
            }
            card.addView(spinner)

            val deleteButton = Button(this).apply {
                text = "ELIMINAR"
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setMessage("¿Eliminar esta reparación?")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Eliminar") { _, _ ->
                            repairs.remove(repair)
                            persistRepairs()
                            refreshRepairList()
                        }.show()
                }
            }
            card.addView(deleteButton)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 12
            listContainer.addView(card, params)
        }
    }

    private fun money(value: Double): String =
        String.format(Locale.getDefault(), "%.2f", value)

}
