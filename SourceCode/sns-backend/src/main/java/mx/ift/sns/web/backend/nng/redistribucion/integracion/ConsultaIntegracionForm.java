package mx.ift.sns.web.backend.nng.redistribucion.integracion;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;

/**
 * Objeto que representa los elementos de la vista de las solicitudes de
 * integración NNG
 * 
 * @author MAVO
 * @since 30 de diciembre de 2023
 */
public class ConsultaIntegracionForm implements Serializable {

	/**
	 * Identificador que hace único al objeto de clase
	 */
	private static final long serialVersionUID = 6815721835930382940L;

	/** Variable que permite conocer si viene del módulo IDO o IDA **/
	private String tipoCodigo;

	/** Consecutivo seleccionado. */
	private String consecutivo;

	/**
	 * Folio de la ventanilla electronica, viene siendo el id_tramite_control en la
	 * BD
	 */
	private String folioVE;

	/** Proveedor seleccionado. */
	private Proveedor proveedor;

	/** Tipo de oficio **/
	private TipoDestinatario tipoOficioSeleccionado;

	/** Numero de Oficio. */
	private String numeroOficio;

	/** Fecha oficio. */
	private Date fechaOficio;

	/** Estado de la solicitud. */
	private EstadoSolicitud estadoSeleccionado;

	/** Fecha solicitud desde. */
	private Date fechaDesdeSolicitud;

	/** Fecha solicitud hasta. */
	private Date fechaHastaSolicitud;

	/** Fecha de redistribución **/
	private Date fechaDesdeRedistribucion;

	/** Fecha de redistribución **/
	private Date fechaHastaRedistribucion;

	/** Clave de servicio. */
	private ClaveServicio claveServicio;

	/** SNA de la serie. */
	private String sna;

	private String prefijoOficio;

	/**
	 * Se encarga de guardar el número de registros por página al cargar la misma.
	 */
	private int registroPorPagina;

	/** Lista de proveedores. */
	private List<Proveedor> listaProveedores;
	/**
	 * Lista estados de la solicitud.
	 */
	private List<EstadoSolicitud> listaEstados;

	/** Lista de Tipos de Destinatario Disponibles. */
	private List<TipoDestinatario> listaTiposOficio;

	private List<ClaveServicio> listaClaves;

	/** Filtros de busqueda. */
	private FiltroBusquedaSolicitudes filtros;

	/** Registro seleccionado de la tabla. */
	private SolicitudIntegracionCIR registroSeleccionado;

	/** Variable que indica si el módulo proveniente es integración IDO o IDA **/
	private boolean esIda;

	/** Constructor, por defecto vacío. */
	public ConsultaIntegracionForm() {

	}

