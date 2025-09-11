
package mx.ift.sns.modelo.mnc.liberacion;

import java.io.Serializable;

/**
 * Objeto que representa en el back la vista de cada solicitud de liberación
 * @author MAVO
 *
 */
public class DetalleConsultaLiberacionMNC implements Serializable {

	/**
	 * Identificador único del objeto
	 */
	private static final long serialVersionUID = 2132859641296671783L;
	
	/** Identificador de la solicitud. */
    private String consecutivo = "";
    
    /** Folio de la ventanilla electronica */
    private String folioVE = "";

    /** Estado de la solicitud. */
    private String semaforo = "";
    
    /** Indica si es posible eliminar una solicitud de liberacion. */
    private boolean cancelarDisponible;
    
    /** Fecha de asignacion de la solicitud. */
    private String fechaAsignacion = "";

    /** Nombre del proveedor de la solicitud. */
    private String proveedor = "";
    
    /** Fecha de solicitud. */
    private String fechaSolicitud = "";
    
    /** Fecha implementación**/
    private String fechaImplementacion ="";
    
    /** Número de Oficio. */
    private String numOficio = "";
    
    /** Estado de la solicitud. */
    private String estatus;
    
    /** Estado de la solicitud. */
    private String idEstatus;

    /** Fecha de implementacion de los códigos solicitados. */
    private String fechaLiberacion = "";

    /** Tipo de oficio o tipos que se ha generado para la solicitud */
    private String tipoOficio = "";

    /** Fecha del Oficio del Pst Solicitante. */
    private String fechaOficio = "";
 
    /** Fecha de prevencion de la solicitud. */
    private String fechaPrevencion = "";

    /** Fecha de prevencion de la solicitud. */
    private String fechaRespuestaPrevencion = "";

    /** Fecha de solicitud de prorroga. */
    private String fechaSolicitudProrroga = "";
    
    /** Fecha de respuesta de prorroga. */
    private String fechaRespuestaSolicitudProrroga = "";

    /** Fecha de desistimiento. */
    private String fechaDesistimiento = "";

    /** Fecha de negativa. */
    private String fechaNegativa= "";
 

	public DetalleConsultaLiberacionMNC() {
		// TODO Auto-generated constructor stub
	}

	/**Metodo que permite obtener el valor
	 * @return  consecutivo
	 */
	public String getConsecutivo() {
		return consecutivo;
	}

	/**Método que permite agregar el valor
	 * @param consecutivo the consecutivo to set
	 */
	public void setConsecutivo(String consecutivo) {
		this.consecutivo = consecutivo;
	}

	/**Metodo que permite obtener el valor
	 * @return  folioVE
	 */
	public String getFolioVE() {
		return folioVE;
	}

