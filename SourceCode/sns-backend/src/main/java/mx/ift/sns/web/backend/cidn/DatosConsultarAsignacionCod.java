package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

public class DatosConsultarAsignacionCod implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Dato para mostrar el consecutivo */
    private String consecutivo;

    /** Dato para mostrar el folio de ventanilla */
    private String folioVE;

    /** Proveedor seleccionado para la búsqueda. */
    private Proveedor proveedorSeleccionado;

    /** Catálogo de proveedores. */
    private List<Proveedor> listaProveedores;

    /** Número de oficio del PST Solicitante. */
    private String oficioPstSolicitante;

    /** Fecha de Oficio. */
    private Date fechaOficio;

    /** Estado de solicitud seleccionado para la búsqueda. */
    private EstadoSolicitud estadoSeleccionado;

    /** Catálogo de estados de solicitud. */
    private List<EstadoSolicitud> listaEstados;

    /** Rango inicio fecha de Asignacion Codigos. */
    private Date fechaSolDesde;

    /** Rango final fecha de Asignacion Codigos. */
    private Date fechaSolHasta;

    /** Listado de los Tipos de Red. */
    private List<TipoRed> listadoTiposRed;

    /** Tipo de Red del Filtro */
    private TipoRed tipoRedSeleccionado;

    /** Fecha de Asignacion desde o inicial. */
    private Date fechaAsignDesde;

    /** Fecha de Asignacion hasta o final. */
    private Date fechaAsignHasta;

    /** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoOficioSeleccionado;

    /** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;


    
    public DatosConsultarAsignacionCod() {
    }

    public void clear() {
    	consecutivo = null;
    	folioVE = null;
    	proveedorSeleccionado = null;
    	oficioPstSolicitante = null;
    	fechaOficio = null;
    	estadoSeleccionado = null;
    	fechaSolDesde = null;
    	fechaSolHasta = null;
    	tipoRedSeleccionado = null;
    	fechaAsignDesde = null;
    	fechaAsignHasta = null;
    	tipoOficioSeleccionado = null;
    }

    public String getConsecutivo() {
        return consecutivo;
    }

    public void setConsecutivo(String consecutivo) {
        this.consecutivo = consecutivo;
    }

    public String getFolioVE() {
        return folioVE;
    }

    public void setFolioVE(String folioVE) {
        this.folioVE = folioVE;
    }

    public Proveedor getProveedorSeleccionado() {
        return proveedorSeleccionado;
    }

    public void setProveedorSeleccionado(Proveedor proveedorSeleccionado) {
        this.proveedorSeleccionado = proveedorSeleccionado;
    }

    public List<Proveedor> getListaProveedores() {
        return listaProveedores;
    }

    public void setListaProveedores(List<Proveedor> listaProveedores) {
        this.listaProveedores = listaProveedores;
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

    public EstadoSolicitud getEstadoSeleccionado() {
        return estadoSeleccionado;
    }

    public void setEstadoSeleccionado(EstadoSolicitud estadoSeleccionado) {
        this.estadoSeleccionado = estadoSeleccionado;
    }

    public List<EstadoSolicitud> getListaEstados() {
        return listaEstados;
    }

    public void setListaEstados(List<EstadoSolicitud> listaEstados) {
        this.listaEstados = listaEstados;
    }

    public Date getFechaSolDesde() {
        return fechaSolDesde;
    }

    public void setFechaSolDesde(Date fechaSolDesde) {
        this.fechaSolDesde = fechaSolDesde;
    }

    public Date getFechaSolHasta() {
        return fechaSolHasta;
    }

    public void setFechaSolHasta(Date fechaSolHasta) {
        this.fechaSolHasta = fechaSolHasta;
    }

    public List<TipoRed> getListadoTiposRed() {
        return listadoTiposRed;
    }

    public void setListadoTiposRed(List<TipoRed> listadoTiposRed) {
        this.listadoTiposRed = listadoTiposRed;
    }

    public TipoRed getTipoRedSeleccionado() {
        return tipoRedSeleccionado;
    }

    public void setTipoRedSeleccionado(TipoRed tipoRedSeleccionado) {
        this.tipoRedSeleccionado = tipoRedSeleccionado;
    }

    public Date getFechaAsignDesde() {
        return fechaAsignDesde;
    }

    public void setFechaAsignDesde(Date fechaAsignDesde) {
        this.fechaAsignDesde = fechaAsignDesde;
    }

    public Date getFechaAsignHasta() {
        return fechaAsignHasta;
    }

    public void setFechaAsignHasta(Date fechaAsignHasta) {
        this.fechaAsignHasta = fechaAsignHasta;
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
