package mx.ift.sns.web.backend.lazymodels;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.time.DateUtils;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.web.backend.cidn.DetalleAsignacionCodigoIdn;

public class AsignacionCodigoIdnLazyModel extends LazyDataModel<DetalleAsignacionCodigoIdn> {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(AsignacionCodigoIdnLazyModel.class);

    /** Filtros de búsqueda. */
    private FiltrosBusquedaSolicitudesCodigoIdaIdo filtros;

    /** Colección de objetos. */
    private List<DetalleAsignacionCodigoIdn> dataSource;

    /** Servicio. */
    private IAsignacionCodIdnService service;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;
    
    /** Parseador de fechas. */
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    /**
    * service para obtener fechas inhábiles
    */
	private ICalendarioService calendarioService;


	private static final Object CDG_OFICIO_PREVENCION = "8";
	
	private static final Object CDG_OFICIO_DESECHAMIENTO = "11";
	
	private static final Object CDG_OFICIO_NEGATIVA = "9";
	
    /** Constructor. */
    public AsignacionCodigoIdnLazyModel() {
        dataSource = new ArrayList<DetalleAsignacionCodigoIdn>(1);
    }

    @Override
    public DetalleAsignacionCodigoIdn getRowData(String rowKey) {
        for (DetalleAsignacionCodigoIdn detAsigCod : dataSource) {
            if (detAsigCod.getConsecutivo().equals(rowKey)) {
                return detAsigCod;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleAsignacionCodigoIdn detAsigCod) {
        return detAsigCod.getConsecutivo();
    }

    @Override
    public List<DetalleAsignacionCodigoIdn> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || service == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleAsignacionCodigoIdn>(1);
        }

        try {
            // Información de paginación. El resto de filtros
            // viene dado por el bean que instancia el objeto.
            filtros.setUsarPaginacion(true);
            filtros.setResultadosPagina(pageSize);

            if (resetPaginacion) {
                filtros.setNumeroPagina(0);
                resetPaginacion = false;
                this.setRowCount(service.findAllSolicitudesAsignacionCodigosCount(filtros));
            } else {
                filtros.setNumeroPagina(first);
            }

            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(filtros.toString());
            }

            dataSource.clear();
            // dataSource.addAll(service.findAllSolicitudesRedistribucion(filtros));
            List<SolicitudAsignacionCodIdn> lista = service.findAllSolicitudesAsignacionCodigos(filtros);
            if (lista != null && lista.size() > 0) {
                for (SolicitudAsignacionCodIdn pSolicitud : lista) {
                	String folioVe=filtros.getOficioPstSolicitante();
                    dataSource.add(getDetalleAsignacionCodIdn(pSolicitud,folioVe));
                }
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            dataSource = new ArrayList<DetalleAsignacionCodigoIdn>(1);
        }

        return dataSource;
    }
    private DetalleAsignacionCodigoIdn getDetalleAsignacionCodIdn(SolicitudAsignacionCodIdn pSolicitud, String folioVe) {
    	DetalleAsignacionCodigoIdn det = new DetalleAsignacionCodigoIdn();
        
        det.setConsecutivo(String.valueOf(pSolicitud.getId()));
        det.setIdTramiteControl(pSolicitud.getIdTramiteControl());
        det.setSolicitante(pSolicitud.getProveedorSolicitante().getNombre());
        det.setEstatus(pSolicitud.getEstadoSolicitud().getDescripcion());
        det.setNombreCorto(pSolicitud.getProveedorSolicitante().getNombreCorto());
        det.setFechaSolicitud(pSolicitud.getFechaSolicitud());
        det.setNumOficioAsignacion(pSolicitud.getNumOficioSolicitante());
        det.setFechaOficioAsignacion(pSolicitud.getFechaAsignacion());
        det.setCancelarDisponible(!pSolicitud.getEstadoSolicitud().getCodigo()
                .equals(EstadoSolicitud.SOLICITUD_CANCELADA));
        if (pSolicitud.getCalculoSolicitudSemaforo() != null)
            det.setSemaforo(pSolicitud.getCalculoSolicitudSemaforo().getRutaImagenBandColor());
        
        det.setSolicitud(pSolicitud);

        if (pSolicitud.getFechaPrevencion() != null) {
        	det.setFechaPrevencion(sdf.format(pSolicitud.getFechaPrevencion()));
        }
        if (pSolicitud.getFechaRespuestaPrevencion() != null) {
        	det.setFechaRespuestaPrevencion(sdf.format(pSolicitud.getFechaRespuestaPrevencion()));
        }
        if (pSolicitud.getFechaSolicitudProrroga() != null) {
        	det.setFechaSolicitudProrroga(sdf.format(pSolicitud.getFechaSolicitudProrroga()));
        }
        if (pSolicitud.getFechaRespuestaProrroga() != null) {
        	det.setFechaRespuestaSolicitudProrroga(sdf.format(pSolicitud.getFechaRespuestaProrroga()));
        }
        if (pSolicitud.getFechaDesistimiento() != null) {
        	det.setFechaDesistimiento(sdf.format(pSolicitud.getFechaDesistimiento()));
        }
        if (pSolicitud.getFechaDesechamiento() != null) {
        	det.setFechaDesechamiento(sdf.format(pSolicitud.getFechaDesechamiento()));
        }
        if (pSolicitud.getFechaNegativa() != null) {
        	det.setFechaNegativa(sdf.format(pSolicitud.getFechaNegativa()));
        }
        
		if (pSolicitud.getOficios() != null && !pSolicitud.getOficios().isEmpty() && folioVe != null) {
			for (Oficio of : pSolicitud.getOficios()) {
				if (of.getNumOficio().equals(folioVe)) {
					det.setNumOficioAsignacion(of.getNumOficio());
					det.setTipoOficio(of.getTipoDestinatario().getDescripcion());
				}
			}
		}
        
        else if (pSolicitud.getOficios() != null && !pSolicitud.getOficios().isEmpty()) {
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
            	det.setTipoOficio("Múltiples");
            } else if (!multiples && tipoOficio != null) {
            	det.setTipoOficio(tipoOficio);
            }
        }
		
