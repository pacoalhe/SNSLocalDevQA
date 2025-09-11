package mx.ift.sns.modelo.bitacora;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.usu.Usuario;

/**
 * Representa Bitacora Log.
 */
@Entity
@Table(name = "BIT_LOG")
public class Bitacora implements Serializable {

    /** Serial ID. */
    private static final long serialVersionUID = 1L;

    /** Fecha. */
    @Id
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FECHA")
    private Date fecha;

    /** Usuario. */

    @ManyToOne
    @JoinColumn(name = "ID_USUARIO", nullable = true)
    private Usuario usuario;

    /** Descripcion. */
    @Column(name = "DESCRIPCION")
    private String descripcion;
    
    /** Descripcion. */
    @Column(name = "DATOS_COMPLEMENTARIOS")
    private String datosComplementarios;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FECHA_FIN")
    private Date fechaFin;  
    
    @ManyToOne
    @JoinColumn(name = "ID_MODULO", nullable = true)
    private CatalogoModulo modulo;
    
    @ManyToOne
    @JoinColumn(name = "ID_SUBMODULO", nullable = true)
    private CatalogoSubmodulo submodulo;
    
    @ManyToOne
    @JoinColumn(name = "ID_PST", nullable = true)
    private Proveedor proveedor;
    

    /**
     * Descripcion.
     * @return the descripcion
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Descripcion.
     * @param descripcion the descripcion to set
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Fecha.
     * @return the fecha
     */
    public Date getFecha() {
        return fecha;
    }

    /**
     * Fecha.
     * @param fecha the fecha to set
     */
    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    /**
     * Usuario.
     * @return the usuario
     */
    public Usuario getUsuario() {
        return usuario;
    }

    /**
     * Usuario.
     * @param usuario the idUsuario to set
     */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

	public Date getFechaFin() {
		return fechaFin;
	}

	public void setFechaFin(Date fechaFin) {
		this.fechaFin = fechaFin;
	}

	public CatalogoModulo getModulo() {
		return modulo;
	}

	public void setModulo(CatalogoModulo modulo) {
		this.modulo = modulo;
	}

	public CatalogoSubmodulo getSubmodulo() {
		return submodulo;
	}

	public void setSubmodulo(CatalogoSubmodulo submodulo) {
		this.submodulo = submodulo;
	}

	public Proveedor getProveedor() {
		return proveedor;
	}

	public void setProveedor(Proveedor proveedor) {
		this.proveedor = proveedor;
	}

	public String getDatosComplementarios() {
		return datosComplementarios;
	}

	public void setDatosComplementarios(String datosComplementarios) {
		this.datosComplementarios = datosComplementarios;
	}
	
	
    
}
