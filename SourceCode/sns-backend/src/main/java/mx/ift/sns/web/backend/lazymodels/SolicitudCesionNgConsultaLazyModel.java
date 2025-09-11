package mx.ift.sns.web.backend.lazymodels;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.ng.CesionSolicitadaNg;
import mx.ift.sns.modelo.ng.SolicitudCesionNg;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.ng.cesion.DetalleConsultaCesionNg;
import mx.ift.sns.web.backend.util.PaginatorUtil;

import org.apache.commons.lang3.time.DateUtils;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementación LazyModel para consulta Lazy de objetos DetalleConsultaCesionNg de Solicitudes de Cesión.
 */
public class SolicitudCesionNgConsultaLazyModel extends LazyDataModel<DetalleConsultaCesionNg> {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudCesionNgConsultaLazyModel.class);

	private static final Object CDG_OFICIO_PREVENCION = "8";
	
	private static final Object CDG_OFICIO_DESECHAMIENTO = "11";
	
	private static final Object CDG_OFICIO_NEGATIVA = "9";

    /** Colección de objetos. */
    private List<DetalleConsultaCesionNg> dataSource;

    /** Filtros de búsqueda. */
    private FiltroBusquedaSolicitudes filtros;

    /** Parseador de fechas. */
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    /** Servicio. */
    private INumeracionGeograficaService service;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;
    
    /**
    * service para obtener fechas inhábiles
    */
	private ICalendarioService calendarioService;

    /** Constructor. */
    public SolicitudCesionNgConsultaLazyModel() {
        dataSource = new ArrayList<DetalleConsultaCesionNg>(1);
    }

    @Override
    public DetalleConsultaCesionNg getRowData(String rowKey) {
        for (DetalleConsultaCesionNg detSol : dataSource) {
            if (detSol.getConsecutivo().equals(rowKey)) {
                return detSol;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleConsultaCesionNg pDetSol) {
        return pDetSol.getConsecutivo();
    }

    @Override
    public List<DetalleConsultaCesionNg> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || service == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleConsultaCesionNg>(1);
        }

        try {
            // Información de paginación. El resto de filtros
            // viene dado por el bean que instancia el objeto.
            filtros.setUsarPaginacion(true);

            // Se saca la consulta del número de elementos para que se realice independientemente de si
            // se está paginando, buscando o eliminando registros de la tabla, de forma que el número de
            // elementos sea siempre el correcto y no pase que se queden páginas inexistentes cuando se
            // eliminan registros.
            this.setRowCount(service.findAllSolicitudesCesionCount(filtros));

            if (resetPaginacion) {
                filtros.setNumeroPagina(0);
                resetPaginacion = false;
            } else {
                // Se establece la página a mostrar dependiendo de los elementos totales, el primer elemento
                // a mostrar y el número de elementos por página.
                filtros.setNumeroPagina(PaginatorUtil.getPagina(this.getRowCount(),
                        first, filtros.getResultadosPagina()));
            }

            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(filtros.toString());
            }

            dataSource.clear();
            List<SolicitudCesionNg> listaSolicitudes = service.findAllSolicitudesCesion(filtros);
            for (SolicitudCesionNg solCes : listaSolicitudes) {
                dataSource.add(this.getDetalleCesion(solCes));
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado: ", e);
            dataSource = new ArrayList<DetalleConsultaCesionNg>(1);
        }

        return dataSource;
    }
    
    private  List<SolicitudCesionNg> process ( List<SolicitudCesionNg> solicitudesSesion){
    	
    	return solicitudesSesion;
    }

    /**
     * Crea un objeto DetalleConsultaCesionNg con la información de la Solicitud de Cesión dada.
     * @param pSolicitud Información de la Solicitud de Cesión.
     * @return Objeto DetalleConsultaCesionNg con la información relevante para la tabla.
     * @throws ParseException 
     */
    private DetalleConsultaCesionNg getDetalleCesion(SolicitudCesionNg pSolicitud) throws ParseException {

        DetalleConsultaCesionNg detCes = new DetalleConsultaCesionNg();
        detCes.setConsecutivo(pSolicitud.getId().toString());
        detCes.setEstatus(pSolicitud.getEstadoSolicitud().getDescripcion());
        detCes.setNumOficio(pSolicitud.getNumOficioSolicitante());
        detCes.setCancelarDisponible(!pSolicitud.getEstadoSolicitud().getCodigo()
                .equals(EstadoSolicitud.SOLICITUD_CANCELADA));
        detCes.setFechaSolicitud(FechasUtils.fechaToString(pSolicitud.getFechaSolicitud()));
        detCes.setFechaAsignacion(FechasUtils.fechaToString(pSolicitud.getFechaAsignacion()));
        detCes.setFechaDesechamiento(FechasUtils.fechaToString(pSolicitud.getFechaDesechamiento()));
        detCes.setIdTramiteControl(pSolicitud.getIdTramiteControl());
        detCes.setSolicitud(pSolicitud);
        
        if (pSolicitud.getProveedorSolicitante() != null) {
            detCes.setCedente(pSolicitud.getProveedorSolicitante().getNombre());
        }
        if (pSolicitud.getProveedorCesionario() != null) {
            detCes.setCesionario(pSolicitud.getProveedorCesionario().getNombre());
        }
        if (pSolicitud.getCalculoSolicitudSemaforo() != null) {
        	detCes.setSemaforo(pSolicitud.getCalculoSolicitudSemaforo().getRutaImagenBandColor());
        }
        if (pSolicitud.getFechaPrevencion() != null) {
        	detCes.setFechaPrevencion(sdf.format(pSolicitud.getFechaPrevencion()));
        }
        if (pSolicitud.getFechaRespuestaPrevencion() != null) {
        	detCes.setFechaRespuestaPrevencion(sdf.format(pSolicitud.getFechaRespuestaPrevencion()));
        }
        if (pSolicitud.getFechaSolicitudProrroga() != null) {
        	detCes.setFechaSolicitudProrroga(sdf.format(pSolicitud.getFechaSolicitudProrroga()));
        }
        if (pSolicitud.getFechaRespuestaProrroga() != null) {
        	detCes.setFechaRespuestaSolicitudProrroga(sdf.format(pSolicitud.getFechaRespuestaProrroga()));
        }
        if (pSolicitud.getFechaDesistimiento() != null) {
        	detCes.setFechaDesistimiento(sdf.format(pSolicitud.getFechaDesistimiento()));
        }
        if (pSolicitud.getFechaNegativa() != null) {
        	detCes.setFechaNegativa(sdf.format(pSolicitud.getFechaNegativa()));
        }

        // Revisamos las fechas de Cesión. Si son iguales serán la fecha que se indique. Si no,
        // se mostrará "Multiples"
        if (pSolicitud.getCesionesSolicitadas() != null) {
            boolean multiples = false;
            Date fecha = null;
            for (CesionSolicitadaNg cesSol : pSolicitud.getCesionesSolicitadas()) {
                if (fecha == null) {
                    fecha = cesSol.getFechaCesion();
                } else {
                    if (cesSol.getFechaCesion()==null || fecha.compareTo(cesSol.getFechaCesion()) != 0) {
                        multiples = true;
                        break;
                    }
                }
            }
            if (multiples) {
                detCes.setFechaImplementacion("Múltiples");
            } else {
                detCes.setFechaImplementacion(FechasUtils.fechaToString(fecha));
            }
        }

        if (pSolicitud.getOficios() != null && !pSolicitud.getOficios().isEmpty()) {
        	boolean multiples = false;
            String tipoOficioId = null;
            String tipoOficio = null;
            for (Oficio of : pSolicitud.getOficios()) {

            	//Filtramos los oficios que no son los que se ocupan en la busqueda
            	//ya que en la tabla de CAT_TIPO_DESTINATARIO hay de todo
            	if (of.getTipoDestinatario().getEsFiltroBusqueda() == null) {
            		continue;
            	}
            	
                if (tipoOficioId == null) {
                	tipoOficioId = of.getTipoDestinatario().getCdg();
                	tipoOficio = of.getTipoDestinatario().getDescripcion();
                } else {
                    if (!tipoOficioId.equalsIgnoreCase(of.getTipoDestinatario().getCdg())) {
                        multiples = true;
                        break;
                    }
                }
            }
            if (multiples) {
            	detCes.setTipoOficio("Múltiples");
            } else if (!multiples && tipoOficio != null) {
            	detCes.setTipoOficio(tipoOficio);
            }
        }
        //se buscan los oficios para mostrar en la columna adecuada
        if (pSolicitud.getOficios() != null && !pSolicitud.getOficios().isEmpty()) {
        	for(Oficio of: pSolicitud.getOficios()) {
        		if(of.getTipoDestinatario().getCdg().equals(CDG_OFICIO_PREVENCION)){
        			detCes.setOficioPrevencion(of.getNumOficio());
        		}
        		if(of.getTipoDestinatario().getCdg().equals(CDG_OFICIO_DESECHAMIENTO)){
        			detCes.setOficioDesechamiento(of.getNumOficio());
        		}
        		if(of.getTipoDestinatario().getCdg().equals(CDG_OFICIO_NEGATIVA)){
        			detCes.setOficioNegativa(of.getNumOficio());
        		}
        	}
        }
        if(pSolicitud.getFechaPrevencion()!=null) {
        	String fLimitePrevencion=sdf.format(calculaFechaLimite(5, pSolicitud.getFechaPrevencion()));
        	detCes.setFechaLimiteResponderPrevencion(fLimitePrevencion);
        	if(pSolicitud.getFechaSolicitudProrroga()!=null) {
        		String fLimiteProrroga=sdf.format(calculaFechaLimite(8, pSolicitud.getFechaPrevencion()));
        	    detCes.setFechaLimiteResponderProrroga(fLimiteProrroga);
        	}
        }
        
        return detCes;
    }
  //Método que devuelve el día límite + 1 a fin de validar que la fecha actual sea anterior a dicho día
    private Date calculaFechaLimite(Integer diasLimite, Date fechaInicial) throws ParseException  {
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
		fechaInicial=DateUtils.addDays(fechaInicial, -1);
		
		return fechaInicial;
	}

    /** Resetea los valores de búsqueda. */
    public void clear() {
        resetPaginacion = true;
    }

    // GETTERS & SETTERS

    /**
     * Asocia los filtros que se usarán en las búsquedas.
     * @param filtros FiltroBusquedaSolicitudes
     */
    public void setFiltros(FiltroBusquedaSolicitudes filtros) {
        this.filtros = filtros;
    }

    /**
     * Asocia el servicio que se usarán en las búsquedas.
     * @param service INumeracionGeograficaService
     */
    public void setService(INumeracionGeograficaService service) {
        this.service = service;
    }

	public ICalendarioService getCalendarioService() {
		return calendarioService;
	}

	public void setCalendarioService(ICalendarioService calendarioService) {
		this.calendarioService = calendarioService;
	}
    
    

}
