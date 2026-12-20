package com.dantec.taller

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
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
    private val clients = mutableListOf<JSONObject>()
    private val expenses = mutableListOf<JSONObject>()
    private val chosenParts = mutableListOf<JSONObject>()
    private lateinit var content: LinearLayout
    private lateinit var navRepairs: Button
    private lateinit var navStock: Button
    private lateinit var navClients: Button
    private lateinit var navFinance: Button
    private lateinit var navWarranty: Button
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
        navClients = navButton("Clientes", "clients")
        navFinance = navButton("Finanzas", "finance")
        navWarranty = navButton("Garantías", "warranty")
        nav.addView(navRepairs, LinearLayout.LayoutParams(0, dp(46), 1f))
        nav.addView(navStock, LinearLayout.LayoutParams(0, dp(46), 1f))
        nav.addView(navClients, LinearLayout.LayoutParams(0, dp(46), 1f))
        nav.addView(navFinance, LinearLayout.LayoutParams(0, dp(46), 1f))
        nav.addView(navWarranty, LinearLayout.LayoutParams(0, dp(46), 1f))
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
            when (target) { "stock" -> showInventory(); "clients" -> showClients(); "finance" -> showFinance(); "warranty" -> showWarranty(); else -> showRepairs() }
        }
    }

    private fun updateNav() {
        if (!::navRepairs.isInitialized) return
        navRepairs.background = shape(if (page == "repairs") accent else surface, 12)
        navRepairs.setTextColor(if (page == "repairs") bg else muted)
        navStock.background = shape(if (page == "stock") accent else surface, 12)
        navStock.setTextColor(if (page == "stock") bg else muted)
        navClients.background = shape(if (page == "clients") accent else surface, 12)
        navClients.setTextColor(if (page == "clients") bg else muted)
        navFinance.background = shape(if (page == "finance") accent else surface, 12)
        navFinance.setTextColor(if (page == "finance") bg else muted)
        navWarranty.background = shape(if (page == "warranty") accent else surface, 12)
        navWarranty.setTextColor(if (page == "warranty") bg else muted)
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

        form.addView(text("REVISIÓN AL RECIBIR EL CELULAR", 12f, accent, true).apply {
            setPadding(0, dp(10), 0, dp(6))
        })
        form.addView(text("Marca los elementos que comprobaste al recibir el equipo.", 11f, muted))
        val checkItems = listOf("Pantalla y táctil", "Cámaras", "Carga y conector", "Altavoz y micrófono",
            "Botones", "Señal y Wi-Fi", "Carcasa y estado físico")
        val inspection = linkedMapOf<String, CheckBox>()
        checkItems.forEach { label ->
            val check = CheckBox(this).apply {
                text = label
                textSize = 13f
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(accent)
            }
            inspection[label] = check
            form.addView(check)
        }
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
                val checkedItems = JSONArray()
                inspection.forEach { (label, check) -> if (check.isChecked) checkedItems.put(label) }
                val repair = JSONObject().apply {
                    put("id", System.currentTimeMillis())
                    put("inspection", checkedItems)
                    put("client", c)
                    put("phone", phone.text.toString().trim())
                    put("model", m)
                    put("fault", f)
                    put("price", p)
                    put("advance", a)
                    put("partsCost", partsCost)
                    put("status", status.selectedItem.toString())
                    put("warrantyDays", 7)
                    put("warrantyConditions", "Cubre fallos relacionados con el trabajo realizado. No cubre golpes, humedad ni manipulación de terceros.")
                    put("warrantyStart", 0L)
                    put("parts", usedParts)
                }
                repairs.add(0, repair)
                registerClient(c, phone.text.toString().trim())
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
            val inspection = repair.optJSONArray("inspection") ?: JSONArray()
            if (inspection.length() > 0) {
                val reviewed = (0 until inspection.length()).joinToString { i -> inspection.optString(i) }
                item.addView(text("Revisado al recibir: " + reviewed, 11f, muted))
            }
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
            item.addView(text("Garantía: " + warrantyText(repair), 11f, if (warrantyExpired(repair)) Color.rgb(255, 181, 84) else muted, true))
            item.addView(button("CONFIGURAR GARANTÍA") { configureWarranty(repair) })
            item.addView(button("VER / COMPARTIR RECIBO") { showReceipt(repair) })
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val spinner = Spinner(this)
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, states)
            spinner.setSelection(states.indexOf(repair.optString("status")).coerceAtLeast(0))
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (repair.optString("status") != states[position]) {
                        repair.put("status", states[position])
                        if (states[position] == "Entregado" && repair.optLong("warrantyStart", 0L) == 0L) {
                            repair.put("warrantyStart", System.currentTimeMillis())
                        }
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

    private fun warrantyExpired(repair: JSONObject): Boolean {
        val start = repair.optLong("warrantyStart", 0L)
        if (start == 0L) return false
        val end = start + repair.optInt("warrantyDays", 7).coerceAtLeast(0) * 24L * 60L * 60L * 1000L
        return System.currentTimeMillis() > end
    }

    private fun warrantyText(repair: JSONObject): String {
        val start = repair.optLong("warrantyStart", 0L)
        val days = repair.optInt("warrantyDays", 7)
        if (start == 0L) return "$days días desde la entrega"
        val end = start + days.coerceAtLeast(0) * 24L * 60L * 60L * 1000L
        val date = java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(java.util.Date(end))
        return if (warrantyExpired(repair)) "Vencida ($date)" else "Vigente hasta $date"
    }

    private fun showWarranty() {
        content.removeAllViews()
        heading("Control de garantías")
        val delivered = repairs.filter { it.optLong("warrantyStart", 0L) > 0L }
        val active = delivered.filter { !warrantyExpired(it) }
        val expired = delivered.filter { warrantyExpired(it) }
        val notStarted = repairs.size - delivered.size

        val summary = card()
        summary.addView(text(active.size.toString() + " garantías vigentes", 18f, accent, true))
        summary.addView(text(expired.size.toString() + " garantías vencidas", 14f, Color.rgb(255, 181, 84), true))
        summary.addView(text(notStarted.toString() + " pendientes de iniciar (equipo no marcado como entregado)", 12f, muted))
        content.addView(summary)

        fun addWarrantySection(title: String, items: List<JSONObject>, expiredSection: Boolean) {
            heading(title)
            if (items.isEmpty()) {
                content.addView(text("No hay garantías en esta sección.", 12f, muted))
                return
            }
            items.forEach { repair ->
                val item = card()
                item.addView(text(repair.optString("client") + " · " + repair.optString("model"), 15f, Color.WHITE, true))
                item.addView(text("Teléfono: " + repair.optString("phone", "No indicado"), 12f, muted))
                item.addView(text("Trabajo: " + repair.optString("fault"), 12f, muted))
                item.addView(text("Orden: " + repair.optLong("id"), 11f, muted))
                item.addView(text(warrantyText(repair), 13f,
                    if (expiredSection) Color.rgb(255, 181, 84) else accent, true))
                item.addView(button("VER RECIBO") { showReceipt(repair) })
                item.addView(button("CONFIGURAR GARANTÍA") { configureWarranty(repair) })
                content.addView(item)
                gap(8)
            }
        }

        addWarrantySection("Garantías vigentes", active, false)
        addWarrantySection("Garantías vencidas", expired, true)
        heading("Garantías aún no iniciadas")
        val waiting = repairs.filter { it.optLong("warrantyStart", 0L) == 0L }
        if (waiting.isEmpty()) {
            content.addView(text("No hay reparaciones pendientes de entrega.", 12f, muted))
        } else {
            content.addView(text("La garantía comienza cuando cambias el estado de la reparación a «Entregado».", 12f, muted))
        }
    }

    private fun configureWarranty(repair: JSONObject) {
        val days = EditText(this).apply {
            hint = "Duración en días"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(repair.optInt("warrantyDays", 7).toString())
        }
        val conditions = EditText(this).apply {
            hint = "Condiciones de garantía"
            setText(repair.optString("warrantyConditions",
                "Cubre fallos relacionados con el trabajo realizado. No cubre golpes, humedad ni manipulación de terceros."))
            minLines = 3
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), 0)
            addView(days)
            addView(conditions)
        }
        AlertDialog.Builder(this).setTitle("Garantía de reparación").setView(box)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar") { _, _ ->
                val duration = days.text.toString().toIntOrNull()
                val terms = conditions.text.toString().trim()
                if (duration == null || duration < 0 || duration > 3650 || terms.isBlank()) {
                    toast("Introduce una duración válida y las condiciones.")
                } else {
                    repair.put("warrantyDays", duration)
                    repair.put("warrantyConditions", terms)
                    saveData()
                    showRepairs()
                    toast("Garantía actualizada.")
                }
            }.show()
    }

    private fun showReceipt(repair: JSONObject) {
        val date = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            .format(java.util.Date(repair.optLong("id", System.currentTimeMillis())))
        val total = repair.optDouble("price", 0.0)
        val paid = repair.optDouble("advance", 0.0)
        val balance = (total - paid).coerceAtLeast(0.0)
        val parts = repair.optJSONArray("parts") ?: JSONArray()
        val partLines = if (parts.length() == 0) "Sin repuestos registrados" else
            (0 until parts.length()).joinToString("\\n") { i ->
                val part = parts.getJSONObject(i)
                "• " + part.optString("name") + " x" + part.optInt("quantity")
            }
        val receipt = """
DANTEC
GESTIÓN DE REPARACIONES
--------------------------------
RECIBO DE SERVICIO
Fecha: $date
Cliente: ${repair.optString("client")}
Teléfono: ${repair.optString("phone", "No indicado")}
Equipo: ${repair.optString("model")}
Avería / trabajo solicitado:
${repair.optString("fault")}
--------------------------------
Repuestos utilizados:
$partLines
--------------------------------
Total: ${money(total)}
Anticipo recibido: ${money(paid)}
SALDO PENDIENTE: ${money(balance)}
Estado: ${repair.optString("status")}
Garantía: ${warrantyText(repair)}
Condiciones: ${repair.optString("warrantyConditions", "Consultar con el taller.")}
--------------------------------
Gracias por confiar en DANTEC.
Conserve este recibo como comprobante.
        """.trimIndent()
        AlertDialog.Builder(this)
            .setTitle("Recibo DANTEC")
            .setMessage(receipt)
            .setNegativeButton("Cerrar", null)
            .setPositiveButton("Compartir") { _, _ ->
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Recibo de reparación DANTEC")
                    putExtra(Intent.EXTRA_TEXT, receipt)
                }
                startActivity(Intent.createChooser(share, "Compartir recibo"))
            }.show()
    }

    private fun registerClient(name: String, phone: String) {
        val normalized = phone.trim()
        val existing = clients.find {
            (normalized.isNotBlank() && it.optString("phone").trim() == normalized) ||
                (normalized.isBlank() && it.optString("name").equals(name, true))
        }
        if (existing == null) {
            clients.add(0, JSONObject().apply {
                put("id", System.currentTimeMillis())
                put("name", name)
                put("phone", normalized)
            })
            saveData()
        }
    }

    private fun showClients() {
        content.removeAllViews()
        heading("Clientes")
        val summary = card()
        summary.addView(text(clients.size.toString() + " clientes registrados", 19f, accent, true))
        summary.addView(text("Cada ficha reúne las reparaciones y el saldo pendiente.", 12f, muted))
        content.addView(summary)
        heading("Añadir cliente")
        val form = card()
        val name = input("Nombre del cliente")
        val phone = input("Teléfono de contacto")
        form.addView(name)
        form.addView(phone)
        form.addView(button("GUARDAR CLIENTE") {
            val n = name.text.toString().trim()
            val p = phone.text.toString().trim()
            if (n.isBlank()) toast("Escribe el nombre del cliente.")
            else if (clients.any { p.isNotBlank() && it.optString("phone").trim() == p }) {
                toast("Ya existe un cliente con ese teléfono.")
            } else {
                clients.add(0, JSONObject().apply {
                    put("id", System.currentTimeMillis())
                    put("name", n)
                    put("phone", p)
                })
                saveData()
                showClients()
                toast("Cliente guardado.")
            }
        })
        content.addView(form)
        heading("Directorio de clientes")
        if (clients.isEmpty()) content.addView(text("Los clientes aparecerán aquí al registrarlos o al crear su primera reparación.", 13f, muted))
        clients.forEach { client ->
            val history = repairs.filter {
                val cp = client.optString("phone").trim()
                if (cp.isNotBlank()) it.optString("phone").trim() == cp
                else it.optString("client").equals(client.optString("name"), true)
            }
            val due = history.sumOf { (it.optDouble("price") - it.optDouble("advance")).coerceAtLeast(0.0) }
            val item = card()
            item.addView(text(client.optString("name"), 16f, Color.WHITE, true))
            item.addView(text("Teléfono: " + client.optString("phone", "No indicado"), 12f, muted))
            item.addView(text(history.size.toString() + " reparaciones · Pendiente: " + money(due), 12f, accent, true))
            item.addView(button("VER HISTORIAL") { showClientHistory(client) })
            content.addView(item)
            gap(9)
        }
    }

    private fun showClientHistory(client: JSONObject) {
        content.removeAllViews()
        heading("Historial del cliente")
        val profile = card()
        profile.addView(text(client.optString("name"), 19f, accent, true))
        profile.addView(text("Teléfono: " + client.optString("phone"), 13f, muted))
        content.addView(profile)
        val history = repairs.filter {
            val cp = client.optString("phone").trim()
            if (cp.isNotBlank()) it.optString("phone").trim() == cp
            else it.optString("client").equals(client.optString("name"), true)
        }
        val totalPaid = history.sumOf { it.optDouble("advance") }
        val totalDue = history.sumOf { (it.optDouble("price") - it.optDouble("advance")).coerceAtLeast(0.0) }
        val totals = card()
        totals.addView(text("Reparaciones: " + history.size, 14f, Color.WHITE, true))
        totals.addView(text("Anticipos registrados: " + money(totalPaid), 13f, muted))
        totals.addView(text("Saldo pendiente: " + money(totalDue), 13f, accent, true))
        content.addView(totals)
        heading("Órdenes de reparación")
        if (history.isEmpty()) content.addView(text("Este cliente todavía no tiene reparaciones.", 13f, muted))
        history.forEach { repair ->
            val item = card()
            item.addView(text(repair.optString("model"), 15f, Color.WHITE, true))
            item.addView(text(repair.optString("fault"), 12f, muted))
            item.addView(text("Estado: " + repair.optString("status"), 12f, accent, true))
            item.addView(text("Precio: " + money(repair.optDouble("price")) +
                " · Anticipo: " + money(repair.optDouble("advance")) +
                " · Debe: " + money((repair.optDouble("price") - repair.optDouble("advance")).coerceAtLeast(0.0)), 12f, muted))
            content.addView(item)
            gap(8)
        }
        content.addView(button("VOLVER A CLIENTES") { showClients() })
    }

    private fun showFinance() {
        content.removeAllViews()
        heading("Finanzas del taller")
        val received = repairs.sumOf { it.optDouble("advance", 0.0) }
        val outstanding = repairs.sumOf { (it.optDouble("price", 0.0) - it.optDouble("advance", 0.0)).coerceAtLeast(0.0) }
        val spent = expenses.sumOf { it.optDouble("amount", 0.0) }
        val cash = received - spent
        val summary = card()
        summary.addView(text("Dinero recibido: " + money(received), 17f, accent, true))
        summary.addView(text("Pendiente por cobrar: " + money(outstanding), 14f, Color.WHITE, true))
        summary.addView(text("Gastos registrados: " + money(spent), 14f, muted))
        summary.addView(text("Balance de caja: " + money(cash), 16f, if (cash >= 0) accent else Color.rgb(255, 181, 84), true))
        summary.addView(text("El balance resta los gastos registrados al dinero cobrado; no incluye cobros aún pendientes.", 11f, muted))
        content.addView(summary)

        heading("Registrar un cobro")
        val pendingRepairs = repairs.filter { it.optDouble("advance") < it.optDouble("price") }
        if (pendingRepairs.isEmpty()) {
            content.addView(text("No hay reparaciones con saldo pendiente.", 12f, muted))
        } else {
            pendingRepairs.forEach { repair ->
                val due = (repair.optDouble("price") - repair.optDouble("advance")).coerceAtLeast(0.0)
                val item = card()
                item.addView(text(repair.optString("client") + " · " + repair.optString("model"), 14f, Color.WHITE, true))
                item.addView(text("Debe: " + money(due) + " · Anticipos: " + money(repair.optDouble("advance")), 12f, muted))
                item.addView(button("REGISTRAR PAGO") {
                    val amount = EditText(this).apply {
                        hint = "Importe recibido"
                        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                    }
                    AlertDialog.Builder(this).setTitle("Registrar pago").setView(amount)
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Guardar") { _, _ ->
                            val payment = amount.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
                            val currentDue = (repair.optDouble("price") - repair.optDouble("advance")).coerceAtLeast(0.0)
                            if (payment <= 0 || payment > currentDue) {
                                toast("Introduce un importe válido, hasta " + money(currentDue))
                            } else {
                                repair.put("advance", repair.optDouble("advance") + payment)
                                saveData()
                                showFinance()
                                toast("Pago registrado.")
                            }
                        }.show()
                })
                content.addView(item)
                gap(7)
            }
        }

        heading("Registrar gasto")
        val form = card()
        val description = input("Concepto del gasto")
        val amount = input("Importe", false, true)
        form.addView(description)
        form.addView(amount)
        form.addView(button("GUARDAR GASTO") {
            val d = description.text.toString().trim()
            val a = amount.text.toString().replace(",", ".").toDoubleOrNull()
            if (d.isBlank() || a == null || a <= 0) {
                toast("Escribe el concepto y un importe válido.")
            } else {
                expenses.add(0, JSONObject().apply {
                    put("id", System.currentTimeMillis())
                    put("description", d)
                    put("amount", a)
                    put("date", System.currentTimeMillis())
                })
                saveData()
                showFinance()
                toast("Gasto guardado.")
            }
        })
        content.addView(form)

        heading("Gastos registrados")
        if (expenses.isEmpty()) content.addView(text("Todavía no hay gastos registrados.", 12f, muted))
        expenses.forEach { expense ->
            val item = card()
            item.addView(text(expense.optString("description"), 14f, Color.WHITE, true))
            item.addView(text(money(expense.optDouble("amount")), 13f, accent, true))
            item.addView(button("Eliminar gasto") {
                AlertDialog.Builder(this).setMessage("¿Eliminar este gasto?")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Eliminar") { _, _ ->
                        expenses.remove(expense)
                        saveData()
                        showFinance()
                    }.show()
            })
            content.addView(item)
            gap(7)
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
        try {
            val oldClients = JSONArray(prefs.getString("clients", "[]") ?: "[]")
            for (i in 0 until oldClients.length()) clients.add(oldClients.getJSONObject(i))
        } catch (_: Exception) { clients.clear() }
        try {
            val oldExpenses = JSONArray(prefs.getString("expenses", "[]") ?: "[]")
            for (i in 0 until oldExpenses.length()) expenses.add(oldExpenses.getJSONObject(i))
        } catch (_: Exception) { expenses.clear() }
        repairs.forEach { repair ->
            val name = repair.optString("client").trim()
            val phone = repair.optString("phone").trim()
            if (name.isNotBlank() && clients.none {
                (phone.isNotBlank() && it.optString("phone").trim() == phone) ||
                    (phone.isBlank() && it.optString("name").equals(name, true))
            }) {
                clients.add(JSONObject().apply {
                    put("id", repair.optLong("id"))
                    put("name", name)
                    put("phone", phone)
                })
            }
        }
    }

    private fun saveData() {
        val r = JSONArray()
        repairs.forEach { r.put(it) }
        val s = JSONArray()
        inventory.forEach { s.put(it) }
        getSharedPreferences(prefsName, MODE_PRIVATE).edit()
            .putString("repairs", r.toString())
            .putString("inventory", s.toString())
            .putString("clients", JSONArray().apply { clients.forEach { put(it) } }.toString())
            .putString("expenses", JSONArray().apply { expenses.forEach { put(it) } }.toString())
            .apply()
    }

    private fun money(value: Double) = String.format(Locale.getDefault(), "%.2f", value)
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}