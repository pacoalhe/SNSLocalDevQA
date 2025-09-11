package mx.ift.sns.modelo.pst;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import mx.ift.sns.modelo.ot.Estado;

@Entity
@Table(name = "CAT_DOMICILIO_PST")
@SequenceGenerator(name = "SEQ_ID_DOMICILIO_PST", sequenceName = "SEQ_ID_DOMICILIO_PST", allocationSize = 1)
@NamedQuery(name = "DomicilioProveedor.findAll", query = "SELECT dp FROM DomicilioProveedor dp")
public class DomicilioProveedor implements Serializable {

	private static final long serialVersionUID = -8164641773576529941L;
	
	/** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ID_DOMICILIO_PST")
    @Column(name = "ID_DOMICILIO", unique = true, nullable = false)
    private BigDecimal id;
    
    /** Relación: Un proveedor tiene un solo domicilio */
    @OneToOne
    @JoinColumn(name = "ID_PST", nullable = false)
    private Proveedor proveedor;

    /** Calle. */
    @Column(name = "CALLE", length = 100)
    private String calle;

    /** Ciudad. */
    @Column(name = "CIUDAD", length = 50)
    private String ciudad;

    /** Colonia. */
    @Column(name = "COLONIA", length = 100)
    private String colonia;

    /** Código Postal. */
    @Column(name = "CP", length = 10)
    private String cp;

    /** Número exterior. */
    @Column(name = "NUM_EXT", length = 50)
    private String numExt;

    /** Número interior. */
    @Column(name = "NUM_INT", length = 50)
    private String numInt;
    
    /** Relación: Muchos proveedores pueden pertenecer al mismo estado (OT). */
    @ManyToOne
    @JoinColumn(name = "ID_ESTADO_OT", nullable = false)
    private Estado estado;
        
    /** Bandera de indicador del domicilio prinicipal del PST. */
	@Column(name = "DOMICILIO_PRINCIPAL")
	private Boolean domicilioPrincipal;
    
    /** Constructor, por defecto vacío. */
    public DomicilioProveedor() {
		
	}
    
    // GETTERS & SETTERS
    
	public BigDecimal getId() {
		return id;
	}

	public void setId(BigDecimal id) {
		this.id = id;
	}

	public Proveedor getProveedor() {
		return proveedor;
	}

	public void setProveedor(Proveedor proveedor) {
		this.proveedor = proveedor;
	}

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

	public String getColonia() {
		return colonia;
	}

	public void setColonia(String colonia) {
		this.colonia = colonia;
	}

	public String getCp() {
		return cp;
	}

	public void setCp(String cp) {
		this.cp = cp;
	}

	public String getNumExt() {
		return numExt;
	}

	public void setNumExt(String numExt) {
		this.numExt = numExt;
	}

	public String getNumInt() {
		return numInt;
	}

	public void setNumInt(String numInt) {
		this.numInt = numInt;
	}

	public Estado getEstado() {
		return estado;
	}

	public void setEstado(Estado estado) {
		this.estado = estado;
	}

	public Boolean getDomicilioPrincipal() {
		return domicilioPrincipal;
	}

	public void setDomicilioPrincipal(Boolean domicilioPrincipal) {
		this.domicilioPrincipal = domicilioPrincipal;
	}
	
}
