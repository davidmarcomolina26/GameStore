/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.modelo;

/**
 *
 * @author david
 */

/**
 * Representa a un cliente registrado en GameStore.
 */
public class Cliente extends Usuario {

    private String nombre;
    private String apellidos;
    private String telefono;

    //Constructor para registrar un cliente nuevo.
     
    public Cliente(
            String correo,
            String contrasenaHash,
            String nombre,
            String apellidos,
            String telefono) {

        super(correo, contrasenaHash);

        setNombre(nombre);
        setApellidos(apellidos);
        setTelefono(telefono);
    }

    
    //Constructor para recuperar un cliente existente.
    
    public Cliente(
            Integer idUsuario,
            String correo,
            String contrasenaHash,
            boolean activo,
            String nombre,
            String apellidos,
            String telefono) {

        super(idUsuario, correo, contrasenaHash, activo);

        setNombre(nombre);
        setApellidos(apellidos);
        setTelefono(telefono);
    }

    // GETTERS

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    // SETTERS

    public void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        this.nombre = nombre.trim();
    }

    public void setApellidos(String apellidos) {

        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException(
                    "Los apellidos son obligatorios."
            );
        }

        this.apellidos = apellidos.trim();
    }

    public void setTelefono(String telefono) {

        this.telefono = telefono == null || telefono.isBlank()
                ? null
                : telefono.trim();
    }

    @Override
    public String getRol() {
        return "CLIENTE";
    }

    @Override
    public String toString() {
        return getNombre() + " " + getApellidos()
                + " - " + getCorreo();
    }
}