	/**Método que permite agregar el valor
	 * @param folioVE the folioVE to set
	 */
	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
	}

	/**Metodo que permite obtener el valor
	 * @return  semaforo
	 */
	public String getSemaforo() {
		return semaforo;
	}

	/**Método que permite agregar el valor
	 * @param semaforo the semaforo to set
	 */
	public void setSemaforo(String semaforo) {
		this.semaforo = semaforo;
	}

	/**Metodo que permite obtener el valor
	 * @return  cancelarDisponible
	 */
	public boolean isCancelarDisponible() {
		return cancelarDisponible;
	}

	/**Método que permite agregar el valor
	 * @param cancelarDisponible the cancelarDisponible to set
	 */
	public void setCancelarDisponible(boolean cancelarDisponible) {
		this.cancelarDisponible = cancelarDisponible;
	}

	/**Metodo que permite obtener el valor
	 * @return  fechaAsignacion
	 */
	public String getFechaAsignacion() {
		return fechaAsignacion;
	}

	/**Método que permite agregar el valor
	 * @param fechaAsignacion the fechaAsignacion to set
	 */
	public void setFechaAsignacion(String fechaAsignacion) {
		this.fechaAsignacion = fechaAsignacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  proveedor
	 */
	public String getProveedor() {
		return proveedor;
	}

	/**Método que permite agregar el valor
	 * @param proveedor the proveedor to set
	 */
	public void setProveedor(String proveedor) {
		this.proveedor = proveedor;
	}

	/**Metodo que permite obtener el valor
	 * @return  fechaSolicitud
	 */
	public String getFechaSolicitud() {
		return fechaSolicitud;
	}

	/**Método que permite agregar el valor
	 * @param fechaSolicitud the fechaSolicitud to set
	 */
	public void setFechaSolicitud(String fechaSolicitud) {
		this.fechaSolicitud = fechaSolicitud;
	}

	/**Metodo que permite obtener el valor
	 * @return  numOficio
	 */
	public String getNumOficio() {
		return numOficio;
	}

	/**Método que permite agregar el valor
	 * @param numOficio the numOficio to set
	 */
	public void setNumOficio(String numOficio) {
		this.numOficio = numOficio;
	}

	

	/**Metodo que permite obtener el valor
	 * @return  fechaLiberacion
	 */
	public String getFechaLiberacion() {
		return fechaLiberacion;
	}

	/**Método que permite agregar el valor
	 * @param fechaLiberacion the fechaLiberacion to set
	 */
	public void setFechaLiberacion(String fechaLiberacion) {
		this.fechaLiberacion = fechaLiberacion;
	}	

	/**Metodo que permite obtener el valor
	 * @return  estatus
	 */
	public String getEstatus() {
		return estatus;
	}

	/**Método que permite agregar el valor
	 * @param estatus the estatus to set
	 */
	public void setEstatus(String estatus) {
		this.estatus = estatus;
	}


	/**Metodo que permite obtener el valor
	 * @return  fechaImplementacion
	 */
	public String getFechaImplementacion() {
		return fechaImplementacion;
	}

	/**Método que permite agregar el valor
	 * @param fechaImplementacion the fechaImplementacion to set
	 */
	public void setFechaImplementacion(String fechaImplementacion) {
		this.fechaImplementacion = fechaImplementacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  idEstatus
	 */
	public String getIdEstatus() {
		return idEstatus;
	}

	/**Método que permite agregar el valor
	 * @param idEstatus the idEstatus to set
	 */
	public void setIdEstatus(String idEstatus) {
		this.idEstatus = idEstatus;
	}

	/**
	 * @return the tipoOficio
	 */
	public String getTipoOficio() {
		return tipoOficio;
	}

	/**
	 * @param tipoOficio the tipoOficio to set
	 */
	public void setTipoOficio(String tipoOficio) {
		this.tipoOficio = tipoOficio;
	}

	/**
	 * @return the fechaOficio
	 */
	public String getFechaOficio() {
		return fechaOficio;
	}

	/**
	 * @param fechaOficio the fechaOficio to set
	 */
	public void setFechaOficio(String fechaOficio) {
		this.fechaOficio = fechaOficio;
	}

	/**
	 * @return the fechaPrevencion
	 */
	public String getFechaPrevencion() {
		return fechaPrevencion;
	}

	/**
	 * @param fechaPrevencion the fechaPrevencion to set
	 */
	public void setFechaPrevencion(String fechaPrevencion) {
		this.fechaPrevencion = fechaPrevencion;
	}

	/**
	 * @return the fechaRespuestaPrevencion
	 */
	public String getFechaRespuestaPrevencion() {
		return fechaRespuestaPrevencion;
	}

	/**
	 * @param fechaRespuestaPrevencion the fechaRespuestaPrevencion to set
	 */
	public void setFechaRespuestaPrevencion(String fechaRespuestaPrevencion) {
		this.fechaRespuestaPrevencion = fechaRespuestaPrevencion;
	}

	/**
	 * @return the fechaSolicitudProrroga
	 */
	public String getFechaSolicitudProrroga() {
		return fechaSolicitudProrroga;
	}

	/**
	 * @param fechaSolicitudProrroga the fechaSolicitudProrroga to set
	 */
	public void setFechaSolicitudProrroga(String fechaSolicitudProrroga) {
		this.fechaSolicitudProrroga = fechaSolicitudProrroga;
	}

	/**
	 * @return the fechaRespuestaSolicitudProrroga
	 */
	public String getFechaRespuestaSolicitudProrroga() {
		return fechaRespuestaSolicitudProrroga;
	}

	/**
	 * @param fechaRespuestaSolicitudProrroga the fechaRespuestaSolicitudProrroga to set
	 */
	public void setFechaRespuestaSolicitudProrroga(String fechaRespuestaSolicitudProrroga) {
		this.fechaRespuestaSolicitudProrroga = fechaRespuestaSolicitudProrroga;
	}

	/**
	 * @return the fechaDesistimiento
	 */
	public String getFechaDesistimiento() {
		return fechaDesistimiento;
	}

	/**
	 * @param fechaDesistimiento the fechaDesistimiento to set
	 */
	public void setFechaDesistimiento(String fechaDesistimiento) {
		this.fechaDesistimiento = fechaDesistimiento;
	}

	/**
	 * @return the fechaNegativa
	 */
	public String getFechaNegativa() {
		return fechaNegativa;
	}

	/**
	 * @param fechaNegativa the fechaNegativa to set
	 */
	public void setFechaNegativa(String fechaNegativa) {
		this.fechaNegativa = fechaNegativa;
	}

}
