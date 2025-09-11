package mx.ift.sns.web.backend.mnc.liberacion;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.mnc.IDevolucionLiberacionFacade;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudLiberacionMncLazyModel;
import mx.ift.sns.web.backend.util.PaginatorUtil;

/**
 * Clase que permite manejar las busquedas de solicitudes de Devolución/Liberación de MNC
 * @author MAVO
 * @since 19/09/2023
 * 
 */
@ManagedBean(name = "consultarLiberacionesMncBean")
@ViewScoped
public class ConsultarLiberacionesMncBean implements Serializable {

	/**
     * Serial UID.
     */
	private static final long serialVersionUID = 3022507670985738238L;

    /** Logger de la clase . */
    private static final Logger log = LoggerFactory.getLogger(ConsultarLiberacionesMncBean.class);
    
    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_ConsultarLiberacionesMnc";
    
	/** Servicio de datos de Solicitudes de Liberacion de MNC */
    private ConsultaLiberacionMncForm dataForm;
    
    /** Model de la tabla de solicitudes. */
    private SolicitudLiberacionMncLazyModel solicitudesLiberacionModel;
    
    /** Filtros de busqueda. */
    private FiltroBusquedaSolicitudesMNC filtros;

    /** Servicio de Devolucion/Liberacion. */
    @EJB(mappedName = "DevolucionLiberacionFacade")
    private IDevolucionLiberacionFacade libFacade;
    
    /**Referencia al Bean de solicitudes de Liberación de MNC*/
    @ManagedProperty("#{solicitudLiberacionMncBean}")
    private SolicitudLiberacionMNCBean solicitudLiberacionMncBean;
    
    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;
    
    
    /** Constructor, por defecto vacío. */
    public ConsultarLiberacionesMncBean() {
	}
    
