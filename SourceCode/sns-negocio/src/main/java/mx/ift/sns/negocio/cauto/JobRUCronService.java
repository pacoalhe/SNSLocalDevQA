package mx.ift.sns.negocio.cauto;

import java.io.BufferedReader;
import java.io.FileReader;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;

import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import mx.ift.sns.modelo.cauto.CargaAutoIFTEntity;
import mx.ift.sns.modelo.cauto.EstadoCargaArchivo;
import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.OficioBlob;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.semaforo.CalculoDiasSemaforo;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.oficios.IOficiosService;
import mx.ift.sns.negocio.oficios.ParametrosOficio;
import mx.ift.sns.negocio.semaforo.ISemaforoService;

@Stateless(name = "JobRUCronService", mappedName = "JobRUCronService")
@Remote(IJobRUCronService.class)
public class JobRUCronService implements IJobRUCronService {

	/**
     * Logger de la clase.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(JobRUCronService.class);
	
	@EJB(name = "CargaAutomaticaService")
    private ICargaAutoService cargaAutomaticaService;
	
	/**
     * Servicio de oficios
     */
	@EJB(mappedName = "OficiosService")
	private IOficiosService oficiosService;
	
	/** Servicio de oficios. */
	@EJB(mappedName = "SemaforoService")
	private ISemaforoService semaforoService;
	
	/**
     * Servicio de Solicitudes Numeración Geográfica.
     */
    @EJB(name = "SolicitudesService")
    private ISolicitudesService solicitudesService;
    
    @EJB(mappedName = "ParametrosService")
	private IParametrosService parametrosService;

	@EJB(mappedName = "CalendarioService")
	private ICalendarioService calendarioService;
    
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService numeracionNacionalService;
	
