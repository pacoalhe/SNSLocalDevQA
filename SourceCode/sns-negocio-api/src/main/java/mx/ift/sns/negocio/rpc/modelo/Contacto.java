package mx.ift.sns.negocio.rpc.modelo;

import java.io.Serializable;

/**
 * Contacto RPC
 */
public class Contacto implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -5875471591685500951L;

	private String correo;
	
    private String nombreCompleto;
    
    private String telefono;

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getNombreCompleto() {
		return nombreCompleto;
	}

	public void setNombreCompleto(String nombreCompleto) {
		this.nombreCompleto = nombreCompleto;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}
    
}