    /**  
     * Método invocado al cargar terminar de instanciar el bean para inicializar los valores del formulario.
     */
    @PostConstruct
    public void init() {

    	try {
    		
    		log.debug("Entra al init");
    		//Inicializamos lo valores
    		dataForm = new ConsultaLiberacionMncForm();
    		// Cargamos el prefijo del numero de oficion
			dataForm.setPrefijoOficio(libFacade.getParamByName(Parametro.PREFIJO));
			dataForm.setNumeroOficio(dataForm.getPrefijoOficio());
    		 // Cargamos el combo de tipo de oficio
    		dataForm.setListaTipoOficios(libFacade.findAllTiposDestinatarioParaFiltros());            
            // Cargamos el combo de proveedores
    		dataForm.setListaProveedores(libFacade.findAllProveedores());
    		 // Cargamos el combo de estados de la solicitud
    		dataForm.setListaEstados(libFacade.findAllEstadosSolicitud());

    		// Carga Lazy y Filtros de búsqueda
	        filtros = new FiltroBusquedaSolicitudesMNC();
	        filtros.setIdEstadoSolicitud(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
	        filtros.setResultadosPagina(
	        		 PaginatorUtil.getRegistrosPorPagina(libFacade,Parametro.REGISTROS_POR_PAGINA_BACK));
	        dataForm.setRegistroPorPagina(filtros.getResultadosPagina());

	        solicitudesLiberacionModel = new SolicitudLiberacionMncLazyModel();
	        solicitudesLiberacionModel.setFiltros(filtros);
	        solicitudesLiberacionModel.setService(libFacade);
    		
    	}catch(Exception e) {
    		 log.error("Error al cargar el post constructor de ConsultarLiberacionesMncBean ",e);
    		 e.printStackTrace();
             MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
    	}
    }
   
   
    /*
     * Limpia los datos del formulario de búsqueda
     */
    public void limpiarBusqueda() {
    	dataForm.resetForm();
    	filtros.clear();
    	solicitudesLiberacionModel = null;
    }
    
    /** Carga la busqueda de solicitudes de liberación MNC. */
    public void realizarBusqueda() {

    	try {
    		if (solicitudesLiberacionModel == null) {
                filtros = new FiltroBusquedaSolicitudesMNC();
                solicitudesLiberacionModel = new SolicitudLiberacionMncLazyModel();
                solicitudesLiberacionModel.setFiltros(filtros);
                solicitudesLiberacionModel.setService(libFacade);
            }

    		// Resetamos los filtros y objeto lazy
	        filtros.clear();
	        solicitudesLiberacionModel.clear();
	        
	        //Seteamos el numero de registros por pagina
	        filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(libFacade,
	                Parametro.REGISTROS_POR_PAGINA_BACK));
	
	        // Filtro de valor de consecutivo
	        if (!StringUtils.isEmpty(dataForm.getConsecutivo())) {
	            if (StringUtils.isNumeric(dataForm.getConsecutivo())) {
	                if (StringUtils.length(dataForm.getConsecutivo()) <= 9) {
	                    filtros.setConsecutivo(Integer.valueOf(dataForm.getConsecutivo()));
	                } else {
	                    MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0007), "");
	                }
	            } else {
	                MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0007), "");
	            }
	        }

	        //Filtro de Folio VE
	        if (!StringUtils.isEmpty(dataForm.getFolioVE())) { // el método valida que no sea nulo o vacio
	            filtros.setFolioVE(Integer.valueOf(dataForm.getFolioVE()));
	        }

	        //Filtro pst cedente
	        if (dataForm.getProveedor() != null) {
	        	filtros.setIdPSTSolicitante(dataForm.getProveedor().getId().intValue());
	        }
	        
	        //Filtro de Número de Oficio
 			if (!StringUtils.isEmpty(dataForm.getNumeroOficio()) && !dataForm.getNumeroOficio().equals(dataForm.getPrefijoOficio())) {
 				filtros.setOficioPstSolicitante(dataForm.getNumeroOficio());
 			}    			
	        
	        //Filtros de fechas (si no se han seleccionado son nulos)
	        filtros.setFechaSolicitudDesde(dataForm.getFechaDesdeSolicitud());
	        filtros.setFechaSolicitudHasta(dataForm.getFechaHastaSolicitud());
	        filtros.setFechaImplementacionDesde(dataForm.getFechaDesdeLiberacion());
	        filtros.setFechaImplementacionHasta(dataForm.getFechaHastaLiberacion());
	        filtros.setFechaOficio(dataForm.getFechaOficio());

	        //Filtro de codigo de red movil
	        if (!StringUtils.isEmpty(dataForm.getMnc())) { // el método valida que no sea nulo o vacio
	            filtros.setIdMnc(Integer.valueOf(dataForm.getMnc()));
	        }

	        //Filtro del estado de la solicitud
	        if (dataForm.getEstadoSeleccionado() != null) {
	        	filtros.setIdEstadoSolicitud(dataForm.getEstadoSeleccionado().getCodigo());
	        }
	        
	        //Filtro del tipo de oficios de la solicitud
	        if (dataForm.getTipoOficioSeleccionado() != null) {
	        	filtros.setIdTipoDestinatario(Integer.valueOf(dataForm.getTipoOficioSeleccionado().getCdg()));
	        }
	        
	        PaginatorUtil.resetPaginacion("FRM_ConsultarLiberacionesMnc:TBL_SolicitudesLiberacion",
	                filtros.getResultadosPagina());
	        
	        solicitudesLiberacionModel.setFiltros(filtros);
    	}catch(Exception e) {
    		log.debug("Error inesperado: ", e);
    		MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
    	}
    }
    /**
     * Edita el registro seleccionado.
     */
    public void editarSolicitud() {
    	log.debug("EDITAR SOLICICITUD SELECCIONADA");
        try {
            if (dataForm.getRegistroSeleccionado() != null && solicitudLiberacionMncBean != null) {
            	SolicitudLiberacionMnc sol = 
            			libFacade.getSolicitudAsignacionEagerLoad(new BigDecimal(dataForm.getRegistroSeleccionado()));
            	
            	solicitudLiberacionMncBean.cargarSolicitud(sol);

            }
        } catch (Exception e) {
        	log.error("Error al editar la solicitud"+e.getStackTrace());
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /*
     * Método que sirve para mandar a generar un oficio desde la tabla de consulta
     */
    public void generaOficio(BigDecimal idSolicitud) {
    	log.debug("Generar oficio de solicitud seleccionada");
    	try {
    		
    		SolicitudLiberacionMnc solicitudLiberacion = libFacade.getSolicitudLiberacionById(idSolicitud);
    		
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud(solicitudLiberacion);
            generadorOficiosBean.cargaOficio();
        } catch (Exception e) {
        	log.error("Error al generar Oficio",e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /**
     * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes.
     */
    public void eliminarSolicitud() {
    	SolicitudLiberacionMnc sol= new SolicitudLiberacionMnc();
    	sol.setId(new BigDecimal(dataForm.getRegistroSeleccionado()));
    	cancelaSolicitud(sol);
    }
    /*
     * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes.
     */
    public void cancelaSolicitud(SolicitudLiberacionMnc solicitud) {
    	log.debug("Cancelar solicitud seleccionada");
    	
    	 try {
			
			  if (!libFacade.isSolicitudEjecutada(solicitud)) {
			  
				  EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
				  estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
				  
				  solicitud.setEstadoSolicitud(estadoSolicitud);
				  
				  solicitud = libFacade.saveSolicitudLiberacion(solicitud);
				  
				  if (dataForm.getEstadoSeleccionado() == null) { 
					  EstadoSolicitud estado = new
					  EstadoSolicitud(); estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
					  dataForm.setEstadoSeleccionado(estado); 
				  }
			  
			  } else { MensajesBean .addErrorMsg(MSG_ID,
			  "No se pueden cancelar solicitudes de asignación" +
			  " con numeraciones en estado asignada o pendiente.", ""); }
			 
    	 } catch (Exception e) {
    		 log.error("Error al cancelar una solicitud ",e);
             MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
         }
    }
    
    

	/**Metodo que permite obtener el valor
	 * @return  dataForm
	 */
	public ConsultaLiberacionMncForm getDataForm() {
		return dataForm;
	}

	/**Método que permite agregar el valor
	 * @param dataForm the dataForm to set
	 */
	public void setDataForm(ConsultaLiberacionMncForm dataForm) {
		this.dataForm = dataForm;
	}

	/**Metodo que permite obtener el valor
	 * @return  solicitudLiberacionMncBean
	 */
	public SolicitudLiberacionMNCBean getSolicitudLiberacionMncBean() {
		return solicitudLiberacionMncBean;
	}

	/**Método que permite agregar el valor
	 * @param solicitudLiberacionMncBean the solicitudLiberacionMncBean to set
	 */
	public void setSolicitudLiberacionMncBean(SolicitudLiberacionMNCBean solicitudLiberacionMncBean) {
		this.solicitudLiberacionMncBean = solicitudLiberacionMncBean;
	}

	/**Metodo que permite obtener el valor
	 * @return  solicitudesLiberacionModel
	 */
	public SolicitudLiberacionMncLazyModel getSolicitudesLiberacionModel() {
		return solicitudesLiberacionModel;
	}

	/**Método que permite agregar el valor
	 * @param solicitudesLiberacionModel the solicitudesLiberacionModel to set
	 */
	public void setSolicitudesLiberacionModel(SolicitudLiberacionMncLazyModel solicitudesLiberacionModel) {
		this.solicitudesLiberacionModel = solicitudesLiberacionModel;
	}

	/**Metodo que permite obtener el valor
	 * @return  generadorOficiosBean
	 */
	public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}

	/**Método que permite agregar el valor
	 * @param generadorOficiosBean the generadorOficiosBean to set
	 */
	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
	}
}
