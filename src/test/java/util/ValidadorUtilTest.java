package util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para ValidadorUtil.
 * Principio S: cada método tiene su propia clase anidada (@Nested).
 * Cobertura: correo, DNI, teléfono, contraseña, colegiatura y tipo de cita.
 */
@DisplayName("ValidadorUtil — Pruebas Unitarias")
class ValidadorUtilTest {

    // ===================================================================
    // noEstaVacio
    // ===================================================================
    @Nested
    @DisplayName("noEstaVacio()")
    class NoEstaVacioTest {

        @Test
        @DisplayName("Retorna true para texto con contenido")
        void textoNormal_retornaTrue() {
            assertTrue(ValidadorUtil.noEstaVacio("Hola"));
        }

        @Test
        @DisplayName("Retorna false para null")
        void null_retornaFalse() {
            assertFalse(ValidadorUtil.noEstaVacio(null));
        }

        @Test
        @DisplayName("Retorna false para cadena vacía")
        void cadenaVacia_retornaFalse() {
            assertFalse(ValidadorUtil.noEstaVacio(""));
        }

        @Test
        @DisplayName("Retorna false para solo espacios en blanco")
        void soloEspacios_retornaFalse() {
            assertFalse(ValidadorUtil.noEstaVacio("   "));
        }
    }

    // ===================================================================
    // esCorreoValido
    // ===================================================================
    @Nested
    @DisplayName("esCorreoValido()")
    class EsCorreoValidoTest {

        @ParameterizedTest
        @ValueSource(strings = {
            "paciente@gmail.com",
            "joan.usuario@posta.pe",
            "test+alias@dominio.org",
            "correo123@empresa.com.pe"
        })
        @DisplayName("Correos válidos retornan true")
        void correosValidos(String correo) {
            assertTrue(ValidadorUtil.esCorreoValido(correo));
        }

        @ParameterizedTest
        @ValueSource(strings = {
            "sinArroba",
            "falta@",
            "@sinusuario.com",
            "espacios en@correo.com",
            "dobleAt@@correo.com"
        })
        @DisplayName("Correos inválidos retornan false")
        void correosInvalidos(String correo) {
            assertFalse(ValidadorUtil.esCorreoValido(correo));
        }

        @Test
        @DisplayName("null retorna false")
        void null_retornaFalse() {
            assertFalse(ValidadorUtil.esCorreoValido(null));
        }
    }

    // ===================================================================
    // esDniValido
    // ===================================================================
    @Nested
    @DisplayName("esDniValido()")
    class EsDniValidoTest {

        @Test
        @DisplayName("DNI de exactamente 8 dígitos es válido")
        void dniOchoDigitos_esValido() {
            assertTrue(ValidadorUtil.esDniValido("71490488"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"1234567", "123456789", "1234567A", "abcdefgh", ""})
        @DisplayName("DNIs con formato incorrecto son inválidos")
        void dniFormato_incorrecto(String dni) {
            assertFalse(ValidadorUtil.esDniValido(dni));
        }

        @Test
        @DisplayName("null retorna false")
        void null_retornaFalse() {
            assertFalse(ValidadorUtil.esDniValido(null));
        }
    }

    // ===================================================================
    // esTelefonoValido
    // ===================================================================
    @Nested
    @DisplayName("esTelefonoValido()")
    class EsTelefonoValidoTest {

        @Test
        @DisplayName("Teléfono vacío es válido (campo opcional)")
        void telefonoVacio_esValido() {
            assertTrue(ValidadorUtil.esTelefonoValido(""));
            assertTrue(ValidadorUtil.esTelefonoValido(null));
        }

        @Test
        @DisplayName("Teléfono que empieza con 9 y tiene 9 dígitos es válido")
        void telefonoValido() {
            assertTrue(ValidadorUtil.esTelefonoValido("987654321"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"12345678", "87654321", "9876543", "98765432100"})
        @DisplayName("Teléfonos con formato incorrecto son inválidos")
        void telefonos_incorrectos(String tel) {
            assertFalse(ValidadorUtil.esTelefonoValido(tel));
        }
    }

