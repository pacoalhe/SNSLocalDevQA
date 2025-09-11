package mx.ift.sns.web.backend.cauto;

import java.io.Serializable;
import java.util.List;

import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracion;
import mx.ift.sns.modelo.cauto.CPSIAutoAsignacion;
import mx.ift.sns.modelo.cauto.CPSNNumeracionSolicitada;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacionSolicitada;
import mx.ift.sns.modelo.cauto.NgCesionSolicitada;
import mx.ift.sns.modelo.cauto.NgLiberacionSolicitada;
import mx.ift.sns.modelo.cauto.NgRedistribucionSolicitada;
import mx.ift.sns.modelo.cauto.NngCesionSolicitada;
import mx.ift.sns.modelo.cauto.NngLiberacionCancelacionSolicitada;
import mx.ift.sns.modelo.cauto.NngLiberacionDevolucionSolicitada;
import mx.ift.sns.modelo.cauto.NumSolicitadaAutoEntity;
import mx.ift.sns.modelo.cauto.NumSolicitadaNngAutoEntity;
import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cpsi.CesionSolicitadaCpsi;
import mx.ift.sns.modelo.cpsi.LiberacionSolicitadaCpsi;
import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.negocio.formatos.ErroresFormato;

public class DatosVerConsultaTramites implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    private List<ErroresFormato> listArchivosErrores;

    private List<NumSolicitadaAutoEntity> listNumSolicitada;

    /** lista para resultados h3113 */
    private List<NumSolicitadaNngAutoEntity> listNngSolicitada;

    /** lista para resultados h3114 */
    private List<NngLiberacionCancelacionSolicitada> listH3114;
    
    /** lista para resultados h3116 */
    private List<NngCesionSolicitada> listH3115;
    
    /** lista para resultados h3116 */
    private List<NngCesionSolicitada> listH3116;

    /** lista para resultados h3117 */
    private List<NngLiberacionDevolucionSolicitada> listH3117;

    private List<NgCesionSolicitada> listCesionDerechos;

    private List<NgLiberacionSolicitada> listLiberacion;

    /** lista para resultados h3109 */
    private List<NgRedistribucionSolicitada> listRedistribucion;

    /** lista para resultados h3119 */
    private List<CodAsignacionSolicitada> listAsigCodigosIdn;

    /** lista para resultados h3125 */
    private List<MNCAutoLiberacionSolicitada> listMncLiberar;

    /** lista para resultados h3122 */
    private List<DevolucionSolicitud> listaDevLiberaciones;
    
    /** lista para resultados h3126 */
    private List<CPSNNumeracionSolicitada> listH3126;

    /** lista para resultados h3129 */
    private List<CPSIAutoAsignacion> listH3129;
    
    private List<CIRSolicitudIntegracion> listIntegracionSolicitadaNng;
    
    /** lista para resultados h3131 */
    private List<LiberacionSolicitadaCpsi> listH3131;
    
    /**
     * Lista para resultados del formato H3128     */
    private List<LiberacionSolicitadaCpsn> listH3128;
    
    private List<ClaveServicio> listH3111;
    
    /** lista para resultados h3130 */
    private List<CesionSolicitadaCpsi> listH3130;

    private boolean activaTabla;

    public DatosVerConsultaTramites() {
        // TODO Auto-generated constructor stub
    }

	/**
	 * @return the listArchivosErrores
	 */
	public List<ErroresFormato> getListArchivosErrores() {
		return listArchivosErrores;
	}

	/**
	 * @param listArchivosErrores the listArchivosErrores to set
	 */
	public void setListArchivosErrores(List<ErroresFormato> listArchivosErrores) {
		this.listArchivosErrores = listArchivosErrores;
	}

	/**
	 * @return the listNumSolicitada
	 */
	public List<NumSolicitadaAutoEntity> getListNumSolicitada() {
		return listNumSolicitada;
	}

	/**
	 * @param listNumSolicitada the listNumSolicitada to set
	 */
	public void setListNumSolicitada(List<NumSolicitadaAutoEntity> listNumSolicitada) {
		this.listNumSolicitada = listNumSolicitada;
	}

	/**
	 * @return the listNngSolicitada
	 */
	public List<NumSolicitadaNngAutoEntity> getListNngSolicitada() {
		return listNngSolicitada;
	}

	/**
	 * @param listNngSolicitada the listNngSolicitada to set
	 */
	public void setListNngSolicitada(List<NumSolicitadaNngAutoEntity> listNngSolicitada) {
		this.listNngSolicitada = listNngSolicitada;
	}

	/**
	 * @return the listH3114
	 */
	public List<NngLiberacionCancelacionSolicitada> getListH3114() {
		return listH3114;
	}

	/**
	 * @param listH3114 the listH3114 to set
	 */
	public void setListH3114(List<NngLiberacionCancelacionSolicitada> listH3114) {
		this.listH3114 = listH3114;
	}

	/**
	 * @return the listCesionDerechos
	 */
	public List<NgCesionSolicitada> getListCesionDerechos() {
		return listCesionDerechos;
	}

	/**
	 * @param listCesionDerechos the listCesionDerechos to set
	 */
	public void setListCesionDerechos(List<NgCesionSolicitada> listCesionDerechos) {
		this.listCesionDerechos = listCesionDerechos;
	}

	/**
	 * @return the listLiberacion
	 */
	public List<NgLiberacionSolicitada> getListLiberacion() {
		return listLiberacion;
	}

	/**
	 * @param listLiberacion the listLiberacion to set
	 */
	public void setListLiberacion(List<NgLiberacionSolicitada> listLiberacion) {
		this.listLiberacion = listLiberacion;
	}

	/**
	 * @return the listRedistribucion
	 */
	public List<NgRedistribucionSolicitada> getListRedistribucion() {
		return listRedistribucion;
	}

	/**
	 * @param listRedistribucion the listRedistribucion to set
	 */
	public void setListRedistribucion(List<NgRedistribucionSolicitada> listRedistribucion) {
		this.listRedistribucion = listRedistribucion;
	}

	/**
	 * @return the listAsigCodigosIdn
	 */
	public List<CodAsignacionSolicitada> getListAsigCodigosIdn() {
		return listAsigCodigosIdn;
	}

	/**
	 * @param listAsigCodigosIdn the listAsigCodigosIdn to set
	 */
	public void setListAsigCodigosIdn(List<CodAsignacionSolicitada> listAsigCodigosIdn) {
		this.listAsigCodigosIdn = listAsigCodigosIdn;
	}

	/**
	 * @return the listMncLiberar
	 */
	public List<MNCAutoLiberacionSolicitada> getListMncLiberar() {
		return listMncLiberar;
	}

	/**
	 * @param listMncLiberar the listMncLiberar to set
	 */
	public void setListMncLiberar(List<MNCAutoLiberacionSolicitada> listMncLiberar) {
		this.listMncLiberar = listMncLiberar;
	}

	/**
	 * @return the listaDevLiberaciones
	 */
	public List<DevolucionSolicitud> getListaDevLiberaciones() {
		return listaDevLiberaciones;
	}

	/**
	 * @param listaDevLiberaciones the listaDevLiberaciones to set
	 */
	public void setListaDevLiberaciones(List<DevolucionSolicitud> listaDevLiberaciones) {
		this.listaDevLiberaciones = listaDevLiberaciones;
	}

	/**
	 * @return the activaTabla
	 */
	public boolean isActivaTabla() {
		return activaTabla;
	}

	/**
	 * @param activaTabla the activaTabla to set
	 */
	public void setActivaTabla(boolean activaTabla) {
		this.activaTabla = activaTabla;
	}

	/**
	 * @return the listH3116
	 */
	public List<NngCesionSolicitada> getListH3116() {
		return listH3116;
	}

	/**
	 * @param listH3116 the listH3116 to set
	 */
	public void setListH3116(List<NngCesionSolicitada> listH3116) {
		this.listH3116 = listH3116;
	}

	/**
	 * @return the listH3117
	 */
	public List<NngLiberacionDevolucionSolicitada> getListH3117() {
		return listH3117;
	}

	/**
	 * @param listH3117 the listH3117 to set
	 */
	public void setListH3117(List<NngLiberacionDevolucionSolicitada> listH3117) {
		this.listH3117 = listH3117;
	}

	/**
	 * @return the listH3115
	 */
	public List<NngCesionSolicitada> getListH3115() {
		return listH3115;
	}

	/**
	 * @param listH3115 the listH3115 to set
	 */
	public void setListH3115(List<NngCesionSolicitada> listH3115) {
		this.listH3115 = listH3115;
	}
	

	public List<CIRSolicitudIntegracion> getListIntegracionSolicitadaNng() {
		return listIntegracionSolicitadaNng;
	}

	public void setListIntegracionSolicitadaNng(List<CIRSolicitudIntegracion> listIntegracionSolicitadaNng) {
		this.listIntegracionSolicitadaNng = listIntegracionSolicitadaNng;
	}

	/**
	 * @return the listH3126
	 */
	public List<CPSNNumeracionSolicitada> getListH3126() {
		return listH3126;
	}

	/**
	 * @param listH3126 the listH3126 to set
	 */
	public void setListH3126(List<CPSNNumeracionSolicitada> listH3126) {
		this.listH3126 = listH3126;
	}

	/**
	 * @return the listH3129
	 */
	public List<CPSIAutoAsignacion> getListH3129() {
		return listH3129;
	}

	/**
	 * @param listH3129 the listH3129 to set
	 */
	public void setListH3129(List<CPSIAutoAsignacion> listH3129) {
		this.listH3129 = listH3129;
	}

	public List<LiberacionSolicitadaCpsi> getListH3131() {
		return listH3131;
	}

	public void setListH3131(List<LiberacionSolicitadaCpsi> listH3131) {
		this.listH3131 = listH3131;
	}

	public List<LiberacionSolicitadaCpsn> getListH3128() {
		return listH3128;
	}

	public void setListH3128(List<LiberacionSolicitadaCpsn> listH3128) {
		this.listH3128 = listH3128;
	}

	public List<ClaveServicio> getListH3111() {
		return listH3111;
	}

	public void setListH3111(List<ClaveServicio> listH3111) {
		this.listH3111 = listH3111;
	}

	public List<CesionSolicitadaCpsi> getListH3130() {
		return listH3130;
	}

	public void setListH3130(List<CesionSolicitadaCpsi> listH3130) {
		this.listH3130 = listH3130;
	}
	
}
