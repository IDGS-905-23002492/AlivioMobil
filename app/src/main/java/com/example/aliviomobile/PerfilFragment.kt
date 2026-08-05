package com.example.aliviomobile

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.utils.SessionManager
import kotlinx.coroutines.launch

class PerfilFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_perfil, container, false)
        sessionManager = SessionManager(requireContext())

        val tvIniciales  = vista.findViewById<TextView>(R.id.tvAvatarIniciales)
        val tvNombreHdr  = vista.findViewById<TextView>(R.id.tvPerfilNombre)
        val tvRolHdr     = vista.findViewById<TextView>(R.id.tvPerfilRol)
        val tvNombre     = vista.findViewById<TextView>(R.id.tvDatoNombre)
        val tvEmail      = vista.findViewById<TextView>(R.id.tvDatoEmail)
        val tvNss        = vista.findViewById<TextView>(R.id.tvDatoNss)
        val tvRol        = vista.findViewById<TextView>(R.id.tvDatoRol)
        val tvTelefono   = vista.findViewById<TextView>(R.id.tvDatoTelefono)
        val btnLogout    = vista.findViewById<Button>(R.id.btnLogout)

        cargarPerfil(tvIniciales, tvNombreHdr, tvRolHdr, tvNombre, tvEmail, tvNss, tvRol, tvTelefono)

        btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Cerrar sesión")
                .setMessage("¿Estás seguro que deseas salir?")
                .setPositiveButton("Sí, salir") { _, _ -> doLogout() }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        return vista
    }

    private fun cargarPerfil(
        tvIniciales: TextView, tvNombreHdr: TextView, tvRolHdr: TextView,
        tvNombre: TextView, tvEmail: TextView, tvNss: TextView,
        tvRol: TextView, tvTelefono: TextView
    ) {
        lifecycleScope.launch {
            try {
                val resp = RetrofitClient.instance.getPerfil(sessionManager.getBearerToken())

                if (resp.isSuccessful && resp.body() != null) {
                    val p = resp.body()!!

                    val nombre   = p.getNombreDisplay()
                    val rol      = p.getRolDisplay()
                    val email    = p.email    ?: "—"
                    val nss      = p.getNss()
                    val telefono = p.telefono ?: "—"

                    // Guardar en sesión
                    sessionManager.saveNombreYRol(nombre, rol)

                    // Iniciales (máx 2 letras)
                    val iniciales = nombre.split(" ")
                        .filter { it.isNotEmpty() }
                        .take(2)
                        .joinToString("") { it.first().uppercaseChar().toString() }

                    tvIniciales.text  = iniciales
                    tvNombreHdr.text  = nombre
                    tvRolHdr.text     = rol
                    tvNombre.text     = nombre
                    tvEmail.text      = email
                    tvNss.text        = nss
                    tvRol.text        = rol
                    tvTelefono.text   = telefono

                } else {
                    usarDatosSesion(tvIniciales, tvNombreHdr, tvRolHdr, tvNombre, tvRol)
                }
            } catch (e: Exception) {
                usarDatosSesion(tvIniciales, tvNombreHdr, tvRolHdr, tvNombre, tvRol)
            }
        }
    }

    private fun usarDatosSesion(
        tvIniciales: TextView, tvNombreHdr: TextView, tvRolHdr: TextView,
        tvNombre: TextView, tvRol: TextView
    ) {
        val nombre = sessionManager.getNombre() ?: "Usuario"
        val rol    = sessionManager.getRol()    ?: ""
        val iniciales = nombre.split(" ").filter { it.isNotEmpty() }
            .take(2).joinToString("") { it.first().uppercaseChar().toString() }

        tvIniciales.text  = iniciales
        tvNombreHdr.text  = nombre
        tvRolHdr.text     = rol
        tvNombre.text     = nombre
        tvRol.text        = rol
    }

    private fun doLogout() {
        lifecycleScope.launch {
            try { RetrofitClient.instance.logout(sessionManager.getBearerToken()) }
            catch (_: Exception) { }
            finally {
                sessionManager.clearSession()
                startActivity(
                    Intent(requireActivity(), MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                )
            }
        }
    }
}