    // ===================================================================
    // esContrasenaValida
    // ===================================================================
    @Nested
    @DisplayName("esContrasenaValida()")
    class EsContrasenaValidaTest {

        @Test
        @DisplayName("Contraseña de 6 o más caracteres es válida")
        void contrasena_minSeisCaracteres_valida() {
            assertTrue(ValidadorUtil.esContrasenaValida("abc123"));
            assertTrue(ValidadorUtil.esContrasenaValida("contrasenaLarga@2026!"));
        }

        @Test
        @DisplayName("Contraseña de menos de 6 caracteres es inválida")
        void contrasena_menosDeSeis_invalida() {
            assertFalse(ValidadorUtil.esContrasenaValida("abc"));
            assertFalse(ValidadorUtil.esContrasenaValida("12345"));
        }

        @Test
        @DisplayName("Contraseña nula o vacía es inválida")
        void contrasena_nula_invalida() {
            assertFalse(ValidadorUtil.esContrasenaValida(null));
            assertFalse(ValidadorUtil.esContrasenaValida(""));
        }
    }

    // ===================================================================
    // esColegiaturaValida
    // ===================================================================
    @Nested
    @DisplayName("esColegiaturaValida()")
    class EsColegiaturaValidaTest {

        @ParameterizedTest
        @ValueSource(strings = {"CMP0012", "12345", "ABCD1234", "cmp01"})
        @DisplayName("Colegiaturas alfanuméricas de 4-10 caracteres son válidas")
        void colegiaturas_validas(String cod) {
            assertTrue(ValidadorUtil.esColegiaturaValida(cod));
        }

        @ParameterizedTest
        @ValueSource(strings = {"AB", "CMP 0012", "12345678901", ""})
        @DisplayName("Colegiaturas con espacios, muy cortas o muy largas son inválidas")
        void colegiaturas_invalidas(String cod) {
            assertFalse(ValidadorUtil.esColegiaturaValida(cod));
        }
    }

    // ===================================================================
    // esTipoCitaValido
    // ===================================================================
    @Nested
    @DisplayName("esTipoCitaValido()")
    class EsTipoCitaValidoTest {

        @ParameterizedTest
        @ValueSource(strings = {"PRESENCIAL", "VIRTUAL", "DOMICILIO",
                                "presencial", "virtual", "domicilio"})
        @DisplayName("Tipos de cita permitidos (mayúsculas o minúsculas) son válidos")
        void tipos_validos(String tipo) {
            assertTrue(ValidadorUtil.esTipoCitaValido(tipo));
        }

        @ParameterizedTest
        @ValueSource(strings = {"URGENCIA", "CONSULTA", "", "presenci4l"})
        @DisplayName("Tipos de cita no permitidos son inválidos")
        void tipos_invalidos(String tipo) {
            assertFalse(ValidadorUtil.esTipoCitaValido(tipo));
        }
    }

    // ===================================================================
    // contrasenasCoinsciden
    // ===================================================================
    @Nested
    @DisplayName("contrasenasCoinsciden()")
    class ContrasenasCoinscidenTest {

        @Test
        @DisplayName("Contraseñas iguales retornan true")
        void iguales_retornaTrue() {
            assertTrue(ValidadorUtil.contrasenasCoinsciden("miClave123", "miClave123"));
        }

        @Test
        @DisplayName("Contraseñas distintas retornan false")
        void distintas_retornaFalse() {
            assertFalse(ValidadorUtil.contrasenasCoinsciden("miClave123", "otraClave456"));
        }

        @Test
        @DisplayName("Contraseña nula retorna false")
        void nula_retornaFalse() {
            assertFalse(ValidadorUtil.contrasenasCoinsciden(null, "miClave123"));
        }
    }
}
