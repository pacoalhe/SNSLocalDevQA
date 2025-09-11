package mx.ift.sns.web.backend.filtros;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

public class DatosConsultarFiltrosGenerales implements Serializable {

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

    /** Lista de tipos de oficio disponibles para el tipo de destinatario seleccionado. */
    private List<TipoDestinatario> listaOficiosDisponibles;

    /** Tipo Oficio de solicitud seleccionado para la búsqueda. */
    private TipoDestinatario tipoOficioSeleccionado;

    /** Rango inicio fecha de Cambio Codigos. */
    private Date fechaSolDesde;

    /** Rango final fecha de Cambio Codigos. */
    private Date fechaSolHasta;

    /** Rango inicio fecha de Redistribucion Solicitud. */
    private Date fechaRedistDesde;

    /** Rango final fecha de Redistribucion Solicitud. */
    private Date fechaRedistHasta;

    /** Identificador de código de región. */
    private String cdgNir;

    /** Identificador de numeración de serie. */
    private String sna;

    /** Identificador de numeración de zona. */
    private String zona;

    /** Identificador para combo de cambioId PST */
    private Integer cambioPst;

    public DatosConsultarFiltrosGenerales() {
        // TODO Auto-generated constructor stub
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

    public List<TipoDestinatario> getListaOficiosDisponibles() {
        return listaOficiosDisponibles;
    }

    public void setListaOficiosDisponibles(List<TipoDestinatario> listaOficiosDisponibles) {
        this.listaOficiosDisponibles = listaOficiosDisponibles;
    }

    public TipoDestinatario getTipoOficioSeleccionado() {
        return tipoOficioSeleccionado;
    }

    public void setTipoOficioSeleccionado(TipoDestinatario tipoOficioSeleccionado) {
        this.tipoOficioSeleccionado = tipoOficioSeleccionado;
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

    public Date getFechaRedistDesde() {
        return fechaRedistDesde;
    }

    public void setFechaRedistDesde(Date fechaRedistDesde) {
        this.fechaRedistDesde = fechaRedistDesde;
    }

    public Date getFechaRedistHasta() {
        return fechaRedistHasta;
    }

    public void setFechaRedistHasta(Date fechaRedistHasta) {
        this.fechaRedistHasta = fechaRedistHasta;
    }

    public String getCdgNir() {
        return cdgNir;
    }

    public void setCdgNir(String cdgNir) {
        this.cdgNir = cdgNir;
    }

    public String getSna() {
        return sna;
    }

    public void setSna(String sna) {
        this.sna = sna;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public Integer getCambioPst() {
        return cambioPst;
    }

    public void setCambioPst(Integer cambioPst) {
        this.cambioPst = cambioPst;
    }

}
