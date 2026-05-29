package com.tecsup.ui.screens

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Planeta(
    val nombre: String,
    val descripcion: String
)

data class HilosUiState(
    val planetas: List<Planeta> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String = ""
)

class HilosViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HilosUiState())
    val uiState: StateFlow<HilosUiState> = _uiState

    private val listaPlanetas = listOf(
        Planeta("Mercurio",  "El planeta más cercano al Sol."),
        Planeta("Venus",     "El más caliente del sistema solar."),
        Planeta("Tierra",    "Nuestro hogar, el planeta azul."),
        Planeta("Marte",     "El planeta rojo con el mayor volcán."),
        Planeta("Júpiter",   "El gigante gaseoso más grande."),
        Planeta("Saturno",   "Famoso por sus anillos de hielo."),
        Planeta("Urano",     "Gira sobre su eje de forma lateral."),
        Planeta("Neptuno",   "El más lejano y ventoso del sistema."),
        Planeta("Plutón",    "Planeta enano, antes el noveno."),
        Planeta("Eris",      "El planeta enano más masivo conocido.")
    )

    // ------------------------------------------------------------------
    // SIN HILO — Thread.sleep() en el Main Thread
    // La UI se congela completamente durante la espera
    // ------------------------------------------------------------------
    fun cargarSinHilo() {
        _uiState.value = HilosUiState(
            cargando = true,
            mensaje = "Cargando sin hilo..."
        )

        // ⚠️ Bloquea el Main Thread — UI no responde
        Thread.sleep(2_500)

        _uiState.value = HilosUiState(
            planetas = listaPlanetas,
            mensaje = "Lista cargada SIN hilo (UI estuvo congelada)"
        )
    }

    // ------------------------------------------------------------------
    // CON HILO — Thread secundario para la espera
    // El Main Thread sigue libre → UI permanece responsiva
    // ------------------------------------------------------------------
    fun cargarConHilo(onUpdate: (HilosUiState) -> Unit) {
        onUpdate(
            HilosUiState(
                cargando = true,
                mensaje = "Cargando con hilo..."
            )
        )

        Thread {
            // ✅ La espera ocurre en hilo secundario
            Thread.sleep(2_500)

            onUpdate(
                HilosUiState(
                    planetas = listaPlanetas,
                    mensaje = "Lista cargada CON hilo (UI estuvo fluida)"
                )
            )
        }.start()
    }

    // ------------------------------------------------------------------
    // LIMPIAR — Resetea el estado a su valor inicial
    // ------------------------------------------------------------------
    fun limpiar() {
        _uiState.value = HilosUiState()
    }

    // Actualiza el StateFlow de forma segura desde un hilo secundario
    fun actualizarEstado(nuevoEstado: HilosUiState) {
        _uiState.value = nuevoEstado
    }
}