	@Override
	public void procesaCsvRU() throws Exception{
		boolean tieneErrores = false; // saber si tiene errores nueva funcionalidad FormatoDTO
        boolean isProcesoAdaptado = false; // activar el proceso a la nueva funcionalidad FormatoDTO

        List<CargaAutoIFTEntity> lista = cargaAutomaticaService.findNoProcesadosIFT();
        LOGGER.info("LISTA NO PROCESADOS IFT=> " + lista.toString());
        if (lista != null) {
            for (CargaAutoIFTEntity cargaAutoIFTEntity : lista) {
                String formatoArchivo = cargaAutoIFTEntity.getNombreArchivo().trim().split("_")[0];
                LOGGER.info("FORMATO => " + formatoArchivo);
                LOGGER.info("cAutoIFT=> " + cargaAutoIFTEntity.toString());
                int index = cargaAutoIFTEntity.getNombreArchivo().lastIndexOf('.');
                String extension = cargaAutoIFTEntity.getNombreArchivo().substring(index + 1);
                if (extension.equals("csv")) {
                    BufferedReader br = null;
                    try {
                        br = new BufferedReader(new FileReader(cargaAutoIFTEntity.getRutaArchivo()
                                + cargaAutoIFTEntity.getNombreArchivo().replace(" ", "")));
                        String line = br.readLine();
                        int contador = 0;
                        ArrayList<String[]> datosFormatos = new ArrayList<String[]>();
                        while (null != line) {
                            String[] datos = line.split(",");

                            if (contador >= 6 && datos.length > 0) {
                                datosFormatos.add(datos);
                            }
                            line = br.readLine();
                            contador++;
                        }

                        switch (formatoArchivo) {
                        case "H3101":
                            FormatoDTO formatoH3101 = cargaAutomaticaService.validarArchivoH3101Csv(datosFormatos,
                                    cargaAutoIFTEntity.getSolicitud());

                            if (formatoH3101.getErrores() != null && !formatoH3101.getErrores().isEmpty()) {
                                tieneErrores = true;
                                Gson gson = new Gson();
                                String json = gson.toJson(formatoH3101);
                                cargaAutoIFTEntity.setErrorJson(json);
                            }
                            isProcesoAdaptado = true;
                            break;

                        case "H3103":
                            FormatoDTO formatoH3103 = cargaAutomaticaService.validarArchivoH3103Csv(datosFormatos,
                                    cargaAutoIFTEntity.getSolicitud());

                            if (formatoH3103.getErrores() != null && !formatoH3103.getErrores().isEmpty()) {
                                tieneErrores = true;
                                Gson gson = new Gson();
                                String json = gson.toJson(formatoH3103);
                                cargaAutoIFTEntity.setErrorJson(json);
                            }
                            isProcesoAdaptado = true;
                            break;

                        case "H3102":
                            FormatoDTO formatoH3102 = cargaAutomaticaService.validarArchivoH3102Csv(datosFormatos,
                                    cargaAutoIFTEntity.getSolicitud());

                            if (formatoH3102.getErrores() != null && !formatoH3102.getErrores().isEmpty()) {
                                tieneErrores = true;
                                Gson gson = new Gson();
                                String json = gson.toJson(formatoH3102);
                                cargaAutoIFTEntity.setErrorJson(json);
                            }
                            isProcesoAdaptado = true;
                            break;

                        case "H3104":
                            FormatoDTO formatoH3104 = cargaAutomaticaService.validarArchivoH3104Csv(datosFormatos,
                                    cargaAutoIFTEntity.getSolicitud());

                            if (formatoH3104.getErrores() != null && !formatoH3104.getErrores().isEmpty()) {
                                tieneErrores = true;
                                Gson gson = new Gson();
                                String json = gson.toJson(formatoH3104);
                                cargaAutoIFTEntity.setErrorJson(json);
                            }
                            isProcesoAdaptado = true;
                            break;

                        case "H3105":
                            FormatoDTO formatoH3105 = cargaAutomaticaService.validarArchivoH3105Csv(datosFormatos,
                                    cargaAutoIFTEntity.getSolicitud());

                            if (formatoH3105.getErrores() != null && !formatoH3105.getErrores().isEmpty()) {
                                tieneErrores = true;
                                Gson gson = new Gson();
                                String json = gson.toJson(formatoH3105);
                                cargaAutoIFTEntity.setErrorJson(json);
                            }
                            isProcesoAdaptado = true;
                            break;
                        case "H3106H01":
                            FormatoDTO formatoH3106H01 = cargaAutomaticaService.validarArchivoH3106H01Csv(
                                    datosFormatos,
                                    cargaAutoIFTEntity.getSolicitud());

                            if (formatoH3106H01.getErrores() != null && !formatoH3106H01.getErrores().isEmpty()) {
                                tieneErrores = true;
                                Gson gson = new Gson();
                                String json = gson.toJson(formatoH3106H01);
                                cargaAutoIFTEntity.setErrorJson(json);
                            }
                            isProcesoAdaptado = true;
                            break;
                        case "H3106H02":
                            FormatoDTO formatoH3106H02 = cargaAutomaticaService.validarArchivoH3106H02Csv(
                                    datosFormatos,
                                    cargaAutoIFTEntity.getSolicitud());

                            if (formatoH3106H02.getErrores() != null && !formatoH3106H02.getErrores().isEmpty()) {
                                tieneErrores = true;
                                Gson gson = new Gson();
                                String json = gson.toJson(formatoH3106H02);
                                cargaAutoIFTEntity.setErrorJson(json);
                            }
                            isProcesoAdaptado = true;
                            break;
                        default:
                            LOGGER.error("Tipo de archivo no valido");
                            break;
                        }
                    } catch (Exception e) {
                        LOGGER.error("ERROR EN LECTURA Y VALIDACION CSV: " + e.getMessage());
                        LOGGER.error("ERROR EN LECTURA Y VALIDACION CSV: " + e);
                    }

                }

                try {
                    if (isProcesoAdaptado) {

                        if (tieneErrores) {
                            EstadoCargaArchivo edo = new EstadoCargaArchivo();
                            edo.setId(EstadoCargaArchivo.SOLICITUD_CON_ERRORES);
                            edo.setEstatus(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR);
                            cargaAutoIFTEntity.setEstatusCarga(edo);
                            
                            if (cargaAutoIFTEntity.getSolicitud() != null
                                    && cargaAutoIFTEntity.getSolicitud().getEstadoSolicitud().getCodigo()
                                            .equals(EstadoSolicitud.SOLICITUD_PREVENIDA)) {
                                EstadoSolicitud edoSol = new EstadoSolicitud();
                                edoSol.setCodigo(EstadoSolicitud.REPORTE_NO_ENTREGADO);
                                edoSol.setDescripcion(EstadoSolicitud.REPORTE_NO_ENTREGADO_STR);
                                cargaAutoIFTEntity.getSolicitud().setEstadoSolicitud(edoSol);
                            } else {
                                EstadoSolicitud edoSol = new EstadoSolicitud();
                                edoSol.setCodigo(EstadoSolicitud.SOLICITUD_PREVENIDA);
                                edoSol.setDescripcion(EstadoSolicitud.SOLICITUD_PREVENIDA_STR);
                                cargaAutoIFTEntity.getSolicitud().setEstadoSolicitud(edoSol);
                                cargaAutoIFTEntity.getSolicitud().setFechaPrevencion(recorreFechaInhabil(new Date()));
                                
                                TipoDestinatario tipoDestinatario = new TipoDestinatario();
                                tipoDestinatario.setCdg(TipoDestinatario.PREVENCION);
                                
                                try {
                                	generaOficioAutomatico(cargaAutoIFTEntity.getSolicitud(),TipoDestinatario.PREVENCION);
                                } catch (Exception e) {
                                	//TODO no funciona
                                    LOGGER.error("ERROR: ",e);
                                }
                            }
                            // Si tiene errores se le pone a la solicitud el estado de Prevenido

                        } else {
                        	
                        		if (cargaAutoIFTEntity.getSolicitud() != null
	                                    && cargaAutoIFTEntity.getSolicitud().getEstadoSolicitud().getCodigo()
	                                            .equals(EstadoSolicitud.SOLICITUD_PREVENIDA)) {
	                        		
                        			CalculoDiasSemaforo calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(cargaAutoIFTEntity.getSolicitud().getTipoSolicitud());
                                	if (calculoSemaforo != null) {
                                		
                                		//Se considera que el limite para entregar el reporte en tiempo es la suma de días límite para desahogar y días límite para prorrogar
                                		Integer diasLimiteRespuestaPrevencion = calculoSemaforo.getConfiguraSemaforo().getDiasLimiteDesahogo() + calculoSemaforo.getConfiguraSemaforo().getDiasLimiteProrroga();

                                		Date fechaLimite = calculaFechaLimite(diasLimiteRespuestaPrevencion,cargaAutoIFTEntity.getSolicitud().getFechaPrevencion());
                                		Date fechaHabil = recorreFechaInhabil(new Date()); 
                                		EstadoSolicitud edoSol = new EstadoSolicitud();
										
										//Si el RU está dentro del límite de tiempo para responder a la prevención se considera entregado en tiempo
										if (fechaHabil.before(fechaLimite)) {	                        		
			                                edoSol.setCodigo(EstadoSolicitud.REPORTE_ENTREGADO);
			                                edoSol.setDescripcion(EstadoSolicitud.REPORTE_ENTREGADO_STR);
			                                cargaAutoIFTEntity.getSolicitud().setEstadoSolicitud(edoSol);
			                                cargaAutoIFTEntity.getSolicitud().setFechaRespuestaPrevencion(fechaHabil);
			                                
			                            //Si el RU está fuera del límite de tiempo para responder a la prevención se considera entregado fuera de tiempo
										} else {
			                                edoSol.setCodigo(EstadoSolicitud.REPORTE_ENTREGADO_FT);
			                                edoSol.setDescripcion(EstadoSolicitud.REPORTE_ENTREGADO_FT_STR);
			                                cargaAutoIFTEntity.getSolicitud().setEstadoSolicitud(edoSol);
			                                cargaAutoIFTEntity.getSolicitud().setFechaRespuestaPrevencion(recorreFechaInhabil(new Date()));
										}
                                	} 
                                	// Validación para reportes procesados de forma normal y en tiempo
                                	else if (cargaAutoIFTEntity.getSolicitud() != null &&
                                			cargaAutoIFTEntity.getSolicitud().getEstadoSolicitud().getCodigo()
                                            .equals(EstadoSolicitud.REPORTE_EN_PROCESO)){
	                        	
		                                EstadoSolicitud edoSol = new EstadoSolicitud();
		                                edoSol.setCodigo(EstadoSolicitud.REPORTE_ENTREGADO);
		                                edoSol.setDescripcion(EstadoSolicitud.REPORTE_ENTREGADO_STR);
		                                cargaAutoIFTEntity.getSolicitud().setEstadoSolicitud(edoSol);
                                	} 
                                	// Validación para reportes no entregados en el plazo y que son entregados fuera de tiempo
                                	else if (cargaAutoIFTEntity.getSolicitud() != null &&
                                			cargaAutoIFTEntity.getSolicitud().getEstadoSolicitud().getCodigo()
                                            .equals(EstadoSolicitud.REPORTE_NO_ENTREGADO)){
	                        	
		                                EstadoSolicitud edoSol = new EstadoSolicitud();
		                                edoSol.setCodigo(EstadoSolicitud.REPORTE_ENTREGADO_FT);
		                                edoSol.setDescripcion(EstadoSolicitud.REPORTE_ENTREGADO_FT_STR);
		                                cargaAutoIFTEntity.getSolicitud().setEstadoSolicitud(edoSol);		
	                            }
                        	}
                        }


                        EstadoCargaArchivo edo = new EstadoCargaArchivo();
                        edo.setId(EstadoCargaArchivo.SOLICITUD_EN_TRAMITE);
                        edo.setEstatus(EstadoCargaArchivo.SOLICITUD_EN_TRAMITE_STR);
                        cargaAutoIFTEntity.setEstatusCarga(edo);
                        
                        cargaAutoIFTEntity.setProcesado(true);
                        cargaAutoIFTEntity.setFechaEdicion(recorreFechaInhabil(new Date()));
                        solicitudesService.saveOrUpdateSolicitud(cargaAutoIFTEntity.getSolicitud());
                        cargaAutomaticaService.saveOrUpdateArchivoIFT(cargaAutoIFTEntity);

                    }
                    
                } catch (Exception e) {
                    LOGGER.error("ERROR: " + e.getMessage());
                    LOGGER.error("ERROR: " + e);
                }
            } // fin de for

        }
	}
	
