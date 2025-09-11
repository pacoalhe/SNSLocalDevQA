package mx.ift.sns.negocio.cauto;

import java.io.File;
import java.io.FileInputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cauto.EstadoCargaArchivo;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRIdaNn;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRIdoNn;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedBloNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedEspNng;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.OficioBlob;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3107;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3108;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3109;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3110;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3111;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3112;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3113;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3114;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3115;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3116;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3117;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3119;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3120_RED_BLO_NNG;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3120_RED_ESP_NNG;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3120_RED_NN;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3121;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3121_IDA_NN;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3121_IDO_NN;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3122;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3123;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3124;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3125;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3126;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3127;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3128;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3129;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3130;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3131;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.oficios.ParametrosOficio;
import mx.ift.sns.negocio.semaforo.ISemaforoService;

@Stateless(name = "JobEformatosCronService", mappedName = "JobEformatosCronService")
@Remote(IJobEformatosCronService.class)
public class JobEformatosCronService implements IJobEformatosCronService {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(JobEformatosCronService.class);

    @EJB(name = "CargaAutomaticaService")
    private ICargaAutoService cargaAutomaticaService;

    @EJB(name = "SolicitudesService")
    private ISolicitudesService solicitudesService;
    
    @EJB(name = "OficiosService")
    private IOficiosService oficiosService;
    
	@EJB(mappedName = "ParametrosService")
	private IParametrosService parametrosService;
	
	@EJB(mappedName = "SemaforoService")
	private ISemaforoService semaforoService;
	
	@EJB(mappedName = "CalendarioService")
	private ICalendarioService calendarioService;
	
	@EJB(mappedName = "NumeracionGeograficaService")
	private INumeracionGeograficaService numeracionNacionalService;

    /* INYECCION DE EFORMATOS */
    @Inject
    private EFormatoH3107 eFormatoH3107;

    @Inject
    private EFormatoH3108 eFormatoH3108;

    @Inject
    private EFormatoH3109 eFormatoH3109;

    @Inject
    private EFormatoH3110 eFormatoH3110;

    @Inject
    private EFormatoH3111 eFormatoH3111;

    @Inject
    private EFormatoH3112 eFormatoH3112;

    @Inject
    private EFormatoH3113 eFormatoH3113;

    @Inject
    private EFormatoH3114 eFormatoH3114;

    @Inject
    private EFormatoH3115 eFormatoH3115;

    @Inject
    private EFormatoH3116 eFormatoH3116;

    @Inject
    private EFormatoH3117 eFormatoH3117;

    @Inject
    private EFormatoH3119 eFormatoH3119;

    @Inject
    private EFormatoH3120_RED_NN eFormatoH3120_RED_NN;
    
    @Inject
    private EFormatoH3120_RED_ESP_NNG eFormatoH3120_RED_ESP_NNG;

    @Inject
    private EFormatoH3120_RED_BLO_NNG eFormatoH3120_RED_BLO_NNG;
    
    @Inject
    private EFormatoH3121 eFormatoH3121;

    @Inject
    private EFormatoH3121_IDO_NN eFormatoH3121_IDO_NN;

    @Inject
    private EFormatoH3121_IDA_NN eFormatoH3121_IDA_NN;

    @Inject
    private EFormatoH3122 eFormatoH3122;

    @Inject
    private EFormatoH3123 eFormatoH3123;

    @Inject
    private EFormatoH3124 eFormatoH3124;

    @Inject
    private EFormatoH3125 eFormatoH3125;

    @Inject
    private EFormatoH3126 eFormatoH3126;

    @Inject
    private EFormatoH3127 eFormatoH3127;

    @Inject
    private EFormatoH3128 eFormatoH3128;

    @Inject
    private EFormatoH3129 eFormatoH3129;

    @Inject
    private EFormatoH3130 eFormatoH3130;

    @Inject
    private EFormatoH3131 eFormatoH3131;
    
    private CargaAutoEntity cargaAutoEntityCurrent = new CargaAutoEntity();

