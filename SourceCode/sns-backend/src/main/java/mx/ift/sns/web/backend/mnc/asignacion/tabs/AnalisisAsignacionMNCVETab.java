package mx.ift.sns.web.backend.mnc.asignacion.tabs;

import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.mnc.AsignacionCodigoAsignadoMNC;
import mx.ift.sns.modelo.mnc.EstructuraMNC;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaSugerenciaAsignacionMNC;
import mx.ift.sns.modelo.solicitud.EstadoAsignacionSolicitada;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.mnc.ICodigoMNCFacade;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/** Clase de soporte para la pestaña de 'Análisis' para el trámite de Asignación MNC 
 * cuando viene por ventanilla electronica en los Wizard. */
public class AnalisisAsignacionMNCVETab extends TabWizard {

	/** Serialización. */
	private static final long serialVersionUID = 937451978600716446L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(AnalisisAsignacionMNCTab.class);
	
	/** Id del campo de errores. */
    private static final String MSG_ID = "MSG_AnalisisAsignacion";

    /** Tipo de MNC´s que tienen los MSIN libres o totalmente asignados a un proveedor */
	private static final String MNC_NUEVOS_COMPLETOS = "N";
	
    /** Tipo de MNC´s que tienen los MSIN ocupados/una parte asignada a un PST */
	private static final String MNC_ASIGNADOS_INCOMPLETOS = "A";

	/** Indica que la solicitud de ventanilla electronica venia con NO */
	private static final String MSIN_ADICIONALES_VALOR_NO = "NO";
	
	/** Indica que la solicitud de ventanilla electronica venia con SI */
	private static final String MSIN_ADICIONALES_VALOR_SI = "SI";

	/** Valor para el campo de MSIN COMPLETOS, cuando se pidieron todos los MSIN */
	private static final String MSIN_COMPLETOS_VALOR_SI = "SI";
	
	/** Valor para el campo de MSIN COMPLETOS, cuando se pidieron solo una parte de los MSIN */
	private static final String MSIN_COMPLETOS_VALOR_NO = "NO";

	/** Valor que indica la cantidad máxima de MSIN que puede tener un MNC */
	private static final String CANTIDAD_MAXIMA_MSIN = "1000000000";

	/** Valor que indica rango de inicio de un MNC con sus MSIN */
	private static final String RANGO_INICIO_MSIN = "000000000";

	/** Valor que indica rango de final MAXIMO de un MNC con sus MSIN */
	private static final String RANGO_FIN_MSIN = "999999999";

    /** Información de la petición de Solicitud. */
    private SolicitudAsignacionMNC solicitud;
   
    /** Lista de tipos de estructura. */
    private List<EstructuraMNC> listaTiposEstructura;

    /** Tipo de estructura que selecciono el usuario. */
    private EstructuraMNC tipoEstructuraSeleccionada;

    /** Indica si el tipo estructura debe estar deshabilitada */
    private boolean tipoEstructuraDeshabilitada;

    /** Tipo de mnc seleccionado por el usuario. */
    private String tipoMNCSeleccionado;

    /** Indica si el tipo MNC debe estar deshabilitado. */
    private boolean tipoMNCdeshabilitado;

    /** Lista de MNC. */
    private List<MNC> listaMNC;

    /** Código seleccionado en el combo. */
    private MNC mncSeleccionado;
    
    /** Indica si el combo de MNC debe estar deshabilitado. */
    private boolean mncdeshabilitado;

    /** Indica si se usa o no la opción de MSIN Adicional */
    private boolean usarMSINAdicional;

    /** Indica si el boolen boton de MSIN Adicionales debe estar deshabilitado. */
    private boolean msinAdicionalDeshabilitado;

    /** Guarda el numero de msin utilizados que se captura en la pantalla */
    private String msinUtilizados;

    /** Indica si el boolen boton de MSIN Utilizados debe estar deshabilitado. */
    private boolean msinUtilizadosDeshabilitados;
    
    /** Guarda el numero de msin no utilizados que se captura en la pantalla */
    private String msinNoUtilizados;

    /** Indica si el boolen boton de MSIN no utilizados debe estar deshabilitado. */
    private boolean msinNoUtilizadosDeshabilitado;

    /** Guarda el porcentaje de msin utilizados que se captura en la pantalla */
    private String msinPorcentajeUtilizados;

    /** Indica si el boolen boton de MSIN porcentaje utilizados debe estar deshabilitado. */
    private boolean msinPorcentajeUtilizadosDeshabilitados;

    /** Indica si se usa o no la opción de MSIN Completos */
    private boolean usarMSINCompletos;

    /** Indica si el boolen boton de MSIN Completos debe estar deshabilitado. */
    private boolean msinCompletosDeshabilitado;

    /** Indica la cantidad de msin que se quieren asignar */
    private String msinCantidad;

    /** Indica si el campo de cantidad de MSIN debe estar deshabilitado. */
    private boolean msinCantidadDeshabilitado;

    /** Lista de registros de MNC que el usuario capturo y se van a validar. */
    private List<AsignacionCodigoAsignadoMNC> listaPreseleccionCodigosAsignados;

    /** Objeto auxiliar que sirve para eliminarlo de la lista de listaPreseleccionCodigosAsignados */
    private AsignacionCodigoAsignadoMNC codigoAsignadoEliminar;

    /** Lista de registros de MNC que el usuario valido y se va a guardar o esta guardado en la bd. */
    private List<AsignacionCodigoAsignadoMNC> listaResumenCodigosAsignados;

    /** Indica si esta habilitado el botón de guardar o el de aplicar asignación */
    private boolean salvarHabilitado;

    /** Lista que contiene los datos que se presentan en la ventana que aparece en el botón sugerir */
    private List<DetalleConsultaSugerenciaAsignacionMNC> listaSugerenciasCantidadesMSIN;

    /** Registro de la ventana de sugerencias seleccionada */
    private DetalleConsultaSugerenciaAsignacionMNC sugerenciaSeleccionada;


