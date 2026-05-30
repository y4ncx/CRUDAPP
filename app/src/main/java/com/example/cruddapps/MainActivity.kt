package com.example.cruddapps

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.IOException

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        val cajaUsuario = findViewById<EditText>(R.id.et_usuario)
        val cajaClave = findViewById<EditText>(R.id.et_clave)
        val btnLogin = findViewById<Button>(R.id.btn_login)
        val btnIrRegistro = findViewById<Button>(R.id.btn_ir_registro)


        val urlBase = "https://olkltxziawwqrssghbuh.supabase.co/rest/v1/Usuario"
        val apiKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9sa2x0eHppYXd3cXJzc2doYnVoIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzk5ODk0MTAsImV4cCI6MjA5NTU2NTQxMH0.663pbzOWkKt5Z-ejlDfBwG7fcThgwHAZQFZ1g_uUYVc"

        // ==========================================
        // EVENTO 1: SALTAR A LA PANTALLA DE REGISTRO
        // ==========================================
        btnIrRegistro.setOnClickListener {
            val intento = Intent(this, RegisterActivity::class.java)
            startActivity(intento)
        }

        // ==========================================
        // EVENTO 2: INICIAR SESIÓN (LOGIN)
        // ==========================================
        btnLogin.setOnClickListener {
            val usuarioEscrito = cajaUsuario.text.toString().trim()
            val claveEscrita = cajaClave.text.toString().trim()

            if (usuarioEscrito.isEmpty() || claveEscrita.isEmpty()) {
                Toast.makeText(this, "Llena los campos. ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val urlBusqueda = "$urlBase?username=eq.$usuarioEscrito&password=eq.$claveEscrita"

            val cliente = OkHttpClient()
            val peticion = Request.Builder()
                .url(urlBusqueda)
                .addHeader("apikey", apiKey)
                .addHeader("Authorization", "Bearer $apiKey")
                .build()

            cliente.newCall(peticion).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread { Toast.makeText(this@MainActivity, "⚠️ Error de red: ${e.message}", Toast.LENGTH_LONG).show() }
                }
                override fun onResponse(call: Call, response: Response) {
                    val respuestaTexto = response.body?.string()
                    runOnUiThread {
                        if (response.isSuccessful) {
                            if (respuestaTexto == "[]") {
                                Toast.makeText(this@MainActivity, "❌ Usuario o contraseña incorrectos", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this@MainActivity, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                                val intento = Intent(this@MainActivity, HomeActivity::class.java)
                                startActivity(intento)
                                finish()
                            }
                        } else {
                            Toast.makeText(this@MainActivity, "⚠️ Error Servidor (${response.code}):\n$respuestaTexto", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            })
        }
    }
}