package com.dantec.taller

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

class MainActivity : Activity() {
    private val prefsName = "dantec_data"
    private val repairs = mutableListOf<JSONObject>()
    private val inventory = mutableListOf<JSONObject>()
    private val chosenParts = mutableListOf<JSONObject>()
    private lateinit var content: LinearLayout
    private lateinit var navRepairs: Button
    private lateinit var navStock: Button
    private var page = "repairs"
    private val bg = Color.rgb(12, 20, 37)
    private val surface = Color.rgb(25, 38, 60)
    private val surface2 = Color.rgb(34, 50, 75)
    private val accent = Color.rgb(44, 211, 220)
    private val muted = Color.rgb(165, 181, 201)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadData()
        buildLayout()
        showRepairs()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun shape(color: Int, radius: Int = 16) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    private fun text(value: String, size: Float = 14f, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }

    private fun buildLayout() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(8), dp(4), dp(18))
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(text("DANTEC", 28f, accent, true))
        brand.addView(text("GESTIÓN PROFESIONAL DE TALLER", 10f, muted, true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(text("●  SIN INTERNET", 10f, accent, true))
        root.addView(header)

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = shape(surface, 15)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        navRepairs = navButton("Reparaciones", "repairs")
        navStock = navButton("Inventario", "stock")
        nav.addView(navRepairs, LinearLayout.LayoutParams(0, dp(46), 1f))
        nav.addView(navStock, LinearLayout.LayoutParams(0, dp(46), 1f))
        root.addView(nav)

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, dp(24))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        updateNav()
    }

    private fun navButton(title: String, target: String) = Button(this).apply {
        text = title
        textSize = 13f
        isAllCaps = false
        setOnClickListener {
            page = target
            updateNav()
            if (target == "stock") showInventory() else showRepairs()
        }
    }

    private fun updateNav() {
        if (!::navRepairs.isInitialized) return
        navRepairs.background = shape(if (page == "repairs") accent else surface, 12)
        navRepairs.setTextColor(if (page == "repairs") bg else muted)
        navStock.background = shape(if (page == "stock") accent else surface, 12)
        navStock.setTextColor(if (page == "stock") bg else muted)
    }

    private fun heading(value: String) {
        content.addView(text(value, 19f, Color.WHITE, true).apply {
            setPadding(dp(2), dp(14), dp(2), dp(10))
        })
    }
    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(14), dp(14), dp(14))
        background = shape(surface, 18)
    }
    private fun gap(height: Int = 10) {
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }
    private fun input(hintValue: String, multi: Boolean = false, numeric: Boolean = false) =
        EditText(this).apply {
            hint = hintValue
            textSize = 14f
            setTextColor(Color.WHITE)
            setHintTextColor(muted)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setSingleLine(!multi)
            if (multi) minLines = 2
            if (numeric) inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            background = shape(surface2, 11)
            val p = LinearLayout.LayoutParams(-1, -2)
            p.bottomMargin = dp(8)
            layoutParams = p
        }
    private fun button(title: String, action: () -> Unit) = Button(this).apply {
        text = title
        textSize = 13f
        isAllCaps = false
        setTextColor(bg)
        background = shape(accent, 12)
        setOnClickListener { action() }
    }

    private fun showRepairs() {
        content.removeAllViews()
        heading("Resumen del taller")
        val summary = card()
        val pending = repairs.count { it.optString("status") != "Entregado" }
        summary.addView(text(pending.toString() + " reparaciones pendientes", 19f, accent, true))
        summary.addView(text(repairs.size.toString() + " órdenes registradas", 12f, muted))
        content.addView(summary)

        heading("Registrar reparación")
        val form = card()
        val client = input("Nombre del cliente")
        val phone = input("Teléfono de contacto")
        val model = input("Marca y modelo del celular")
        val fault = input("Avería o trabajo solicitado", true)
        val price = input("Precio de reparación", false, true)
        val advance = input("Anticipo recibido", false, true)
        listOf(client, phone, model, fault, price, advance).forEach { form.addView(it) }
        val states = arrayOf("Recibido", "En reparación", "Listo para entregar", "Entregado")
        val status = Spinner(this)
        status.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, states)
        form.addView(status)
        form.addView(button("＋  Seleccionar repuestos") { chooseParts() })
        val selectedLabel = text("Repuestos seleccionados: " + chosenParts.size, 12f, muted)
        selectedLabel.setPadding(0, dp(8), 0, dp(8))
        form.addView(selectedLabel)
        content.addView(form)
        gap(8)
        content.addView(button("GUARDAR REPARACIÓN") {
            val c = client.text.toString().trim()
            val m = model.text.toString().trim()
            val f = fault.text.toString().trim()
            val p = price.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val a = advance.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            if (c.isEmpty() || m.isEmpty() || f.isEmpty()) {
                toast("Completa cliente, modelo y avería.")
            } else if (p < 0 || a < 0 || a > p) {
                toast("Revisa los importes. El anticipo no puede superar el precio.")
            } else if (chosenParts.any { part ->
                    val stockItem = inventory.find { it.optLong("id") == part.optLong("id") }
                    stockItem == null || stockItem.optInt("stock") < part.optInt("quantity")
                }) {
                toast("No hay existencias suficientes de uno de los repuestos.")
            } else {
                val usedParts = JSONArray()
                var partsCost = 0.0
                chosenParts.forEach { part ->
                    val stockItem = inventory.find { it.optLong("id") == part.optLong("id") }
                    if (stockItem != null) {
                        val unitCost = stockItem.optDouble("cost", 0.0)
                        stockItem.put("stock", stockItem.optInt("stock") - part.optInt("quantity"))
                        partsCost += unitCost * part.optInt("quantity")
                        usedParts.put(JSONObject(part.toString()).put("unitCost", unitCost))
                    }
                }
                val repair = JSONObject().apply {
                    put("id", System.currentTimeMillis())
                    put("client", c)
                    put("phone", phone.text.toString().trim())
                    put("model", m)
                    put("fault", f)
                    put("price", p)
                    put("advance", a)
                    put("partsCost", partsCost)
                    put("status", status.selectedItem.toString())
                    put("parts", usedParts)
                }
                repairs.add(0, repair)
                chosenParts.clear()
                saveData()
                toast("Reparación guardada y existencias descontadas.")
                showRepairs()
            }
        })

        heading("Reparaciones registradas")
        if (repairs.isEmpty()) content.addView(text("Todavía no hay reparaciones registradas.", 13f, muted))
        repairs.forEach { repair ->
            val item = card()
            item.addView(text(repair.optString("client") + "  ·  " + repair.optString("model"), 15f, Color.WHITE, true))
            item.addView(text(repair.optString("fault"), 12f, muted))
            item.addView(text("Teléfono: " + repair.optString("phone"), 12f, muted))
            val balance = (repair.optDouble("price") - repair.optDouble("advance")).coerceAtLeast(0.0)
            item.addView(text("Total: " + money(repair.optDouble("price")) + "    Pendiente: " + money(balance), 12f, accent, true))
            val partsCost = repair.optDouble("partsCost", 0.0)
            item.addView(text("Coste de repuestos: " + money(partsCost) +
                "    Resta tras piezas: " + money(repair.optDouble("price") - partsCost), 12f, muted, true))
            val used = repair.optJSONArray("parts") ?: JSONArray()
            if (used.length() > 0) {
                val names = (0 until used.length()).joinToString { i ->
                    val part = used.getJSONObject(i)
                    part.optString("name") + " x" + part.optInt("quantity")
                }
                item.addView(text("Repuestos: " + names, 11f, muted))
            }
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val spinner = Spinner(this)
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, states)
            spinner.setSelection(states.indexOf(repair.optString("status")).coerceAtLeast(0))
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (repair.optString("status") != states[position]) {
                        repair.put("status", states[position])
                        saveData()
                    }
                }
            }
            row.addView(spinner, LinearLayout.LayoutParams(0, dp(48), 1f))
            row.addView(button("Eliminar") {
                AlertDialog.Builder(this).setMessage("¿Eliminar esta reparación y devolver sus repuestos al inventario?")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Eliminar") { _, _ ->
                        restoreParts(repair)
                        repairs.remove(repair)
                        saveData()
                        showRepairs()
                    }.show()
            })
            item.addView(row)
            content.addView(item)
            gap(9)
        }
    }

    private fun chooseParts() {
        val available = inventory.filter { it.optInt("stock") > 0 }
        if (available.isEmpty()) {
            toast("No hay repuestos disponibles. Registra existencias en Inventario.")
            return
        }
        val names = available.map { it.optString("name") + " — " + it.optInt("stock") + " disponibles" }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Selecciona un repuesto")
            .setItems(names) { _, index -> askPartQuantity(available[index]) }
            .setNegativeButton("Cerrar", null).show()
    }

    private fun askPartQuantity(item: JSONObject) {
        val qty = EditText(this).apply {
            hint = "Cantidad utilizada"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("1")
        }
        AlertDialog.Builder(this).setTitle(item.optString("name"))
            .setMessage("Disponibles: " + item.optInt("stock"))
            .setView(qty).setNegativeButton("Cancelar", null)
            .setPositiveButton("Añadir") { _, _ ->
                val count = qty.text.toString().toIntOrNull() ?: 0
                val already = chosenParts.find { it.optLong("id") == item.optLong("id") }?.optInt("quantity") ?: 0
                if (count < 1 || count + already > item.optInt("stock")) {
                    toast("Cantidad no válida o superior a las existencias.")
                } else {
                    val existing = chosenParts.find { it.optLong("id") == item.optLong("id") }
                    if (existing == null) {
                        chosenParts.add(JSONObject().apply {
                            put("id", item.optLong("id"))
                            put("name", item.optString("name"))
                            put("unitCost", item.optDouble("cost", 0.0))
                            put("quantity", count)
                        })
                    } else existing.put("quantity", already + count)
                    toast("Repuesto añadido a la reparación.")
                }
            }.show()
    }

    private fun showInventory() {
        content.removeAllViews()
        heading("Inventario")
        val total = inventory.sumOf { it.optInt("stock") }
        val low = inventory.count { it.optInt("stock") <= it.optInt("minimum", 2) }
        val summary = card()
        summary.addView(text(total.toString() + " unidades disponibles", 19f, accent, true))
        summary.addView(text(inventory.size.toString() + " tipos de repuesto · " + low + " con stock bajo", 12f, muted))
        content.addView(summary)

        heading("Añadir repuesto")
        val form = card()
        val name = input("Nombre (ej. Pantalla Samsung A12)")
        val code = input("Código o referencia (opcional)")
        val quantity = input("Cantidad inicial", false, true)
        val cost = input("Coste por unidad (opcional)", false, true)
        val minimum = input("Avisar cuando queden menos de (por defecto 2)", false, true)
        listOf(name, code, quantity, cost, minimum).forEach { form.addView(it) }
        form.addView(button("AÑADIR AL INVENTARIO") {
            val n = name.text.toString().trim()
            val q = quantity.text.toString().toIntOrNull()
            val c = cost.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
            val min = minimum.text.toString().toIntOrNull() ?: 2
            if (n.isEmpty() || q == null || q < 0 || c < 0 || min < 0) {
                toast("Revisa el nombre y las cantidades.")
            } else {
                inventory.add(JSONObject().apply {
                    put("id", System.currentTimeMillis())
                    put("name", n)
                    put("code", code.text.toString().trim())
                    put("stock", q)
                    put("cost", c)
                    put("minimum", min)
                })
                saveData()
                showInventory()
                toast("Repuesto añadido.")
            }
        })
        content.addView(form)

        heading("Piezas registradas")
        if (inventory.isEmpty()) content.addView(text("Tu inventario está vacío. Añade el primer repuesto.", 13f, muted))
        inventory.forEach { part ->
            val item = card()
            val qty = part.optInt("stock")
            val min = part.optInt("minimum", 2)
            item.addView(text(part.optString("name"), 15f, Color.WHITE, true))
            if (part.optString("code").isNotBlank()) item.addView(text("Referencia: " + part.optString("code"), 11f, muted))
            item.addView(text("Existencias: " + qty, 14f, if (qty <= min) Color.rgb(255, 181, 84) else accent, true))
            item.addView(text("Coste unitario: " + money(part.optDouble("cost")), 12f, muted))
            item.addView(button("＋  Registrar entrada de piezas") {
                val amount = EditText(this).apply { hint = "Unidades recibidas"; inputType = InputType.TYPE_CLASS_NUMBER }
                AlertDialog.Builder(this).setTitle("Añadir existencias").setView(amount)
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Guardar") { _, _ ->
                        val add = amount.text.toString().toIntOrNull() ?: 0
                        if (add < 1) toast("Introduce una cantidad válida.")
                        else {
                            part.put("stock", part.optInt("stock") + add)
                            saveData()
                            showInventory()
                        }
                    }.show()
            })
            item.addView(button("Eliminar repuesto") {
                AlertDialog.Builder(this).setMessage("¿Eliminar este repuesto del inventario?")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Eliminar") { _, _ ->
                        inventory.remove(part)
                        saveData()
                        showInventory()
                    }.show()
            })
            content.addView(item)
            gap(9)
        }
    }

    private fun restoreParts(repair: JSONObject) {
        val parts = repair.optJSONArray("parts") ?: return
        for (i in 0 until parts.length()) {
            val used = parts.optJSONObject(i) ?: continue
            val item = inventory.find { it.optLong("id") == used.optLong("id") }
            if (item != null) item.put("stock", item.optInt("stock") + used.optInt("quantity"))
        }
    }

    private fun loadData() {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
        try {
            val oldRepairs = JSONArray(prefs.getString("repairs", "[]") ?: "[]")
            for (i in 0 until oldRepairs.length()) repairs.add(oldRepairs.getJSONObject(i))
        } catch (_: Exception) { repairs.clear() }
        try {
            val oldInventory = JSONArray(prefs.getString("inventory", "[]") ?: "[]")
            for (i in 0 until oldInventory.length()) inventory.add(oldInventory.getJSONObject(i))
        } catch (_: Exception) { inventory.clear() }
    }

    private fun saveData() {
        val r = JSONArray()
        repairs.forEach { r.put(it) }
        val s = JSONArray()
        inventory.forEach { s.put(it) }
        getSharedPreferences(prefsName, MODE_PRIVATE).edit()
            .putString("repairs", r.toString())
            .putString("inventory", s.toString())
            .apply()
    }

    private fun money(value: Double) = String.format(Locale.getDefault(), "%.2f", value)
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}