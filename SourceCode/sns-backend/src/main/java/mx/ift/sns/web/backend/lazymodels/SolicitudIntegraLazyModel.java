
package mx.ift.sns.web.backend.lazymodels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudes;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.nng.redistribucion.integracion.DetalleConsultaIntegracionNng;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * @author MAVO
 *
 */
public class SolicitudIntegraLazyModel extends LazyDataModel<DetalleConsultaIntegracionNng> {

    /**
	 * Serialización
	 */
	private static final long serialVersionUID = 7479934673969714977L;

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudAsignacionNngBloqueLazyModel.class);

    /** Colección de objetos. */
    private List<DetalleConsultaIntegracionNng> dataSource;

    /** Identificador del Componente JSF de mensajes asociado a las búsquedas. */
    private String messagesId = null;

    /** Filtros de búsqueda. */
    private FiltroBusquedaSolicitudes filtros;
    
    /** Servicio. */
    private INumeracionNoGeograficaFacade facade;

    /** Indica si hay que resetear la paginación. */
    private boolean resetPaginacion = true;
    
    /**Constructor**/
    public SolicitudIntegraLazyModel() {
    	 dataSource = new ArrayList<DetalleConsultaIntegracionNng>(1);
	}
    
    @Override
    public DetalleConsultaIntegracionNng getRowData(String rowKey) {
        for (DetalleConsultaIntegracionNng detalle : dataSource) {
            if (detalle.getSolicitud().getId().toString().equals(rowKey)) {
                return detalle;
            }
        }
        return null;
    }

    @Override
    public Object getRowKey(DetalleConsultaIntegracionNng detalle) {
        return detalle.getSolicitud().getId().toString();
    }

    @Override
    public List<DetalleConsultaIntegracionNng> load(int first, int pageSize, String sortField, SortOrder sortOrder,
            Map<String, Object> filters) {

        if (filtros == null || facade == null) {
            LOGGER.error("Error en la carga, el servicio o los filtros no se han definido.");
            return new ArrayList<DetalleConsultaIntegracionNng>(1);
        }

        try {
            // Información de paginación. El resto de filtros
            // viene dado por el bean que instancia el objeto.
            filtros.setUsarPaginacion(true);
            filtros.setResultadosPagina(pageSize);
         if (LOGGER.isDebugEnabled()) {
        	LOGGER.debug("LOS FILTROS A PASAR SON:");
        	 
        	LOGGER.debug("consecutivo:"+filtros.getConsecutivo());
        	LOGGER.debug("foliove:"+filtros.getFolioVE());
        	LOGGER.debug("pst:"+filtros.getProveedor());
        	LOGGER.debug("clave:"+filtros.getClaveServicio());
        	LOGGER.debug("sna:"+filtros.getSna());
        	LOGGER.debug("estatus:"+filtros.getEstado());
         }

            // Se saca la consulta del número de elementos para que se realice independientemente de si
            // se está paginando, buscando o eliminando registros de la tabla, de forma que el número de
            // elementos sea siempre el correcto y no pase que se queden páginas inexistentes cuando se
            // eliminan registros.
            this.setRowCount(facade.findAllSolicitudesIntegraBloqueCount(filtros));

            if (resetPaginacion) {
                filtros.setNumeroPagina(0);
                resetPaginacion = false;
            } else {
                // Se establece la página a mostrar dependiendo de los elementos totales, el primer elemento
                // a mostrar y el número de elementos por página.
                filtros.setNumeroPagina(PaginatorUtil.getPagina(this.getRowCount(),
                        first, filtros.getResultadosPagina()));
            }

            dataSource.clear();
            // Búsqueda con paginación
            List<SolicitudIntegracionCIR> listaSolicitudes = facade.findAllSolicitudesIntegraBloque(filtros);
            LOGGER.debug("Encontró "+ listaSolicitudes.size() + " solicitudes");
            for (SolicitudIntegracionCIR sol : listaSolicitudes) {
                dataSource.add(this.getDetalleSolicitud(sol));
            }

            if (LOGGER.isDebugEnabled()) {
                StringBuffer trace = new StringBuffer("Paginando, ");
                trace.append("First(").append(first).append("), ");
                trace.append("PageSize(").append(pageSize).append("), ");
                trace.append("Filters: ").append(filtros.toString());
                LOGGER.debug(trace.toString());
            }

            // Indicaciones si no hay resultados
            if (dataSource.isEmpty() && (!StringUtils.isEmpty(messagesId))) {
                MensajesBean.addInfoMsg(messagesId, "No se han encontrado resultados para la búsqueda indicada");
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado: ", e);
            MensajesBean.addErrorMsg(messagesId, Errores.ERROR_0004);
            dataSource = new ArrayList<DetalleConsultaIntegracionNng>(1);
        }

        return dataSource;
    }

    /**
     * Obtiene el detalle.
     * @param sol solicitud
     * @return DetalleConsultaAsignacion
     */
    private DetalleConsultaIntegracionNng getDetalleSolicitud(SolicitudIntegracionCIR sol) {

    	DetalleConsultaIntegracionNng detSol = new DetalleConsultaIntegracionNng();

        detSol.setSolicitud(sol);

        if (sol.getCalculoSolicitudSemaforo() != null) {
        	detSol.setSemaforo(sol.getCalculoSolicitudSemaforo().getRutaImagenBandColor());
        }
        
        if (sol.getOficios() != null && !sol.getOficios().isEmpty()) {
        	boolean multiples = false;
            String tipoOficioId = null;
            String tipoOficio = null;
            for (Oficio of : sol.getOficios()) {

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
            	detSol.setTipoOficio("Múltiples");
            } else if (!multiples && tipoOficio != null) {
            	detSol.setTipoOficio(tipoOficio);
            }
        }
        
        return detSol;
    }

    /** Resetea los valores de búsqueda. */
    public void clear() {
    	this.filtros.clear();
        resetPaginacion = true;
        dataSource.clear();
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
     * @param facade INumeracionGeograficaService
     */
    public void setService(INumeracionNoGeograficaFacade facade) {
        this.facade = facade;
    }

    /**
     * @return the resetPaginacion
     */
    public boolean isResetPaginacion() {
        return resetPaginacion;
    }

    /**
     * @param resetPaginacion the resetPaginacion to set
     */
    public void setResetPaginacion(boolean resetPaginacion) {
        this.resetPaginacion = resetPaginacion;
    }

    /**
     * @return the facade
     */
    public INumeracionNoGeograficaFacade getFacade() {
        return facade;
    }

    /**
     * @param facade the facade to set
     */
    public void setFacade(INumeracionNoGeograficaFacade facade) {
        this.facade = facade;
    }
}
