package mx.ift.sns.web.backend.mnc.liberacion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.utils.date.FechasUtils;

/**
 * Objeto que representa la vista de la liberación y devolución MNC
 * 
 * @author MAVO
 * @since 2 de octubre de 2023
 */
public class LiberacionForm implements Serializable {

	/**
	 * Identificador que hace único al objeto
	 */
	private static final long serialVersionUID = -6496523432684680389L;

	/** Valor del tipo de numeración especifica */

	/** Tiempo default para el periodo de reserva */
	public static final String PERIODO_BASE_RESERVA = "0";

	
	/**
	 * El tipo de periodo de reserva que se esta utilizando, en este caso es en días
	 * el cálculo
	 */
	public static final String TIPO_PERIODO_RESERVA_DIAS = "0";

	/** Tiempo default para el periodo de implementación */
	public static final String PERIODO_BASE_IMPLEMENTACION = "0";

	/**
	 * Tiempo default para el periodo de implementación pero cuando tiene una fecha
	 * de reserva
	 */
	public static final String PERIODO_BASE_IMPLEMENTACION_CON_RESERVA = "1";

	/**
	 * El tipo de periodo de reserva que se esta utilizando, een este caso es en
	 * días el cálculo
	 */
	public static final String TIPO_PERIODO_IMPLEMENTACION_DIAS = "0";

	/**
	 * El tipo de periodo de reserva que se esta utilizando, een este caso es en
	 * meses el cálculo
	 */
	public static final String TIPO_PERIODO_IMPLEMENTACION_MESES = "1";

	/**
	 * El tipo de periodo de reserva que se esta utilizando, en este caso es una
	 * fecha que se selecciona del calendario
	 */
	public static final String TIPO_PERIODO_IMPLEMENTACION_CALENDARIO = "2";

	/** Identificador de Calve de servicio. */
	private BigDecimal mcc;

	/** Identificador de numeración. */
	private String mnc;

	/** Lista de liberaciones solicitadas. */
	private List<LiberacionSolicitadaMnc> listaLiberaciones;

	/** Fecha de implementación de la liberación. */
	private Date fechaImplementacion;

	/**
	 * Indica la cantidad de rango que se ha de fraccionar a partir del número
	 * inicial.
	 */
	private String cantidad = "1";

	/** Indica el primer número de la serie o rango a fraccionar. */
	private String numInicial = "";

	/** Indica el último numero reservado para la serie o rango fraccionado. */
	private int numFinal = 0;

	/** Indica si estamos actualizando los campos al editar la solicitud. */
	private boolean actualizandoCampos = false;

	/** Rango Seleccionado de la lista de Rangos. */
	private RangoMNC rangoSeleccionado;

	/** Indica si la implementación es inmediata o programada. */
	private boolean implementacionInmediata = true;

	/** Tipo de Periodo de Reserva (Días / Meses). */
	private String tipoPeriodoReserva;

	/** Periodo de reserva de la numeración. */
	private String periodoReserva = PERIODO_BASE_RESERVA;

	/** Fecha de Finalización del Perido de Reserva. */
	private Date fechaFinReserva;

	/** Indica el número de inicio por el que se hará la búsqueda de rangos */
	private String numeroInicioBusqueda;

	/** Indica el número de final por el que se hará la búsqueda de rangos */
	private String numeroFinalBusqueda;

	/** Días / meses / fecha indicada para la implementación programada. */
	private String periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;

	/** Tipo de Fecha de Implementación (Calendario / Días / Meses). */
	private String tipoPeriodoImplementacion;

	/** Indica si la fecha de implementación se selecciona usando el calendario. */
	private boolean fechaImplCalendario = true;

	private boolean esIda;
	
	private boolean pstConMnc;
	