    @Override
    public void procesarEFormatosGenerales() throws Exception {
    	
    	/*Variable de control para identificar si es un eFormato el archivo procesado*/
    	Boolean esEformatoSolicitud;

    	try {

            List<CargaAutoEntity> lista = cargaAutomaticaService.findNoProcesados();

            if (lista == null || lista.isEmpty()) {
            	return;
            }

            for (CargaAutoEntity cargaAutoEntity : lista) {
            	
            	cargaAutoEntityCurrent = cargaAutoEntity;
            	esEformatoSolicitud = true;
                String fileName = cargaAutoEntity.getNombreArchivo().trim();
                /**
                 * Posición 0 - id tipo solicitud, Posición 1 - id PST, Posición 2 - Fecha y hora de solicitud,
                 * Posición 3 - id tramite VE
                 */
                String[] arrDataArch = obtenerValoresArchivo(fileName);
                String formatoArchivo = arrDataArch[0].trim();
                boolean tieneErrores = false; // saber si tiene errores nueva funcionalidad FormatoDTO
		
		FileInputStream fileGen = new FileInputStream(
                        new File(cargaAutoEntity.getRutaArchivo() + fileName));
                /**Validaciones generales**/
                //validar FET/FER
                //Validar nombre
                
                switch (formatoArchivo) {
                case "H3107":
                    FormatoDTO formatoH3107 = eFormatoH3107.procesarFormato(fileGen, cargaAutoEntity.getSolicitud(), fileName);
                    if (formatoH3107.getErrores() != null &&
                            !formatoH3107.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3107);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3108":
                    FormatoDTO formatoH3108 = eFormatoH3108.procesarFormato(fileGen,
                            cargaAutoEntity.getSolicitud(), fileName);
                    if (formatoH3108.getErrores() != null && !formatoH3108.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3108);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3109":
                    FormatoDTO formato109 = eFormatoH3109.procesarFormato(fileGen,
                            cargaAutoEntity.getSolicitud(), cargaAutoEntity.getEstatusCarga().getEstatus(),fileName);
                    if (formato109.getErrores() != null && !formato109.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formato109);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3110":
                    FormatoDTO formatoH3110 = eFormatoH3110.procesarFormato(fileGen, cargaAutoEntity);
                    if (formatoH3110.getErrores() != null && !formatoH3110.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3110);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3111":
                    FormatoDTO formatoH3111 = eFormatoH3111.procesarFormato(fileGen,
                            cargaAutoEntity);
                    if (formatoH3111.getErrores() != null &&
                            !formatoH3111.getErrores().isEmpty() && formatoH3111.getErrores().size() > 0) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3111);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3112":
                    FormatoDTO formatoH3112 = eFormatoH3112.procesarFormato(fileGen,cargaAutoEntity);
                    if (formatoH3112.getErrores() != null &&
                            !formatoH3112.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3112);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3113":
                    FormatoDTO formatoH3113 = eFormatoH3113.procesarFormato(fileGen,
                            cargaAutoEntity);
                    if (formatoH3113.getErrores() != null && !formatoH3113.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3113);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3114":
                    FormatoDTO formatoH3114 = eFormatoH3114.procesarFormato(fileGen, cargaAutoEntity.getSolicitud());
                    if (formatoH3114.getErrores() != null &&
                            !formatoH3114.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3114);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3115":
                    FormatoDTO formatoH3115 = eFormatoH3115.procesarFormato(fileGen,
                            cargaAutoEntity);
                    if (formatoH3115.getErrores() != null && !formatoH3115.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3115);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3116":
                    FormatoDTO formatoH3116 = eFormatoH3116.procesarFormato(fileGen,
                            cargaAutoEntity);
                    if (formatoH3116.getErrores() != null &&
                            !formatoH3116.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3116);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3117":
                    FormatoDTO formatoH3117 = eFormatoH3117.procesarFormato(fileGen,cargaAutoEntity);
                    if (formatoH3117.getErrores() != null && !formatoH3117.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3117);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3119":
                    FormatoDTO formatoH3119 = eFormatoH3119.procesarFormato(fileGen,
                            cargaAutoEntity.getSolicitud(), cargaAutoEntity.getEstatusCarga().getEstatus(), fileName);
                    if (formatoH3119.getErrores() != null && !formatoH3119.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3119);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3120":

                	FormatoDTO formatoH3120 = null;

                	if (cargaAutoEntity.getSolicitud() instanceof SolicitudIntegracionCIRRedEspNng) {
                		formatoH3120 = eFormatoH3120_RED_ESP_NNG.procesarFormato(fileGen, cargaAutoEntity);
                	} else if (cargaAutoEntity.getSolicitud() instanceof SolicitudIntegracionCIRRedBloNng) {
                		formatoH3120 = eFormatoH3120_RED_BLO_NNG.procesarFormato(fileGen, cargaAutoEntity);
                	} else {
                		formatoH3120 = eFormatoH3120_RED_NN.procesarFormato(fileGen, cargaAutoEntity);
                	}

                    if (formatoH3120.getErrores() != null && !formatoH3120.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3120);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3121":
                    FormatoDTO formatoH3121 = null;

                    if (cargaAutoEntity.getSolicitud() instanceof SolicitudIntegracionCIRIdoNn) {
                    	formatoH3121 = eFormatoH3121_IDO_NN.procesarFormato(fileGen, cargaAutoEntity);
                    } else if (cargaAutoEntity.getSolicitud() instanceof SolicitudIntegracionCIRIdaNn) {
                    	formatoH3121 = eFormatoH3121_IDA_NN.procesarFormato(fileGen, cargaAutoEntity);
                    }else {
                    	formatoH3121 = eFormatoH3121.procesarFormato(fileGen, cargaAutoEntity);
                    }

                    if (formatoH3121.getErrores() != null && !formatoH3121.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3121);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3122":
                    FormatoDTO formatoH3122 = eFormatoH3122.procesarFormato(
                            fileGen, cargaAutoEntity.getSolicitud(),
                            cargaAutoEntity.getEstatusCarga().getEstatus());
                    if (formatoH3122.getErrores() != null && !formatoH3122.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3122);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3123":
                    FormatoDTO formatoH3123 = eFormatoH3123.procesarFormato(fileGen, cargaAutoEntity);
                    if (formatoH3123.getErrores() != null && !formatoH3123.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3123);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3124":
                    FormatoDTO formatoH3124 = eFormatoH3124.procesarFormato(fileGen, cargaAutoEntity);
                    if (formatoH3124.getErrores() != null && !formatoH3124.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3124);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3125":
                    FormatoDTO formatoH3125 = eFormatoH3125.procesarFormato(fileGen, cargaAutoEntity.getSolicitud());
                    if (formatoH3125.getErrores() != null && !formatoH3125.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3125);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3126":
                    FormatoDTO formatoH3126 = eFormatoH3126.procesarFormato(fileGen, cargaAutoEntity);
                    if (formatoH3126.getErrores() != null &&
                            !formatoH3126.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3126);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3127":
                    FormatoDTO formatoH3127 = eFormatoH3127.procesarFormato(fileGen,
                            cargaAutoEntity);
                    if (formatoH3127.getErrores() != null && !formatoH3127.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3127);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3128":
                    FormatoDTO formatoH3128 = eFormatoH3128.procesarFormato(fileGen, cargaAutoEntity);
                    if (formatoH3128.getErrores() != null &&
                            !formatoH3128.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3128);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3129":
                    FormatoDTO formatoH3129 = eFormatoH3129.procesarFormato(fileGen, cargaAutoEntity);
                    if (formatoH3129.getErrores() != null && !formatoH3129.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3129);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3130":
                    FormatoDTO formatoH3130 = eFormatoH3130.procesarFormato(fileGen,
                            cargaAutoEntity);
                    if (formatoH3130.getErrores() != null &&
                            !formatoH3130.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3130);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;
                case "H3131":
                    FormatoDTO formatoH3131 = eFormatoH3131.procesarFormato(fileGen, cargaAutoEntity.getSolicitud());
                    if (formatoH3131.getErrores() != null && !formatoH3131.getErrores().isEmpty()) {
                        tieneErrores = true;
                        Gson gson = new Gson();
                        String json = gson.toJson(formatoH3131);
                        cargaAutoEntity.setErrorJson(json);
                    }
                    break;

                default:
                	esEformatoSolicitud = false;
                    LOGGER.error(
                            "El formato " + formatoArchivo
                                    + " de archivo no es válido para el procesamiento...");
                    break;
                }
                //399 es el numero maximo de caracteres
                if (Objects.nonNull(cargaAutoEntity.getErrorJson()) && cargaAutoEntity.getErrorJson().length() > 3999){
                    ErroresFormato eForm = new ErroresFormato();
                    eForm.setError("Excepción general");
                    eForm.setDescripcion("El formato no pudo ser procesado, se excedio el numero de errores.");
                    List<ErroresFormato> errores = new ArrayList<ErroresFormato>();
                    errores.add(eForm);
                    FormatoDTO formatoError = new FormatoDTO();
                    formatoError.setErrores(errores);
                    Gson gson = new Gson();
                    String json = gson.toJson(formatoError);
                    cargaAutoEntity.setErrorJson(json);
                }
                fileGen.close();
                if (esEformatoSolicitud) {
	                if (tieneErrores) {
	                    EstadoCargaArchivo edo = new EstadoCargaArchivo();
	                    edo.setId(EstadoCargaArchivo.SOLICITUD_CON_ERRORES);
	                    edo.setEstatus(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR);
	                    cargaAutoEntity.setEstatusCarga(edo);
	
	                    EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
	                    if (cargaAutoEntity.getSolicitud() != null) {
	                    	//La solicitud fue anteriormente prevenida o prórrogada y volvió a presentar errores
	                    	if (cargaAutoEntity.getSolicitud().getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA) ||
	                    			cargaAutoEntity.getSolicitud().getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PRORROGA)) {
	                    		//La solicitud pasa a un estado de desechamiento
	                    		estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_DESECHADO);
	                    		cargaAutoEntity.getSolicitud().setEstadoSolicitud(estadoSolicitud);
	                    		
	                    		//Se genera automáticamente el oficio de desechamiento al haber vuelto a presentar errores la solicitud
	                    		generaOficioAutomatico(cargaAutoEntity.getSolicitud(),TipoDestinatario.DESECHAMIENTO);
		                        
		                        solicitudesService.saveOrUpdateSolicitud(cargaAutoEntity.getSolicitud());
	                		}else if (cargaAutoEntity.getSolicitud().getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_INICIADA)) {
                                estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_CON_ERRORES);
                                cargaAutoEntity.getSolicitud().setEstadoSolicitud(estadoSolicitud);
                                solicitudesService.saveOrUpdateSolicitud(cargaAutoEntity.getSolicitud());
	                		}
	                    }
	                } else {
	                	
		            	 EstadoCargaArchivo edo = new EstadoCargaArchivo();
		                 edo.setId(EstadoCargaArchivo.SOLICITUD_EN_TRAMITE);
		                 edo.setEstatus(EstadoCargaArchivo.SOLICITUD_EN_TRAMITE_STR);
		                 cargaAutoEntity.setEstatusCarga(edo);
	                	
		                 EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
		                 
		                 if (cargaAutoEntity.getSolicitud().getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA)) {
		                	CalculoDiasSemaforo calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(cargaAutoEntity.getSolicitud().getTipoSolicitud());
							if (calculoSemaforo != null) {
								Integer diasDesahogo = calculoSemaforo.getConfiguraSemaforo().getDiasLimiteDesahogo();
								Date fechaLimite = calculaFechaLimite(diasDesahogo, cargaAutoEntity.getSolicitud().getFechaPrevencion());
								Date fechaHabil = recorreFechaInhabil(new Date());
								
								//Se valida que la solicitud esté en tiempo de atención a la prevención
								if (fechaHabil.before(fechaLimite)) {
									cargaAutoEntity.getSolicitud().setFechaRespuestaPrevencion(fechaHabil);
									
					                estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
					                cargaAutoEntity.getSolicitud().setEstadoSolicitud(estadoSolicitud);
				                	 
				                	solicitudesService.saveOrUpdateSolicitud(cargaAutoEntity.getSolicitud());
								} else {
									//En caso contrario la solicitud pasa a un estado de desechamiento
		                    		estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_DESECHADO);
		                    		cargaAutoEntity.getSolicitud().setEstadoSolicitud(estadoSolicitud);
		                    		
		                    		//Se genera automáticamente el oficio de desechamiento al haber vuelto a presentar errores la solicitud
		                    		generaOficioAutomatico(cargaAutoEntity.getSolicitud(),TipoDestinatario.DESECHAMIENTO);
			                        
			                        solicitudesService.saveOrUpdateSolicitud(cargaAutoEntity.getSolicitud());
								}
							} 
		                 }else if (cargaAutoEntity.getSolicitud().getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PRORROGA)) {
		                	 CalculoDiasSemaforo calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(cargaAutoEntity.getSolicitud().getTipoSolicitud());
		                	 if (calculoSemaforo != null) {
									Integer diasDesahogo = calculoSemaforo.getConfiguraSemaforo().getDiasLimiteDesahogo();
									Integer diasProrroga = calculoSemaforo.getConfiguraSemaforo().getDiasLimiteProrroga();
									Date fechaLimite = calculaFechaLimite((diasDesahogo + diasProrroga), cargaAutoEntity.getSolicitud().getFechaPrevencion());
									Date fechaHabil = recorreFechaInhabil(new Date());
									
									//Se valida que la solicitud esté en tiempo de atención a la prórroga
									if (fechaHabil.before(fechaLimite)) {
										cargaAutoEntity.getSolicitud().setFechaRespuestaProrroga(fechaHabil);
					                	 
						                 estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
						                 cargaAutoEntity.getSolicitud().setEstadoSolicitud(estadoSolicitud);
						                 
					                	 solicitudesService.saveOrUpdateSolicitud(cargaAutoEntity.getSolicitud());
									} else {
										//En caso contrario la solicitud pasa a un estado de desechamiento
			                    		estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_DESECHADO);
			                    		cargaAutoEntity.getSolicitud().setEstadoSolicitud(estadoSolicitud);
			                    		
			                    		//Se genera automáticamente el oficio de desechamiento al haber vuelto a presentar errores la solicitud
			                    		generaOficioAutomatico(cargaAutoEntity.getSolicitud(),TipoDestinatario.DESECHAMIENTO);
				                        
				                        solicitudesService.saveOrUpdateSolicitud(cargaAutoEntity.getSolicitud());
									}
		                	 }
		                 } else if (cargaAutoEntity.getSolicitud().getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_INICIADA)) {

                             estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
                             cargaAutoEntity.getSolicitud().setEstadoSolicitud(estadoSolicitud);
                             solicitudesService.saveOrUpdateSolicitud(cargaAutoEntity.getSolicitud());
		                 }
	                }
                } else {
                	EstadoCargaArchivo edo = new EstadoCargaArchivo();
                 	edo.setId(EstadoCargaArchivo.SOLICITUD_CANCELADA);
                 	edo.setEstatus(EstadoCargaArchivo.SOLICITUD_CANCELADA_STR);
	                cargaAutoEntity.setEstatusCarga(edo);
                 	
                 	ErroresFormato eForm = new ErroresFormato();
                    eForm.setError("El eFormato no es válido");
                    eForm.setDescripcion("El eFormato a procesar no corresponde a los trámites admitidos por el módulo. Se cancela en automático.");
                    List<ErroresFormato> errores = new ArrayList<ErroresFormato>();
                    
                    errores.add(eForm);
                    FormatoDTO formatoError = new FormatoDTO(); 
                    formatoError.setErrores(errores);
                    
                    Gson gson = new Gson();
                    String json = gson.toJson(formatoError);
                    cargaAutoEntity.setErrorJson(json);
                }
                cargaAutoEntity.setProcesado(true);
                cargaAutoEntity.setFechaEdicion(new Date());

                cargaAutomaticaService.saveOrUpdateArchivo(cargaAutoEntity);
            } // fin de for

        } catch (Exception e) {
        	
        	// En caso de una excepción no controlada, se procede a marcar el archivo como procesado para evitar que quede ciclada la carga y se retome el procesamiento en la siguiente ejecución
        	if (cargaAutoEntityCurrent != null) {
	        	EstadoCargaArchivo edo = new EstadoCargaArchivo();
	            edo.setId(EstadoCargaArchivo.SOLICITUD_CON_ERRORES);
	            edo.setEstatus(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR);
	            
	            cargaAutoEntityCurrent.setEstatusCarga(edo);
	        	
	            cargaAutoEntityCurrent.setProcesado(true);
	            cargaAutoEntityCurrent.setFechaEdicion(new Date());
	            
	            ErroresFormato eForm = new ErroresFormato();
                eForm.setError("Excepción general");
                eForm.setDescripcion("El eFormato no pudo ser procesado, favor de reintentar el proceso de carga.");
                List<ErroresFormato> errores = new ArrayList<ErroresFormato>();
                
                errores.add(eForm);
                FormatoDTO formatoError = new FormatoDTO(); 
                formatoError.setErrores(errores);
                
                Gson gson = new Gson();
                String json = gson.toJson(formatoError);
                cargaAutoEntityCurrent.setErrorJson(json);
	
	            cargaAutomaticaService.saveOrUpdateArchivo(cargaAutoEntityCurrent);
	            
	            // Se actualiza el estatus de la solicitud a con errores
	            if (cargaAutoEntityCurrent.getSolicitud() != null)
	            	solicitudesService.cambiaEstadoSolicitud(cargaAutoEntityCurrent.getSolicitud(),EstadoSolicitud.SOLICITUD_CON_ERRORES);
        	}
        	
            LOGGER.error("Error ejecutando procesarEFormatosGenerales: ", e);
        }

    }

    /**
     * Método para obtener los valores del nombre del archivo
     * @param fileName
     * @return
     */
    private String[] obtenerValoresArchivo(String fileName) {
        String[] arrArchivo = null;

        try {
            String fileAux = fileName;
            String fe = FilenameUtils.getExtension(fileAux);
            fileAux = fileAux.replaceAll("." + fe, "");
            arrArchivo = fileAux.trim().split("_");
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }

        return arrArchivo;
    }
    
    private Oficio generaOficioAutomatico(Solicitud solicitud, String tipoOficio) throws Exception {
    	ParametrosOficio params = new ParametrosOficio();
    	
    	TipoDestinatario tipoDestinatario = new TipoDestinatario();
    	tipoDestinatario.setCdg(tipoOficio);
		
		params.setSolicitud(solicitud);
		params.setFechaOficio(new Date());
		params.setNumOficio(generaNumeroOficioAutomatico());
		params.setTipoDestinatario(tipoDestinatario);

		ClasificacionArchivistica clasArch = numeracionNacionalService.getClasificacionArchivisticaByClaveTramite(solicitud.getTipoSolicitud().getCodigoTramite());
	    params.setClasificacionArchivo(clasArch.getClasificacion());

		
	    Oficio oficioGenerado = oficiosService.crearOficio(params);
		
		OficioBlob oficioBlob = new OficioBlob();
		oficioBlob = oficiosService.getOficioBlob(oficioGenerado.getIdOficioBlob());
		oficioGenerado.setIdOficioBlob(oficioBlob.getId());
		oficioGenerado = oficiosService.saveOficio(oficioGenerado);
		
		return oficioGenerado;
    } 
    
    private String generaNumeroOficioAutomatico() {
    	Calendar cal = Calendar.getInstance();
    	
    	/* Número de Oficio compuesto para la generacion del documento. */
		StringBuffer sbNumOficio = new StringBuffer();
		String prefijo = parametrosService.getParamByName(Parametro.PREFIJO);
		String numOficio = "A" + cal.get(Calendar.DAY_OF_MONTH) + (cal.get(Calendar.MONTH) + 1) + cal.get(Calendar.YEAR); 
		String anio = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
		sbNumOficio.append(prefijo).append("/").append(numOficio).append("/").append(anio);
		
    	return sbNumOficio.toString();
    }
    
    //Método que devuelve el día límite + 1 a fin de validar que la fecha actual sea anterior a dicho día
    private Date calculaFechaLimite(Integer diasLimite, Date fechaInicial) throws ParseException {
		Calendar cal = Calendar.getInstance();
		
		for (int i = 0; i <= diasLimite; i++) {
			//Se agrega 1 día a la fecha límite
			fechaInicial = DateUtils.addDays(fechaInicial, 1);
			cal.setTime(fechaInicial);
			
			//Se valida si la nueva fecha es un día del fin de semana o un día inhábil para sumar a los días para realizar la prevención
			if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                    cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY ||
                    calendarioService.diaInhabilExistente(fechaInicial)) {
				diasLimite++; 
			}
		}
		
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

	@SuppressWarnings("unlikely-arg-type")
	@Override
	public void cambiarEstatusEFormatosGenerales() throws Exception {
		try {
			CalculoDiasSemaforo calculoSemaforo=null;
			Integer diasProrroga = null;
			Integer diasPrevencion = null;
			Date fechaLimite = null;
			Date todayDate = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			String valorContinuaflujo=null;
			
			String fechasolicitudformat = null;
			String fechaLimiteformat = null;
			
            List<Solicitud> solicitudPrevencion = solicitudesService.findSolicitudesPrevenidas();
            List<Solicitud> solicitudProrroga = solicitudesService.findSolicitudesProrroga();

            for(Solicitud sol : solicitudPrevencion) {
            	if(sol.getEstadoSolicitud().getCodigo().equals("P")) {
        			calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(sol.getTipoSolicitud());
        		    diasPrevencion = calculoSemaforo.getConfiguraSemaforo().getDiasLimitePrevencion();
        		    fechaLimite = calculaFechaLimitePrevencionProrroga(diasPrevencion, sol.getFechaPrevencion());
        		    
        		    fechasolicitudformat = sdf.format(todayDate);
        		    fechaLimiteformat = sdf.format(fechaLimite);
        			if (todayDate.before(fechaLimite) || fechasolicitudformat.equals(fechaLimiteformat)) {
         				LOGGER.info("no se actualizo la prevencion por que si cumple con el tiempo");
        			}else {
         				LOGGER.info("ya se paso el tiempo");
         				LOGGER.info("fecha hoy: " + todayDate);
         				LOGGER.info("fecha limite "+ fechaLimite);
         				solicitudesService.actualizarSolicitudesPrevenidas(sol);
        			}
            	}
        	}
            for(Solicitud sol : solicitudProrroga) {
            	 if (sol.getEstadoSolicitud().getCodigo().equals("R")){
         		    calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(sol.getTipoSolicitud());
         			diasProrroga = calculoSemaforo.getConfiguraSemaforo().getDiasLimiteProrroga();
        		    diasPrevencion = calculoSemaforo.getConfiguraSemaforo().getDiasLimitePrevencion();

         			if(sol.getFechaPrevencion()!=null) {
         			fechaLimite=calculaFechaLimitePrevencionProrroga(diasProrroga+diasPrevencion, sol.getFechaPrevencion());
         			}else {
             		fechaLimite=calculaFechaLimitePrevencionProrroga(diasProrroga, sol.getFechaPrevencion());
         			}
         			
        		    fechasolicitudformat = sdf.format(todayDate);
        		    fechaLimiteformat = sdf.format(fechaLimite);
        			if (todayDate.before(fechaLimite) || fechasolicitudformat.equals(fechaLimiteformat)) {
        				valorContinuaflujo="continuaflujo";
        			}else {
         				solicitudesService.actualizarSolicitudesconProrroga(sol);
        			}
            }
          }
		} catch (Exception e) {
            LOGGER.error("Error ejecutando cambiarEstatusEFormatosGenerales: ", e);
		}
	}
	
	//Método que devuelve el día límite + 1 a fin de validar que la fecha actual sea anterior a dicho día
		private Date calculaFechaLimitePrevencionProrroga(Integer diasLimite, Date fechaInicial) throws ParseException {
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
		
  	
}
