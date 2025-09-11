package mx.ift.sns.negocio.rpc.modelo;

import java.io.Serializable;

/**
 * Concesion RPC
 */
public class Concesion implements Serializable{
	

	/**
	 * 
	 */
	private static final long serialVersionUID = -4487145792866915365L;

	private Long idConcesion;
	
    private String cadenaFet;
	
    private String razonSocial;

    private String nombreCorto;

    private String tipo;

    private Integer idUso;

    private String uso;

    private String tipoConcesion;

    private String estatus;

    private Domicilio domicilio;

    private Contacto contacto;

	public Long getIdConcesion() {
		return idConcesion;
	}

	public void setIdConcesion(Long idConcesion) {
		this.idConcesion = idConcesion;
	}

	public String getCadenaFet() {
		return cadenaFet;
	}

	public void setCadenaFet(String cadenaFet) {
		this.cadenaFet = cadenaFet;
	}

	public String getRazonSocial() {
		return razonSocial;
	}

	public void setRazonSocial(String razonSocial) {
		this.razonSocial = razonSocial;
	}

	public String getNombreCorto() {
		return nombreCorto;
	}

	public void setNombreCorto(String nombreCorto) {
		this.nombreCorto = nombreCorto;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public Integer getIdUso() {
		return idUso;
	}

	public void setIdUso(Integer idUso) {
		this.idUso = idUso;
	}

	public String getUso() {
		return uso;
	}

	public void setUso(String uso) {
		this.uso = uso;
	}

	public String getTipoConcesion() {
		return tipoConcesion;
	}

	public void setTipoConcesion(String tipoConcesion) {
		this.tipoConcesion = tipoConcesion;
	}

	public String getEstatus() {
		return estatus;
	}

	public void setEstatus(String estatus) {
		this.estatus = estatus;
	}

	public Domicilio getDomicilio() {
		return domicilio;
	}

	public void setDomicilio(Domicilio domicilio) {
		this.domicilio = domicilio;
	}

	public Contacto getContacto() {
		return contacto;
	}

	public void setContacto(Contacto contacto) {
		this.contacto = contacto;
	}
	
}
