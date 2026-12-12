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
 * Representa a un administrador de GameStore.
 */
public class Administrador extends Usuario {

    
    //Constructor para registrar un administrador nuevo.
    
    public Administrador(String correo, String contrasenaHash) {
        super(correo, contrasenaHash);
    }

    
    //Constructor para recuperar un administrador existente.
     
    public Administrador(
            Integer idUsuario,
            String correo,
            String contrasenaHash,
            boolean activo) {

        super(idUsuario, correo, contrasenaHash, activo);
    }

    @Override
    public String getRol() {
        return "ADMINISTRADOR";
    }

    @Override
    public String toString() {
        return "Administrador - " + getCorreo();
    }
}
