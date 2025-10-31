package com.momofigures.service;


import com.momofigures.modelo.Usuario;
import com.momofigures.servicio.UsuarioServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UsuarioServicioTest {
    private UsuarioServicio usuarioService;
    private Usuario usuarioPrueba;

    @BeforeEach
    void setUp() {
        // Inicializa el servicio antes de cada prueba
        usuarioService = new UsuarioServicio();
        
        // Define un usuario de prueba (usaremos un email único por prueba si es posible)
        usuarioPrueba = new Usuario(
            "Test", "User", "999888777", "test" + System.currentTimeMillis() + "@prueba.com", "passwordSegura123"
        );
        // NOTA: Para las pruebas, la capa DAO (la base de datos) debe estar limpia o usar un mock.
        // Asumiremos que el DAO se conecta a la BD de prueba para este avance.
    }

    @Test
    void testRegistrarUsuarioExitoso() {
        // ARRANGE (Preparar): El usuarioPrueba está listo
        
        // ACT (Actuar): Llama al método a probar
        boolean resultado = usuarioService.registrarUsuario(usuarioPrueba);
        
        // ASSERT (Comprobar): Verificar que el registro fue exitoso
        assertTrue(resultado, "El registro del usuario debería ser exitoso si el email es nuevo.");
        
        // Opcional: Verificar que la contraseña fue hasheada
        Usuario usuarioGuardado = usuarioService.autenticar(usuarioPrueba.getEmail(), "passwordSegura123");
        assertNotNull(usuarioGuardado, "El usuario guardado debería poder autenticarse.");
        assertNotEquals(usuarioPrueba.getPasswordHash(), usuarioGuardado.getPasswordHash(), 
                        "La contraseña almacenada DEBE ser el hash, no el texto plano.");
    }
    
    @Test
    void testRegistrarUsuarioEmailDuplicado() {
        // ARRANGE: Registrar un usuario primero (depende del test anterior, pero se simula)
        usuarioService.registrarUsuario(usuarioPrueba);
        
        // Crear un segundo usuario con el mismo email
        Usuario usuarioDuplicado = new Usuario(
            "Otro", "User", "999888777", usuarioPrueba.getEmail(), "otraPassword"
        );
        
        // ACT: Intentar registrar el duplicado
        boolean resultado = usuarioService.registrarUsuario(usuarioDuplicado);
        
        // ASSERT: Verificar que el registro del duplicado falló
        assertFalse(resultado, "El registro debería fallar ya que el email ya existe.");
    }
    
    @Test
    void testAutenticacionExitosa() {
        // ARRANGE: Asegurar que el usuario esté registrado y hasheado
        usuarioService.registrarUsuario(usuarioPrueba);
        
        // ACT
        Usuario usuarioLogueado = usuarioService.autenticar(usuarioPrueba.getEmail(), "passwordSegura123");
        
        // ASSERT
        assertNotNull(usuarioLogueado, "La autenticación debe ser exitosa con credenciales correctas.");
        assertEquals(usuarioPrueba.getEmail(), usuarioLogueado.getEmail(), "El email del usuario logueado debe coincidir.");
    }
}
