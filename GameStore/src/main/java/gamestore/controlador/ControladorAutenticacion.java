/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.controlador;

/**
 *
 * @author david
 */

import gamestore.modelo.Cliente;
import gamestore.modelo.Usuario;
import gamestore.servicio.ServicioAutenticacion;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Gestiona las operaciones de autenticación de GameStore.
 */
public class ControladorAutenticacion {

    private final ServicioAutenticacion servicioAutenticacion;
    private Usuario usuarioAutenticado;

    public ControladorAutenticacion() {
        this.servicioAutenticacion = new ServicioAutenticacion();
        this.usuarioAutenticado = null;
    }

    //Registra un nuevo cliente en GameStore.

    public Cliente registrarCliente(
            String correo,
            char[] contrasena,
            String nombre,
            String apellidos,
            String telefono) throws SQLException {

        return servicioAutenticacion.registrarCliente(
                correo,
                contrasena,
                nombre,
                apellidos,
                telefono
        );
    }

    //Inicia la sesión de un usuario comprobando sus credenciales.

    public Optional<Usuario> iniciarSesion(
            String correo,
            char[] contrasena) throws SQLException {

        //Comprobar las credenciales mediante el servicio.

        Optional<Usuario> resultado =
                servicioAutenticacion.iniciarSesion(
                        correo,
                        contrasena
                );

        //Guardar el usuario autenticado si las credenciales son correctas.

        usuarioAutenticado = resultado.orElse(null);

        return resultado;
    }

    //Cierra la sesión del usuario actual.

    public void cerrarSesion() {

        usuarioAutenticado = null;
    }

    //Obtiene el usuario que tiene actualmente la sesión iniciada.

    public Optional<Usuario> obtenerUsuarioAutenticado() {

        return Optional.ofNullable(usuarioAutenticado);
    }

    //Comprueba si existe una sesión activa.

    public boolean haySesionActiva() {

        return usuarioAutenticado != null
                && usuarioAutenticado.isActivo();
    }

    //Comprueba si el usuario autenticado es un administrador.

    public boolean esAdministrador() {

        return haySesionActiva()
                && "ADMINISTRADOR".equals(
                        usuarioAutenticado.getRol());
    }

    //Comprueba si el usuario autenticado es un cliente.

    public boolean esCliente() {

        return haySesionActiva()
                && "CLIENTE".equals(
                        usuarioAutenticado.getRol());
    }
}