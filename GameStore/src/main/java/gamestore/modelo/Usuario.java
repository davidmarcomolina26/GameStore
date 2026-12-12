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
 * Clase abstracta que representa a los usuarios de GameStore.
 * Contiene los atributos y comportamientos comunes a clientes
 * y administradores.
 */
public abstract class Usuario {

    private Integer idUsuario;
    private String correo;
    private String contrasenaHash;
    private boolean activo;

    
    //Constructor para crear un usuario nuevo.
     
    protected Usuario(String correo, String contrasenaHash) {
        this(null, correo, contrasenaHash, true);
    }

    //Constructor para recuperar un usuario existente.
    
    protected Usuario(
            Integer idUsuario,
            String correo,
            String contrasenaHash,
            boolean activo) {

        if (idUsuario != null && idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo."
            );
        }

        this.idUsuario = idUsuario;
        setCorreo(correo);
        setContrasenaHash(contrasenaHash);
        this.activo = activo;
    }

    // GETTERS

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public boolean isActivo() {
        return activo;
    }

    //Devuelve el rol correspondiente al tipo de usuario.
     
    public abstract String getRol();

    // SETTERS

    public void asignarIdUsuario(int idUsuario) {

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo."
            );
        }

        if (this.idUsuario != null) {
            throw new IllegalStateException(
                    "El usuario ya tiene un identificador."
            );
        }

        this.idUsuario = idUsuario;
    }

    public void setCorreo(String correo) {

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo electrónico es obligatorio."
            );
        }

        String correoLimpio = correo.trim();

        int arroba = correoLimpio.indexOf('@');
        int punto = correoLimpio.lastIndexOf('.');

        if (arroba <= 0
                || punto < arroba + 2
                || punto == correoLimpio.length() - 1
                || correoLimpio.contains(" ")) {

            throw new IllegalArgumentException(
                    "El formato del correo electrónico no es válido."
            );
        }

        this.correo = correoLimpio;
    }

    public void setContrasenaHash(String contrasenaHash) {

        if (contrasenaHash == null || contrasenaHash.isBlank()) {
            throw new IllegalArgumentException(
                    "El hash de la contraseña es obligatorio."
            );
        }

        this.contrasenaHash = contrasenaHash;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Usuario{"
                + "idUsuario=" + idUsuario
                + ", correo='" + correo + '\''
                + ", rol='" + getRol() + '\''
                + ", activo=" + activo
                + '}';
    }
}