    /** Facade de Servicios para Códigos de Red Movil. */
    private ICodigoMNCFacade mncFacade;

    /** Referencia al Bean de Generador Oficios. */
    private GeneradorOficiosBean generadorOficiosBean;


    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Análisis'.
     * @param pWizard Wizard
     * @param pCodigoCpsiFacade Facade de Servicios de MNC.
     */
	public AnalisisAsignacionMNCVETab(
			Wizard pWizard, ICodigoMNCFacade mncFacade,  GeneradorOficiosBean generadorOficiosBean) {

        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);
        setIdMensajes(MSG_ID);
        
        // Asociamos la solicitud que usaremos en todo el Wizard
        this.solicitud = (SolicitudAsignacionMNC) getWizard().getSolicitud();

        // Asociamos el Facade de Servicios.
        this.mncFacade = mncFacade;
        this.generadorOficiosBean = generadorOficiosBean;
		listaResumenCodigosAsignados = new ArrayList<>();
 
	}

	@Override
	public boolean isAvanzar() {

		boolean resultado = true;
		
		if (this.isTabHabilitado()) {
            // Continuamos siempre y cuando haya asignaciones por procesar
            if (listaResumenCodigosAsignados.isEmpty()) {

                MensajesBean.addErrorMsg(MSG_ID,
                        MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.error.almenosUna"), "");
                resultado = false;

            } else {
                resultado = (this.guardarCambios() && this.aplicarLiberacionesAlcambioDePestania());
            }
        } else {
            resultado = true;
        }

        if (!resultado) {
            // Al no permitirse avanzar se muestra en el Wizard el mensaje indicado por el TabWizard
            this.setSummaryError(MensajesBean.getTextoResource("error.avanzar"));
        }

        return resultado;
	}

	@Override
	public void actualizaCampos() {
		
		try {

			// Reseteamos las variables del formulario
            this.resetTab();

            // Asociamos la solicitud que usaremos en todo el Wizard
            this.solicitud = (SolicitudAsignacionMNC) getWizard().getSolicitud();

            // Si ya trae registros de MNC se los asociamos a la tabla de resumen y activamos botones
            if (!this.solicitud.getAsignacionesSolicitadas().isEmpty()) {
            	this.listaResumenCodigosAsignados = this.solicitud.getAsignacionesSolicitadas();
            	this.salvarHabilitado = true;
            }

            // Tipos de estructuras
            this.listaTiposEstructura = this.mncFacade.findAllTiposEstructuras();

            // Información proveniente de la ventanilla electronica
			this.cargarInformacionSolicitudVE();


		} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
	}

	@Override
	public void resetTab() {

		this.solicitud = null;
		this.tipoEstructuraSeleccionada = null;
		this.tipoEstructuraDeshabilitada = true;
		this.tipoMNCSeleccionado = null;
		this.tipoMNCdeshabilitado = true;
		this.mncSeleccionado = null;
		this.mncdeshabilitado = true;
		this.usarMSINAdicional = false;
		this.msinAdicionalDeshabilitado = true;
		this.msinUtilizados = null;
		this.msinUtilizadosDeshabilitados = true;
		this.msinNoUtilizados = null;
		this.msinNoUtilizadosDeshabilitado = true;
		this.msinPorcentajeUtilizados = null;
		this.msinPorcentajeUtilizadosDeshabilitados = true;
		this.msinCompletosDeshabilitado = true;
		this.usarMSINCompletos = false;
		this.msinCantidad = null;
		this.msinCantidadDeshabilitado = true;
		this.codigoAsignadoEliminar = null;
		this.salvarHabilitado = false;
		this.sugerenciaSeleccionada = null;

		this.listaTiposEstructura = new ArrayList<EstructuraMNC>();
		this.listaMNC = new ArrayList<MNC>();
		this.listaPreseleccionCodigosAsignados = new ArrayList<AsignacionCodigoAsignadoMNC>();
		this.listaSugerenciasCantidadesMSIN = new ArrayList<DetalleConsultaSugerenciaAsignacionMNC>();
	}
	
	/**
	 * Método para limpiar el apartado filtros
	 * NOTA: no es igual que el resetTab cuidado!
	 */
	public void limpiar() {

		this.cargarInformacionSolicitudVE();
	}

	/**
	 * Método que se manda llamar cuando se selecciona un tipo de estructura
	 */
	public void seleccionTipoEstructura() {

		try {

			//1.- Reiniciar variables
			this.listaMNC = new ArrayList<MNC>();
			this.mncSeleccionado = null;
			this.mncdeshabilitado = true;
			this.msinCantidad = null;
			this.msinCantidadDeshabilitado = true;
			
			//Todo lo de MSIN Adicionales no se toca puesto que ya viene precargado y/o
			//nulo desde la carga de los valores de la solicitud
	
			//Solo reiniciamos para esta opcion porque en la otra ya viene precargada la informacion
			if (this.solicitud.getMsinAdicionales().equalsIgnoreCase(MSIN_ADICIONALES_VALOR_NO)) {
				this.msinCompletosDeshabilitado = true;
				this.usarMSINCompletos = false;
			}
			
			//2.- Hacemos validaciones para parar el flujo
			if (tipoEstructuraSeleccionada == null) {
				return;
			}

			if (tipoMNCSeleccionado.equals(MNC_NUEVOS_COMPLETOS)) {
				
				this.listaMNC = this.mncFacade.obtenerMNCCompletosPorIdEstructura(this.tipoEstructuraSeleccionada.getIdEstructuraMnc());
	
			} else if (tipoMNCSeleccionado.equals(MNC_ASIGNADOS_INCOMPLETOS)) {
	
				this.listaMNC = this.mncFacade.obtenerMNCIncompletosPorIdEstructura(this.tipoEstructuraSeleccionada.getIdEstructuraMnc());
			}
			
			this.mncdeshabilitado = false;
		
		} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
	}

	/**
	 * Método que se manda llamar cuando se selecciona un MNC
	 */
	public void seleccionMNC() {

		//1.- Reiniciamos los valores de componentes subsecuentes
		this.msinCantidad = null;
		this.msinCantidadDeshabilitado = true;
		this.msinCompletosDeshabilitado = true;
		this.usarMSINCompletos = false;
		
		//2.- Hacemos validaciones para parar el flujo en caso de que haya un error
		if (mncSeleccionado == null) {
			return;
		}

		//Para MNC completos
		if (tipoMNCSeleccionado.equals(MNC_NUEVOS_COMPLETOS) && mncSeleccionado.getRangoMNC() != null) {

			MensajesBean.addWarningMsg(MSG_ID, 
					"No se puede seleccionar el código " + mncSeleccionado.getId().getIdMNC() +
					" ya asignado a " + mncSeleccionado.getRangoMNC().getAsignatario().getNombre(), "");
			this.mncSeleccionado = null;
			return;
		}
		//Para MNC incompletos
		else if (tipoMNCSeleccionado.equals(MNC_ASIGNADOS_INCOMPLETOS) 
		&& mncSeleccionado.getRangoMNC().getAsignatario().getId().compareTo(solicitud.getProveedorSolicitante().getId()) != 0) {

			MensajesBean.addWarningMsg(MSG_ID, "No se puede seleccionar este código ya que no está asignado al mismo pst solicitante", "");
			this.mncSeleccionado = null;
			return;
		}

		//3.- Revisamos validaciones para ver que se habilita y que se deshabilita
		if (tipoMNCSeleccionado.equals(MNC_NUEVOS_COMPLETOS))  {
			
			this.msinCompletosDeshabilitado = false;
			this.usarMSINCompletos = true;

		} else {

			this.msinCantidadDeshabilitado = false;
		}

	}

	/**
	 * Método que se manda llamar cuando se selecciona el boolean boton de MSIN Completos
	 */
	public void selccionMSINCompletos() {

		this.msinCantidad = null;

		if (this.usarMSINCompletos) {
			this.msinCantidadDeshabilitado = true;
		} else {
			this.msinCantidadDeshabilitado = false;
		}
	}

	/**
	 * Método que se manda llamar cuando se quiere agregar un registro de MNC
	 */
	public void agregarMNC() {

		//1.- Validamos
		if (this.validarDatosAgregar()) {
			return;
		}

		//2.- Generamos nuevo registro
		EstadoAsignacionSolicitada estatus = new EstadoAsignacionSolicitada();
		estatus.setCodigo(EstadoAsignacionSolicitada.PENDIENTE);
		estatus.setDescripcion(EstadoAsignacionSolicitada.TXT_PENDIENTE);
		
		AsignacionCodigoAsignadoMNC nuevoRegistro = new AsignacionCodigoAsignadoMNC();
		nuevoRegistro.setMnc(mncSeleccionado);
		nuevoRegistro.setMsinCompletos(this.usarMSINCompletos ? MSIN_COMPLETOS_VALOR_SI : MSIN_COMPLETOS_VALOR_NO);
		nuevoRegistro.setMsinCantidad(this.usarMSINCompletos ? CANTIDAD_MAXIMA_MSIN : this.msinCantidad);
		nuevoRegistro.setMsinInicio(RANGO_INICIO_MSIN);
		nuevoRegistro.setMsinFin(this.generaRangoFinalMSIN());
		nuevoRegistro.setEstatus(estatus);
		nuevoRegistro.setSolicitudAsignacion(this.solicitud);

		listaPreseleccionCodigosAsignados.add(nuevoRegistro);

		//3.- Limpiamos los filtros
		this.limpiar();
	}

	/**
	 * Método para eliminar un registro de la tabla de MNC Solicitados
	 */
	public void eliminarRegistroPreseleccion() {

		for (AsignacionCodigoAsignadoMNC registro : listaPreseleccionCodigosAsignados) {

			if (registro.getMnc().equals(codigoAsignadoEliminar.getMnc())) {
				listaPreseleccionCodigosAsignados.remove(codigoAsignadoEliminar);
				break;
			}
		}
	}

	/**
	 * Método para mandar llamar la ventana de oficios
	 */
	public void generaOficio() {
        try {
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud(solicitud);
            generadorOficiosBean.cargaOficio();
            
            // Mostramos la modal.
            RequestContext context = RequestContext.getCurrentInstance();
            context.execute("PF('modalOficioTramite3').show()");
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
	
	/**
	 * Método para agregar en la tabla de resumen los códigos capturados
	 */
	public void agregarAsignacionCodigoAsignadoMNC() {

		//1.- Validaciones para que no este vacia la tabla
		if (listaPreseleccionCodigosAsignados.isEmpty()) {
			MensajesBean.addWarningMsg(MSG_ID, "Debe haber agregado al menos un código de red móvil en la tabla de MNC Solicitado", "");
			return;
		}

		//2.- Validaciones para no agregar el mismo MNC
		for (AsignacionCodigoAsignadoMNC nuevo : listaPreseleccionCodigosAsignados) {
			
			for (AsignacionCodigoAsignadoMNC asignado : listaResumenCodigosAsignados) {
				
				if (nuevo.getMnc().equals(asignado.getMnc())) {
					MensajesBean.addWarningMsg(MSG_ID, 
							"Ya existe el MNC "+asignado.getMnc().getId().getIdMNC() + " en la lista de la tabla de resumen", "");
					return;
				}
			} 
		}

		//3.- Agregamos el registro o los registros a la tabla de resumen
		for (AsignacionCodigoAsignadoMNC registro : listaPreseleccionCodigosAsignados) {

			registro.setFechaAsignacion(FechasUtils.getFechaHoy());
			listaResumenCodigosAsignados.add(registro);
		}
		
		//4.- Limpiamos la tabla de MNC Solicitados
		listaPreseleccionCodigosAsignados.clear();
		
		//5.- Habilitamos los botones de guardar
		if (!listaResumenCodigosAsignados.isEmpty()) {
			this.salvarHabilitado = true;
		}
	}

	/**
     * Método invocado al pulsar sobre el botón 'Guardar'.
     */
    public void guardarCambiosManual() {
        // Guardamos los cambios realizados en la solicitud.
        if (this.guardarCambios()) {
            // Mensaje de información al usuario.
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
        }
    }

    /**
     * Método que se manda llamar al dar clic en el botón de aplicar asignación
     */
    public void asignarCodigos() {

    	if (listaResumenCodigosAsignados.isEmpty()) {
    		MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.error.almenosUna"), "");
            return;
    	}

    	boolean resultado = (this.guardarCambios() && this.aplicarAsignaciones());

    	if (resultado) {

        	//Mandamos mensaje de éxito
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.asignar")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");

        } else {

        	MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.error.aplicar"), "");
        }
    }

    /**
     * Método para eliminar un registro de una asignación de código de la solicitud
     */
    public void eliminarAsignacion() {

    	try {
    		
	    	for (AsignacionCodigoAsignadoMNC asignado : listaResumenCodigosAsignados) {
	
	    		if (asignado.getMnc().equals(codigoAsignadoEliminar.getMnc())) {
	 
	    			listaResumenCodigosAsignados.remove(asignado);
	    			break;
	    		}
			}

	    	solicitud.setAsignacionesSolicitadas(listaResumenCodigosAsignados);
	    	//this.mncFacade.saveSolicitudAsignacion(solicitud);
	    	
	    	if (listaResumenCodigosAsignados.isEmpty()) {
	    		this.salvarHabilitado = false;
	    	}
	
	    	//Mandamos mensaje de éxito
	        StringBuffer sBuf = new StringBuffer();
	        sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.eliminar")).append(" ");
	        sBuf.append(solicitud.getId());
	        MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");

    	} catch (Exception e) {
    		LOGGER.error("",e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Método que genera la lista de sugerencias que se le presenta al usuario en la ventana de sugerir
     */
    public void generarSugerenciasCantidadMSIN() throws Exception {

    	this.listaSugerenciasCantidadesMSIN = mncFacade.obtenerSugerenciasCantidadMsinParaAsignar(
    					tipoMNCSeleccionado, mncSeleccionado, solicitud.getProveedorSolicitante().getId());
    }

    /**
     * Método que carga la información seleccionada en el campo de cantidad de MSIN
     */
    public void cargarCantidadMSINSugerida(SelectEvent event) {

    	DetalleConsultaSugerenciaAsignacionMNC registro = (DetalleConsultaSugerenciaAsignacionMNC)event.getObject();
    	this.msinCantidad = registro.getCantidadMSIN();
    }

    /**
     * Método que se manda llamar en el botón de Generar análisis el cual
     * crea un reporte en excel con la información del PST Solicitante en 
     * relación a sus MNC Asignados.
     */
    public StreamedContent getReporteAnalisisAsignacionMNC() throws Exception {

    	//1.- Obtenemos el reporte
    	InputStream stream = mncFacade.generarReporteDeAnalisisDeAsignacion(solicitud.getProveedorSolicitante());

    	//2.- Generamos el nombre del reporte
    	Calendar fechaActual = Calendar.getInstance();
    	String nombreDocumento = "ANALISIS_ASIGNACION_MNC_";
    	nombreDocumento = nombreDocumento.concat(solicitud.getProveedorSolicitante().getNombreCorto().replace(" ", "_"));
    	nombreDocumento = nombreDocumento.concat("_").concat(Integer.toString(fechaActual.get(Calendar.DAY_OF_MONTH)))
                			.concat(Integer.toString(fechaActual.get(Calendar.MONTH) + 1))
                			.concat(Integer.toString(fechaActual.get(Calendar.YEAR)));
    	nombreDocumento = nombreDocumento.concat(".xlsx");

    	//3.- Cerramos el stream
    	stream.close();

    	LOGGER.debug("Nombre reporte generado: {}", nombreDocumento);

    	return new DefaultStreamedContent(stream,
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", nombreDocumento);
    }

	/**
	 * Método para cargar la información que viene desde la ventanilla electronica
	 */
	private void cargarInformacionSolicitudVE() {

		try {

	        // Cargamos los datos de ventanilla para cuando el valor es "SI" en MSIN Adicionales
			if (this.solicitud.getMsinAdicionales().equalsIgnoreCase(MSIN_ADICIONALES_VALOR_SI)) {

				//Primero buscamos cuantos MNC tiene incompletos
				List<MNC> mncIncompletosSolicitante = this.mncFacade.obtenerMNCIncompletosPorIdPSTAsignatario(this.solicitud.getProveedorSolicitante().getId());

				//Si hay 1 mnc incompleto nada mas para este proveedor, preseleccionamos la información (petición del usuario)
				if (mncIncompletosSolicitante.size() == 1) {

					MNC mncEncontrado = mncIncompletosSolicitante.get(0);
					
					//1.- TIPO ESTRUCTURA (necesitamos hacer una consulta para traer los datos que se preseleccionan)
					this.tipoEstructuraSeleccionada = MNC.getEstructuraMNCbyIdMNC(mncEncontrado.getId().getIdMNC());
					this.tipoEstructuraDeshabilitada = true;
					
					//2.- TIPO DE MNC 
					this.tipoMNCSeleccionado = MNC_ASIGNADOS_INCOMPLETOS;
					this.tipoMNCdeshabilitado = true;
					
					//3.- MNC
					this.listaMNC = this.mncFacade.obtenerMNCIncompletosPorIdEstructura(this.tipoEstructuraSeleccionada.getIdEstructuraMnc());
					this.mncSeleccionado = mncEncontrado;
					this.mncdeshabilitado = true;

					//4.- MSIN ADICIONALES
					this.usarMSINAdicional = true;
					this.msinAdicionalDeshabilitado = true;
					this.msinUtilizados = String.valueOf(this.solicitud.getMsinUtilizados().intValue());
					this.msinNoUtilizados = String.valueOf(this.solicitud.getMsinNoUtilizados().intValue());
					this.msinPorcentajeUtilizados = String.valueOf(this.solicitud.getMsinPorcentajeUtilizados().intValue());
					this.msinUtilizadosDeshabilitados = true;
					this.msinNoUtilizadosDeshabilitado = true;
					this.msinPorcentajeUtilizadosDeshabilitados = true;

					//5.- MSIN COMPLETOS
					this.msinCompletosDeshabilitado = true;
					this.usarMSINCompletos = false;
					
					//6.- CANTIDAD MSIN
					this.msinCantidad = null;
					this.msinCantidadDeshabilitado = false;
					
				}

				//Si hay mas de 1 mnc incompleto nada mas para este proveedor, preseleccionamos algunos componentes 
				else {

					//1.- TIPO ESTRUCTURA (necesitamos hacer una consulta para traer los datos que se preseleccionan)
					this.tipoEstructuraSeleccionada = null;
					this.tipoEstructuraDeshabilitada = false;

					//2.- TIPO DE MNC 
					this.tipoMNCSeleccionado = MNC_ASIGNADOS_INCOMPLETOS;
					this.tipoMNCdeshabilitado = true;

					//3.- MNC
					this.listaMNC = new ArrayList<MNC>();
					this.mncSeleccionado = null;
					this.mncdeshabilitado = true;

					//4.- MSIN ADICIONALES
					this.usarMSINAdicional = true;
					this.msinAdicionalDeshabilitado = true;
					this.msinUtilizados = String.valueOf(this.solicitud.getMsinUtilizados().intValue());
					this.msinNoUtilizados = String.valueOf(this.solicitud.getMsinNoUtilizados().intValue());
					this.msinPorcentajeUtilizados = String.valueOf(this.solicitud.getMsinPorcentajeUtilizados().intValue());
					this.msinUtilizadosDeshabilitados = true;
					this.msinNoUtilizadosDeshabilitado = true;
					this.msinPorcentajeUtilizadosDeshabilitados = true;

					//5.- MSIN COMPLETOS
					this.msinCompletosDeshabilitado = true;
					this.usarMSINCompletos = false;
					
					//6.- CANTIDAD MSIN
					this.msinCantidad = null;
					this.msinCantidadDeshabilitado = false;
				}
	
			} else if (this.solicitud.getMsinAdicionales().equalsIgnoreCase(MSIN_ADICIONALES_VALOR_NO)) {
				
				//1.- TIPO ESTRUCTURA
				this.tipoEstructuraSeleccionada = null;
				this.tipoEstructuraDeshabilitada = false;
				
				//2.- TIPO DE MNC 
				this.tipoMNCSeleccionado = MNC_NUEVOS_COMPLETOS;
				this.tipoMNCdeshabilitado = true;
				
				//3.- MNC
				this.listaMNC = new ArrayList<MNC>();
				this.mncSeleccionado = null;
				this.mncdeshabilitado = true;
				
				//4.- MSIN ADICIONALES
				this.usarMSINAdicional = false;
				this.msinAdicionalDeshabilitado = true;
				this.msinUtilizados = null;
				this.msinNoUtilizados = null;
				this.msinPorcentajeUtilizados = null;
				this.msinUtilizadosDeshabilitados = true;
				this.msinNoUtilizadosDeshabilitado = true;
				this.msinPorcentajeUtilizadosDeshabilitados = true;

				//5.- MSIN COMPLETOS
				this.msinCompletosDeshabilitado = true;
				this.usarMSINCompletos = false;

				//6.- CANTIDAD MSIN
				this.msinCantidad = null;
				this.msinCantidadDeshabilitado = true;
			}
	
	        //Alerta para avisar al usuario con que valor viene la solicitud
	        MensajesBean.addInfoMsg(MSG_ID, "La solicitud viene con el valor '"+this.solicitud.getMsinAdicionales()+"' en MSIN Adicionales", "");

		} catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, "Hubo un error al cargar la información proveniente de la solicitud de ventanilla electrónica");
        }
	}

	/**
	 * Método para validar los datos que se van a agregar en la tabla de MNC Solicitados
	 * @return boolean: si es true no puede avanzar, si es false continua
	 */
	private boolean validarDatosAgregar() {
		
		boolean respuesta = false;

		if (this.tipoEstructuraSeleccionada == null) {
			MensajesBean.addWarningMsg(
					MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.validacion.estructurarequerida"), "");
			return true;
		}
		
		if (this.tipoMNCSeleccionado == null) {
			MensajesBean.addWarningMsg(
					MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.validacion.tipomncrequerido"), "");
			return true;
		}

		if (this.mncSeleccionado == null) {
			MensajesBean.addWarningMsg(
					MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.validacion.mncrequerido"), "");
			return true;
		}

		for (AsignacionCodigoAsignadoMNC nuevoMNC : listaPreseleccionCodigosAsignados) {
			
			if (nuevoMNC.getMnc().equals(this.mncSeleccionado)) {
				MensajesBean.addWarningMsg(MSG_ID, 
				"Ya existe el MNC "+this.mncSeleccionado.getId().getIdMNC() + " en la lista de MNC solicitados", "");
				return true;
			}
		}

		if (this.usarMSINAdicional) {
			
			if (this.msinUtilizados == null || this.msinUtilizados.isEmpty() || this.msinUtilizados.equals("0")) {
				MensajesBean.addWarningMsg(
						MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.validacion.numeromsinutilizadosrequerido"), "");
				return true;
			}
			
			if (this.msinNoUtilizados == null || this.msinNoUtilizados.isEmpty() || this.msinNoUtilizados.equals("0")) {
				MensajesBean.addWarningMsg(
						MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.validacion.numeromsinnoutilizadosrequerido"), "");
				return true;
			}
			
			if (this.msinPorcentajeUtilizados == null || this.msinPorcentajeUtilizados.isEmpty() || this.msinPorcentajeUtilizados.equals("0")) {
				MensajesBean.addWarningMsg(
						MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.validacion.porcentajemsinutilizadosrequerido"), "");
				return true;
			}
			
		}

		if (!this.usarMSINCompletos) {
			
			if (this.msinCantidad == null || this.msinCantidad.isEmpty() || this.msinCantidad.equals("0")) {
				MensajesBean.addWarningMsg(
						MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.validacion.cantidadrequerida"), "");
				return true;
			}

			if (this.tipoMNCSeleccionado.equalsIgnoreCase(MNC_ASIGNADOS_INCOMPLETOS)) {
				
				String msinFinalActual = this.mncSeleccionado.getRangoMNC().getMsinFin();
				BigInteger msinCantidadActual = new BigInteger(msinFinalActual).add(new BigInteger("1")); //sumamos uno para que de la cantidad real
				BigInteger msinCantidadNueva = new BigInteger(this.msinCantidad);
				BigInteger suma = msinCantidadActual.add(msinCantidadNueva);

				if (suma.compareTo(new BigInteger(CANTIDAD_MAXIMA_MSIN)) > 0) {
					MensajesBean.addWarningMsg(
							MSG_ID, MensajesBean.getTextoResource("asignacion.mnc.tab.analisis.validacion.cantidadsuperada"), "");
					return true;
				}

			}
		}

		return respuesta;
	}

	/**
	 * Método para generar el rango/msin final para el rango MNC dependiendo de los datos capturados por el usuario
	 * @return
	 */
	private String generaRangoFinalMSIN() {

		if (this.usarMSINCompletos) {
			
			return RANGO_FIN_MSIN;
			
		} else {
			
			if (this.tipoMNCSeleccionado.equalsIgnoreCase(MNC_ASIGNADOS_INCOMPLETOS)) {
				
				String msinFinalActual = this.mncSeleccionado.getRangoMNC().getMsinFin();
				BigInteger msinRangoActual = new BigInteger(msinFinalActual);
				BigInteger msinCantidadNueva = new BigInteger(this.msinCantidad);
				BigInteger suma = msinRangoActual.add(msinCantidadNueva);
				
				return StringUtils.leftPad(suma.toString(), 9, '0');
				
			} else {
				
				BigInteger msinCantidadNueva = new BigInteger(this.msinCantidad).subtract(new BigInteger("1")); //quitamos uno para convertir en rango
				String msinCantidadNuevaString = msinCantidadNueva.toString();
				return StringUtils.leftPad(msinCantidadNuevaString, 9, '0');
				
			}
		}
	}

	/**
     * Guarda los cambios realizados hasta el momento en el trámite/solicitud.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {

    	try {

            //1.- Guardamos los cambios y generamos los nuevos registros
            solicitud.setAsignacionesSolicitadas(listaResumenCodigosAsignados);
            solicitud = mncFacade.saveSolicitudAsignacion(solicitud);

            //2.- Actualizamos la solicitud para todos los tabs
            this.getWizard().setSolicitud(solicitud);

            return true;

    	} catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }

    	return false;
    }

    /**
     * Aplica las asignaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las asignaciones.
     */
    private boolean aplicarAsignaciones() {

    	try {
    		
    		//1.- Agreamos valores de asignación por defecto
            if (solicitud.getFechaAsignacion() == null) {
            	solicitud.setFechaAsignacion(FechasUtils.getFechaHoy());
            }

    		//2.- Aplicamos la asignaciones solicitadas y generación de rangos.
    		SolicitudAsignacionMNC solAsig = mncFacade.applyAsignacionesSolicitadas(solicitud);
 
    		//3.- Asociamos la nueva instancia de solicitud al Wizard
            this.getWizard().setSolicitud(solAsig);

            //4.- Una vez persistidas las asignaciones rehacemos la tabla de resumen para que todas
            // tengan el id ya generado
            solicitud = solAsig;
            listaResumenCodigosAsignados.clear();
            listaResumenCodigosAsignados.addAll(solicitud.getAsignacionesSolicitadas());

            return true;
    		
    	} catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {

        	if (e.getMessage().contains("NUEVO_ASIGNATARIO")) {
        		String[] mensajeArreglo = e.getMessage().split("\\|");
        		MensajesBean.addErrorMsg(MSG_ID, "El código de red móvil "+mensajeArreglo[1]+ 
        				" ya no se encuenta asignado al solicitante, actualmente esta con " + mensajeArreglo[2] + " favor de revisar la información.", "");
        	} else if (e.getMessage().contains("CAMBIO_ESTATUS")) {
        		String[] mensajeArreglo = e.getMessage().split("\\|");
        		MensajesBean.addErrorMsg(MSG_ID, "El código de red móvil "+mensajeArreglo[1]+ 
        				" se ha modificado a estatus " + mensajeArreglo[2] + " por lo que no es posible asignarlo.", "");
        	} else {
        		LOGGER.error("Error inesperado", e);
                MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        	}

        }

        return false;
    }

    /**
     * Aplica las liberaciones seleccionadas por el usuario.
     * @return True si se han aplicado correctamente las liberaciones.
     */
    private boolean aplicarLiberacionesAlcambioDePestania() {

    	try {

    		//1.- Agreamos valores de asignación por defecto
            if (solicitud.getFechaAsignacion() == null) {
            	solicitud.setFechaAsignacion(FechasUtils.getFechaHoy());
            }

    		//2.- Aplicamos la asignaciones solicitadas y generación de rangos.
    		SolicitudAsignacionMNC solAsig = 
    				mncFacade.applyAsignacionesSolicitadasYActualizaEstatusSolicitud(solicitud);
 
    		//3.- Asociamos la nueva instancia de solicitud al Wizard
            this.getWizard().setSolicitud(solAsig);

            return true;
    		
    	} catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
        } catch (Exception e) {
        	
        	if (e.getMessage().contains("NUEVO_ASIGNATARIO")) {
        		String[] mensajeArreglo = e.getMessage().split("\\|");
        		MensajesBean.addErrorMsg(MSG_ID, "El código de red móvil "+mensajeArreglo[1]+ 
        				" ya no se encuenta asignado al solicitante, actualmente esta con " + mensajeArreglo[2] + " favor de revisar la información.", "");
        	} else if (e.getMessage().contains("CAMBIO_ESTATUS")) {
        		String[] mensajeArreglo = e.getMessage().split("\\|");
        		MensajesBean.addErrorMsg(MSG_ID, "El código de red móvil "+mensajeArreglo[1]+ 
        				" se ha modificado a estatus " + mensajeArreglo[2] + " por lo que no es posible asignarlo.", "");
        	}
        	
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }

        return false;
    }

	/**
	 * @return the solicitud
	 */
	public SolicitudAsignacionMNC getSolicitud() {
		return solicitud;
	}

	/**
	 * @return the listaTiposEstructura
	 */
	public List<EstructuraMNC> getListaTiposEstructura() {
		return listaTiposEstructura;
	}

	/**
	 * @return the tipoEstructuraSeleccionada
	 */
	public EstructuraMNC getTipoEstructuraSeleccionada() {
		return tipoEstructuraSeleccionada;
	}

	/**
	 * @param tipoEstructuraSeleccionada the tipoEstructuraSeleccionada to set
	 */
	public void setTipoEstructuraSeleccionada(EstructuraMNC tipoEstructuraSeleccionada) {
		this.tipoEstructuraSeleccionada = tipoEstructuraSeleccionada;
	}

	/**
	 * @return the tipoMNCSeleccionado
	 */
	public String getTipoMNCSeleccionado() {
		return tipoMNCSeleccionado;
	}

	/**
	 * @param tipoMNCSeleccionado the tipoMNCSeleccionado to set
	 */
	public void setTipoMNCSeleccionado(String tipoMNCSeleccionado) {
		this.tipoMNCSeleccionado = tipoMNCSeleccionado;
	}

	/**
	 * @return the tipoMNCdeshabilitado
	 */
	public boolean isTipoMNCdeshabilitado() {
		return tipoMNCdeshabilitado;
	}

	/**
	 * @param tipoMNCdeshabilitado the tipoMNCdeshabilitado to set
	 */
	public void setTipoMNCdeshabilitado(boolean tipoMNCdeshabilitado) {
		this.tipoMNCdeshabilitado = tipoMNCdeshabilitado;
	}


	/**
	 * @return the listaMNC
	 */
	public List<MNC> getListaMNC() {
		return listaMNC;
	}

	/**
	 * @return the mncSeleccionado
	 */
	public MNC getMncSeleccionado() {
		return mncSeleccionado;
	}

	/**
	 * @param mncSeleccionado the mncSeleccionado to set
	 */
	public void setMncSeleccionado(MNC mncSeleccionado) {
		this.mncSeleccionado = mncSeleccionado;
	}

	/**
	 * @return the mncdeshabilitado
	 */
	public boolean isMncdeshabilitado() {
		return mncdeshabilitado;
	}

	/**
	 * @param mncdeshabilitado the mncdeshabilitado to set
	 */
	public void setMncdeshabilitado(boolean mncdeshabilitado) {
		this.mncdeshabilitado = mncdeshabilitado;
	}

	/**
	 * @return the usarMSINAdicional
	 */
	public boolean isUsarMSINAdicional() {
		return usarMSINAdicional;
	}

	/**
	 * @param usarMSINAdicional the usarMSINAdicional to set
	 */
	public void setUsarMSINAdicional(boolean usarMSINAdicional) {
		this.usarMSINAdicional = usarMSINAdicional;
	}

	/**
	 * @return the msinAdicionalDeshabilitado
	 */
	public boolean isMsinAdicionalDeshabilitado() {
		return msinAdicionalDeshabilitado;
	}

	/**
	 * @param msinAdicionalDeshabilitado the msinAdicionalDeshabilitado to set
	 */
	public void setMsinAdicionalDeshabilitado(boolean msinAdicionalDeshabilitado) {
		this.msinAdicionalDeshabilitado = msinAdicionalDeshabilitado;
	}

	/**
	 * @return the msinUtilizados
	 */
	public String getMsinUtilizados() {
		return msinUtilizados;
	}

	/**
	 * @param msinUtilizados the msinUtilizados to set
	 */
	public void setMsinUtilizados(String msinUtilizados) {
		this.msinUtilizados = msinUtilizados;
	}

	/**
	 * @return the msinNoUtilizados
	 */
	public String getMsinNoUtilizados() {
		return msinNoUtilizados;
	}

	/**
	 * @param msinNoUtilizados the msinNoUtilizados to set
	 */
	public void setMsinNoUtilizados(String msinNoUtilizados) {
		this.msinNoUtilizados = msinNoUtilizados;
	}

	/**
	 * @return the msinPorcentajeUtilizados
	 */
	public String getMsinPorcentajeUtilizados() {
		return msinPorcentajeUtilizados;
	}

	/**
	 * @param msinPorcentajeUtilizados the msinPorcentajeUtilizados to set
	 */
	public void setMsinPorcentajeUtilizados(String msinPorcentajeUtilizados) {
		this.msinPorcentajeUtilizados = msinPorcentajeUtilizados;
	}

	/**
	 * @return the usarMSINCompletos
	 */
	public boolean isUsarMSINCompletos() {
		return usarMSINCompletos;
	}

	/**
	 * @param usarMSINCompletos the usarMSINCompletos to set
	 */
	public void setUsarMSINCompletos(boolean usarMSINCompletos) {
		this.usarMSINCompletos = usarMSINCompletos;
	}

	/**
	 * @return the msinCompletosDeshabilitado
	 */
	public boolean isMsinCompletosDeshabilitado() {
		return msinCompletosDeshabilitado;
	}

	/**
	 * @param msinCompletosDeshabilitado the msinCompletosDeshabilitado to set
	 */
	public void setMsinCompletosDeshabilitado(boolean msinCompletosDeshabilitado) {
		this.msinCompletosDeshabilitado = msinCompletosDeshabilitado;
	}

	/**
	 * @return the msinCantidad
	 */
	public String getMsinCantidad() {
		return msinCantidad;
	}

	/**
	 * @param msinCantidad the msinCantidad to set
	 */
	public void setMsinCantidad(String msinCantidad) {
		this.msinCantidad = msinCantidad;
	}

	/**
	 * @return the msinUtilizadosDeshabilitados
	 */
	public boolean isMsinUtilizadosDeshabilitados() {
		return msinUtilizadosDeshabilitados;
	}

	/**
	 * @param msinUtilizadosDeshabilitados the msinUtilizadosDeshabilitados to set
	 */
	public void setMsinUtilizadosDeshabilitados(boolean msinUtilizadosDeshabilitados) {
		this.msinUtilizadosDeshabilitados = msinUtilizadosDeshabilitados;
	}

	/**
	 * @return the msinNoUtilizadosDeshabilitado
	 */
	public boolean isMsinNoUtilizadosDeshabilitado() {
		return msinNoUtilizadosDeshabilitado;
	}

	/**
	 * @param msinNoUtilizadosDeshabilitado the msinNoUtilizadosDeshabilitado to set
	 */
	public void setMsinNoUtilizadosDeshabilitado(boolean msinNoUtilizadosDeshabilitado) {
		this.msinNoUtilizadosDeshabilitado = msinNoUtilizadosDeshabilitado;
	}

	/**
	 * @return the msinPorcentajeUtilizadosDeshabilitados
	 */
	public boolean isMsinPorcentajeUtilizadosDeshabilitados() {
		return msinPorcentajeUtilizadosDeshabilitados;
	}

	/**
	 * @param msinPorcentajeUtilizadosDeshabilitados the msinPorcentajeUtilizadosDeshabilitados to set
	 */
	public void setMsinPorcentajeUtilizadosDeshabilitados(boolean msinPorcentajeUtilizadosDeshabilitados) {
		this.msinPorcentajeUtilizadosDeshabilitados = msinPorcentajeUtilizadosDeshabilitados;
	}

	/**
	 * @return the msinCantidadDeshabilitado
	 */
	public boolean isMsinCantidadDeshabilitado() {
		return msinCantidadDeshabilitado;
	}

	/**
	 * @param msinCantidadDeshabilitado the msinCantidadDeshabilitado to set
	 */
	public void setMsinCantidadDeshabilitado(boolean msinCantidadDeshabilitado) {
		this.msinCantidadDeshabilitado = msinCantidadDeshabilitado;
	}

	/**
	 * @return the tipoEstructuraDeshabilitada
	 */
	public boolean isTipoEstructuraDeshabilitada() {
		return tipoEstructuraDeshabilitada;
	}

	/**
	 * @param tipoEstructuraDeshabilitada the tipoEstructuraDeshabilitada to set
	 */
	public void setTipoEstructuraDeshabilitada(boolean tipoEstructuraDeshabilitada) {
		this.tipoEstructuraDeshabilitada = tipoEstructuraDeshabilitada;
	}

	/**
	 * @return the listaPreseleccionCodigosAsignados
	 */
	public List<AsignacionCodigoAsignadoMNC> getListaPreseleccionCodigosAsignados() {
		return listaPreseleccionCodigosAsignados;
	}

	/**
	 * @param listaPreseleccionCodigosAsignados the listaPreseleccionCodigosAsignados to set
	 */
	public void setListaPreseleccionCodigosAsignados(List<AsignacionCodigoAsignadoMNC> listaPreseleccionCodigosAsignados) {
		this.listaPreseleccionCodigosAsignados = listaPreseleccionCodigosAsignados;
	}

	/**
	 * @return the codigoAsignadoEliminar
	 */
	public AsignacionCodigoAsignadoMNC getCodigoAsignadoEliminar() {
		return codigoAsignadoEliminar;
	}

	/**
	 * @param codigoAsignadoEliminar the codigoAsignadoEliminar to set
	 */
	public void setCodigoAsignadoEliminar(AsignacionCodigoAsignadoMNC codigoAsignadoEliminar) {
		this.codigoAsignadoEliminar = codigoAsignadoEliminar;
	}

	/**
	 * @return the generadorOficiosBean
	 */
	public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}

	/**
	 * @param generadorOficiosBean the generadorOficiosBean to set
	 */
	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
	}

	/**
	 * @return the listaResumenCodigosAsignados
	 */
	public List<AsignacionCodigoAsignadoMNC> getListaResumenCodigosAsignados() {
		return listaResumenCodigosAsignados;
	}

	/**
	 * @return the salvarHabilitado
	 */
	public boolean isSalvarHabilitado() {
		return salvarHabilitado;
	}

	/**
	 * @return the listaSugerenciasCantidadesMSIN
	 */
	public List<DetalleConsultaSugerenciaAsignacionMNC> getListaSugerenciasCantidadesMSIN() {
		return listaSugerenciasCantidadesMSIN;
	}

	/**
	 * @param listaSugerenciasCantidadesMSIN the listaSugerenciasCantidadesMSIN to set
	 */
	public void setListaSugerenciasCantidadesMSIN(
			List<DetalleConsultaSugerenciaAsignacionMNC> listaSugerenciasCantidadesMSIN) {
		this.listaSugerenciasCantidadesMSIN = listaSugerenciasCantidadesMSIN;
	}

	/**
	 * @return the sugerenciaSeleccionada
	 */
	public DetalleConsultaSugerenciaAsignacionMNC getSugerenciaSeleccionada() {
		return sugerenciaSeleccionada;
	}

	/**
	 * @param sugerenciaSeleccionada the sugerenciaSeleccionada to set
	 */
	public void setSugerenciaSeleccionada(DetalleConsultaSugerenciaAsignacionMNC sugerenciaSeleccionada) {
		this.sugerenciaSeleccionada = sugerenciaSeleccionada;
	}

}
