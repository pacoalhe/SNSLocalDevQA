package mx.ift.sns.negocio.rpc.modelo;

import java.io.Serializable;

/**
 * Domicilio RPC
 */
public class Domicilio implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 7092529695253764360L;

	private String calle;
	
	private String ciudad;
	
	private String codigoPostal;
	
	private String colonia;
	
	private String estado;
	
	private String numExterior;
	
	private String numInterior;

	public String getCalle() {
		return calle;
	}

	public void setCalle(String calle) {
		this.calle = calle;
	}

	public String getCiudad() {
		return ciudad;
	}

	public void setCiudad(String ciudad) {
		this.ciudad = ciudad;
	}

	public String getCodigoPostal() {
		return codigoPostal;
	}

	public void setCodigoPostal(String codigoPostal) {
		this.codigoPostal = codigoPostal;
	}

	public String getColonia() {
		return colonia;
	}

	public void setColonia(String colonia) {
		this.colonia = colonia;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getNumExterior() {
		return numExterior;
	}

	public void setNumExterior(String numExterior) {
		this.numExterior = numExterior;
	}

	public String getNumInterior() {
		return numInterior;
	}

	public void setNumInterior(String numInterior) {
		this.numInterior = numInterior;
	}
	
}
