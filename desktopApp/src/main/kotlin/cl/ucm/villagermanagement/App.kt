package cl.ucm.villagermanagement

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cl.ucm.villagermanagement.data.CambioListener
import cl.ucm.villagermanagement.data.GestorDatos
import cl.ucm.villagermanagement.data.UsuarioRegistro
import cl.ucm.villagermanagement.data.guardarTemaOscuro
import cl.ucm.villagermanagement.data.leerTemaOscuro
import cl.ucm.villagermanagement.ui.AuthView
import cl.ucm.villagermanagement.ui.MainView
import cl.ucm.villagermanagement.ui.formasApp

/**
 * Punto de composición de la aplicación. Conserva la sesión activa, el tema y
 * el contador de versiones que dispara la recomposición cuando cambian los datos.
 */
@Composable
fun App() {
    val gestor = remember { GestorDatos() }
    var version by remember { mutableIntStateOf(0) }
    var cuenta by remember { mutableStateOf<UsuarioRegistro?>(null) }
    var modoOscuro by remember { mutableStateOf(leerTemaOscuro()) }
    val listener = remember { CambioListener { version++ } }

    DisposableEffect(gestor) {
        gestor.observar(listener)
        onDispose { gestor.dejarDeObservar(listener) }
    }

    val alternarTema: () -> Unit = {
        modoOscuro = !modoOscuro
        guardarTemaOscuro(modoOscuro)
    }

    MaterialTheme(
        colorScheme = if (modoOscuro) darkColorScheme() else lightColorScheme(),
        shapes = formasApp
    ) {
        Surface(Modifier.fillMaxSize()) {
            if (cuenta == null) {
                AuthView(gestor, modoOscuro, alternarTema, onLogin = { cuenta = it })
            } else {
                MainView(gestor, version, cuenta!!, modoOscuro, alternarTema, onLogout = { cuenta = null })
            }
        }
    }
}