		//se buscan los oficios para mostrar en la columna adecuada
        if (pSolicitud.getOficios() != null && !pSolicitud.getOficios().isEmpty()) {
        	for(Oficio of: pSolicitud.getOficios()) {
        		if(of.getTipoDestinatario().getCdg().equals(CDG_OFICIO_PREVENCION)){
        			det.setOficioPrevencion(of.getNumOficio());
        		}
        		if(of.getTipoDestinatario().getCdg().equals(CDG_OFICIO_DESECHAMIENTO)){
        			det.setOficioDesechamiento(of.getNumOficio());
        		}
        		if(of.getTipoDestinatario().getCdg().equals(CDG_OFICIO_NEGATIVA)){
        			det.setOficioNegativa(of.getNumOficio());
        		}
        	}
        }
        if(pSolicitud.getFechaPrevencion()!=null) {
        	String fLimitePrevencion = null;
			try {
				fLimitePrevencion = sdf.format(calculaFechaLimite(5, pSolicitud.getFechaPrevencion()));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        	det.setFechaLimiteResponderPrevencion(fLimitePrevencion);
        	if(pSolicitud.getFechaSolicitudProrroga()!=null) {
        		String fLimiteProrroga = null;
				try {
					fLimiteProrroga = sdf.format(calculaFechaLimite(8, pSolicitud.getFechaPrevencion()));
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
        		det.setFechaLimiteResponderProrroga(fLimiteProrroga);
        	}
        }
        
        return det;
    }

    private DetalleAsignacionCodigoIdn getDetalleAsignacionCodIdn(SolicitudAsignacionCodIdn pSolicitud) {
        return getDetalleAsignacionCodIdn(pSolicitud,null);

    }

    /** Resetea los valores de búsqueda. */
    public void clear() {
        resetPaginacion = true;
    }

    // GETTERS & SETTERS
    public FiltrosBusquedaSolicitudesCodigoIdaIdo getFiltros() {
        return filtros;
    }

    public void setFiltros(FiltrosBusquedaSolicitudesCodigoIdaIdo filtros) {
        this.filtros = filtros;
    }

    public IAsignacionCodIdnService getService() {
        return service;
    }

    public void setService(IAsignacionCodIdnService service) {
        this.service = service;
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

	public ICalendarioService getCalendarioService() {
		return calendarioService;
	}

	public void setCalendarioService(ICalendarioService calendarioService) {
		this.calendarioService = calendarioService;
	}

}
