/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.servicio;

/**
 *
 * @author david
 */

import gamestore.modelo.Cliente;
import gamestore.modelo.Usuario;
import gamestore.persistencia.UsuarioDAO;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;

/**
 * Gestiona el registro de clientes y la autenticación de usuarios.
 */
public class ServicioAutenticacion {

    private final UsuarioDAO usuarioDAO;

    public ServicioAutenticacion() {
        this.usuarioDAO = new UsuarioDAO();
    }

    //Registra un nuevo cliente en GameStore.
     
    public Cliente registrarCliente(
            String correo,
            char[] contrasena,
            String nombre,
            String apellidos,
            String telefono) throws SQLException {

        if (contrasena == null) {
            throw new IllegalArgumentException(
                    "La contraseña no puede ser nula.");
        }

        try {
            if (correo == null || correo.isBlank()) {
                throw new IllegalArgumentException(
                        "El correo no puede estar vacío.");
            }

            if (nombre == null || nombre.isBlank()) {
                throw new IllegalArgumentException(
                        "El nombre no puede estar vacío.");
            }

            if (apellidos == null || apellidos.isBlank()) {
                throw new IllegalArgumentException(
                        "Los apellidos no pueden estar vacíos.");
            }

            if (usuarioDAO.buscarPorCorreo(correo).isPresent()) {
                throw new IllegalArgumentException(
                        "Ya existe un usuario registrado con ese correo.");
            }

            String hash = HashContrasenas.generarHash(contrasena);

            Cliente cliente = new Cliente(
                    correo.trim(),
                    hash,
                    nombre,
                    apellidos,
                    telefono
            );

            usuarioDAO.registrarCliente(cliente);

            return cliente;

        } finally {
            Arrays.fill(contrasena, '\0');
        }
    }

    //Comprueba las credenciales de un usuario.
    //Devuelve el usuario si las credenciales son correctas y su cuenta está activa.
     
    public Optional<Usuario> iniciarSesion(
            String correo,
            char[] contrasena) throws SQLException {

        if (contrasena == null) {
            throw new IllegalArgumentException(
                    "La contraseña no puede ser nula.");
        }

        try {
            if (correo == null || correo.isBlank()
                    || contrasena.length == 0) {
                return Optional.empty();
            }

            Optional<Usuario> usuarioEncontrado =
                    usuarioDAO.buscarPorCorreo(correo.trim());

            if (usuarioEncontrado.isEmpty()) {
                return Optional.empty();
            }

            Usuario usuario = usuarioEncontrado.get();

            if (!usuario.isActivo()) {
                return Optional.empty();
            }

            boolean contrasenaCorrecta =
                    HashContrasenas.verificar(
                            contrasena,
                            usuario.getContrasenaHash()
                    );

            return contrasenaCorrecta
                    ? Optional.of(usuario)
                    : Optional.empty();

        } finally {
            Arrays.fill(contrasena, '\0');
        }
    }
}