	@Override 
	public void validarDiasConfiguradosReportesUtilizacion() throws Exception{
        LOGGER.info("EMPIEZAAAAAA ----> ");
        List<CargaAutoIFTEntity> lista = cargaAutomaticaService.findProcesados();
        for (CargaAutoIFTEntity reporte : lista) {
            if (reporte.getSolicitud().getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA)
                    || reporte.getSolicitud().getEstadoSolicitud().getDescripcion()
                            .equals(EstadoSolicitud.SOLICITUD_PREVENIDA_STR)) {
                LOGGER.info("REPORTEEE ----> " + reporte);
                
                // Se obtienen la cantidad de días configurados para entregar el reporte después de una prevención
                CalculoDiasSemaforo calculoSemaforo = semaforoService.findAllSemaforosBySolicitud(reporte.getSolicitud().getTipoSolicitud());
           		//Se considera que el limite para entregar el reporte en tiempo es la suma de días límite para desahogar y días límite para prorrogar
           		Integer diasLimiteRespuestaPrevencion = calculoSemaforo.getConfiguraSemaforo().getDiasLimiteDesahogo() + calculoSemaforo.getConfiguraSemaforo().getDiasLimiteProrroga();
                
           		Date fechaLimite = calculaFechaLimite(diasLimiteRespuestaPrevencion, reporte.getFechaEdicion());
           		Date fechaHabil = recorreFechaInhabil(new Date());

                // Si la fecha de ejeccución del cron es mayor a la fecha limite entonces
                // el estado pasa a ser reporte no entregado
                if (fechaHabil.before(fechaLimite)) {
                    EstadoSolicitud edoSol = new EstadoSolicitud();
                    edoSol.setCodigo(EstadoSolicitud.REPORTE_NO_ENTREGADO);
                    edoSol.setDescripcion(EstadoSolicitud.REPORTE_NO_ENTREGADO_STR);
                    reporte.getSolicitud().setEstadoSolicitud(edoSol);
                    solicitudesService.saveOrUpdateSolicitud(reporte.getSolicitud());
                }
            }
        }

        LOGGER.error("termina cron consultar los archivo de carga masiva . " + new Date().toString());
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
		String numOficio = "RU" + cal.get(Calendar.DAY_OF_MONTH) + (cal.get(Calendar.MONTH) + 1) + cal.get(Calendar.YEAR); 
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
  			
  			//Se valida si la nueva fecha es un día del fin de semana o un día inhábil para sumar a los días límite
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
}
