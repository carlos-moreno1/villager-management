package cl.ucm.villagermanagement.models.user

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class GestorUsuariosTest {

    @Test
    fun registroExitosoDevuelveElUsuarioCreado() {
        val gestor = GestorUsuarios()

        val resultado = gestor.registrar("Alex", "secreta", "secreta")

        val exito = assertIs<ResultadoCuenta.Exito>(resultado)
        assertEquals("Alex", exito.usuario.nickname)
        assertNotNull(gestor.buscar("Alex"))
    }

    @Test
    fun registroFallaConNombreVacio() {
        val gestor = GestorUsuarios()

        val resultado = gestor.registrar("   ", "secreta", "secreta")

        assertIs<ResultadoCuenta.Error>(resultado)
    }

    @Test
    fun registroFallaSiLasContrasenasNoCoinciden() {
        val gestor = GestorUsuarios()

        val resultado = gestor.registrar("Alex", "secreta", "otra")

        assertIs<ResultadoCuenta.Error>(resultado)
        assertNull(gestor.buscar("Alex"))
    }

    @Test
    fun registroFallaConNicknameDuplicadoIgnorandoMayusculas() {
        val gestor = GestorUsuarios()
        gestor.registrar("Alex", "secreta", "secreta")

        val resultado = gestor.registrar("ALEX", "otra", "otra")

        assertIs<ResultadoCuenta.Error>(resultado)
        assertEquals(
            1,
            gestor.obtenerUsuarios().count { it.nickname.equals("Alex", ignoreCase = true) }
        )
    }

    @Test
    fun loginCorrectoDevuelveElMismoUsuario() {
        val gestor = GestorUsuarios()
        val registro = assertIs<ResultadoCuenta.Exito>(
            gestor.registrar("Alex", "secreta", "secreta")
        )

        val login = assertIs<ResultadoCuenta.Exito>(
            gestor.iniciarSesion("alex", "secreta")
        )

        assertEquals(registro.usuario, login.usuario)
    }

    @Test
    fun loginFallaConContrasenaIncorrecta() {
        val gestor = GestorUsuarios()
        gestor.registrar("Alex", "secreta", "secreta")

        assertIs<ResultadoCuenta.Error>(gestor.iniciarSesion("Alex", "incorrecta"))
    }

    @Test
    fun loginFallaConUsuarioInexistente() {
        val gestor = GestorUsuarios()

        assertIs<ResultadoCuenta.Error>(gestor.iniciarSesion("Nadie", "x"))
    }

    @Test
    fun lasCuentasDeEjemploPermitenIniciarSesion() {
        val gestor = GestorUsuarios()

        assertIs<ResultadoCuenta.Exito>(gestor.iniciarSesion("Notch", "maincra"))
        assertIs<ResultadoCuenta.Exito>(gestor.iniciarSesion("Steve", "1234"))
    }
}
