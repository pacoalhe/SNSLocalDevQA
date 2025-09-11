package mx.ift.sns.web.backend.ac.oficios;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.primefaces.context.RequestContext;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.constants.OficiosConstant;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.OficioBlob;
import mx.ift.sns.modelo.oficios.Plantilla;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.OficioSeleccionado;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.oficios.ParametrosOficio;
import mx.ift.sns.negocio.semaforo.ISemaforoService;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;

@ManagedBean(name = "generadorOficiosBean")
@ViewScoped
public class GeneradorOficiosBean implements Serializable {

	/**
	 * serial Version.
	 */
	private static final long serialVersionUID = 1L;

	/** Logger. */
	private static final Logger log = LoggerFactory.getLogger(GeneradorOficiosBean.class);

	/** Id del mensajes Genera Oficio. */
	private static final String MSG_GO_ID = "MSG_GenerarOficio";
	
    private static final String NEGATIVA = "NEGATIVA";

	private static final String DESECHAMIENTO = "DESECHAMIENTO";

	private static final String PREVENCION = "PREVENCION";

	/** Solicitud con la información del oficio. */
	private Solicitud solicitud;
	
	private OficioSeleccionado oficioSeleccionadotemporal;
	/** Uid del usuario en sesión. */
    private String uid;
	
	/** Usuario en sesión **/
    private Usuario user;

	/** Fecha de Oficio. */
	private Date fechaOficio;

	/** Fecha Solictud de la Prorroga seleccionada */
	private Date fechaSolicitudProrroga;

	/** Prefijo del número de oficio. */
	private String prefijo;

	/** Número de oficio. */
	private String numOficio;

	/** Año de oficio. */
	private String anio;

	/** Fecha de Inicio de Utilización. */
	private Date fechaIniUtilizacion;

	/** Lista de tipos de destinatario. */
	private List<TipoDestinatario> listaDestinatarios;

	/** Tipo de Destinatario Seleccionado. */
	private TipoDestinatario destinatarioSeleccionado;

	/** Indica si el botón de generar oficio está disponible. */
	private boolean generarDisponible = false;

	/** Indica si el botón de descargar oficio está disponible. */
	private boolean descargaDisponible = false;

	/** Indica si el botón de cargar oficio está disponible. */
	private boolean cargaDisponible = false;

	/** Indica si el botón de actualizar oficio está disponible. */
	private boolean actualizarDisponible = false;

	/** Fichero seleccionado para actualizar. */
	private UploadedFile ficheroSubido = null;

	/** Oficio generado. */
	private Oficio oficioGenerado = null;

	/** Dias para aplicacion de la solicitud. */
	private Integer diasAplicacion = 20;

	/** Tamaño máximo de fichero para plantillas. */
	private String plantillaMaxSize = "";

	/**
	 * Lista de tipos de oficio disponibles para el tipo de destinatario
	 * seleccionado.
	 */
	private List<TipoDestinatario> listaOficiosDisponibles;

	/** Oficio seleccionado para generar. */
	private TipoDestinatario oficioSeleccionado;

	/** Ruta del fichero seleccionado para actualizar la plantilla. */
	private String pathFichero = "";

	/** Contenedor de tipos de destinatario. */
	private HashMap<String, TipoDestinatario> tiposDest;

	/** Indica el oficio de Proveedor Solicitante. */
	private boolean oficioPSTSolicitante = false;

	/** Indica el oficio de Prevencion. */
	private boolean oficioPrevencion = false;

	/** Indica el oficio de Desechamiento. */
	private boolean oficioDesechamiento = false;

	/** Indica el oficio de Solicitud Respuesta Prorroga. */
	private boolean oficioRespuestaProrroga = false;

	/** Indica el oficio de Solicitud Respuesta Desistimiento. */
	private boolean oficioRespuestaDesistimiento = false;

	/** Indica el oficio de Negativa. */
	private boolean oficioNegativa = false;

	/** Indica el oficio de Aviso PST. */
	private boolean oficioAvisoPST = false;

	/** Indica el destinatario Proveedor Solicitante. */
	private boolean destinatarioSolicitante = false;

	/** Indica el destinatario Resto de Proveedores. */
	private boolean destinatarioRestoPST = false;

	/** Indica el destinatario Entidad Gubernamental. */
	private boolean destinatarioEntidadGubernamental = false;

	/** Indica el destinatario Unidad de Cumplimiento. */
	private boolean destinatarioUnidadCumplimiento = false;

	/** Indica si la ventana se esta llamando desde la consulta de tramites de VE */
	private boolean consultaCargaTramitesVE = false;
	
	/** Número de oficio del PST Solicitante. */
    private String numOficioPstSolicitante = "";

	/**
	 * Indica el estatus que tuvo el registro de la solicitud en la pantalla de
	 * carga de tramites
	 */
	private String estatusCargaTramitesVE;

	private boolean verificarOficioPrevencion=false;
	
    /** Indica que el oficio en curso es un trámite de Asignación. */
    private boolean oficioAsignacionCommon = false;
	
	/** Servicio de oficios. */
	@EJB(mappedName = "OficiosService")
	private IOficiosService oficiosService;

	/** Servicio de Solicitudes. */
	@EJB(mappedName = "SolicitudesService")
	private ISolicitudesService solicitudService;

	/** Servicio de parametros. */
	@EJB(mappedName = "ParametrosService")
	private IParametrosService parametrosService;
	
	/** Servicio de oficios. */
	@EJB(mappedName = "SemaforoService")
	private ISemaforoService semaforoService;
	
	@EJB(mappedName = "CalendarioService")
	private ICalendarioService calendarioService;
	
	/** Servicio de oficios. */
	@EJB(mappedName = "NumeracionGeograficaService")
	private INumeracionGeograficaService numeracionNacionalService;
	
	/** Servicio de BitacoraService. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;

    /** Servicio de UsuarioService. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;

	/** Servicio de Parámetros. */
    @EJB(mappedName = "ParametrosService")
	private IParametrosService paramService;
    
	@PostConstruct
	public void init() {
		log.debug("Inicia el proceso de Generacion de Oficios de Tramites SNS!");
		
		ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpSession session = (HttpSession) ec.getSession(false);
        uid = (String) session.getAttribute("uid");
        user = usuariosService.findUsuario(uid);
	}

	/** Default Constructor. */
	public GeneradorOficiosBean() {
	}

