package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;

@Entity
@Table(name = "CAT_CLAVE_SERVICIO")
@NamedQuery(name = "CatClaveServicio.findAll", query = "SELECT n FROM CatClaveServicio n")
public class CatClaveServicio implements Serializable {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "ID_CLAVE_SERVICIO", nullable = false)
    private int idClaveServicio;

    @Column(name = "DESCRIPCION")
    private String descripcion;

    @Column(name = "DESCRIPCION_LARGA")
    private String descripcionLarga;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_ESTATUS")
    private Estatus idEstatus;

    @Column(name = "ID_USUARIO_CREA")
    private int idUsuarioCrea;

    /** Fecha de Solicitud. */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_CREACION")
    private Date fechaCreacion;

    @Column(name = "ID_USUARIO_MOD")
    private int idUsuarioMod;

    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_MODIFICACION")
    private Date fechaModificacion;

    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_BAJA")
    private Date fechaBaja;
    
    @OneToOne
    @JoinColumn(name = "ID_SOL_SOLICITUD")
    private SolicitudClaveServicioNng claveServicio;

    @Column(name = "VERSION")
    private int version;

    @Column(name = "VISIBLE_WEB", length=1)
    private Boolean visibleWeb;
    

    public CatClaveServicio() {
        super();
    }

    public CatClaveServicio(int idClaveServicio, String descripcion, String descripcionLarga, Estatus idEstatus,
            int idUsuarioCrea, Date fechaCreacion, int idUsuarioMod, Date fechaModificacion, int version,
            boolean visibleWeb) {
        super();
        this.idClaveServicio = idClaveServicio;
        this.descripcion = descripcion;
        this.descripcionLarga = descripcionLarga;
        this.idEstatus = idEstatus;
        this.idUsuarioCrea = idUsuarioCrea;
        this.fechaCreacion = fechaCreacion;
        this.idUsuarioMod = idUsuarioMod;
        this.fechaModificacion = fechaModificacion;
        this.version = version;
        this.visibleWeb = visibleWeb;

    }

    public int getIdClaveServicio() {
        return idClaveServicio;
    }

    public void setIdClaveServicio(int idClaveServicio) {
        this.idClaveServicio = idClaveServicio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcionLarga() {
        return descripcionLarga;
    }

    public void setDescripcionLarga(String descripcionLarga) {
        this.descripcionLarga = descripcionLarga;
    }

    public Estatus getIdEstatus() {
        return idEstatus;
    }

    public void setIdEstatus(Estatus idEstatus) {
        this.idEstatus = idEstatus;
    }

    public int getIdUsuarioCrea() {
        return idUsuarioCrea;
    }

    public void setIdUsuarioCrea(int idUsuarioCrea) {
        this.idUsuarioCrea = idUsuarioCrea;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public int getIdUsuarioMod() {
        return idUsuarioMod;
    }

    public void setIdUsuarioMod(int idUsuarioMod) {
        this.idUsuarioMod = idUsuarioMod;
    }

    public Date getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(Date fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public boolean getVisibleWeb() {
        return visibleWeb;
    }

    public void setVisibleWeb(boolean visibleWeb) {
        this.visibleWeb = visibleWeb;
    }

    public SolicitudClaveServicioNng getClaveServicio() {
        return claveServicio;
    }

    public void setClaveServicio(SolicitudClaveServicioNng claveServicio) {
        this.claveServicio = claveServicio;
    }

	/**
	 * @return the fechaBaja
	 */
	public Date getFechaBaja() {
		return fechaBaja;
	}

	/**
	 * @param fechaBaja the fechaBaja to set
	 */
	public void setFechaBaja(Date fechaBaja) {
		this.fechaBaja = fechaBaja;
	}

	/**
	 * @param visibleWeb the visibleWeb to set
	 */
	public void setVisibleWeb(Boolean visibleWeb) {
		this.visibleWeb = visibleWeb;
	}

}
