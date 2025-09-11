/**
 * 
 */
package mx.ift.sns.modelo.cauto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

/**
 * Representa una liberación solicitada de MNC para archivos de carga
 * @author MAVO
 * @since 26 de septiembre de 2023
 */
@Entity
@Table(name = "MNC_LIBERACION_SOLICITADA")
@NamedQuery(name = "MNCAutoLiberacionSolicitada.findAll", query = "SELECT s FROM MNCAutoLiberacionSolicitada s")
public class MNCAutoLiberacionSolicitada implements Serializable {

	/**
	 * Número de serie de la clase
	 */
	private static final long serialVersionUID = -6163113505356050939L;
	
	 /** Identificador. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_MNC_LIBERACION_SOLICITADA")
    @Column(name = "ID_MNC_LIBERACION_SOL", unique = true, nullable = false)
    private BigDecimal id;
    
    @Column(name = "ID_SOL_SOLICITUD", nullable = false)
    private BigDecimal idSolicitud;
   
    @Column(name = "ID_MNC", nullable = false)
    private int idMnc;
    
    @Column(name = "ID_MCC", nullable = false)
    private  int idMcc;
    
    @Column(name = "ID_ESTRUCTURA_MNC", nullable = false)
    private int idEstructuraMnc;
    
    @Column(name = "ID_PST", nullable = false)
    private int proveedor;
    
   
    /** Inicio del rango de código de red móvil. */
    @Column(name = "MSIN_INICIO", nullable = false, precision = 9)
    private String msinInicio;

    /** Final del rango de código de red móvil. */
    @Column(name = "MSIN_FIN", nullable = false, precision = 9)
    private String msinFinal;
    
    /** Fecha de liberación del código de red móvil */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_LIBERACION", nullable = false)
    private Date fechaLiberacion;
    
    /** Fecha de liberación del código de red móvil */
    @Temporal(TemporalType.DATE)
    @Column(name = "FECHA_ASIGNACION", nullable = false)
    private Date fechaAsignacion;

    /** Consecutivo generado al momento de la asignación */
    @Column(name = "CONSECUTIVO_ASIGNACION", nullable = true)
    private BigDecimal consecutivoAsignacion;
    
    /** Indica si la liberación genera fraccionamiento sobre la numeración. */
    @Column(name = "FRACCIONAMIENTO_MSIN", nullable = true, length = 1)
    private String fraccionamientoMsin;
    
    /** Número de Oficio de Asignación del Rango seleccionado para Liberar. */
    @Column(name = "NUM_OFICIO_ASIG_MNC", nullable = true, length = 55)
    private String numOficioAsigMnc;
    
    /** Tiempo de periodo de reserva indicado. */
    @Column(name = "PERIODO_RESERVA", length = 10)
    private String periodoReserva;
    
