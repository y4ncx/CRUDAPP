package com.example.cruddapps

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.IOException

class HomeActivity : AppCompatActivity() {
    private var modoEdicion = false
    private var nombreEdificioAEditar = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)


        val scrollLista = findViewById<ScrollView>(R.id.scroll_lista)
        val scrollFormulario = findViewById<ScrollView>(R.id.scroll_formulario)


        val btnCargar = findViewById<Button>(R.id.btn_cargar_edificios)
        val txtLista = findViewById<TextView>(R.id.txt_lista_edificios)
        val btnCrear = findViewById<Button>(R.id.btn_crear)
        val btnEditar = findViewById<Button>(R.id.btn_editar)
        val btnBorrar = findViewById<Button>(R.id.btn_borrar)
        val btnGuardarNuevo = findViewById<Button>(R.id.btn_guardar_nuevo)


        val etNombre = findViewById<EditText>(R.id.et_nombre)
        val etMetros = findViewById<EditText>(R.id.et_metros)
        val etAltura = findViewById<EditText>(R.id.et_altura)
        val etPisos = findViewById<EditText>(R.id.et_pisos)
        val etApartamentos = findViewById<EditText>(R.id.et_apartamentos)
        val etOficinas = findViewById<EditText>(R.id.et_oficinas)
        val etParqueadero = findViewById<EditText>(R.id.et_parqueadero)
        val etPiscinas = findViewById<EditText>(R.id.et_piscinas)
        val etPais = findViewById<EditText>(R.id.et_pais)
        val etDepartamento = findViewById<EditText>(R.id.et_departamento)
        val etCiudad = findViewById<EditText>(R.id.et_ciudad)
        val etAscensor = findViewById<EditText>(R.id.et_ascensor)
        val etValorAdmin = findViewById<EditText>(R.id.et_valor_admin)
        val etZonaSocial = findViewById<EditText>(R.id.et_zona_social)


        val urlEdificios = "https://olkltxziawwqrssghbuh.supabase.co/rest/v1/Edificios"
        val apiKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9sa2x0eHppYXd3cXJzc2doYnVoIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzk5ODk0MTAsImV4cCI6MjA5NTU2NTQxMH0.663pbzOWkKt5Z-ejlDfBwG7fcThgwHAZQFZ1g_uUYVc"
        val cliente = OkHttpClient()

        fun limpiarFormulario() {
            etNombre.setText(""); etMetros.setText(""); etAltura.setText("")
            etPisos.setText(""); etApartamentos.setText(""); etOficinas.setText("")
            etParqueadero.setText(""); etPiscinas.setText(""); etPais.setText("")
            etDepartamento.setText(""); etCiudad.setText(""); etAscensor.setText("")
            etValorAdmin.setText(""); etZonaSocial.setText("")
        }


        btnCrear.setOnClickListener {
            modoEdicion = false
            limpiarFormulario()
            btnGuardarNuevo.text = "💾 Guardar Edificio"
            scrollLista.visibility = View.GONE
            scrollFormulario.visibility = View.VISIBLE
        }


        btnCargar.setOnClickListener {
            scrollFormulario.visibility = View.GONE
            scrollLista.visibility = View.VISIBLE
            txtLista.text = "Buscando en la base de datos..."
            val peticion = Request.Builder().url(urlEdificios).addHeader("apikey", apiKey).addHeader("Authorization", "Bearer $apiKey").build()

            cliente.newCall(peticion).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread { Toast.makeText(this@HomeActivity, "Error de red", Toast.LENGTH_SHORT).show() }
                }
                override fun onResponse(call: Call, response: Response) {
                    val jsonRespuesta = response.body?.string()
                    runOnUiThread {
                        if (response.isSuccessful && jsonRespuesta != null) {
                            try {
                                val arregloJson = org.json.JSONArray(jsonRespuesta)
                                var textoLimpio = ""
                                for (i in 0 until arregloJson.length()) {
                                    val objetoEdificio = arregloJson.getJSONObject(i)
                                    textoLimpio += "🏢 ${objetoEdificio.getString("nombre")}\n\n"
                                }
                                txtLista.text = if (textoLimpio.isEmpty()) "No hay edificios registrados." else textoLimpio
                            } catch (e: Exception) { txtLista.text = "Error JSON: ${e.message}" }
                        } else { txtLista.text = "Error servidor: ${response.code}" }
                    }
                }
            })
        }


        btnEditar.setOnClickListener {
            val cajaTexto = EditText(this)
            cajaTexto.hint = "Ej: Edificio ZenFi"
            cajaTexto.setPadding(50, 40, 50, 40)
            android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle("✏️ Editar Edificio").setMessage("Escribe el nombre EXACTO del edificio a editar:").setView(cajaTexto).setPositiveButton("Buscar") { _, _ ->
                val Ghentry = cajaTexto.text.toString()
                if (Ghentry.isNotEmpty()) {
                    txtLista.text = "Buscando datos..."
                    val urlBuscar = "$urlEdificios?nombre=eq.$Ghentry"
                    val peticion = Request.Builder().url(urlBuscar).addHeader("apikey", apiKey).addHeader("Authorization", "Bearer $apiKey").build()

                    cliente.newCall(peticion).enqueue(object : Callback {
                        override fun onFailure(call: Call, e: IOException) {}
                        override fun onResponse(call: Call, response: Response) {
                            val jsonRespuesta = response.body?.string()
                            runOnUiThread {
                                if (response.isSuccessful && jsonRespuesta != null && jsonRespuesta != "[]") {
                                    try {
                                        val edificio = org.json.JSONArray(jsonRespuesta).getJSONObject(0)
                                        etNombre.setText(edificio.optString("nombre", ""))
                                        etMetros.setText(edificio.optString("metrosCuadrados", ""))
                                        etAltura.setText(edificio.optString("altura", ""))
                                        etPisos.setText(edificio.optString("numPisos", ""))
                                        etApartamentos.setText(edificio.optString("numApartamentos", ""))
                                        etOficinas.setText(edificio.optString("numOficinas", ""))
                                        etParqueadero.setText(edificio.optString("numParqueadero", ""))

                                        // NOMBRES EXACTOS PARA LEER:
                                        etPiscinas.setText(edificio.optString("numPiscinas", ""))
                                        etAscensor.setText(edificio.optString("tieneAscensor", ""))
                                        etZonaSocial.setText(edificio.optString("tieneZonaSocial", ""))

                                        etPais.setText(edificio.optString("pais", ""))
                                        etDepartamento.setText(edificio.optString("departamento", ""))
                                        etCiudad.setText(edificio.optString("ciudad", ""))
                                        etValorAdmin.setText(edificio.optString("valorAdministracion", ""))

                                        modoEdicion = true
                                        nombreEdificioAEditar = Ghentry
                                        btnGuardarNuevo.text = "🔄 Actualizar Edificio"
                                        scrollLista.visibility = View.GONE
                                        scrollFormulario.visibility = View.VISIBLE
                                    } catch (e: Exception) { Toast.makeText(this@HomeActivity, "Error mapeo", Toast.LENGTH_SHORT).show() }
                                } else { Toast.makeText(this@HomeActivity, "No encontrado", Toast.LENGTH_SHORT).show(); btnCargar.performClick() }
                            }
                        }
                    })
                }
            }.setNegativeButton("Cancelar", null).show()
        }


        btnGuardarNuevo.setOnClickListener {
            val nombre = etNombre.text.toString()
            if (nombre.isEmpty()) return@setOnClickListener

            val metros = etMetros.text.toString().toLongOrNull() ?: 0L
            val altura = etAltura.text.toString().toLongOrNull() ?: 0L
            val pisos = etPisos.text.toString().toIntOrNull() ?: 0
            val apartamentos = etApartamentos.text.toString().toIntOrNull() ?: 0
            val oficinas = etOficinas.text.toString().toIntOrNull() ?: 0
            val numParqueadero = etParqueadero.text.toString().toIntOrNull() ?: 0
            val piscinas = etPiscinas.text.toString().toIntOrNull() ?: 0
            val pais = etPais.text.toString()
            val depto = etDepartamento.text.toString()
            val ciudad = etCiudad.text.toString()
            val valorAdmin = etValorAdmin.text.toString().toLongOrNull() ?: 0L

            val ascensorTexto = etAscensor.text.toString()
            val zonaSocialTexto = etZonaSocial.text.toString()


            val jsonBody = """
                {
                    "nombre": "$nombre",
                    "metrosCuadrados": $metros,
                    "altura": $altura,
                    "numPisos": $pisos,
                    "numApartamentos": $apartamentos,
                    "numOficinas": $oficinas,
                    "numParqueadero": $numParqueadero,
                    "numPiscinas": $piscinas,
                    "pais": "$pais",
                    "departamento": "$depto",
                    "ciudad": "$ciudad",
                    "tieneAscensor": "$ascensorTexto",
                    "valorAdministracion": $valorAdmin,
                    "tieneZonaSocial": "$zonaSocialTexto"
                }
            """.trimIndent()

            val constructorPeticion = Request.Builder().addHeader("apikey", apiKey).addHeader("Authorization", "Bearer $apiKey").addHeader("Content-Type", "application/json").addHeader("Prefer", "return=representation")
            val cuerpoPeticion = RequestBody.create("application/json".toMediaTypeOrNull(), jsonBody)

            if (modoEdicion) constructorPeticion.url("$urlEdificios?nombre=eq.$nombreEdificioAEditar").patch(cuerpoPeticion)
            else constructorPeticion.url(urlEdificios).post(cuerpoPeticion)

            cliente.newCall(constructorPeticion.build()).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {}
                override fun onResponse(call: Call, response: Response) {
                    val respuestaServidor = response.body?.string()
                    runOnUiThread {
                        if (response.isSuccessful || response.code == 201 || response.code == 200 || response.code == 204) {
                            Toast.makeText(this@HomeActivity, "¡Operación exitosa!", Toast.LENGTH_LONG).show()
                            limpiarFormulario()
                            scrollFormulario.visibility = View.GONE
                            scrollLista.visibility = View.VISIBLE
                            modoEdicion = false
                            btnCargar.performClick()
                        } else {
                            scrollFormulario.visibility = View.GONE
                            scrollLista.visibility = View.VISIBLE
                            txtLista.text = "⚠️ ERROR DETALLADO DE SUPABASE:\n\n$respuestaServidor"
                        }
                    }
                }
            })
        }


        btnBorrar.setOnClickListener {
            val cajaTexto = EditText(this)
            cajaTexto.hint = "Ej: Edificio ZenFi"
            cajaTexto.setPadding(50, 40, 50, 40)
            android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle("🗑️ Borrar Edificio").setMessage("Escribe el nombre EXACTO:").setView(cajaTexto).setPositiveButton("Borrar") { _, _ ->
                val nombreABorrar = cajaTexto.text.toString()
                if (nombreABorrar.isNotEmpty()) {
                    val peticionDelete = Request.Builder().url("$urlEdificios?nombre=eq.$nombreABorrar").addHeader("apikey", apiKey).addHeader("Authorization", "Bearer $apiKey").delete().build()
                    cliente.newCall(peticionDelete).enqueue(object : Callback {
                        override fun onFailure(call: Call, e: IOException) {}
                        override fun onResponse(call: Call, response: Response) {
                            runOnUiThread { if (response.isSuccessful || response.code == 204) btnCargar.performClick() }
                        }
                    })
                }
            }.setNegativeButton("Cancelar", null).show()
        }
    }
}