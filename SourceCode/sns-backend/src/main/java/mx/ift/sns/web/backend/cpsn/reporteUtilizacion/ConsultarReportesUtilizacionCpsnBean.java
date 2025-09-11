package mx.ift.sns.web.backend.cpsn.reporteUtilizacion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.config.Parametro;
import mx.ift.sns.modelo.cpsn.ArchivoTramiteH6H1;
import mx.ift.sns.modelo.cpsn.SolicitudRuCpsn;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCpsn;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cpsn.ICodigoCPSNFacade;
import mx.ift.sns.negocio.cpsn.IReporteUtilizacionCPSNService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudReporteUtilizacionCpsnConsultaLazyModel;
import mx.ift.sns.web.backend.ng.reporteUtilizacion.ConsultaArchivoDesconocidoBean;
import mx.ift.sns.web.backend.util.PaginatorUtil;


/** Bean asociado a la búsqueda de Reportes de Utilizacion de CPSI. */
@ManagedBean(name = "consultarReportesUtilizacionCpsnBean")
@ViewScoped
public class ConsultarReportesUtilizacionCpsnBean implements Serializable {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultarReportesUtilizacionCpsnBean.class);

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_ReportesUtilizacionMCN";
    
    /** Servicio de CodigoCPSN. */
    @EJB(mappedName = "ReporteUtilizacionCPSNService")
    private IReporteUtilizacionCPSNService cpsnFacade;

    /** Referencia al Bean de Solicitud de Asignaciones . */
    @ManagedProperty("#{solicitudReporteUtilizacionCpsnBean}")
    private SolicitudReporteUtilizacionCpsnBean solicitudReporteUtilizacionCpsnBean;
    
    /** Modelo Lazy para carga de solicitudes de Reportes de utilización CPSI. */
    private SolicitudReporteUtilizacionCpsnConsultaLazyModel solicitudesReportesUtilizacionModel;
    
    private String consecutivo;

    /** Proveedor seleccionado para la búsqueda. */
    private Proveedor proveedorSeleccionado;
    
    /** Catálogo de proveedores. */
    private List<Proveedor> listaProveedores;
    
    /** Año **/
    private String fecha;
    
    /** Estatus de entrega. */
    private String estatusEntrega;
    
    /** Estatus del reporte. */
    private String estatusReporte;
    
    /** Rango Inicial Fecha del reporte de Utilizacion. */
    private Date fechaRuDesde;
    
    /** Rango Inicial Fecha del reporte de Utilizacion. */
    private Date fechaRuHasta;
    
    /** Folio de la ventanilla electronica **/
    private String folioVE;
    
    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;
    
    /** Prefijo para la búsqueda de oficios. */
    private String prefijoOficio;
    
    /** Búsqueda por oficio del proveedor solicitante. */
    private String oficioPstSolicitante = "";
    
    /** Estatus de solicitud seleccionado para la búsqueda. */
    private EstadoSolicitud estatusSeleccionado;
    
    /** Catálogo de Estatus de solicitud. */
    private List<EstadoSolicitud> listaEstatus;
    
    /** Filtros de búsqueda de Solicitudes. */
    private FiltroBusquedaSolicitudesCpsn filtros;
    
    /** Solicitud seleccionada en la tabla de búsqueda de solicitudes. */
    private DetalleConsultaReporteUtilizacionCpsn solicitudSeleccionada;
    
    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;
    
    @ManagedProperty("#{consultaArchivoDesconocidoBean}")
    private ConsultaArchivoDesconocidoBean archivoDesconocidoBean;
    
    /** Constructor, por defecto vacío. */
    public ConsultarReportesUtilizacionCpsnBean() {
    	
    }
    
	/** JSR260, Método invocado al cargar terminar de instanciar el bean. */
    @PostConstruct
    public void init() {
        try {
            // Listado de proveedores de servicio
            listaProveedores = cpsnFacade.findAllProveedores();
            proveedorSeleccionado = new Proveedor();
            folioVE = null;



            // Carga Lazy y Filtros de búsqueda.
            filtros = new FiltroBusquedaSolicitudesCpsn();
            

            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(cpsnFacade,
                    Parametro.REGISTROS_POR_PAGINA_BACK));
            registroPorPagina = filtros.getResultadosPagina();
            EstadoSolicitud estadoSeleccionadoAux = new EstadoSolicitud();
            estadoSeleccionadoAux.setCodigo(EstadoSolicitud.REPORTE_EN_PROCESO);

           // filtros.setEstado(estadoSeleccionadoAux);
            solicitudesReportesUtilizacionModel = new SolicitudReporteUtilizacionCpsnConsultaLazyModel();
            solicitudesReportesUtilizacionModel.setFiltros(filtros);
            solicitudesReportesUtilizacionModel.setFacade(cpsnFacade);
            
            // Listado de estado de solicitudes
            listaEstatus = cpsnFacade.findAllEstadosRU();
            estatusSeleccionado = new EstadoSolicitud();
            estatusSeleccionado.setCodigo(null);
            

            // Plantilla de oficio PST Solicitante
            prefijoOficio = cpsnFacade.getParamByName(Parametro.PREFIJO);
            oficioPstSolicitante = new String(prefijoOficio);

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    public void generaOficio(ArchivoTramiteH6H1 solicitud) {
        try {
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud(solicitud);
            generadorOficiosBean.cargaOficio();
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Método invocado al pulsar sobre el botón 'Editar' en la tabla de solicitudes. */
    public void editarSolicitud() {
        try {
            if (solicitudSeleccionada != null && solicitudReporteUtilizacionCpsnBean != null) {
            	
            	ArchivoTramiteH6H1 solicitud = cpsnFacade.getReportesH6H1ById(solicitudSeleccionada.getIdArchivo());
            	solicitudReporteUtilizacionCpsnBean.cargarSolicitud(solicitud);
           
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /**
     * Método invocado al pulsar sobre el botón 'Editar' de la consulta general de solicitudes.
     * @param pSolicitud solicitud
     */
    public void editarSolicitud(Solicitud pSolicitud) {
        try {
            if (solicitudReporteUtilizacionCpsnBean != null) {
            	solicitudReporteUtilizacionCpsnBean.cargarSolicitud( (ArchivoTramiteH6H1) pSolicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    
    /** Método invocado al pulsar el botón 'buscar' sobre el buscador de solicitudes. */
    public void realizarBusqueda() {
        try {
            if (solicitudesReportesUtilizacionModel == null) {
                filtros = new FiltroBusquedaSolicitudesCpsn();
                solicitudesReportesUtilizacionModel = new SolicitudReporteUtilizacionCpsnConsultaLazyModel();
                solicitudesReportesUtilizacionModel.setFiltros(filtros);
                solicitudesReportesUtilizacionModel.setFacade(cpsnFacade);
            }

            // Resetamos los filtros
            filtros.clear();
            solicitudesReportesUtilizacionModel.clear();

            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(cpsnFacade,
                    Parametro.REGISTROS_POR_PAGINA_BACK));

            // Filtro de valor de consecutivo
            if (!StringUtils.isEmpty(consecutivo)) {
                if (StringUtils.isNumeric(consecutivo) && (StringUtils.length(consecutivo) <= 9)) {
                    filtros.setConsecutivo(consecutivo);
                } else {
                    MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0007);
                }
            }
            
            if (!StringUtils.isEmpty(estatusEntrega)) {
                if (estatusEntrega.equals("En tiempo")) {
                	filtros.setEstatusEntrega(new BigDecimal(0));
                } else {
                	filtros.setEstatusEntrega(new BigDecimal(1));
                }
            } 

            // El resto de parámetros si no se han seleccionado son nulos
            filtros.setFechaSolicitudDesde(fechaRuDesde);
            filtros.setFechaSolicitudHasta(fechaRuHasta);
            filtros.setProveedor(proveedorSeleccionado);
            filtros.setEstado(estatusSeleccionado);
            
            if (!StringUtils.isEmpty(fecha)) { // el método valida que no sea nulo o vacio
                filtros.setAnio(new BigDecimal(fecha));
            }
            
            if (!StringUtils.isEmpty(folioVE)) { // el método valida que no sea nulo o vacio
                filtros.setFolioVE(new BigDecimal(folioVE));
            }

            // Oficio del PST Solicitante
            if (!StringUtils.isEmpty(oficioPstSolicitante) && !oficioPstSolicitante.equals(prefijoOficio)) {
                filtros.setOficioPstSolicitante(oficioPstSolicitante);
            }

            PaginatorUtil.resetPaginacion("FRM_ConsultarReportesUtilizacionCPSN:TBL_SolicitudesReportesUtilizacionCPSN",
                    filtros.getResultadosPagina());

            // Si ha seleccionado fechas comprobamos que sean coherentes (VL1)
            if ((fechaRuDesde != null && fechaRuHasta != null)
                    && (fechaRuHasta.before(fechaRuDesde))) {
                MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            }

            if ((fechaRuDesde != null && fechaRuHasta != null)
                    && (fechaRuHasta.before(fechaRuDesde))) {
                MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    
    /**
     * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes.
     * @param solicitud solicitud
     */
    public void eliminarSolicitud(DetalleConsultaReporteUtilizacionCpsn pSolicitud) {
        try {
        	ArchivoTramiteH6H1 solicitudCancelar = cpsnFacade.getReportesH6H1ById(pSolicitud.getIdArchivo());
        	
            EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
            estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            
            solicitudCancelar.setEstadoSolicitud(estadoSolicitud);
            
            cpsnFacade.saveSolicitudRu(solicitudCancelar);

        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);

        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Método invocado al pulsar el botón 'limpiar' sobre el buscador de solicitudes. */
    public void limpiarBusqueda() {
        this.consecutivo = null;
        this.proveedorSeleccionado = null;
        this.fecha = null;
        this.estatusSeleccionado = null;
        this.fechaRuHasta = null;
        this.fechaRuDesde = null;
        this.oficioPstSolicitante = new String(prefijoOficio);
        this.solicitudesReportesUtilizacionModel = null;
        this.solicitudSeleccionada = null;
        this.folioVE = null;
        this.estatusEntrega = null;
    }

    //GETTERS & SETTERS


	public String getConsecutivo() {
		return consecutivo;
	}

	public IReporteUtilizacionCPSNService getCpsnFacade() {
		return cpsnFacade;
	}

	public void setCpsnFacade(IReporteUtilizacionCPSNService cpsnFacade) {
		this.cpsnFacade = cpsnFacade;
	}

	public void setConsecutivo(String consecutivo) {
		this.consecutivo = consecutivo;
	}

	public Proveedor getProveedorSeleccionado() {
		return proveedorSeleccionado;
	}

	public void setProveedorSeleccionado(Proveedor proveedorSeleccionado) {
		this.proveedorSeleccionado = proveedorSeleccionado;
	}

	public List<Proveedor> getListaProveedores() {
		return listaProveedores;
	}

	public void setListaProveedores(List<Proveedor> listaProveedores) {
		this.listaProveedores = listaProveedores;
	}

	public String getFecha() {
		return fecha;
	}

	public void setFecha(String fecha) {
		this.fecha = fecha;
	}

	public String getEstatusEntrega() {
		return estatusEntrega;
	}

	public void setEstatusEntrega(String estatusEntrega) {
		this.estatusEntrega = estatusEntrega;
	}

	public String getEstatusReporte() {
		return estatusReporte;
	}

	public void setEstatusReporte(String estatusReporte) {
		this.estatusReporte = estatusReporte;
	}

	public Date getFechaRuDesde() {
		return fechaRuDesde;
	}

	public void setFechaRuDesde(Date fechaRuDesde) {
		this.fechaRuDesde = fechaRuDesde;
	}

	public Date getFechaRuHasta() {
		return fechaRuHasta;
	}

	public void setFechaRuHasta(Date fechaRuHasta) {
		this.fechaRuHasta = fechaRuHasta;
	}

	public String getFolioVE() {
		return folioVE;
	}

	public void setFolioVE(String folioVE) {
		this.folioVE = folioVE;
	}

	public int getRegistroPorPagina() {
		return registroPorPagina;
	}

	public void setRegistroPorPagina(int registroPorPagina) {
		this.registroPorPagina = registroPorPagina;
	}

	public String getPrefijoOficio() {
		return prefijoOficio;
	}

	public void setPrefijoOficio(String prefijoOficio) {
		this.prefijoOficio = prefijoOficio;
	}

	public String getOficioPstSolicitante() {
		return oficioPstSolicitante;
	}

	public void setOficioPstSolicitante(String oficioPstSolicitante) {
		this.oficioPstSolicitante = oficioPstSolicitante;
	}

	public EstadoSolicitud getEstatusSeleccionado() {
		return estatusSeleccionado;
	}

	public void setEstatusSeleccionado(EstadoSolicitud estatusSeleccionado) {
		this.estatusSeleccionado = estatusSeleccionado;
	}

	public List<EstadoSolicitud> getListaEstatus() {
		return listaEstatus;
	}

	public void setListaEstatus(List<EstadoSolicitud> listaEstatus) {
		this.listaEstatus = listaEstatus;
	}

	public FiltroBusquedaSolicitudesCpsn getFiltros() {
		return filtros;
	}

	public void setFiltros(FiltroBusquedaSolicitudesCpsn filtros) {
		this.filtros = filtros;
	}

	public SolicitudReporteUtilizacionCpsnConsultaLazyModel getSolicitudesReportesUtilizacionModel() {
		return solicitudesReportesUtilizacionModel;
	}

	public void setSolicitudesReportesUtilizacionModel(
			SolicitudReporteUtilizacionCpsnConsultaLazyModel solicitudesReportesUtilizacionModel) {
		this.solicitudesReportesUtilizacionModel = solicitudesReportesUtilizacionModel;
	}

	public DetalleConsultaReporteUtilizacionCpsn getSolicitudSeleccionada() {
		return solicitudSeleccionada;
	}

	public void setSolicitudSeleccionada(DetalleConsultaReporteUtilizacionCpsn solicitudSeleccionada) {
		this.solicitudSeleccionada = solicitudSeleccionada;
	}

	public SolicitudReporteUtilizacionCpsnBean getSolicitudReporteUtilizacionCpsnBean() {
		return solicitudReporteUtilizacionCpsnBean;
	}

	public void setSolicitudReporteUtilizacionCpsnBean(
			SolicitudReporteUtilizacionCpsnBean solicitudReporteUtilizacionCpsnBean) {
		this.solicitudReporteUtilizacionCpsnBean = solicitudReporteUtilizacionCpsnBean;
	}
    
    public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}

	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
	}

	public ConsultaArchivoDesconocidoBean getArchivoDesconocidoBean() {
		return archivoDesconocidoBean;
	}

	public void setArchivoDesconocidoBean(ConsultaArchivoDesconocidoBean archivoDesconocidoBean) {
		this.archivoDesconocidoBean = archivoDesconocidoBean;
	}
	
}