	public void reset() {
		consecutivo = null;
		folioVE = null;
		proveedor = null;
		tipoOficioSeleccionado = null;
		if (this.prefijoOficio != null) {
			numeroOficio = new String(this.prefijoOficio);
		} else {
			numeroOficio = null;
		}
		fechaOficio = null;
		estadoSeleccionado = null;
		fechaDesdeSolicitud = null;
		fechaHastaSolicitud = null;
		fechaDesdeRedistribucion = null;
		fechaHastaRedistribucion = null;
		claveServicio = null;
		sna = null;
		registroPorPagina = 0;
		registroSeleccionado = null;
		filtros = null;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return folioVE
	 */
	public String getFolioVE() {
		return folioVE;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoOficioSeleccionado
	 */
	public TipoDestinatario getTipoOficioSeleccionado() {
		return tipoOficioSeleccionado;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaOficio
	 */
	public Date getFechaOficio() {
		return fechaOficio;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaDesdeSolicitud
	 */
	public Date getFechaDesdeSolicitud() {
		return fechaDesdeSolicitud;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaDesdeRedistribucion
	 */
	public Date getFechaDesdeRedistribucion() {
		return fechaDesdeRedistribucion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaHastaRedistribucion
	 */
	public Date getFechaHastaRedistribucion() {
		return fechaHastaRedistribucion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return claveServicio
	 */
	public ClaveServicio getClaveServicio() {
		return claveServicio;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return sna
	 */
	public String getSna() {
		return sna;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return registroPorPagina
	 */
	public int getRegistroPorPagina() {
		return registroPorPagina;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaEstados
	 */
	public List<EstadoSolicitud> getListaEstados() {
		return listaEstados;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaTiposOficio
	 */
	public List<TipoDestinatario> getListaTiposOficio() {
		return listaTiposOficio;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return filtros
	 */
	public FiltroBusquedaSolicitudes getFiltros() {
		return filtros;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return registroSeleccionado
	 */
	public SolicitudIntegracionCIR getRegistroSeleccionado() {
		return registroSeleccionado;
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
	 * Método que permite agregar el valor
	 * 
	 * @param folioVE the folioVE to set
	 */
	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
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
	 * Método que permite agregar el valor
	 * 
	 * @param tipoOficioSeleccionado the tipoOficioSeleccionado to set
	 */
	public void setTipoOficioSeleccionado(TipoDestinatario tipoOficioSeleccionado) {
		this.tipoOficioSeleccionado = tipoOficioSeleccionado;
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
	 * Método que permite agregar el valor
	 * 
	 * @param fechaOficio the fechaOficio to set
	 */
	public void setFechaOficio(Date fechaOficio) {
		this.fechaOficio = fechaOficio;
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
	 * Método que permite agregar el valor
	 * 
	 * @param fechaDesdeSolicitud the fechaDesdeSolicitud to set
	 */
	public void setFechaDesdeSolicitud(Date fechaDesdeSolicitud) {
		this.fechaDesdeSolicitud = fechaDesdeSolicitud;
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
	 * Método que permite agregar el valor
	 * 
	 * @param fechaDesdeRedistribucion the fechaDesdeRedistribucion to set
	 */
	public void setFechaDesdeRedistribucion(Date fechaDesdeRedistribucion) {
		this.fechaDesdeRedistribucion = fechaDesdeRedistribucion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaHastaRedistribucion the fechaHastaRedistribucion to set
	 */
	public void setFechaHastaRedistribucion(Date fechaHastaRedistribucion) {
		this.fechaHastaRedistribucion = fechaHastaRedistribucion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param claveServicio the claveServicio to set
	 */
	public void setClaveServicio(ClaveServicio claveServicio) {
		this.claveServicio = claveServicio;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param sna the sna to set
	 */
	public void setSna(String sna) {
		this.sna = sna;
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
	 * Método que permite agregar el valor
	 * 
	 * @param registroPorPagina the registroPorPagina to set
	 */
	public void setRegistroPorPagina(int registroPorPagina) {
		this.registroPorPagina = registroPorPagina;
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
	 * Método que permite agregar el valor
	 * 
	 * @param listaEstados the listaEstados to set
	 */
	public void setListaEstados(List<EstadoSolicitud> listaEstados) {
		this.listaEstados = listaEstados;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaTiposOficio the listaTiposOficio to set
	 */
	public void setListaTiposOficio(List<TipoDestinatario> listaTiposOficio) {
		this.listaTiposOficio = listaTiposOficio;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param filtros the filtros to set
	 */
	public void setFiltros(FiltroBusquedaSolicitudes filtros) {
		this.filtros = filtros;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param registroSeleccionado the registroSeleccionado to set
	 */
	public void setRegistroSeleccionado(SolicitudIntegracionCIR registroSeleccionado) {
		this.registroSeleccionado = registroSeleccionado;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaClaves
	 */
	public List<ClaveServicio> getListaClaves() {
		return listaClaves;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaClaves the listaClaves to set
	 */
	public void setListaClaves(List<ClaveServicio> listaClaves) {
		this.listaClaves = listaClaves;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoCodigo
	 */
	public String getTipoCodigo() {
		return tipoCodigo;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoCodigo the tipoCodigo to set
	 */
	public void setTipoCodigo(String tipoCodigo) {
		this.tipoCodigo = tipoCodigo;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return esIda
	 */
	public boolean isEsIda() {
		return esIda;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param esIda the esIda to set
	 */
	public void setEsIda(boolean esIda) {
		this.esIda = esIda;
	}

}
