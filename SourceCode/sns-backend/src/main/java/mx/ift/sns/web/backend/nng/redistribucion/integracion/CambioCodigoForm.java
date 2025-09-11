package mx.ift.sns.web.backend.nng.redistribucion.integracion;

import java.io.Serializable;
import java.util.Date;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosNng;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.web.backend.lazymodels.multiseleccion.MultiSelectionOnLazyModelManager;
import mx.ift.sns.web.backend.nng.asignacion.DetalleSerieAnalisisNng;

/**
 * Objeto que representa la vista del cambio de IDO o IDA de una solciitud NNG CIR
 * 
 * @author MAVO
 *@since  20 de diciembre de 2023
 */
public class CambioCodigoForm implements Serializable {

	/**
	 * Objeto único de identificador de clase
	 */
	private static final long serialVersionUID = 6781673372871566141L;

	/** Tiempo default para el periodo de implementación */
	public static final String PERIODO_BASE_IMPLEMENTACION = "0";
	/**
	 * El tipo de periodo de reserva que se esta utilizando, en este caso es una
	 * fecha que se selecciona del calendario
	 */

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

	/**
	 * Tiempo default para el periodo de implementación pero cuando tiene una fecha
	 * de reserva
	 */
	public static final String PERIODO_BASE_IMPLEMENTACION_CON_RESERVA = "1";

	/** Clave de serivio seleccionada del combo **/
	private ClaveServicio claveSeleccionada;
	/** SNA de la numeracion solicitada. Se mapea aparte para validarlo. */
	private String sna;
	/** Numeracion inicial del rango a cambiar. */
	private String numeroInicial;
	/** Numeracion inicial del rango a cambiar. */
	private String numeroFinal;
	/** Código Ido seleccionado **/
	private CatalogoCodigosPst idoSelected;
	/** Código Ida seleccionado **/
	private CatalogoCodigosPst idaSelected;
	/** Código Rango a modificar seleccionado **/
	private DetalleSerieAnalisisNng selectedRangosPorCambiar;
	/** Fecha de implementación de la liberación. */
	private Date fechaImplementacion;
	/** Indica si la implementación es inmediata o programada. */
	private boolean implementacionInmediata;
	/** Días / meses / fecha indicada para la implementación programada. */
	private String periodoImplementacion;
	/** Tipo de Fecha de Implementación (Calendario / Días / Meses). */
	private String tipoPeriodoImplementacion;
	/** Indica si la fecha de implementación se selecciona usando el calendario. */
	private boolean fechaImplCalendario;
	/** Rango seleccionado de la tabla Resumen actualizado **/
	private RangoSerieNng rangoActSeleccionado;
	/** Indica si estamos actualizando los campos al editar la solicitud. */
	private boolean actualizandoCampos;
	/** Habilita o deshabilita el botón de 'Guardar Cambios'. */
	private boolean salvarHabilitado;
	/** Indica si habrá o no fraccionamiento **/
	private boolean fraccionamiento;
	/** Cantidad a fraccionar **/
	private String cantidad;
	/** Número inicial a fraccionar **/
	private String numInicialF;
	/** Número final a fraccionar **/
	private String numFinalF;
	/** Indica si la solicitud viene de ventanilla o es manual **/
	private boolean esVentanilla;
	/** Indica si se modificó algún dato después del guardado **/
	private boolean yaGuardado;
	/**
	 * Indica si los datos a vienen de un registro a editar o aplicará a toda la
	 * tabla
	 **/
	private boolean estaEditando;
	/** Indica si el tipo de código que se va a cambiar es ido o ida **/
	private boolean esIda;

	/** Integracion solicitada seleccionada de la tabla resumen actual **/
	private IntegracionCIRSolicitadosNng integracionSeleccionada;
	/** Integración a editar **/
	private IntegracionCIRSolicitadosNng integracionPorEditar;

	private MultiSelectionOnLazyModelManager<IntegracionCIRSolicitadosNng> selectedIntegracionSolicitada;
	