	/**VARIABLES PARA HABILITAR Y DESHABILITAR BOTONES**/
	private boolean botonBuscar;
	private boolean botonLimpiar;
	private boolean botonAgregar;
	private boolean botonGuardar;
	private boolean botonAplicar;
	
	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return mcc
	 */
	public BigDecimal getMcc() {
		return mcc;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param mcc the mcc to set
	 */
	public void setMcc(BigDecimal mcc) {
		this.mcc = mcc;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return listaClavesServicio
	 */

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
	 * @return listaLiberaciones
	 */
	public List<LiberacionSolicitadaMnc> getListaLiberaciones() {
		return listaLiberaciones;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param listaLiberaciones the listaLiberaciones to set
	 */
	public void setListaLiberaciones(List<LiberacionSolicitadaMnc> listaLiberaciones) {
		this.listaLiberaciones = listaLiberaciones;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaImplementacion
	 */
	public Date getFechaImplementacion() {
		return fechaImplementacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaImplementacion the fechaImplementacion to set
	 */
	public void setFechaImplementacion(Date fechaImplementacion) {
		this.fechaImplementacion = fechaImplementacion;
	}

	/**
	 * Habilita o deshabilita el botón de 'Guardar Cambios'.
	 * 
	 * @return True para habilitar el botón
	 */
	public boolean isSalvarHabilitado() {
		return (listaLiberaciones != null && !listaLiberaciones.isEmpty());
	}


	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return cantidad
	 */
	public String getCantidad() {
		return cantidad;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param cantidad the cantidad to set
	 */
	public void setCantidad(String cantidad) {
		this.cantidad = cantidad;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numInicial
	 */
	public String getNumInicial() {
		return numInicial;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numInicial the numInicial to set
	 */
	public void setNumInicial(String numInicial) {
		this.numInicial = numInicial;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numFinal
	 */
	public int getNumFinal() {
		return numFinal;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numFinal the numFinal to set
	 */
	public void setNumFinal(int numFinal) {
		this.numFinal = numFinal;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return actualizandoCampos
	 */
	public boolean isActualizandoCampos() {
		return actualizandoCampos;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param actualizandoCampos the actualizandoCampos to set
	 */
	public void setActualizandoCampos(boolean actualizandoCampos) {
		this.actualizandoCampos = actualizandoCampos;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return rangoSeleccionado
	 */
	public RangoMNC getRangoSeleccionado() {
		return rangoSeleccionado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param rangoSeleccionado the rangoSeleccionado to set
	 */
	public void setRangoSeleccionado(RangoMNC rangoSeleccionado) {
		this.rangoSeleccionado = rangoSeleccionado;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return implementacionInmediata
	 */
	public boolean isImplementacionInmediata() {
		return implementacionInmediata;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param implementacionInmediata the implementacionInmediata to set
	 */
	public void setImplementacionInmediata(boolean implementacionInmediata) {
		this.implementacionInmediata = implementacionInmediata;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoPeriodoReserva
	 */
	public String getTipoPeriodoReserva() {
		return tipoPeriodoReserva;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoPeriodoReserva the tipoPeriodoReserva to set
	 */
	public void setTipoPeriodoReserva(String tipoPeriodoReserva) {
		this.tipoPeriodoReserva = tipoPeriodoReserva;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return periodoReserva
	 */
	public String getPeriodoReserva() {
		return periodoReserva;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param periodoReserva the periodoReserva to set
	 */
	public void setPeriodoReserva(String periodoReserva) {
		this.periodoReserva = periodoReserva;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaFinReserva
	 */
	public Date getFechaFinReserva() {
		return fechaFinReserva;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaFinReserva the fechaFinReserva to set
	 */
	public void setFechaFinReserva(Date fechaFinReserva) {
		this.fechaFinReserva = fechaFinReserva;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numeroInicioBusqueda
	 */
	public String getNumeroInicioBusqueda() {
		return numeroInicioBusqueda;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numeroInicioBusqueda the numeroInicioBusqueda to set
	 */
	public void setNumeroInicioBusqueda(String numeroInicioBusqueda) {
		this.numeroInicioBusqueda = numeroInicioBusqueda;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numeroFinalBusqueda
	 */
	public String getNumeroFinalBusqueda() {
		return numeroFinalBusqueda;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numeroFinalBusqueda the numeroFinalBusqueda to set
	 */
	public void setNumeroFinalBusqueda(String numeroFinalBusqueda) {
		this.numeroFinalBusqueda = numeroFinalBusqueda;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return periodoImplementacion
	 */
	public String getPeriodoImplementacion() {
		return periodoImplementacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param periodoImplementacion the periodoImplementacion to set
	 */
	public void setPeriodoImplementacion(String periodoImplementacion) {
		this.periodoImplementacion = periodoImplementacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoPeriodoImplementacion
	 */
	public String getTipoPeriodoImplementacion() {
		return tipoPeriodoImplementacion;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param tipoPeriodoImplementacion the tipoPeriodoImplementacion to set
	 */
	public void setTipoPeriodoImplementacion(String tipoPeriodoImplementacion) {
		this.tipoPeriodoImplementacion = tipoPeriodoImplementacion;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return fechaImplCalendario
	 */
	public boolean isFechaImplCalendario() {
		return fechaImplCalendario;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fechaImplCalendario the fechaImplCalendario to set
	 */
	public void setFechaImplCalendario(boolean fechaImplCalendario) {
		this.fechaImplCalendario = fechaImplCalendario;
	}
	
	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return esida
	 */
	public boolean isEsIda() {
		return esIda;
	}

	public boolean isPstConMnc() {
		return pstConMnc;
	}

	public void setPstConMnc(boolean pstConMnc) {
		this.pstConMnc = pstConMnc;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param esida the esida to set
	 */
	public void setEsIda(boolean esIda) {
		this.esIda = esIda;
	}


	public void inicializaFormulario() {
		// Inicializaciones para cargar los campos de Faces sin errores
		listaLiberaciones = new ArrayList<>();

		// Fecha de Implementación y cuarentena
		fechaImplementacion = new Date();
		tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
		periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
		fechaFinReserva = new Date();
		periodoReserva = PERIODO_BASE_RESERVA;
		tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
	}

	public void inicializaFormularioVE() {
		// Inicializaciones para cargar los campos de Faces sin errores
		listaLiberaciones = new ArrayList<>();

		// Fecha de Implementación y cuarentena
		this.implementacionInmediata = true;
		this.fechaImplCalendario = true;
		this.periodoReserva = PERIODO_BASE_RESERVA;
		this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
		this.periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
		this.tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
		this.fechaFinReserva = new Date();
		this.fechaImplementacion = new Date();
	}

	public void resetForm() {

		listaLiberaciones.clear();
		implementacionInmediata = true;
		//salvarHabilitado = false;

		periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
		fechaImplCalendario = true;
		fechaImplementacion = new Date();
		tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
		periodoReserva = PERIODO_BASE_RESERVA;
		tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
		fechaFinReserva = new Date();
	}

	public void resetFormVE() {

		implementacionInmediata = true;
		fechaImplementacion = new Date();

		periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
		fechaImplCalendario = true;
		tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
		periodoReserva = PERIODO_BASE_RESERVA;
		tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
		fechaFinReserva = new Date();

		listaLiberaciones.clear();

	}

	public void limpiaReserva() {
		periodoReserva = PERIODO_BASE_RESERVA;
		tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
	}

	public void limpiaImplementacion() {
		tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
		periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
	}

	public void initFechaImplementacion() {
		if (implementacionInmediata) {

			fechaImplementacion = FechasUtils.getFechaHoy();
			tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
			periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
			fechaImplCalendario = false;

			this.periodoReserva = PERIODO_BASE_RESERVA;
			this.tipoPeriodoReserva = TIPO_PERIODO_RESERVA_DIAS;
			this.fechaFinReserva = new Date();

		} else {
			// La fecha de implementación programada siempre es a partir de mañana.
			fechaImplementacion = FechasUtils.calculaFecha(1, 0, 0);
			tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
			periodoImplementacion = PERIODO_BASE_IMPLEMENTACION_CON_RESERVA;
			fechaImplCalendario = true;
		}
	}

	public boolean isBotonBuscar() {
		return botonBuscar;
	}

	public void setBotonBuscar(boolean botonBuscar) {
		this.botonBuscar = botonBuscar;
	}

	public boolean isBotonLimpiar() {
		return botonLimpiar;
	}

	public void setBotonLimpiar(boolean botonLimpiar) {
		this.botonLimpiar = botonLimpiar;
	}

	public boolean isBotonAgregar() {
		return botonAgregar;
	}

	public void setBotonAgregar(boolean botonAgregar) {
		this.botonAgregar = botonAgregar;
	}

	public boolean isBotonGuardar() {
		return botonGuardar;
	}

	public void setBotonGuardar(boolean botonGuardar) {
		this.botonGuardar = botonGuardar;
	}

	public boolean isBotonAplicar() {
		return botonAplicar;
	}

	public void setBotonAplicar(boolean botonAplicar) {
		this.botonAplicar = botonAplicar;
	}

	
}
