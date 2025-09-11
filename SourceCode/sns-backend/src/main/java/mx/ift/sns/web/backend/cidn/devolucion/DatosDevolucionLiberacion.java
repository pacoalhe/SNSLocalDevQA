package mx.ift.sns.web.backend.cidn.devolucion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Clase de Filtros de negocio de Devolucion de Codigos Id.
 */
public class DatosDevolucionLiberacion implements Serializable {

    /** Serial version */
    private static final long serialVersionUID = 1L;

    /** Consecutivo, entero de 9 dígitos (String) en la tabla. */
    private String consecutivo;

    /** Folio de la ventanilla electronica. */
    private BigDecimal folioVE;

    /** Proveedor de servicios PST. */
    private Proveedor proveedor;

    /** Tipo de PSTs. */
    private List<Proveedor> proveedores;

    /** Tipo Proveedor. */
    private TipoProveedor tipoProveedor;

    /** Tipo Proveedor de servicios PST. */
    private List<TipoProveedor> tipoProveedores;

    /** Tipo de Red. */
    private TipoRed red;

    /** Tipo de Redes. */
    private List<TipoRed> redes;

    /** Tipo de Oficio. */
    private List<Oficio> oficios;

    /** Numero de Oficio. */
    private String oficioPstSolicitante;

    /** Fecha de Oficio. */
    private Date fechaOficio;

    /** Estado de la Solicitud. */
    private EstadoSolicitud estado;

    /** Estados de la Solicitud. */
    private List<EstadoSolicitud> estatus;

    /** Fecha de Solcitud Desde. */
    private Date fechaSolicitudDesde;

    /** Fecha de Solcitud Hasta. */
    private Date fechaSolicitudHasta;

    /** Fecha de Liberacion Desde. */
    private Date fechaLiberacionDesde;

    /** Fecha de Liberacion Hasta. */
    private Date fechaLiberacionHasta;

    /** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoOficioSeleccionado;

    /** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;



    public DatosDevolucionLiberacion() {
    }

    public String getConsecutivo() {
        return consecutivo;
    }

    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    public BigDecimal getFolioVE() {
        return folioVE;
    }

    public void setFolioVE(BigDecimal folioVE) {
        this.folioVE = folioVE;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public List<Proveedor> getProveedores() {
        return proveedores;
    }

    public void setProveedores(List<Proveedor> proveedores) {
        this.proveedores = proveedores;
    }

    public TipoProveedor getTipoProveedor() {
        return tipoProveedor;
    }

    public void setTipoProveedor(TipoProveedor tipoProveedor) {
        this.tipoProveedor = tipoProveedor;
    }

    public List<TipoProveedor> getTipoProveedores() {
        return tipoProveedores;
    }

    public void setTipoProveedores(List<TipoProveedor> tipoProveedores) {
        this.tipoProveedores = tipoProveedores;
    }

    public TipoRed getRed() {
        return red;
    }

    public void setRed(TipoRed red) {
        this.red = red;
    }

    public List<TipoRed> getRedes() {
        return redes;
    }

    public void setRedes(List<TipoRed> redes) {
        this.redes = redes;
    }

    public List<Oficio> getOficios() {
        return oficios;
    }

    public void setOficios(List<Oficio> oficios) {
        this.oficios = oficios;
    }

    public String getOficioPstSolicitante() {
        return oficioPstSolicitante;
    }

    public void setOficioPstSolicitante(String oficioPstSolicitante) {
        this.oficioPstSolicitante = oficioPstSolicitante;
    }

    public Date getFechaOficio() {
        return fechaOficio;
    }

    public void setFechaOficio(Date fechaOficio) {
        this.fechaOficio = fechaOficio;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    public List<EstadoSolicitud> getEstatus() {
        return estatus;
    }

    public void setEstatus(List<EstadoSolicitud> estatus) {
        this.estatus = estatus;
    }

    public Date getFechaSolicitudDesde() {
        return fechaSolicitudDesde;
    }

    public void setFechaSolicitudDesde(Date fechaSolicitudDesde) {
        this.fechaSolicitudDesde = fechaSolicitudDesde;
    }

    public Date getFechaSolicitudHasta() {
        return fechaSolicitudHasta;
    }

    public void setFechaSolicitudHasta(Date fechaSolicitudHasta) {
        this.fechaSolicitudHasta = fechaSolicitudHasta;
    }

    public Date getFechaLiberacionDesde() {
        return fechaLiberacionDesde;
    }

    public void setFechaLiberacionDesde(Date fechaLiberacionDesde) {
        this.fechaLiberacionDesde = fechaLiberacionDesde;
    }

    public Date getFechaLiberacionHasta() {
        return fechaLiberacionHasta;
    }

    public void setFechaLiberacionHasta(Date fechaLiberacionHasta) {
        this.fechaLiberacionHasta = fechaLiberacionHasta;
    }

	/**
	 * @return the tipoOficioSeleccionado
	 */
	public TipoDestinatario getTipoOficioSeleccionado() {
		return tipoOficioSeleccionado;
	}

	/**
	 * @param tipoOficioSeleccionado the tipoOficioSeleccionado to set
	 */
	public void setTipoOficioSeleccionado(TipoDestinatario tipoOficioSeleccionado) {
		this.tipoOficioSeleccionado = tipoOficioSeleccionado;
	}

	/**
	 * @return the listaTipoOficios
	 */
	public List<TipoDestinatario> getListaTipoOficios() {
		return listaTipoOficios;
	}

	/**
	 * @param listaTipoOficios the listaTipoOficios to set
	 */
	public void setListaTipoOficios(List<TipoDestinatario> listaTipoOficios) {
		this.listaTipoOficios = listaTipoOficios;
	}

}