	/**Variables para habilitar o deshabilitar botones**/
	private boolean botonBscar;
	private boolean botonLimpiar;
	private boolean botonAgregar;
	private boolean botonGuardar;
	private boolean botonEditar;
	private boolean botonAplicar;

	/**
	 * Método para reiniciar los valores del formulario
	 */
	public void resetValues() {
		selectedIntegracionSolicitada = new MultiSelectionOnLazyModelManager<IntegracionCIRSolicitadosNng>();
		claveSeleccionada = null;
		sna = null;
		numeroInicial = null;
		numeroFinal = null;
		idoSelected = null;
		idaSelected = null;
		selectedRangosPorCambiar = new DetalleSerieAnalisisNng();
		fechaImplementacion = null;
		implementacionInmediata = true;
		periodoImplementacion = CambioCodigoForm.PERIODO_BASE_IMPLEMENTACION;
		tipoPeriodoImplementacion = null;
		fechaImplCalendario = true;
		rangoActSeleccionado = null;
		actualizandoCampos = false;
		fraccionamiento = false;
	}
	
	public void resetSearch() {
		claveSeleccionada= null;
		sna = null;
		numeroInicial = null;
		numeroFinal = null;
	} 

	
	/**
	 * Método que apoya a limpiar los datos de implementación
	 */
	public void limpiaImplementacion() {
		tipoPeriodoImplementacion = TIPO_PERIODO_IMPLEMENTACION_CALENDARIO;
		periodoImplementacion = PERIODO_BASE_IMPLEMENTACION;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return claveSeleccionada
	 */
	public ClaveServicio getClaveSeleccionada() {
		return claveSeleccionada;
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
	 * @return numeroInicial
	 */
	public String getNumeroInicial() {
		return numeroInicial;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numeroFinal
	 */
	public String getNumeroFinal() {
		return numeroFinal;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param claveSeleccionada the claveSeleccionada to set
	 */
	public void setClaveSeleccionada(ClaveServicio claveSeleccionada) {
		this.claveSeleccionada = claveSeleccionada;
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
	 * @param numeroInicial the numeroInicial to set
	 */
	public void setNumeroInicial(String numeroInicial) {
		this.numeroInicial = numeroInicial;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numeroFinal the numeroFinal to set
	 */
	public void setNumeroFinal(String numeroFinal) {
		this.numeroFinal = numeroFinal;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return selectedRangosPorCambiar
	 */
	public DetalleSerieAnalisisNng getSelectedRangosPorCambiar() {
		return selectedRangosPorCambiar;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param selectedRangosPorCambiar the selectedRangosPorCambiar to set
	 */
	public void setSelectedRangosPorCambiar(DetalleSerieAnalisisNng selectedRangosPorCambiar) {
		this.selectedRangosPorCambiar = selectedRangosPorCambiar;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return idoSelected
	 */
	public CatalogoCodigosPst getIdoSelected() {
		return idoSelected;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param idoSelected the idoSelected to set
	 */
	public void setIdoSelected(CatalogoCodigosPst idoSelected) {
		this.idoSelected = idoSelected;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return idaSelected
	 */
	public CatalogoCodigosPst getIdaSelected() {
		return idaSelected;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param idaSelected the idaSelected to set
	 */
	public void setIdaSelected(CatalogoCodigosPst idaSelected) {
		this.idaSelected = idaSelected;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return implementacionInmediata
	 */
	public boolean isImplementacionInmediata() {
		return implementacionInmediata;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return tipoPeriodoImplementacion
	 */
	public String getTipoPeriodoImplementacion() {
		return tipoPeriodoImplementacion;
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
	 * @param fechaImplementacion the fechaImplementacion to set
	 */
	public void setFechaImplementacion(Date fechaImplementacion) {
		this.fechaImplementacion = fechaImplementacion;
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
	 * Método que permite agregar el valor
	 * 
	 * @param periodoImplementacion the periodoImplementacion to set
	 */
	public void setPeriodoImplementacion(String periodoImplementacion) {
		this.periodoImplementacion = periodoImplementacion;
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
	 * @return rangoActSeleccionado
	 */
	public RangoSerieNng getRangoActSeleccionado() {
		return rangoActSeleccionado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param rangoActSeleccionado the rangoActSeleccionado to set
	 */
	public void setRangoActSeleccionado(RangoSerieNng rangoActSeleccionado) {
		this.rangoActSeleccionado = rangoActSeleccionado;
	}

	public boolean isBotonEditar() {
		return botonEditar;
	}

	public void setBotonEditar(boolean botonEditar) {
		this.botonEditar = botonEditar;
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
	 * Metodo que permite obtener el valor
	 * 
	 * @return salvarHabilitado
	 */
	public boolean isSalvarHabilitado() {
		return salvarHabilitado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param salvarHabilitado the salvarHabilitado to set
	 */
	public void setSalvarHabilitado(boolean salvarHabilitado) {
		this.salvarHabilitado = salvarHabilitado;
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
	 * @return fraccionamiento
	 */
	public boolean isFraccionamiento() {
		return fraccionamiento;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param fraccionamiento the fraccionamiento to set
	 */
	public void setFraccionamiento(boolean fraccionamiento) {
		this.fraccionamiento = fraccionamiento;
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
	 * @return numInicialF
	 */
	public String getNumInicialF() {
		return numInicialF;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numInicialF the numInicialF to set
	 */
	public void setNumInicialF(String numInicialF) {
		this.numInicialF = numInicialF;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return numFinalF
	 */
	public String getNumFinalF() {
		return numFinalF;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param numFinalF the numFinalF to set
	 */
	public void setNumFinalF(String numFinalF) {
		this.numFinalF = numFinalF;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return esVentanilla
	 */
	public boolean isEsVentanilla() {
		return esVentanilla;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param esVentanilla the esVentanilla to set
	 */
	public void setEsVentanilla(boolean esVentanilla) {
		this.esVentanilla = esVentanilla;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return yaGuardado
	 */
	public boolean isYaGuardado() {
		return yaGuardado;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param yaGuardado the yaGuardado to set
	 */
	public void setYaGuardado(boolean yaGuardado) {
		this.yaGuardado = yaGuardado;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return selectedIntegracionSolicitada
	 */
	public MultiSelectionOnLazyModelManager<IntegracionCIRSolicitadosNng> getSelectedIntegracionSolicitada() {
		return selectedIntegracionSolicitada;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param selectedIntegracionSolicitada the selectedIntegracionSolicitada to set
	 */
	public void setSelectedIntegracionSolicitada(
			MultiSelectionOnLazyModelManager<IntegracionCIRSolicitadosNng> selectedIntegracionSolicitada) {
		this.selectedIntegracionSolicitada = selectedIntegracionSolicitada;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return integracionseleccionada
	 */
	public IntegracionCIRSolicitadosNng getIntegracionSeleccionada() {
		return integracionSeleccionada;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param integracionseleccionada the integracionseleccionada to set
	 */
	public void setIntegracionSeleccionada(IntegracionCIRSolicitadosNng integracionSeleccionada) {
		this.integracionSeleccionada = integracionSeleccionada;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return estaEditando
	 */
	public boolean isEstaEditando() {
		return estaEditando;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param estaEditando the estaEditando to set
	 */
	public void setEstaEditando(boolean estaEditando) {
		this.estaEditando = estaEditando;
	}

	/**
	 * Metodo que permite obtener el valor
	 * 
	 * @return integracionPorEditar
	 */
	public IntegracionCIRSolicitadosNng getIntegracionPorEditar() {
		return integracionPorEditar;
	}

	/**
	 * Método que permite agregar el valor
	 * 
	 * @param integracionPorEditar the integracionPorEditar to set
	 */
	public void setIntegracionPorEditar(IntegracionCIRSolicitadosNng integracionPorEditar) {
		this.integracionPorEditar = integracionPorEditar;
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

	public boolean isBotonBscar() {
		return botonBscar;
	}

	public void setBotonBscar(boolean botonBscar) {
		this.botonBscar = botonBscar;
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