    /** Fecha de finalización del periodo de reserva. */
    @Column(name = "FECHA_FIN_RESERVA", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date fechaFinReserva;
    
    @Column(name = "ID_ESTATUS_LIBERACION", nullable = false)
    private Character estatus;
    /** Indicador de tiempo de implementación. */
    @Column(name = "PERIODO_IMPLEMENTACION")
    private String periodoImplementacion;
    
    /** Indicador de tipo de periodo de implementación (dias o meses). */
    @Column(name = "TIPO_PERIODO_IMPLEMENTACION", nullable = true, length = 1)
    private Character tipoPeriodoImplementacion;
    
    /** Indicador de tipo de periodo de reserva. */
    @Column(name = "TIPO_PERIODO_RESERVA", nullable = true, length = 1)
    private Character tipoPeriodoReserva;
    
    /** Fecha de finalización del periodo de reserva. */
    @Column(name = "FECHA_RESERVA", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date fechaReserva;
    
    /** Fecha de finalización del periodo de reserva. */
    @Column(name = "FECHA_IMPLEMENTACION", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date fechaImplementacion;
    
    @Transient
    private String strNoInicialCompleto;

    @Transient
    private String strNoFinalCompleto;
    
    
    public String getStrNoInicialCompleto() {
        strNoInicialCompleto = String.valueOf(idMcc + "" + idMnc + "") + msinInicio;
        return strNoInicialCompleto;
    }

    public void setStrNoInicialCompleto(String strNoInicialCompleto) {
        this.strNoInicialCompleto = strNoInicialCompleto;
    }

    public String getStrNoFinalCompleto() {
        strNoFinalCompleto = String.valueOf(idMcc + "" + idMnc + "") + msinFinal;
        return strNoFinalCompleto;
    }

    public void setStrNoFinalCompleto(String strNoFinalCompleto) {
        this.strNoFinalCompleto = strNoFinalCompleto;
    }

	/**Metodo que permite obtener el valor
	 * @return  id
	 */
	public BigDecimal getId() {
		return id;
	}

	/**Método que permite agregar el valor
	 * @param id the id to set
	 */
	public void setId(BigDecimal id) {
		this.id = id;
	}

	/**Metodo que permite obtener el valor
	 * @return  idSolicitud
	 */
	public BigDecimal getIdSolicitud() {
		return idSolicitud;
	}

	/**Método que permite agregar el valor
	 * @param idSolicitud the idSolicitud to set
	 */
	public void setIdSolicitud(BigDecimal idSolicitud) {
		this.idSolicitud = idSolicitud;
	}

	/**Metodo que permite obtener el valor
	 * @return  idMnc
	 */
	public int getIdMnc() {
		return idMnc;
	}

	/**Método que permite agregar el valor
	 * @param idMnc the idMnc to set
	 */
	public void setIdMnc(int idMnc) {
		this.idMnc = idMnc;
	}

	/**Metodo que permite obtener el valor
	 * @return  idMcc
	 */
	public int getIdMcc() {
		return idMcc;
	}

	/**Método que permite agregar el valor
	 * @param idMcc the idMcc to set
	 */
	public void setIdMcc(int idMcc) {
		this.idMcc = idMcc;
	}

	/**Metodo que permite obtener el valor
	 * @return  idEstructuraMnc
	 */
	public int getIdEstructuraMnc() {
		return idEstructuraMnc;
	}

	/**Método que permite agregar el valor
	 * @param idEstructuraMnc the idEstructuraMnc to set
	 */
	public void setIdEstructuraMnc(int idEstructuraMnc) {
		this.idEstructuraMnc = idEstructuraMnc;
	}

	/**Metodo que permite obtener el valor
	 * @return  proveedor
	 */
	public int getProveedor() {
		return proveedor;
	}

	/**Método que permite agregar el valor
	 * @param proveedor the proveedor to set
	 */
	public void setProveedor(int proveedor) {
		this.proveedor = proveedor;
	}

	/**Metodo que permite obtener el valor
	 * @return  msinInicio
	 */
	public String getMsinInicio() {
		return msinInicio;
	}

	/**Método que permite agregar el valor
	 * @param msinInicio the msinInicio to set
	 */
	public void setMsinInicio(String msinInicio) {
		this.msinInicio = msinInicio;
	}

	/**Metodo que permite obtener el valor
	 * @return  msinFinal
	 */
	public String getMsinFinal() {
		return msinFinal;
	}

	/**Método que permite agregar el valor
	 * @param msinFinal the msinFinal to set
	 */
	public void setMsinFinal(String msinFinal) {
		this.msinFinal = msinFinal;
	}

	/**Metodo que permite obtener el valor
	 * @return  fechaLiberacion
	 */
	public Date getFechaLiberacion() {
		return fechaLiberacion;
	}

	/**Método que permite agregar el valor
	 * @param fechaLiberacion the fechaLiberacion to set
	 */
	public void setFechaLiberacion(Date fechaLiberacion) {
		this.fechaLiberacion = fechaLiberacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  fechaAsignacion
	 */
	public Date getFechaAsignacion() {
		return fechaAsignacion;
	}

	/**Método que permite agregar el valor
	 * @param fechaAsignacion the fechaAsignacion to set
	 */
	public void setFechaAsignacion(Date fechaAsignacion) {
		this.fechaAsignacion = fechaAsignacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  consecutivoAsignacion
	 */
	public BigDecimal getConsecutivoAsignacion() {
		return consecutivoAsignacion;
	}

	/**Método que permite agregar el valor
	 * @param consecutivoAsignacion the consecutivoAsignacion to set
	 */
	public void setConsecutivoAsignacion(BigDecimal consecutivoAsignacion) {
		this.consecutivoAsignacion = consecutivoAsignacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  fraccionamientoMsin
	 */
	public String getFraccionamientoMsin() {
		return fraccionamientoMsin;
	}

	/**Método que permite agregar el valor
	 * @param fraccionamientoMsin the fraccionamientoMsin to set
	 */
	public void setFraccionamientoMsin(String fraccionamientoMsin) {
		this.fraccionamientoMsin = fraccionamientoMsin;
	}

	/**Metodo que permite obtener el valor
	 * @return  numOficioAsigMnc
	 */
	public String getNumOficioAsigMnc() {
		return numOficioAsigMnc;
	}

	/**Método que permite agregar el valor
	 * @param numOficioAsigMnc the numOficioAsigMnc to set
	 */
	public void setNumOficioAsigMnc(String numOficioAsigMnc) {
		this.numOficioAsigMnc = numOficioAsigMnc;
	}

	/**Metodo que permite obtener el valor
	 * @return  periodoReserva
	 */
	public String getPeriodoReserva() {
		return periodoReserva;
	}

	/**Método que permite agregar el valor
	 * @param periodoReserva the periodoReserva to set
	 */
	public void setPeriodoReserva(String periodoReserva) {
		this.periodoReserva = periodoReserva;
	}

	/**Metodo que permite obtener el valor
	 * @return  fechaFinReserva
	 */
	public Date getFechaFinReserva() {
		return fechaFinReserva;
	}

	/**Método que permite agregar el valor
	 * @param fechaFinReserva the fechaFinReserva to set
	 */
	public void setFechaFinReserva(Date fechaFinReserva) {
		this.fechaFinReserva = fechaFinReserva;
	}

	/**Metodo que permite obtener el valor
	 * @return  estatus
	 */
	public Character getEstatus() {
		return estatus;
	}

	/**Método que permite agregar el valor
	 * @param estatus the estatus to set
	 */
	public void setEstatus(Character estatus) {
		this.estatus = estatus;
	}

	/**Metodo que permite obtener el valor
	 * @return  periodoImplementacion
	 */
	public String getPeriodoImplementacion() {
		return periodoImplementacion;
	}

	/**Método que permite agregar el valor
	 * @param periodoImplementacion the periodoImplementacion to set
	 */
	public void setPeriodoImplementacion(String periodoImplementacion) {
		this.periodoImplementacion = periodoImplementacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  tipoPeriodoImplementacion
	 */
	public Character getTipoPeriodoImplementacion() {
		return tipoPeriodoImplementacion;
	}

	/**Método que permite agregar el valor
	 * @param tipoPeriodoImplementacion the tipoPeriodoImplementacion to set
	 */
	public void setTipoPeriodoImplementacion(Character tipoPeriodoImplementacion) {
		this.tipoPeriodoImplementacion = tipoPeriodoImplementacion;
	}

	/**Metodo que permite obtener el valor
	 * @return  tipoPeriodoReserva
	 */
	public Character getTipoPeriodoReserva() {
		return tipoPeriodoReserva;
	}

	/**Método que permite agregar el valor
	 * @param tipoPeriodoReserva the tipoPeriodoReserva to set
	 */
	public void setTipoPeriodoReserva(Character tipoPeriodoReserva) {
		this.tipoPeriodoReserva = tipoPeriodoReserva;
	}

	/**Metodo que permite obtener el valor
	 * @return  fechaReserva
	 */
	public Date getFechaReserva() {
		return fechaReserva;
	}

	/**Método que permite agregar el valor
	 * @param fechaReserva the fechaReserva to set
	 */
	public void setFechaReserva(Date fechaReserva) {
		this.fechaReserva = fechaReserva;
	}

	/**Metodo que permite obtener el valor
	 * @return  fechaImplementacion
	 */
	public Date getFechaImplementacion() {
		return fechaImplementacion;
	}

	/**Método que permite agregar el valor
	 * @param fechaImplementacion the fechaImplementacion to set
	 */
	public void setFechaImplementacion(Date fechaImplementacion) {
		this.fechaImplementacion = fechaImplementacion;
	}
    


}