	/** Carga Valores iniciales del Oficio. */
	public void cargaOficio() {
		try {
			log.debug("Inicia carga de datos para generar Oficios!");
			prefijo = parametrosService.getParamByName(Parametro.PREFIJO);
			anio = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
			diasAplicacion = 20;
			oficioAsignacionCommon = false;

			// Opciones de Oficios a generar.
			tiposDest = new HashMap<String, TipoDestinatario>();
			tiposDest.put(TipoDestinatario.PST_SOLICITANTE,
					oficiosService.getTipoDestinatarioByCdg(TipoDestinatario.PST_SOLICITANTE));
			tiposDest.put(TipoDestinatario.AVISO_PST,
					oficiosService.getTipoDestinatarioByCdg(TipoDestinatario.AVISO_PST));
			tiposDest.put(TipoDestinatario.DESECHAMIENTO,
					oficiosService.getTipoDestinatarioByCdg(TipoDestinatario.DESECHAMIENTO));
			tiposDest.put(TipoDestinatario.RESPUESTA_SOL_PRORROGA,
					oficiosService.getTipoDestinatarioByCdg(TipoDestinatario.RESPUESTA_SOL_PRORROGA));
			tiposDest.put(TipoDestinatario.RESPUESTA_SOL_DESISTIMIENTO,
					oficiosService.getTipoDestinatarioByCdg(TipoDestinatario.RESPUESTA_SOL_DESISTIMIENTO));
			tiposDest.put(TipoDestinatario.PREVENCION,
					oficiosService.getTipoDestinatarioByCdg(TipoDestinatario.PREVENCION));
			tiposDest.put(TipoDestinatario.NEGATIVA,
					oficiosService.getTipoDestinatarioByCdg(TipoDestinatario.NEGATIVA));

			listaDestinatarios = new ArrayList<TipoDestinatario>();

			listaOficiosDisponibles = new ArrayList<TipoDestinatario>();

			/* Tamaño máximo de fichero para plantillas. */
			plantillaMaxSize = parametrosService.getParamByName(Parametro.FICH_OFICIO_SIZE);

		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_GO_ID, Errores.ERROR_0004);
			log.debug("No fue posible realizar le generacion del Oficio!");
		}
	}

	/** Selector 'Dirigido a'. */
	public void seleccionDestinatario() {
		try {

			destinatarioSolicitante = destinatarioSeleccionado.getCdg().equals(TipoDestinatario.PST_SOLICITANTE);
			//destinatarioRestoPST = destinatarioSeleccionado.getCdg().equals(TipoDestinatario.RESTO_PST);
			destinatarioEntidadGubernamental = destinatarioSeleccionado.getCdg()
					.equals(TipoDestinatario.ENTIDAD_GUBERNAMENTAL);
			destinatarioUnidadCumplimiento = destinatarioSeleccionado.getCdg()
					.equals(TipoDestinatario.UNIDAD_CUMPLIMIENTO);

			getListaOficiosDisponibles();

			/* Se obliga a seleccionar el oficio. */
			oficioSeleccionado = null;
			this.seleccionOficio();

		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_GO_ID, Errores.ERROR_0004);
		}
	}

	/** Selector 'Oficio a generar'. */
	public void seleccionOficio() {
		try {

			if (oficioSeleccionado != null) {
			

				// cargaSolicitud();

				// Oficio específico para tipo Resolucion Solicitante.
				oficioPSTSolicitante = (oficioSeleccionado.getCdg()
						.equals(TipoDestinatario.PST_SOLICITANTE));

				// Oficio específico para tipo Desechamiento.
				oficioDesechamiento = oficioSeleccionado.getCdg().equals(TipoDestinatario.DESECHAMIENTO);

				// Oficio específico para tipo Prevencion.
				oficioPrevencion = oficioSeleccionado.getCdg().equals(TipoDestinatario.PREVENCION);
				if(oficioPrevencion) {
					diasAplicacion = 5;
				}else {
					diasAplicacion = 20;
				}
				// Oficio específico para tipo Respuesta Prorroga.
				oficioRespuestaProrroga = oficioSeleccionado.getCdg().equals(TipoDestinatario.RESPUESTA_SOL_PRORROGA);

				// Oficio específico para tipo Negativa.
				oficioNegativa = oficioSeleccionado.getCdg().equals(TipoDestinatario.NEGATIVA);

				// Oficio específico para tipo Aviso PST.
				oficioAvisoPST = oficioSeleccionado.getCdg().equals(TipoDestinatario.AVISO_PST);

				// Oficio específico para tipo Respuesta Desistimiento.
				oficioRespuestaDesistimiento = oficioSeleccionado.getCdg()
						.equals(TipoDestinatario.RESPUESTA_SOL_DESISTIMIENTO);


				// Cargamos el Oficio de BBDD
				if((destinatarioRestoPST && oficioAvisoPST)) {
					oficioGenerado = oficiosService.getOficio(solicitud.getId(), oficioSeleccionado.getCdg());
				}else if (destinatarioSolicitante && oficioPSTSolicitante) {
					oficioGenerado = oficiosService.getOficio(solicitud.getId(), destinatarioSeleccionado.getCdg());
				}else {
					oficioGenerado = oficiosService.getOficio(solicitud.getId(), oficioSeleccionado.getCdg());
				}
				
				/* Si existe el oficio se actualiza */
				if (oficioGenerado != null) {
					fechaOficio = oficioGenerado.getFechaOficio();
					numOficio = procesarNumeroOficio(oficioGenerado.getNumOficio());

					/* Actualizamos las acciones disponibles. */
					descargaDisponible = true;
					actualizarDisponible = true;
					generarDisponible = false;

				} else {
					generarDisponible = true;
					descargaDisponible = false;
					actualizarDisponible = false;
				}
				
	            Oficio pstSolicitantePrevio = oficiosService.getOficio(this.solicitud.getId(), TipoDestinatario.PST_SOLICITANTE);
	            Oficio pstAvisoPST = oficiosService.getOficio(this.solicitud.getId(), TipoDestinatario.AVISO_PST);
	            boolean comprobarPstSolicitante=false;
            	boolean comprobarAvisoPST=true;

            	if(pstSolicitantePrevio!=null) {
            		if(pstSolicitantePrevio.getTipoDestinatario().getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
	    				comprobarPstSolicitante = true;
	    			}
	    		}
              	if(pstAvisoPST!=null) {
            		if(pstAvisoPST.getTipoDestinatario().getCdg().equals(TipoDestinatario.AVISO_PST)) {
            			comprobarAvisoPST = false;
	    			}
	    		}
                if (oficioSeleccionado.getCdg().equals(TipoDestinatario.AVISO_PST) && comprobarPstSolicitante && comprobarAvisoPST){
    	            fechaOficio = pstSolicitantePrevio.getFechaOficio();
    	            numOficio = pstSolicitantePrevio.getNumOficio();
                    // Para el Resto de PST's el número de oficio se rellena automáticamente.
                    int numOficioInt = Integer.valueOf(this.procesarNumeroOficio(numOficio));
                    numOficio = String.valueOf(numOficioInt + 1);
                }  
				
				if(oficioPrevencion && oficioGenerado != null && verificarOficioPrevencion==false) {
				MensajesBean.addWarningMsg(MSG_GO_ID, "No es posible realizar más de una prevención para la solicitud: "
						+ solicitud.getTipoSolicitud().getDescripcion() + ", por lo que es necesario desechar la solicitud",
						"");
				}else {
					verificarOficioPrevencion=false;
				}
				

			} else {
				generarDisponible = false;
				descargaDisponible = false;
				actualizarDisponible = false;
				fechaOficio = null;
				numOficio = "";
				oficioGenerado = null;
				verificarOficioPrevencion=false;
			}

			/* Forzamos que vuelva a elegir un fichero para actualizar. */
			ficheroSubido = null;

		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_GO_ID, Errores.ERROR_0004);
		}
	}

	/** Botón 'Generar Oficio'. */
	public void generarOficio() {
		log.debug("Inicia generarOficio()...!");
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

		try {
			if (oficioSeleccionado == null) {
				return;
			}

			if (log.isDebugEnabled()) {
				StringBuffer sbTrace = new StringBuffer("Generación de Oficio.");
				sbTrace.append(" Tipo Solicitud: ").append(solicitud.getTipoSolicitud().getDescripcion());
				sbTrace.append(", Tipo Destinatario: ").append(oficioSeleccionado.getDescripcion());
				log.debug(sbTrace.toString());
			}

			boolean isOficioGenerado = false;

			// Carga Masiva Auto de V.E.
			if (consultaCargaTramitesVE) {
				// Generacion a un tipo de destinatario.
				if (destinatarioSolicitante) {
					// Generacion de un tipo de oficio.
					if (oficioNegativa) {
						if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.EN_TRAMITE)) {
						//En caso de ejecutar en el sistema en día inhábil se debe recorrer la fecha de hoy a la próxima hábil
						Date fechaHabil = recorreFechaInhabil(new Date());
						solicitud.setFechaNegativa(fechaHabil);
						estatusCargaTramitesVE = OficiosConstant.ERRORES_TRAMITE;
						isOficioGenerado = this.generarOficioPstSolicitanteErrores();
						}else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "La solicitud:  "
									+ solicitud.getTipoSolicitud().getDescripcion() + " no puede cambiarse a estatus de Negativa debido a que no se encuentra En Trámite.",
									"");
						}
					}else if (oficioPrevencion){
						//Se busca la configuración del semáforo para el trámite
						CalculoDiasSemaforo calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(solicitud.getTipoSolicitud());
						if (calculoSemaforo != null) {
							Integer diasPrevencion = calculoSemaforo.getConfiguraSemaforo().getDiasLimitePrevencion();
														
							//Se valida que el oficio se pueda generar, para ello la solicitud debe estar "Con Errores" 
							//y la fecha actual no debe ser mayor a la de registro de solicitud más los días para poder prevenir
							if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.ERRORES_TRAMITE)) {
								if (solicitud.getFechaRespuestaPrevencion() == null) {
									
									//Se procede a llamar al método para calcular la fecha límite considerando los días inhábiles
									Date fechaLimite = calculaFechaLimite(diasPrevencion, solicitud.getFechaSolicitud());
									
									log.debug("Fecha límite para prevenir ::::::::::: " + fechaLimite.toString());
									
									//En caso de ejecutar en el sistema en día inhábil se debe recorrer la fecha de hoy a la próxima hábil
									Date fechaHabil = recorreFechaInhabil(new Date());
									
									Date todayDate = new Date();
									
									Date getFechaSolicitudf = solicitud.getFechaSolicitud();
									Date fechaLimitef = fechaLimite;

									String fechasolicitudformat = sdf.format(getFechaSolicitudf);
									String fechaLimiteformat = sdf.format(fechaLimitef);
									
									if (todayDate.before(fechaLimite) || fechasolicitudformat.equals(fechaLimiteformat)) {

										solicitud.setFechaPrevencion(fechaHabil);
										estatusCargaTramitesVE = OficiosConstant.ERRORES_TRAMITE;
										
										isOficioGenerado = this.generarOficioPstSolicitanteErrores();
									}else {
										MensajesBean.addWarningMsg(MSG_GO_ID, "Su solicitud:  "
												+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prevenida, debido a que ha rebasado la fecha máxima para realizar la prevención: " + sdf.format(fechaLimite),
												"");
									}
								} else {
									MensajesBean.addWarningMsg(MSG_GO_ID, "Su solicitud:  "
											+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prevenida, debido a que ya realizó previamente dicho proceso y ha sido desahogada la prevención, en caso de encontrar inconsistencias de favor deseche la solicitud.",
											"");
								}
							} else {
								MensajesBean.addWarningMsg(MSG_GO_ID, "Su solicitud:  "
										+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prevenida, debido a que no esta en el estatus Con Errores.",
										"");
							}
						} else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "Su Tramite:  "
									+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prevenido debido a que no tiene un semáforo configurado.",
									"");
						}
						
					} else if (oficioDesechamiento) {
						if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.EN_TRAMITE) ||
								solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.PREVENCION) ||
								solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.PRORROGA)){
						estatusCargaTramitesVE = OficiosConstant.ERRORES_TRAMITE;
						solicitud.setFechaDesechamiento(new Date());
						isOficioGenerado = this.generarOficioPstSolicitanteErrores();
						} else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "La solicitud:  "
									+ solicitud.getTipoSolicitud().getDescripcion() + " solo se puede desechar si tiene un estatus de \"En Trámite\" \"Prevenido\" o \"Con Prórroga\".",
									"");
						}
					} else if (oficioRespuestaProrroga) {
						MensajesBean.addWarningMsg(MSG_GO_ID, "No se puede generar el oficio de respuesta a prórroga desde este módulo, realice dicho proceso desde el módulo del trámite correspondiente.",
								"");
					} else if (oficioPSTSolicitante) {
						MensajesBean.addWarningMsg(MSG_GO_ID, "No se puede generar el oficio de resolución desde este módulo, realice dicho proceso desde el módulo del trámite correspondiente.",
								"");
					} else if (oficioAvisoPST) {
						MensajesBean.addWarningMsg(MSG_GO_ID, "No se puede generar el oficio de avisos al PST desde este módulo, realice dicho proceso desde el módulo del trámite correspondiente.",
								"");
					} else if (oficioRespuestaDesistimiento) {
						Date fechaHabil = recorreFechaInhabil(new Date());
						solicitud.setFechaDesistimiento(fechaHabil);
						this.actualizaEstadoSolicitud();
						MensajesBean.addInfoMsg(MSG_GO_ID,
								"La solicitud:  " + solicitud.getTipoSolicitud().getDescripcion()
										+ " se ha actualizado al estado de \"Desistida\".",
								"");
					}
				} else if (destinatarioRestoPST) {
					if (oficioAvisoPST) {
						// Cargamos el número de oficio del PST Solicitante si ya está generado.
			            if (!StringUtils.isEmpty(solicitud.getNumOficioSolicitante())) {
			                numOficioPstSolicitante = solicitud.getNumOficioSolicitante();
			            }
						if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.TERMINADO)
								&& (!StringUtils.isEmpty(numOficioPstSolicitante))) {
							isOficioGenerado = this.generarOficioRestoPSTs();
						}else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "No se puede generar el oficio de avisos al PST desde este módulo, realice dicho proceso desde el módulo del trámite correspondiente.",
									"");
						}
					}

				} else if (destinatarioEntidadGubernamental) {
					MensajesBean.addWarningMsg(MSG_GO_ID, "No se puede generar el oficio de aviso a Entidad Gubernamental desde este módulo, realice dicho proceso desde el módulo del trámite correspondiente.",
							"");

				} else if (destinatarioUnidadCumplimiento) {
					MensajesBean.addWarningMsg(MSG_GO_ID, "No se puede generar el oficio aviso a la Unidad de Cumplimiento desde este módulo, realice dicho proceso desde el módulo del trámite correspondiente.",
							"");
				}

				// Tamites SNS.
			} else {
				// Generacion por tipo de destinatario.
				if (destinatarioSolicitante) {
					// Generacion por tipo de oficio. Solo genera oficio si existe su plantilla
					// correspondiente.
					if (!oficioPSTSolicitante && solicitud.getIdTramiteControl() == null) {
						MensajesBean.addErrorMsg(MSG_GO_ID,
								"No se puede generar el oficio seleccionado para la solicitud debido a que el trámite no proviene de la Ventanilla Electrónica.",
								"");
					}else if (oficioPSTSolicitante) {
						if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.TERMINADO)) {
							isOficioGenerado = this.generarOficioPstSolicitante();
						}else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "No se puede generar el oficio de Resolución debido a que la solicitud no está en estatus Terminada.",
									"");
						}

					} else if (oficioNegativa) {
						if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.EN_TRAMITE)) {
							//En caso de ejecutar en el sistema en día inhábil se debe recorrer la fecha de hoy a la próxima hábil
							Date fechaHabil = recorreFechaInhabil(new Date());
							
							solicitud.setFechaNegativa(fechaHabil);
							estatusCargaTramitesVE = OficiosConstant.ERRORES_TRAMITE;
							isOficioGenerado = this.generarOficioPstSolicitanteErrores();
							//isOficioGenerado = this.generarOficioPstSolicitante();
						}else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "La solicitud:  "
									+ solicitud.getTipoSolicitud().getDescripcion() + " no puede cambiarse a estatus de Negativa debido a que no se encuentra En Trámite.",
									"");
						}

					} else if (oficioRespuestaProrroga && solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.PREVENCION)) {
						CalculoDiasSemaforo calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(solicitud.getTipoSolicitud());
						if (calculoSemaforo != null) {
							Integer diasProrroga = calculoSemaforo.getConfiguraSemaforo().getDiasLimiteProrroga();
														
							if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.PREVENCION)) {
								//Se procede a llamar al método para calcular la fecha límite considerando los días inhábiles
								Date fechaLimite = calculaFechaLimite(diasProrroga, solicitud.getFechaPrevencion());
								
								log.debug("Fecha límite para prórrogar ::::::::::: " + fechaLimite.toString());
								
								//En caso de ejecutar en el sistema en día inhábil se debe recorrer la fecha de hoy a la próxima hábil
								Date fechaHabil = recorreFechaInhabil(new Date());

								Date todayDate = new Date();
								
								Date getFechaPrevencionf = solicitud.getFechaPrevencion();
								Date fechaLimitef = fechaLimite;

								String fechaprevencionformat = sdf.format(getFechaPrevencionf);
								String fechaLimiteformat = sdf.format(fechaLimitef);
								
								if (todayDate.before(fechaLimite) || fechaprevencionformat.equals(fechaLimiteformat)) {

									solicitud.setFechaSolicitudProrroga(fechaHabil);
									isOficioGenerado = this.generarOficioPstSolicitante();
								}else {
									MensajesBean.addWarningMsg(MSG_GO_ID, "Su solicitud:  "
											+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prórrogada, debido a que ha rebasado la fecha máxima para solicitar la prórroga: " + sdf.format(fechaLimite),
											"");
								}
							}else {
								MensajesBean.addWarningMsg(MSG_GO_ID, "Su solicitud:  "
										+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prórrogada, debido a que no está en el estatus Prevenido.",
										"");
							}
						}else{
							MensajesBean.addWarningMsg(MSG_GO_ID, "Su Tramite:  "
									+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prórrogada debido a que no tiene un semáforo configurado.",
									"");
						}

					} else if (oficioDesechamiento) {
						if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.EN_TRAMITE) ||
								solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.PREVENCION) ||
									solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.PRORROGA)) {
							//isOficioGenerado = this.generarOficioPstSolicitante();
							estatusCargaTramitesVE = OficiosConstant.ERRORES_TRAMITE;
							solicitud.setFechaDesechamiento(new Date());
							isOficioGenerado = this.generarOficioPstSolicitanteErrores();
						} else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "La solicitud:  "
									+ solicitud.getTipoSolicitud().getDescripcion() + " solo se puede desechar si tiene un estatus de \"En Trámite\" \"Prevenido\" o \"Con Prórroga\".",
									"");
						}

					} else if (oficioRespuestaDesistimiento) {
						if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.EN_TRAMITE)) {
							//En caso de ejecutar en el sistema en día inhábil se debe recorrer la fecha de hoy a la próxima hábil
							Date fechaHabil = recorreFechaInhabil(new Date());
							solicitud.setFechaDesistimiento(fechaHabil);
							this.actualizaEstadoSolicitud();
							MensajesBean.addInfoMsg(MSG_GO_ID,
									"La solicitud:  " + solicitud.getTipoSolicitud().getDescripcion()
											+ " se ha actualizado al estado de \"Desistida\".",
									"");
						}

					} else if (oficioPrevencion) {
						//Se busca la configuración del semáforo para el trámite
						CalculoDiasSemaforo calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(solicitud.getTipoSolicitud());
						if (calculoSemaforo != null) {
							Integer diasPrevencion = calculoSemaforo.getConfiguraSemaforo().getDiasLimitePrevencion();
														
							//Se valida que el oficio se pueda generar, para ello la solicitud debe estar "En Trámite" 
							//y la fecha actual no debe ser mayor a la de registro de solicitud más los días para poder prevenir
							if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.EN_TRAMITE)) {
								if (solicitud.getFechaRespuestaPrevencion() == null) {
									
									//Se procede a llamar al método para calcular la fecha límite considerando los días inhábiles
									Date fechaLimite = calculaFechaLimite(diasPrevencion, solicitud.getFechaSolicitud());
									
									log.debug("Fecha límite para prevenir ::::::::::: " + fechaLimite.toString());
									
									//En caso de ejecutar en el sistema en día inhábil se debe recorrer la fecha de hoy a la próxima hábil
									Date fechaHabil = recorreFechaInhabil(new Date());
									
									Date todayDate = new Date();
									
									Date getFechaSolicitudf = solicitud.getFechaSolicitud();
									Date fechaLimitef = fechaLimite;

									String fechasolicitudformat = sdf.format(getFechaSolicitudf);
									String fechaLimiteformat = sdf.format(fechaLimitef);
									
									if (todayDate.before(fechaLimite) || fechasolicitudformat.equals(fechaLimiteformat)) {

										solicitud.setFechaPrevencion(fechaHabil);
										estatusCargaTramitesVE = OficiosConstant.ERRORES_TRAMITE;
										isOficioGenerado = this.generarOficioPstSolicitanteErrores();
										//isOficioGenerado = this.generarOficioPstSolicitante();
									}else {
										MensajesBean.addWarningMsg(MSG_GO_ID, "Su solicitud:  "
												+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prevenida, debido a que ha rebasado la fecha máxima para realizar la prevención: " + sdf.format(fechaLimite),
												"");
									}
								} else {
									MensajesBean.addWarningMsg(MSG_GO_ID, "Su solicitud:  "
											+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prevenida, debido a que ya realizó previamente dicho proceso y ha sido desahogada la prevención, en caso de encontrar inconsistencias de favor deseche la solicitud.",
											"");
								}
							} else {
								MensajesBean.addWarningMsg(MSG_GO_ID, "Su solicitud:  "
										+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prevenida, debido a que no esta en el estatus En Trámite.",
										"");
							}
						} else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "Su Tramite:  "
									+ solicitud.getTipoSolicitud().getDescripcion() + " no puede ser prevenido debido a que no tiene un semáforo configurado.",
									"");
						}
					}

				} else if (destinatarioRestoPST) {
					if (oficioAvisoPST) {
						// Cargamos el número de oficio del PST Solicitante si ya está generado.
			            if (!StringUtils.isEmpty(solicitud.getNumOficioSolicitante())) {
			                numOficioPstSolicitante = solicitud.getNumOficioSolicitante();
			            }
			            boolean pstSolicitanteProcesado=false;
			    		List<Oficio> oficeList = oficiosService.getOficiosBySolicitud(solicitud.getId());	
			    		for(Oficio o : oficeList) {
			    			if(o.getTipoDestinatario().getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
			    				pstSolicitanteProcesado = true;
			    			}
			    		}
						if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.TERMINADO)
								&& (!StringUtils.isEmpty(numOficioPstSolicitante) && pstSolicitanteProcesado) ) {
							isOficioGenerado = this.generarOficioRestoPSTs();
						}else {
							MensajesBean.addWarningMsg(MSG_GO_ID, "No se puede generar el oficio de Aviso a los PST debido a que la solicitud no está en estatus Terminada, adicionalmente para generar este oficio previamente tuvo que haber sido procesado el oficio de respuesta al solicitante.",
									"");
						}
					}

				} else if (destinatarioEntidadGubernamental) {
					if (oficioPSTSolicitante || oficioDesechamiento || oficioRespuestaProrroga) {
						isOficioGenerado = this.generarOficioEntidadGubernamental();
					}

				} else if (destinatarioUnidadCumplimiento) {
					isOficioGenerado = this.generarOficioUnidadCumplimiento();
				}
			}

			/* Al generar el documento blob tambien se persiste el oficio. */
			if (isOficioGenerado) {

				/* Actualizamos los botones del formulario y la instancia del oficio. */
				this.seleccionOficio();
			}
		} catch (RegistroModificadoException rme) {
			MensajesBean.addErrorMsg("Generacion de Oficios", Errores.ERROR_0015);
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_GO_ID, Errores.ERROR_0004);
		}
	}

	/** Generar a PST Solicitante con errores en carga masiva. Unico caso. */
	public boolean generarOficioPstSolicitanteErrores() throws Exception {
		log.debug("Inicia generarOficioPstSolicitanteErrores()...!");
		oficioSeleccionadotemporal = new OficioSeleccionado();
		boolean isGenerar = false;
		ParametrosOficio params = new ParametrosOficio();

		/* Número de Oficio compuesto para la generacion del documento. */
		StringBuffer sbNumOficio = new StringBuffer();
		sbNumOficio.append(prefijo).append("/").append(numOficio).append("/").append(anio);

		Oficio oficioPrevio = oficiosService.getOficio(solicitud.getId(), oficioSeleccionado.getCdg());
		/*
		 * Si no existe un Oficio previo se genera, si ya existe entonces se actualiza.
		 */
		if (oficioPrevio == null) {
			
			if(oficioPrevencion) {
				verificarOficioPrevencion=true;
			}
			
			/* Comprobamos que no exista el número de oficio en carga masiva. */
			if (oficiosService.existeNumeroOficio(sbNumOficio.toString())) {
				MensajesBean.addErrorMsg(MSG_GO_ID,
						"El número de oficio " + sbNumOficio.toString() + " ya existe para otro oficio de su trámite .",
						"");
			} else {
								
				if(oficioPrevencion) {
					oficioSeleccionadotemporal.setOficioSeleccionadoTemporal(PREVENCION);
				}else if (oficioDesechamiento){
					oficioSeleccionadotemporal.setOficioSeleccionadoTemporal(DESECHAMIENTO);
					Oficio oficioNumOficio= oficiosService.getOficio(solicitud.getId(), TipoDestinatario.PREVENCION);
					oficioSeleccionadotemporal.setReq(oficioNumOficio != null ? oficioNumOficio.getNumOficio() :  "");
					if(oficioNumOficio!=null) {
					if(!oficioNumOficio.getFechaOficio().equals(null)) {
						oficioSeleccionadotemporal.setFechaOficioGenerado(oficioNumOficio.getFechaOficio());
					}else {
						oficioSeleccionadotemporal.setFechaOficioGenerado(null);
					}
					}
				}else if (oficioNegativa){
					oficioSeleccionadotemporal.setOficioSeleccionadoTemporal(NEGATIVA);
				}else {
					oficioSeleccionadotemporal.setOficioSeleccionadoTemporal("NO APLICA");
				}
		        log.info("tipoOficiotipoOficiotipoOficiotipoOficiotipoOficiotipoOficio"+oficioSeleccionadotemporal.getOficioSeleccionadoTemporal());

				try {
				if(oficioSeleccionadotemporal.getOficioSeleccionadoTemporal().equals(PREVENCION) || oficioSeleccionadotemporal.getOficioSeleccionadoTemporal().equals(DESECHAMIENTO)
						|| oficioSeleccionadotemporal.getOficioSeleccionadoTemporal().equals(NEGATIVA))
				oficioSeleccionadotemporal.setTramite(paramService.getTramiteByTipoSolicitud(solicitud.getTipoSolicitud().getCdg(),oficioSeleccionadotemporal.getOficioSeleccionadoTemporal()));
				oficioSeleccionadotemporal.setNumeral(paramService.getNumeralByTipoSolicitud(solicitud.getTipoSolicitud().getCdg(),oficioSeleccionadotemporal.getOficioSeleccionadoTemporal()));
				oficioSeleccionadotemporal.setPlan(paramService.getPlanByTipoSolicitud(solicitud.getTipoSolicitud().getCdg(),oficioSeleccionadotemporal.getOficioSeleccionadoTemporal()));
				}catch (Exception ex) {
					log.info("no existe informacion en ComplementoPlantilla"+ex);
				}				
				
				params.setOficioSeleccionado(oficioSeleccionadotemporal);
				params.setSolicitud(solicitud);
				params.setFechaOficio(fechaOficio);
				params.setNumOficio(sbNumOficio.toString());
				params.setTipoDestinatario(oficioSeleccionado);
				params.setOficioCargaMasiva(true);

				clasificacionArchivo(params);

				/* Creamos el documento y persistimos el blob. */
				// oficioGenerado = oficiosService.creaOficioComun(params);

				Plantilla plantillaCA = oficiosService.getPlantillaCargaMasiva(params.getSolicitud().getTipoSolicitud(),
						params.getTipoDestinatario());

				if (plantillaCA != null) {

					oficioGenerado = oficiosService.creaOficioErrores(params);

					OficioBlob oficioBlob = new OficioBlob();
					oficioBlob = oficiosService.getOficioBlob(oficioGenerado.getIdOficioBlob());

					if (oficioBlob != null) {
						oficioPrevio = datosOficioNuevo(sbNumOficio, oficioBlob);

						oficioGenerado = oficiosService.saveOficio(oficioPrevio);

						/* Al generar el oficio se actualiza el estado de la solicitud. */
						if (estatusCargaTramitesVE != null
								&& estatusCargaTramitesVE.equals(OficiosConstant.ERRORES_TRAMITE)) {
							// solicitudService.actualizaEstatusSolicitud(solicitud);
							actualizaEstadoSolicitud();
						}

						MensajesBean.addInfoMsg(MSG_GO_ID,
								oficioSeleccionado.getDescripcion() + " generado: " + oficioGenerado.getNumOficio(),
								"");
					}

					isGenerar = true;
				} else {
					MensajesBean.addWarningMsg(MSG_GO_ID,
							"No existe la Plantilla para Oficio: " + oficioSeleccionado.getDescripcion()
									+ ", Destinatario: " + destinatarioSeleccionado.getDescripcion(),
							"");

					isGenerar = false;
				}
			}

		} else {
			datosOficioExistente(params, oficioPrevio);
			clasificacionArchivo(params);

			/* Actualizamos el Oficio. */
			// oficioGenerado = oficiosService.actualizarOficioComun(params);
			oficioGenerado = oficiosService.actualizarOficioErrores(params);

			MensajesBean.addInfoMsg(MSG_GO_ID,
					oficioSeleccionado.getDescripcion() + " actualizado: " + oficioGenerado.getNumOficio(), "");
			isGenerar = true;
		}
		oficioSeleccionadotemporal=null;
		return isGenerar;
	}

	/** Generar a PST Solicitante para direfentes oficios. */
	public boolean generarOficioPstSolicitante() throws Exception {
		log.debug("Inicia generarOficioPstSolicitante()...!");
		boolean isGenerar = false;
		ParametrosOficio params = new ParametrosOficio();

		/* Número de Oficio compuesto para la generacion del documento. */
		StringBuffer sbNumOficio = new StringBuffer();
		sbNumOficio.append(prefijo).append("/").append(numOficio).append("/").append(anio);

		Oficio oficioPrevio;
		
		if ((destinatarioSolicitante && oficioPSTSolicitante)) {
			oficioPrevio = oficiosService.getOficio(solicitud.getId(), destinatarioSeleccionado.getCdg());
		}else {
			oficioPrevio = oficiosService.getOficio(solicitud.getId(), oficioSeleccionado.getCdg());
		}
		/*
		 * Si no existe un Oficio previo se genera, si ya existe entonces se actualiza.
		 */
		if (oficioPrevio == null) {
			log.debug("SIN OFICIO PREVIO ..................!");

			/* Comprobamos que no exista el número de oficio en carga masiva. */
			if (oficiosService.existeNumeroOficio(sbNumOficio.toString())) {
				MensajesBean.addErrorMsg(MSG_GO_ID,
						"El número de oficio " + sbNumOficio.toString() + " ya existe para otro oficio.",
						"");
			} else {

				params.setSolicitud(solicitud);
				params.setFechaOficio(fechaOficio);
				params.setNumOficio(sbNumOficio.toString());
				params.setTipoDestinatario(oficioSeleccionado);
				params.setEsVentanillaElectronica(solicitud.getIdTramiteControl() != null && solicitud.getIdTramiteControl().intValue() != 0 ? true:false);

				clasificacionArchivo(params);

				/* Creamos el documento y persistimos el blob. */
				oficioGenerado = oficiosService.creaOficioComun(params);

				OficioBlob oficioBlob = new OficioBlob();
				oficioBlob = oficiosService.getOficioBlob(oficioGenerado.getIdOficioBlob());

				
				
				if (oficioBlob != null) {
					oficioPrevio = datosOficioNuevo(sbNumOficio, oficioBlob);

					oficioGenerado = oficiosService.saveOficio(oficioPrevio);

					/* Al generar el oficio se actualiza el estado de la solicitud. */
					actualizaEstadoSolicitud();

					MensajesBean.addInfoMsg(MSG_GO_ID,
							oficioSeleccionado.getDescripcion() + " generado: " + oficioGenerado.getNumOficio(), "");
				}
	            if (oficioSeleccionado.getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
	                solicitud.setNumOficioSolicitante(oficioGenerado.getNumOficio());
	            }
				   // Agregamos el oficio a la solicitud. El oficio y el blob se guardan al guardar la solicitud.
	            solicitud.addOficio(oficioGenerado);
	            solicitudService.saveOrUpdateSolicitud(solicitud);
				isGenerar = true;
			}

		} else {
			log.debug("HAY UN OFICIO PREVIO ..................!");
			datosOficioExistente(params, oficioPrevio);
			clasificacionArchivo(params);

			/* Actualizamos el Oficio. */
			oficioGenerado = oficiosService.actualizarOficioComun(params);

			MensajesBean.addInfoMsg(MSG_GO_ID,
					oficioSeleccionado.getDescripcion() + " actualizado: " + oficioGenerado.getNumOficio(), "");
			isGenerar = true;
		}

		return isGenerar;
	}

	/** Oficio Resto de PST's. */
	public boolean generarOficioRestoPSTs() throws Exception {
	     // Resultado del proceso.
	     boolean generarOk = false;
		
       /* if (!StringUtils.isEmpty(numOficioPstSolicitante)) {
            // Para el Resto de PST's el número de oficio se rellena automáticamente.
            int numOficioInt = Integer.valueOf(this.procesarNumeroOficio(numOficioPstSolicitante));
            numOficio = String.valueOf(numOficioInt + 1);
        } else {
            numOficio = "";
        }*/

        ParametrosOficio params = new ParametrosOficio();

        Oficio oficioPrevio = oficiosService.getOficio(this.solicitud.getId(), destinatarioSeleccionado.getCdg());
        if (oficioPrevio == null) {
            // Número de Oficio Completo
            StringBuffer sbNumOfi = new StringBuffer();
            sbNumOfi.append(prefijo).append("/").append(numOficio).append("/").append(anio);
            // Comprobamos que no exista el número de oficio para otros trámites
            if (oficiosService.existeNumeroOficio(sbNumOfi.toString())) {

                MensajesBean.addErrorMsg(MSG_GO_ID, "El número de oficio " + sbNumOfi.toString()
                        + " ya existe para otro trámite.", "");
                return false;
            }

            params.setNumOficio(sbNumOfi.toString());
            params.setSolicitud(solicitud);
            params.setTipoDestinatario(oficioSeleccionado);
            params.setFechaOficio(fechaOficio);
			params.setEsVentanillaElectronica(solicitud.getIdTramiteControl() != null && solicitud.getIdTramiteControl().intValue() != 0 ? true:false);

            // Creamos el Oficio
            oficioGenerado = oficiosService.crearOficio(params);
            MensajesBean.addInfoMsg(MSG_GO_ID,
                    oficioSeleccionado.getDescripcion() + " generado: " + oficioGenerado.getNumOficio(), "");

            // Agregamos el oficio a la solicitud. El oficio y el blob se guardan al guardar la solicitud.
            solicitud.addOficio(oficioGenerado);
            if (oficioSeleccionado.getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
                solicitud.setNumOficioSolicitante(oficioGenerado.getNumOficio());
            }
            generarOk = true;

        } else {
            // Número de Oficio Completo
            StringBuffer sbNumOfi = new StringBuffer();
            sbNumOfi.append(prefijo).append("/").append(numOficio).append("/").append(anio);
            // Validamos si se modifico el numero de oficio
            if (!oficioPrevio.getNumOficio().equalsIgnoreCase(sbNumOfi.toString())) {
                // Comprobamos que no exista el número de oficio para otros trámites
                if (oficiosService.existeNumeroOficio(sbNumOfi.toString())) {
                    MensajesBean.addErrorMsg(MSG_GO_ID, "El número de oficio " + sbNumOfi.toString()
                            + " ya existe para otro trámite.", "");
                    return false;
                } else {
                    oficioPrevio.setNumOficio(sbNumOfi.toString());
                }
            }
            oficioPrevio.setFechaOficio(fechaOficio);
            params.setSolicitud(solicitud);
            params.setOficio(oficioPrevio);
            params.setTipoDestinatario(oficioPrevio.getTipoDestinatario());
            params.setFechaOficio(fechaOficio);
            params.setNumOficio(sbNumOfi.toString());
			params.setEsVentanillaElectronica(solicitud.getIdTramiteControl() != null && solicitud.getIdTramiteControl().intValue() != 0 ? true:false);

            // Actualizamos el oficio
            oficioGenerado = oficiosService.actualizarOficio(params);
            // Actualizamos el oficio que va en la solicitud
            for (Oficio oficioPST : solicitud.getOficios()) {
                if (oficioPST.getId().equals(oficioGenerado.getId())) {
                    solicitud.removeOficio(oficioPST);
                    solicitud.addOficio(oficioGenerado);
                    break;
                }
            }
            MensajesBean.addInfoMsg(MSG_GO_ID,
                    oficioSeleccionado.getDescripcion() + " actualizado: " + oficioGenerado.getNumOficio(), "");
            generarOk = true;

        }

        return generarOk;
	}

	/** Oficio Entidad Gubernamental. */
	public boolean generarOficioEntidadGubernamental() throws Exception {
		log.debug("Inicia generarOficioEntidadGubernamental()...!");
		return false;
	}

	/** Oficio Unidad de Cumplimiento. */
	public boolean generarOficioUnidadCumplimiento() throws Exception {
		log.debug("Inicia generarOficioUnidadCumplimiento()...!");
		return false;
	}

	private void datosOficioExistente(ParametrosOficio params, Oficio oficioPrevio) {
		params.setSolicitud(solicitud);
		params.setOficio(oficioPrevio);
		params.setNumOficio(oficioPrevio.getNumOficio());
		params.setFechaOficio(oficioPrevio.getFechaOficio());
		params.setTipoDestinatario(oficioPrevio.getTipoDestinatario());
	}

	private Oficio datosOficioNuevo(StringBuffer sbNumOficio, OficioBlob oficioBlob) {
		Oficio nuevoOficio = new Oficio();
		nuevoOficio.setFechaOficio(fechaOficio);
		nuevoOficio.setNumOficio(sbNumOficio.toString());
		nuevoOficio.setTipoDestinatario(oficioSeleccionado);
		nuevoOficio.setIdOficioBlob(oficioBlob.getId());
		nuevoOficio.setSolicitud(solicitud);
		return nuevoOficio;
	}

	/**
	 * Metodo de seleccion de clasificacion archivistica en base al tipo de tramite.
	 * 
	 * @param params
	 */
	private void clasificacionArchivo(ParametrosOficio params) {
		ClasificacionArchivistica clasArch;		
		try {
			clasArch = numeracionNacionalService.getClasificacionArchivisticaByClaveTramite(solicitud.getTipoSolicitud().getCodigoTramite());
	        params.setClasificacionArchivo(clasArch.getClasificacion());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/** Actualiza el estado de la solicitud. */
	private void actualizaEstadoSolicitud() throws Exception {
		CatalogoSubmodulo submodulo = bitacoraService.findSubmoduloTramiteByTipoSolicitud(solicitud.getTipoSolicitud().getCdg());
		
		log.debug("Inicia actualizaEstadoEnTramite...!");
		Date currentDate = new Date();

		// Solicitud actual en Tramite e ingresa la fecha actual al estatus
		// afectado "En caso de que lo solicite el requerimiento".
		if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.EN_TRAMITE)) {
			if (oficioPrevencion) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.PREVENCION,
						currentDate);
				String mensaje = "Se efectúo la generación del oficio de prevención para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			} else if (oficioPSTSolicitante) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.TERMINADO,
						currentDate);
				
				String mensaje = "Se efectúo la generación del oficio de resolución para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			} else if (oficioNegativa) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.NEGATIVA,
						currentDate);
				
				String mensaje = "Se efectúo la generación del oficio de negativa para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			} else if (oficioRespuestaDesistimiento) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.DESISTIDA,
						currentDate);
				
				String mensaje = "Se efectúo la generación del desistimiento para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			} else if (oficioDesechamiento) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.DESECHADO,
						currentDate);
				
				String mensaje = "Se efectúo la generación del oficio de desechamiento para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			}

			// Solicitud actual con errores.
		} else if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.ERRORES_TRAMITE)) {
			if (oficioPrevencion) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.PREVENCION,
						currentDate);
				
				String mensaje = "Se efectúo la generación del oficio de prevención para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			} else if (oficioNegativa) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.NEGATIVA,
						currentDate);
				
				String mensaje = "Se efectúo la generación del oficio de negativa para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			} else if (oficioDesechamiento) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.DESECHADO,
						currentDate);
				
				String mensaje = "Se efectúo la generación del oficio de desechamiento para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			} else if (oficioRespuestaDesistimiento) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.DESISTIDA,
						currentDate);
				
				String mensaje = "Se efectúo la generación del desistimiento para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			}

			// Solicitud actual en Prevencion.
		} else if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.PREVENCION)) {
			if (oficioDesechamiento) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.DESECHADO,
						currentDate);
				
				String mensaje = "Se efectúo la generación del oficio de desechamiento para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			} else if (oficioRespuestaProrroga) {
				addFechaProrroga();
				
				String mensaje = "Se efectúo la generación del oficio de prórroga para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			}

			// Solicitud actual en Prorroga.
		} else if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.PRORROGA)) {
			if (oficioDesechamiento) {
				solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.DESECHADO,
						currentDate);
				
				String mensaje = "Se efectúo la generación del oficio de desechamiento para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
				bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
			}
		} else if (solicitud.getEstadoSolicitud().getCodigo().equals(OficiosConstant.TERMINADO)) {
			if (oficioPSTSolicitante) {
			solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.TERMINADO,
					currentDate);
			
			String mensaje = "Se efectúo la generación del oficio de resolución para el trámite con folio " + solicitud.getIdTramiteControl() + " del tipo " + solicitud.getTipoSolicitud().getDescripcion();
			bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), solicitud.getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
		}
		}
	}

	private void addFechaProrroga() {
		log.debug(
				"FECHA PRORROGA " + fechaSolicitudProrroga + " .....................................................!");
		solicitudService.actualizaEstadoBySolicitudStatus(solicitud.getId(), OficiosConstant.PRORROGA,
				fechaSolicitudProrroga);
	}

	/**
	 * Botón 'Descargar Oficio'.
	 * 
	 * @return StreamedContent Fichero a Descargar
	 */
	public StreamedContent getDescargarPlantilla() {
		try {
			if (oficioSeleccionado != null) {
				if (log.isDebugEnabled()) {
					StringBuffer sbTrace = new StringBuffer("Inicia Descarga de Oficio...");
					sbTrace.append(" Tipo Solicitud: ").append(solicitud.getTipoSolicitud().getDescripcion());
					sbTrace.append(", Tipo Destinatario: ").append(oficioSeleccionado.getDescripcion());
					sbTrace.append(", Solicitud: ").append(solicitud.getId());
					log.debug(sbTrace.toString());
				}

				OficioBlob oficioBlob = oficiosService.getOficioBlob(oficioGenerado.getIdOficioBlob());
				InputStream stream = new ByteArrayInputStream(oficioBlob.getDocumento());

				StringBuffer docName = new StringBuffer();
				if (oficioSeleccionado.getCdg().equals(TipoDestinatario.PREVENCION)) {
					docName.append("Oficio_").append(oficioGenerado.getNumOficio()).append(".docx");
				} else if (oficioSeleccionado.getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
					docName.append("Oficio_").append(oficioGenerado.getNumOficio()).append(".docx");
				} else if (oficioSeleccionado.getCdg().equals(TipoDestinatario.DESECHAMIENTO)) {
					docName.append("Oficio_").append(oficioGenerado.getNumOficio()).append(".docx");
				} else if (oficioSeleccionado.getCdg().equals(TipoDestinatario.NEGATIVA)) {
					docName.append("Oficio_").append(oficioGenerado.getNumOficio()).append(".docx");
				} else if (oficioSeleccionado.getCdg().equals(TipoDestinatario.AVISO_PST)) {
					docName.append("Oficio_").append(oficioGenerado.getNumOficio()).append(".docx");
				} else if (oficioSeleccionado.getCdg().equals(TipoDestinatario.RESPUESTA_SOL_PRORROGA)) {
					docName.append("Oficio_").append(oficioGenerado.getNumOficio()).append(".docx");
				}

				/* Word Mime Type. */
				String wordMimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
				StreamedContent downFile = new DefaultStreamedContent(stream, wordMimeType, docName.toString());

				return downFile;
			}
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_GO_ID, Errores.ERROR_0004);
		}
		return null;
	}

	/**
	 * Dado un Número de Oficio Compuesto lo parsea e inicializa.
	 * 
	 * @param numeroOficio Número de Oficio
	 * @return Devuelve el número de Oficio sin prefijo ni año.
	 */
	private String procesarNumeroOficio(String numeroOficio) {
		try {
			/* Número de Oficio. */
			String[] numOfiParts = numeroOficio.split("/");
			anio = numOfiParts[numOfiParts.length - 1];
			String num = numOfiParts[numOfiParts.length - 2];

			StringBuffer sb = new StringBuffer();
			for (int i = 0; i < (numOfiParts.length - 2); i++) {
				sb.append(numOfiParts[i]).append("/");
			}
			sb.replace(sb.length() - 1, sb.length(), "");

			prefijo = sb.toString();
			return num;
		} catch (Exception ex) {
			return "";
		}
	}

	/** Botón 'Actualizar'. */
	public void actualizaAction() {
		generarDisponible = false;
		descargaDisponible = false;
		actualizarDisponible = false;
		cargaDisponible = true;
	}

	/**
	 * Fichero seleccionado para actualizar el oficio.
	 * 
	 * @param event FileUploadEvent
	 */
	public void cargaArchivoAction(FileUploadEvent event) {
		try {
			if (log.isDebugEnabled()) {
				log.debug("Fichero seleccionado: " + event.getFile().getFileName());
			}

			ficheroSubido = (event.getFile());

			/* Fichero cargado. */
			StringBuilder sbFile = new StringBuilder();
			sbFile.append(ficheroSubido.getFileName()).append(" (").append(ficheroSubido.getSize());
			sbFile.append(" bytes)");
			pathFichero = sbFile.toString();

			/* Fichero cargado, se pudo actualizar. */
			MensajesBean.addInfoMsg("Generacion de Oficio", "Fichero cargado correctamente", "");
			actualizarDisponible = true;

		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_GO_ID, Errores.ERROR_0004);
			ficheroSubido = null;
			pathFichero = "";
		}
	}

	/**
	 * Método invocado al pulsar sobre el botón 'Guardar' para actualizar oficio.
	 */
	public void updateOficio() {
		try {
			if (ficheroSubido != null) {
				if (log.isDebugEnabled()) {
					StringBuffer sbTrace = new StringBuffer("Actualizar Oficio.");
					sbTrace.append(" Tipo Solicitud: ").append(solicitud.getTipoSolicitud().getDescripcion());
					sbTrace.append(", Tipo Destinatario: ").append(oficioSeleccionado.getDescripcion());
					sbTrace.append(", Solicitud: ").append(solicitud.getId());
					log.debug(sbTrace.toString());
				}

				/* Actualizamos el Documento. */
				OficioBlob oficioBlob = oficiosService.getOficioBlob(oficioGenerado.getIdOficioBlob());
				oficioBlob.setDocumento(ficheroSubido.getContents());
				oficiosService.saveOficioBlob(oficioBlob);

				/* Actualizamos el Oficio. */
				oficioGenerado.setFechaActualizacion(new Date());
				oficioGenerado = oficiosService.saveOficio(oficioGenerado);

				 if (oficioSeleccionado.getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
	                    MensajesBean.addInfoMsg(MSG_GO_ID, "PST solicitante actualizado:  " + oficioGenerado.getNumOficio() , "");
	                }else {
	    				MensajesBean.addInfoMsg("Generacion de Oficio",
	    						"Oficio " + oficioGenerado.getNumOficio() + " Actualizado", "");
	                }
				/* Actualizamos los componentes. */
				cargaDisponible = false;
				ficheroSubido = null;
				pathFichero = "";
				generarDisponible = false;
				descargaDisponible = true;
				actualizarDisponible = true;
			} else {
				MensajesBean.addErrorMsg("Generacion de Oficio",
						"Es necesario seleccionar un documento para actualizar", "");
			}
		} catch (Exception e) {
			log.error("Error inesperado", e);
			MensajesBean.addErrorMsg(MSG_GO_ID, Errores.ERROR_0004);
		}
	}

	public void limpiarOficio() {
		destinatarioSeleccionado = null;
		oficioSeleccionado = null;
		fechaOficio = null;
		fechaIniUtilizacion = null;
		tiposDest = null;
		listaDestinatarios = null;
		cargaDisponible = false;
		generarDisponible = false;
		descargaDisponible = false;
		actualizarDisponible = false;
		pathFichero = null;
		fechaSolicitudProrroga = null;
		RequestContext.getCurrentInstance().update("oficioForm");
	}

	/**
	 * Indica si la descarga de la plantilla esta disponible o no.
	 * 
	 * @return True si está habilitado
	 */
	public boolean isDescargaDisponible() {
		return descargaDisponible;
	}

	/**
	 * Indica si la descarga de la plantilla esta disponible o no.
	 * 
	 * @param descargaDisponible True si está habilitado
	 */
	public void setDescargaDisponible(boolean descargaDisponible) {
		this.descargaDisponible = descargaDisponible;
	}

	/**
	 * Indica si es el botón de actualización de oficio esta habilitado o no.
	 * 
	 * @return True si está habilitado
	 */
	public boolean isActualizarDisponible() {
		return actualizarDisponible;
	}

	/**
	 * Indica si es el botón de actualización de oficio esta habilitado o no.
	 * 
	 * @param actualizacionDisponible True si está habilitado
	 */
	public void setActualizarDisponible(boolean actualizarDisponible) {
		this.actualizarDisponible = actualizarDisponible;
	}

	/**
	 * Indica si la plantilla esta lista para ser cargada.
	 * 
	 * @return True si está habilitado
	 */
	public boolean isCargaDisponible() {
		return cargaDisponible;
	}

	/**
	 * Indica si la plantilla esta lista para ser cargada.
	 * 
	 * @param cargaDisponible True si está habilitado
	 */
	public void setCargaDisponible(boolean cargaDisponible) {
		this.cargaDisponible = cargaDisponible;
	}

	/**
	 * Indica si el botón 'Generar' esta habilitado o no.
	 * 
	 * @return True si está habilitado
	 */
	public boolean isGenerarDisponible() {
		return generarDisponible;
	}

	/**
	 * Indica si el botón 'Generar' esta habilitado o no.
	 * 
	 * @param generarDisponible True si está habilitado
	 */
	public void setGenerarDisponible(boolean generarDisponible) {
		this.generarDisponible = generarDisponible;
	}

	/**
	 * Fecha de Oficio.
	 * 
	 * @return Date
	 */
	public Date getFechaOficio() {
		return fechaOficio;
	}

	/**
	 * Fecha de Oficio.
	 * 
	 * @param fechaOficio Date
	 */
	public void setFechaOficio(Date fechaOficio) {
		this.fechaOficio = fechaOficio;
	}

	/**
	 * Prefijo del Oficio.
	 * 
	 * @return String
	 */
	public String getPrefijo() {
		return prefijo;
	}

	/**
	 * Prefijo del Oficio.
	 * 
	 * @param prefijo String
	 */
	public void setPrefijo(String prefijo) {
		this.prefijo = prefijo;
	}

	/**
	 * Número de Oficio Proveedor Solicitante.
	 * 
	 * @return String
	 */
	public String getNumOficio() {
		return numOficio;
	}

	/**
	 * Número de Oficio Proveedor Solicitante.
	 * 
	 * @param numOficio String
	 */
	public void setNumOficio(String numOficio) {
		this.numOficio = numOficio;
	}

	/**
	 * Año de Oficio.
	 * 
	 * @return String
	 */
	public String getAnio() {
		return anio;
	}

	/**
	 * Año de Oficio.
	 * 
	 * @param anio String
	 */
	public void setAnio(String anio) {
		this.anio = anio;
	}

	/**
	 * Fecha de Inicio de Utilización.
	 * 
	 * @return Date
	 */
	public Date getFechaIniUtilizacion() {
		return fechaIniUtilizacion;
	}

	/**
	 * Fecha Inicio de Utilizacion.
	 * 
	 * @param fechaIniUtilizacion Date
	 */
	public void setFechaIniUtilizacion(Date fechaIniUtilizacion) {
		this.fechaIniUtilizacion = fechaIniUtilizacion;
	}

	/**
	 * Destinatario seleccionado para la generación de documentos.
	 * 
	 * @return TipoDestinatario
	 */
	public TipoDestinatario getDestinatarioSeleccionado() {
		return destinatarioSeleccionado;
	}

	/**
	 * Destinatario seleccionado para la generación de documentos.
	 * 
	 * @param destinatarioSeleccionado TipoDestinatario
	 */
	public void setDestinatarioSeleccionado(TipoDestinatario destinatarioSeleccionado) {
		this.destinatarioSeleccionado = destinatarioSeleccionado;
	}

	/**
	 * Solicitud.
	 * 
	 * @return solicitud Solicitud
	 */
	public Solicitud getsolicitud() {
		return solicitud;
	}

	/**
	 * Solicitud.
	 * 
	 * @param solicitud Solicitud
	 */
	public void setsolicitud(Solicitud solicitud) {
		this.solicitud = solicitud;
	}

	/**
	 * @return Integer diasAplicacion.
	 */
	public Integer getDiasAplicacion() {
		return diasAplicacion;
	}

	/**
	 * @param diasAplicacion the diasAplicacion to set
	 */
	public void setDiasAplicacion(Integer diasAplicacion) {
		this.diasAplicacion = diasAplicacion;
	}

	/**
	 * Tamaño máximo de fichero para plantillas.
	 * 
	 * @return String
	 */
	public String getPlantillaMaxSize() {
		return plantillaMaxSize;
	}

	/**
	 * Lista de tipos de oficio disponibles para el tipo de destinatario
	 * seleccionado.
	 * 
	 * @return List<TipoDestinatario>
	 */
	public List<TipoDestinatario> getListaOficiosDisponibles() {
		if (destinatarioSeleccionado == null) {
			listaOficiosDisponibles = new ArrayList<>();
		} else {
			if (solicitud != null) {
				if (destinatarioSolicitante) {
					listaOficiosDisponibles.clear();
					//listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.PST_SOLICITANTE));
					listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.DESECHAMIENTO));
					//listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.RESPUESTA_SOL_PRORROGA));
					//listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.RESPUESTA_SOL_DESISTIMIENTO));
					listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.PREVENCION));
					listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.NEGATIVA));
				} else if (destinatarioRestoPST) {
					listaOficiosDisponibles.clear();
					listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.AVISO_PST));
				} else if (destinatarioEntidadGubernamental) {
					listaOficiosDisponibles.clear();
					listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.PST_SOLICITANTE));
					listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.DESECHAMIENTO));
					listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.RESPUESTA_SOL_PRORROGA));
					listaOficiosDisponibles.add(tiposDest.get(TipoDestinatario.RESPUESTA_SOL_DESISTIMIENTO));
				} else if (destinatarioUnidadCumplimiento) {
					listaOficiosDisponibles.clear();
					// agregar lista aqui.
				}
			}
		}

		return listaOficiosDisponibles;
	}
	
	//Método que devuelve el día límite + 1 a fin de validar que la fecha actual sea anterior a dicho día
	private Date calculaFechaLimite(Integer diasLimite, Date fechaInicial) throws ParseException {
		Calendar cal = Calendar.getInstance();
		fechaInicial = DateUtils.addDays(fechaInicial,0);
		cal.setTime(fechaInicial);
			while(cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
				cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY 
				|| calendarioService.diaInhabilExistente(fechaInicial)) 
			{
				fechaInicial = DateUtils.addDays(fechaInicial, 1); 
				cal.setTime(fechaInicial);
			}
		
		fechaInicial = DateUtils.addDays(fechaInicial, +1);  
															
		cal.setTime(fechaInicial);
		
		for (int i = 1; i <= diasLimite; i++) {	

			if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
					cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY 
					|| calendarioService.diaInhabilExistente(fechaInicial)) 
				{
					fechaInicial = DateUtils.addDays(fechaInicial, 1); 
					cal.setTime(fechaInicial);
					diasLimite++;
				}else {
					fechaInicial = DateUtils.addDays(fechaInicial, 1); 
					cal.setTime(fechaInicial);
				}
		}
		fechaInicial = DateUtils.addDays(fechaInicial, -1); 


	return fechaInicial;

	}
	
	//Método que devuelve el día dentro de una fecha hábil
	private Date recorreFechaInhabil(Date fechaInicial) throws ParseException {
		Boolean esInhabil = false;
		Calendar cal = Calendar.getInstance();
		cal.setTime(fechaInicial);
		
		if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY ||
                calendarioService.diaInhabilExistente(fechaInicial)) {
			esInhabil = true;
		}else {
			return fechaInicial;
		}
		
		while (esInhabil) {
			//Se agrega 1 día a la fecha y se vuelve a validar si es inhábil
			fechaInicial = DateUtils.addDays(fechaInicial, 1);
			cal.setTime(fechaInicial);
			
			//Se valida si la nueva fecha es un día del fin de semana o un día inhábil 
			if (cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY &&
                    cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY &&
                    !calendarioService.diaInhabilExistente(fechaInicial)) {
				esInhabil = false; 
			}
		}
		
		return fechaInicial;
	}

	/**
	 * Oficio seleccionado para generar.
	 * 
	 * @return TipoDestinatario
	 */
	public TipoDestinatario getoficioSeleccionado() {
		return oficioSeleccionado;
	}

	/**
	 * Oficio seleccionado para generar.
	 * 
	 * @param oficioSeleccionado TipoDestinatario
	 */
	public void setoficioSeleccionado(TipoDestinatario oficioSeleccionado) {
		this.oficioSeleccionado = oficioSeleccionado;
	}

	/**
	 * Ruta del fichero seleccionado para actualizar la plantilla.
	 * 
	 * @return String
	 */
	public String getPathFichero() {
		return pathFichero;
	}

	/**
	 * Ruta del fichero seleccionado para actualizar la plantilla.
	 * 
	 * @param pathFichero the pathFichero to set
	 */
	public void setPathFichero(String pathFichero) {
		this.pathFichero = pathFichero;
	}

	/**
	 * Lista de destinatarios.
	 * 
	 * @return List
	 */
	public List<TipoDestinatario> getListaDestinatarios() {
		try {
			listaDestinatarios = oficiosService.getListaDestinatarios();
			if (listaDestinatarios == null) {
				listaDestinatarios = new ArrayList<>();
			}
		} catch (Exception e) {
			log.error("Error al obtener listaDestinatarios");
		}

		return listaDestinatarios;
	}


	/**
	 * Indica que el oficio de PST Solicitante.
	 * 
	 * @return boolean
	 */
	public boolean isOficioPSTSolicitante() {
		return oficioPSTSolicitante;
	}

	/**
	 * Indica que el oficio de Prevencion.
	 * 
	 * @return boolean
	 */
	public boolean isOficioPrevencion() {
		return oficioPrevencion;
	}

	/**
	 * Indica que el oficio de Desechamiento.
	 * 
	 * @return boolean
	 */
	public boolean isOficioDesechamiento() {
		return oficioDesechamiento;
	}

	/**
	 * Indica que el oficio de Respuesta Solicitud Prorroga.
	 * 
	 * @return boolean
	 */
	public boolean isOficioRespuestaProrroga() {
		return oficioRespuestaProrroga;
	}

	/**
	 * Indica que el oficio de Desistimiento.
	 * 
	 * @return boolean
	 */
	public boolean isOficioRespuestaDesistimiento() {
		return oficioRespuestaDesistimiento;
	}

	/**
	 * Indica que el oficio de Negativa.
	 * 
	 * @return boolean
	 */
	public boolean isOficioNegativa() {
		return oficioNegativa;
	}

	/**
	 * Indica que el oficio de Aviso PST.
	 * 
	 * @return boolean
	 */
	public boolean isOficioAvisoPST() {
		return oficioAvisoPST;
	}

	/**
	 * Indica el destinatario Proveedor Solicitante.
	 * 
	 * @return boolean
	 */
	public boolean isDestinatarioSolicitante() {
		return destinatarioSolicitante;
	}

	/**
	 * Indica el destinatario Resto de Proveedores.
	 * 
	 * @return boolean
	 */
	public boolean isDestinatarioRestoPST() {
		return destinatarioRestoPST;
	}

	/**
	 * Indica el destinatario Entidad Gubernamental.
	 * 
	 * @return boolean
	 */
	public boolean isDestinatarioEntidadGubernamental() {
		return destinatarioEntidadGubernamental;
	}

	/**
	 * Indica el destinatario Unidad de Cumplimiento.
	 * 
	 * @return boolean
	 */
	public boolean isDestinatarioUnidadCumplimiento() {
		return destinatarioUnidadCumplimiento;
	}

	/**
	 * @return the consultaCargaTramitesVE
	 */
	public boolean isConsultaCargaTramitesVE() {
		return consultaCargaTramitesVE;
	}

	/**
	 * @param consultaCargaTramitesVE the consultaCargaTramitesVE to set
	 */
	public void setConsultaCargaTramitesVE(boolean consultaCargaTramitesVE) {
		this.consultaCargaTramitesVE = consultaCargaTramitesVE;
	}

	/**
	 * @return the estatusCargaTramitesVE
	 */
	public String getEstatusCargaTramitesVE() {
		return estatusCargaTramitesVE;
	}

	/**
	 * @param estatusCargaTramitesVE the estatusCargaTramitesVE to set
	 */
	public void setEstatusCargaTramitesVE(String estatusCargaTramitesVE) {
		this.estatusCargaTramitesVE = estatusCargaTramitesVE;
	}

	/**
	 * fechaSolicitudProrroga
	 * 
	 * @return Date
	 */
	public Date getFechaSolicitudProrroga() {
		return fechaSolicitudProrroga;
	}

	/**
	 * fechaSolicitudProrroga
	 * 
	 * @param fechaSolicitudProrroga
	 */
	public void setFechaSolicitudProrroga(Date fechaSolicitudProrroga) {
		this.fechaSolicitudProrroga = fechaSolicitudProrroga;
	}

	public boolean isOficioAsignacionCommon() {
		return oficioAsignacionCommon;
	}

	public void setOficioAsignacionCommon(boolean oficioAsignacionCommon) {
		this.oficioAsignacionCommon = oficioAsignacionCommon;
	}

	public OficioSeleccionado getOficioSeleccionadotemporal() {
		return oficioSeleccionadotemporal;
	}

	public void setOficioSeleccionadotemporal(OficioSeleccionado oficioSeleccionadotemporal) {
		this.oficioSeleccionadotemporal = oficioSeleccionadotemporal;
	}
	
	

}
