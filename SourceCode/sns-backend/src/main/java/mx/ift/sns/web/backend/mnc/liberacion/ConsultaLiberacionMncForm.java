
package mx.ift.sns.web.backend.mnc.liberacion;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;

/**
 * Objeto que representa la vista de la consulta de liberaciones MNC
 * 
 * @author MAVO
 * @since 26 de septiembre de 2023
 */
public class ConsultaLiberacionMncForm implements Serializable {

	/**
	 * Identificador que hace único al objeto
	 */
	private static final long serialVersionUID = 1495621760472764083L;

	/** Consecutivo seleccionado. */
	private String consecutivo;

	/** Proveedor seleccionado. */
	private Proveedor proveedor;

	/** Numero de Oficio. */
	private String numeroOficio;

	/** Lista de proveedores. */
	private List<Proveedor> listaProveedores;

	/**
	 * Lista estados de la solicitud.
	 */
	private List<EstadoSolicitud> listaEstados;

	/** Listado de tipos de oficios. **/
    private List<TipoDestinatario> listaTipoOficios;

	/** Fecha asignación desde. */
	private Date fechaDesdeLiberacion;

	/** Fecha asignación hasta. */
	private Date fechaHastaLiberacion;

	/** Fecha solicitud desde. */
	private Date fechaDesdeSolicitud;

	/** Fecha solicitud hasta. */
	private Date fechaHastaSolicitud;

	/** MCN de la INSI. */
	private String mnc;

	/** Estado de la solicitud. */
	private EstadoSolicitud estadoSeleccionado;

	/**
	 * Folio de la ventanilla electronica, viene siendo el id_tramite_control en la
	 * BD
	 */
	private String folioVE;

	/** Tipo de oficio seleccionado (es un objeto tipo destinatario) */
    private TipoDestinatario tipoOficioSeleccionado;

	/** Registro seleccionado. */
	private String registroSeleccionado;

	/** Prefijo para la búsqueda de oficios. */
	private String prefijoOficio;

	/** Fecha oficio. */
	private Date fechaOficio;

	/**
	 * Se encarga de guardar el número de registros por página al cargar la misma.
	 */
	private int registroPorPagina;

	public ConsultaLiberacionMncForm() {
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return consecutivo
	 */
	public String getConsecutivo() {
		return consecutivo;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param consecutivo the consecutivo to set
	 */
	public void setConsecutivo(String consecutivo) {
		this.consecutivo = consecutivo;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return proveedor
	 */
	public Proveedor getProveedor() {
		return proveedor;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param proveedor the proveedor to set
	 */
	public void setProveedor(Proveedor proveedor) {
		this.proveedor = proveedor;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numeroOficio
	 */
	public String getNumeroOficio() {
		return numeroOficio;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numeroOficio the numeroOficio to set
	 */
	public void setNumeroOficio(String numeroOficio) {
		this.numeroOficio = numeroOficio;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaProveedores
	 */
	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaProveedores the listaProveedores to set
	 */
	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaEstados
	 */
	public List<EstadoSolicitud> getListaEstados() {
		return listaEstados;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaEstados the listaEstados to set
	 */
	public void setListaEstados(List<EstadoSolicitud> listaEstados) {
		this.listaEstados = listaEstados;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaDesdeLiberacion
	 */
	public Date getFechaDesdeLiberacion() {
		return fechaDesdeLiberacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaDesdeLiberacion the fechaDesdeLiberacion to set
	 */
	public void setFechaDesdeLiberacion(Date fechaDesdeLiberacion) {
		this.fechaDesdeLiberacion = fechaDesdeLiberacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaHastaLiberacion
	 */
	public Date getFechaHastaLiberacion() {
		return fechaHastaLiberacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaHastaLiberacion the fechaHastaLiberacion to set
	 */
	public void setFechaHastaLiberacion(Date fechaHastaLiberacion) {
		this.fechaHastaLiberacion = fechaHastaLiberacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaDesdeSolicitud
	 */
	public Date getFechaDesdeSolicitud() {
		return fechaDesdeSolicitud;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaDesdeSolicitud the fechaDesdeSolicitud to set
	 */
	public void setFechaDesdeSolicitud(Date fechaDesdeSolicitud) {
		this.fechaDesdeSolicitud = fechaDesdeSolicitud;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaHastaSolicitud
	 */
	public Date getFechaHastaSolicitud() {
		return fechaHastaSolicitud;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaHastaSolicitud the fechaHastaSolicitud to set
	 */
	public void setFechaHastaSolicitud(Date fechaHastaSolicitud) {
		this.fechaHastaSolicitud = fechaHastaSolicitud;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return estadoSeleccionado
	 */
	public EstadoSolicitud getEstadoSeleccionado() {
		return estadoSeleccionado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param estadoSeleccionado the estadoSeleccionado to set
	 */
	public void setEstadoSeleccionado(EstadoSolicitud estadoSeleccionado) {
		this.estadoSeleccionado = estadoSeleccionado;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return folioVE
	 */
	public String getFolioVE() {
		return folioVE;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param folioVE the folioVE to set
	 */
	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return registroSeleccionado
	 */
	public String getRegistroSeleccionado() {
		return registroSeleccionado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param registroSeleccionado the registroSeleccionado to set
	 */
	public void setRegistroSeleccionado(String registroSeleccionado) {
		this.registroSeleccionado = registroSeleccionado;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return mnc
	 */
	public String getMnc() {
		return mnc;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param mnc the mnc to set
	 */
	public void setMnc(String mnc) {
		this.mnc = mnc;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaOficio
	 */
	public Date getFechaOficio() {
		return fechaOficio;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaOficio the fechaOficio to set
	 */
	public void setFechaOficio(Date fechaOficio) {
		this.fechaOficio = fechaOficio;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return registroPorPagina
	 */
	public int getRegistroPorPagina() {
		return registroPorPagina;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param registroPorPagina the registroPorPagina to set
	 */
	public void setRegistroPorPagina(int registroPorPagina) {
		this.registroPorPagina = registroPorPagina;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return prefijoOficio
	 */
	public String getPrefijoOficio() {
		return prefijoOficio;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param prefijoOficio the prefijoOficio to set
	 */
	public void setPrefijoOficio(String prefijoOficio) {
		this.prefijoOficio = prefijoOficio;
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

	/** Método que resetea los valores del form */
	public void resetForm() {
		consecutivo = "";
		proveedor = null;
		numeroOficio = new String(this.prefijoOficio);
		fechaDesdeLiberacion = null;
		fechaHastaLiberacion = null;
		fechaDesdeSolicitud = null;
		fechaHastaSolicitud = null;
		mnc = "";
		estadoSeleccionado = null;
		folioVE = null;
		tipoOficioSeleccionado = null;
		registroSeleccionado = null;
		fechaOficio = null;
	}
	
}
