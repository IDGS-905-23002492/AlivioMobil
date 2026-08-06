package com.example.aliviomobile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.network.models.LoginRequest
import com.example.aliviomobile.utils.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LoginFormActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private val ROLES_PERMITIDOS = listOf("paciente", "dependiente")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_form)

        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            goToDashboard(); return
        }

        val etEmail            = findViewById<EditText>(R.id.etEmail)
        val etPassword         = findViewById<EditText>(R.id.etPassword)
        val btnLogin           = findViewById<Button>(R.id.btnLogin)
        val btnBack            = findViewById<LinearLayout>(R.id.btnBack)
        val layoutLoading      = findViewById<LinearLayout>(R.id.layoutLoading)
        val imgPill            = findViewById<ImageView>(R.id.imgPillLoader)
        val btnTogglePassword  = findViewById<ImageButton>(R.id.btnTogglePassword)

        btnBack.setOnClickListener { finish() }

        // ── Ojito: mostrar/ocultar contraseña ──
        var passwordVisible = false
        btnTogglePassword.setOnClickListener {
            passwordVisible = !passwordVisible
            if (passwordVisible) {
                // Mostrar contraseña
                etPassword.inputType =
                    android.text.InputType.TYPE_CLASS_TEXT or
                            android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view)
                btnTogglePassword.alpha = 1.0f
            } else {
                // Ocultar contraseña
                etPassword.inputType =
                    android.text.InputType.TYPE_CLASS_TEXT or
                            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view)
                btnTogglePassword.alpha = 0.4f
            }
            // Mover cursor al final
            etPassword.setSelection(etPassword.text.length)
        }

        btnLogin.setOnClickListener {
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty())    { etEmail.error    = "Ingresa tu correo";     return@setOnClickListener }
            if (password.isEmpty()) { etPassword.error = "Ingresa tu contraseña"; return@setOnClickListener }

            setLoading(true, btnLogin, layoutLoading, imgPill)

            lifecycleScope.launch {
                try {
                    // ── Delay de 2 segundos para mostrar la píldora ──
                    delay(2000)

                    // ── 1. LOGIN ──
                    val loginResp = RetrofitClient.instance.login(
                        LoginRequest(email = email, password = password)
                    )

                    if (!loginResp.isSuccessful || loginResp.body()?.token == null) {
                        setLoading(false, btnLogin, layoutLoading, imgPill)
                        Toast.makeText(this@LoginFormActivity,
                            when (loginResp.code()) {
                                401  -> "Correo o contraseña incorrectos"
                                403  -> "Sin permiso para acceder"
                                404  -> "Usuario no encontrado"
                                500  -> "Error del servidor"
                                else -> "Error ${loginResp.code()}"
                            }, Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    val token = loginResp.body()!!.token!!

                    // ── 2. PERFIL ──
                    val perfilResp = RetrofitClient.instance.getPerfil("Bearer $token")

                    if (!perfilResp.isSuccessful || perfilResp.body() == null) {
                        setLoading(false, btnLogin, layoutLoading, imgPill)
                        Toast.makeText(this@LoginFormActivity,
                            "No se pudo verificar tu cuenta", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    val perfil   = perfilResp.body()!!
                    val rolClave = perfil.getRolClave()

                    // ── 3. VERIFICAR ROL ──
                    if (!ROLES_PERMITIDOS.contains(rolClave.lowercase())) {
                        setLoading(false, btnLogin, layoutLoading, imgPill)
                        Toast.makeText(this@LoginFormActivity,
                            "Esta app es solo para pacientes y dependientes.\n" +
                                    "Usa el portal web para administración.",
                            Toast.LENGTH_LONG).show()
                        return@launch
                    }

                    // ── 4. GUARDAR SESIÓN ──
                    sessionManager.saveSession(token)
                    sessionManager.saveNombreYRol(
                        nombre = perfil.getNombreDisplay(),
                        rol    = perfil.getRolDisplay()
                    )

                    goToDashboard()

                } catch (e: java.net.UnknownHostException) {
                    setLoading(false, btnLogin, layoutLoading, imgPill)
                    Toast.makeText(this@LoginFormActivity,
                        "Sin conexión a internet", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    setLoading(false, btnLogin, layoutLoading, imgPill)
                    Toast.makeText(this@LoginFormActivity,
                        "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun goToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun setLoading(
        loading: Boolean,
        btn: Button,
        layout: LinearLayout,
        pill: ImageView
    ) {
        btn.isEnabled     = !loading
        btn.text          = if (loading) "" else "Iniciar sesión"
        layout.visibility = if (loading) View.VISIBLE else View.GONE

        if (loading) {
            pill.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.anim_pill_rotate)
            )
        } else {
            pill.clearAnimation()
        }
    }
}