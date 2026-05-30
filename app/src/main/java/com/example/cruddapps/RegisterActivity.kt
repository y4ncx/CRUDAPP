package com.example.cruddapps

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.IOException

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)


        val etNombre = findViewById<EditText>(R.id.et_registro_nombre)
        val etEmail = findViewById<EditText>(R.id.et_registro_email)
        val etUsuario = findViewById<EditText>(R.id.et_nuevo_usuario)
        val etClave = findViewById<EditText>(R.id.et_nueva_clave)
        val etConfirmarClave = findViewById<EditText>(R.id.et_confirmar_clave)
        val btnRegistrar = findViewById<Button>(R.id.btn_registrar)

        // URL tabla Usuarios
        val urlBase = "https://olkltxziawwqrssghbuh.supabase.co/rest/v1/Usuario"
        val apiKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9sa2x0eHppYXd3cXJzc2doYnVoIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzk5ODk0MTAsImV4cCI6MjA5NTU2NTQxMH0.663pbzOWkKt5Z-ejlDfBwG7fcThgwHAZQFZ1g_uUYVc"

        btnRegistrar.setOnClickListener {

            val nombre = etNombre.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val usuario = etUsuario.text.toString().trim()
            val clave = etClave.text.toString().trim()
            val confirmarClave = etConfirmarClave.text.toString().trim()


            if (nombre.isEmpty() || email.isEmpty() || usuario.isEmpty() || clave.isEmpty() || confirmarClave.isEmpty()) {
                Toast.makeText(this, "Llena todos los campos.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (clave != confirmarClave) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            val jsonBody = """
                {
                    "nombre": "$nombre",
                    "email": "$email",
                    "username": "$usuario",
                    "password": "$clave"
                }
            """.trimIndent()

            val cliente = OkHttpClient()
            val cuerpoPeticion = RequestBody.create("application/json".toMediaTypeOrNull(), jsonBody)
            val peticion = Request.Builder()
                .url(urlBase)
                .addHeader("apikey", apiKey)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .post(cuerpoPeticion)
                .build()

            cliente.newCall(peticion).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread { Toast.makeText(this@RegisterActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show() }
                }

                override fun onResponse(call: Call, response: Response) {
                    val respuestaTexto = response.body?.string()
                    runOnUiThread {
                        if (response.isSuccessful || response.code == 201) {
                            Toast.makeText(this@RegisterActivity, "¡Cuenta creada con éxito!", Toast.LENGTH_LONG).show()

                            finish()
                        } else {
                            Toast.makeText(this@RegisterActivity, "Error al registrar (${response.code}):\n$respuestaTexto", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            })
        }
    }
}