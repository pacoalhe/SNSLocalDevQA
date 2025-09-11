package mx.ift.sns.web.backend.ng.reporteUtilizacion.numerosNacionales;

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
import mx.ift.sns.modelo.filtros.FiltroReportesUtilizacion;
import mx.ift.sns.modelo.ng.ArchivoTramiteH1;
import mx.ift.sns.modelo.ng.SolicitudReportesUtilNg;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.ng.IReporteUtilizacionGeograficaNnService;
import mx.ift.sns.web.backend.ac.oficios.GeneradorOficiosBean;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.lazymodels.SolicitudReporteUtilizacionNnConsultaLazyModel;
import mx.ift.sns.web.backend.ng.reporteUtilizacion.ConsultaArchivoDesconocidoBean;
import mx.ift.sns.web.backend.util.PaginatorUtil;


/** Bean asociado a la búsqueda de Reportes de utilizacion NN. */
@ManagedBean(name = "consultaReportesUtilizacionNnBean")
@ViewScoped
public class ConsultaReportesUtilizacionNnBean implements Serializable {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultaReportesUtilizacionNnBean.class);
    
    /** Serialización. */
    private static final long serialVersionUID = 1L;
    
    
    /** Identificador del componente de mensajes JSF. */
    private static final String MSG_ID = "MSG_ReportesUtilizacionNumerosNacionales";
    
    /** Facade de Servicios para Códigos de Puntos de Señalización Nacional. */
    @EJB(mappedName = "ReporteUtilizacionGeograficaNnService")
    private IReporteUtilizacionGeograficaNnService ngFacade;
    
    /** Filtros de busqueda. */
    private FiltroReportesUtilizacion filtros;
    
    /** Referencia al Bean de Generador Oficios. */
    @ManagedProperty("#{generadorOficiosBean}")
    private GeneradorOficiosBean generadorOficiosBean;
    
    /** Identificador de solicitud. */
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
    private Date fechaSolicitudDesde;
    
    /** Rango Inicial Fecha del reporte de Utilizacion. */
    private Date fechaSolicitudHasta;
    
    /** Rango Inicial Fecha del reporte de Utilizacion. */
    private Date fechaReporteDesde;
    
    /** Rango Inicial Fecha del reporte de Utilizacion. */
    private Date fechaReporteHasta;
    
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
    
    /** Búsqueda por bimestre. */
    private String bimestre = "";
    
    /** Búsqueda por mes. */
    private String mes = "";
    
    /** Búsqueda por tipoReporte. */
    private String tipoReporte = "";
    
    /** Modelo Lazy para carga de solicitudes de Reportes de utilización de Numeros Nacionales. */
    private SolicitudReporteUtilizacionNnConsultaLazyModel solicitudesReportesUtilizacionModel;
    
    /** Solicitud seleccionada en la tabla de búsqueda de solicitudes. */
    private DetalleConsultaReporteUtilizacionNn solicitudSeleccionada;
    
    /** Referencia al Bean de Solicitud de Asignación Nng. */
    @ManagedProperty("#{solicitudReporteUtilizacionNnBean}")
    private SolicitudReporteUtilizacionNnBean solicitudAsignacionBean;
    
    @ManagedProperty("#{consultaArchivoDesconocidoBean}")
    private ConsultaArchivoDesconocidoBean archivoDesconocidoBean;
    
    /** Constructor, por defecto vacío. */
    public ConsultaReportesUtilizacionNnBean() {}
    
    /** JSR260, Método invocado al cargar terminar de instanciar el bean. */
    @PostConstruct
    public void init() {
        try {
        	
            // Listado de proveedores de servicio
            listaProveedores = ngFacade.findAllProveedores();
            proveedorSeleccionado = new Proveedor();

            // Carga Lazy y Filtros de búsqueda.
            filtros = new FiltroReportesUtilizacion();
            EstadoSolicitud estadoSeleccionadoAux = new EstadoSolicitud();
            estadoSeleccionadoAux.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);//se cambio de en proceso a en tramite
          //  filtros.setEstado(estadoSeleccionadoAux);
            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(ngFacade,
                    Parametro.REGISTROS_POR_PAGINA_BACK));
            registroPorPagina = filtros.getResultadosPagina();
            
            solicitudesReportesUtilizacionModel = new SolicitudReporteUtilizacionNnConsultaLazyModel();
            solicitudesReportesUtilizacionModel.setFiltros(filtros);
            solicitudesReportesUtilizacionModel.setFacade(ngFacade);
            //solicitudesReportesUtilizacionModel.setMessagesId(MSG_ID);
            
            // Listado de estado de solicitudes
            listaEstatus = ngFacade.findAllEstadosRU();
            estatusSeleccionado = new EstadoSolicitud();
            estatusSeleccionado.setCodigo(null);

            // Plantilla de oficio PST Solicitante
            prefijoOficio = ngFacade.getParamByName(Parametro.PREFIJO);
            oficioPstSolicitante = new String(prefijoOficio);

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    public void generaOficio(ArchivoTramiteH1 solicitud) {
        try {
            generadorOficiosBean.limpiarOficio();
            generadorOficiosBean.setsolicitud(solicitud);
            generadorOficiosBean.cargaOficio();
        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /**
     * Método invocado al pulsar sobre el botón 'Cancelar' en la tabla de solicitudes.
     * @param solicitud solicitud
     */
    public void eliminarSolicitud(DetalleConsultaReporteUtilizacionNn pSolicitud) {
        try {
        	ArchivoTramiteH1 archivoCancelar = ngFacade.getReportesH1ById(pSolicitud.getIdArchivo());
        	
            EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
            estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_CANCELADA);
            
            archivoCancelar.setEstadoSolicitud(estadoSolicitud);
            
            ngFacade.saveSolicitudNN(archivoCancelar);

        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);

        } catch (Exception e) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Método invocado al pulsar el botón 'buscar' sobre el buscador de solicitudes. */
    public void realizarBusqueda() {
        try {
            if (solicitudesReportesUtilizacionModel == null) {
                filtros = new FiltroReportesUtilizacion();
                solicitudesReportesUtilizacionModel = new SolicitudReporteUtilizacionNnConsultaLazyModel();
                solicitudesReportesUtilizacionModel.setFiltros(filtros);
                solicitudesReportesUtilizacionModel.setFacade(ngFacade);
            }

            // Resetamos los filtros
            filtros.clear();
            solicitudesReportesUtilizacionModel.clear();

            filtros.setResultadosPagina(PaginatorUtil.getRegistrosPorPagina(ngFacade,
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
            
            if (!StringUtils.isEmpty(bimestre)) { // el método valida que no sea nulo o vacio
                filtros.setBimestre(new BigDecimal(bimestre));
            }
            // El resto de parámetros si no se han seleccionado son nulos
            filtros.setFechaSolicitudDesde(fechaSolicitudDesde);
            filtros.setFechaSolicitudHasta(fechaSolicitudHasta);
            filtros.setFechaAsignacionDesde(fechaReporteDesde);
            filtros.setFechaAsignacionHasta(fechaReporteHasta);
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

            PaginatorUtil.resetPaginacion("FRM_ConsultarReportesUtilizacionNN:TBL_SolicitudesReportesUtilizacionNN",
                    filtros.getResultadosPagina());

            // Si ha seleccionado fechas comprobamos que sean coherentes (VL1)
            if ((fechaSolicitudDesde != null && fechaSolicitudHasta != null)
                    && (fechaSolicitudHasta.before(fechaSolicitudDesde))) {
                MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            }

            if ((fechaSolicitudDesde != null && fechaSolicitudHasta != null)
                    && (fechaSolicitudHasta.before(fechaSolicitudDesde))) {
                MensajesBean.addErrorMsg(MSG_ID, "La fecha final debe ser mayor o igual a la fecha de inicio", "");
            }

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Método invocado al pulsar sobre el botón 'Editar' en la tabla de solicitudes. */
    public void editarSolicitud() {
        try {
            if (solicitudSeleccionada != null && solicitudAsignacionBean != null) {
            	
                ArchivoTramiteH1 archivo = ngFacade.getReportesH1ById(solicitudSeleccionada.getIdArchivo());
            	solicitudAsignacionBean.cargarSolicitudArch(archivo);
           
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
            if (solicitudAsignacionBean != null) {
                solicitudAsignacionBean.cargarSolicitud((SolicitudReportesUtilNg) pSolicitud);
            }
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Método invocado al pulsar el botón 'limpiar' sobre el buscador de solicitudes. */
    public void limpiarBusqueda() {
        this.consecutivo = null;
        this.proveedorSeleccionado = null;
        this.fecha = null;
        this.estatusSeleccionado = null;
        this.fechaSolicitudHasta = null;
        this.fechaSolicitudDesde = null;
        this.fechaReporteDesde = null;
        this.fechaReporteHasta = null;
        this.oficioPstSolicitante = new String(prefijoOficio);
        this.solicitudesReportesUtilizacionModel = null;
        this.solicitudSeleccionada = null;
        this.folioVE = null;
        this.bimestre = null;
        this.estatusEntrega = null;

    }
    
    public void resetTabs() {
        if (solicitudSeleccionada != null) {
        	   solicitudAsignacionBean.getAsignacionManualBean().resetTabs();
        }
    }


	public IReporteUtilizacionGeograficaNnService getNgFacade() {
		return ngFacade;
	}

	public void setNgFacade(IReporteUtilizacionGeograficaNnService ngFacade) {
		this.ngFacade = ngFacade;
	}

	public FiltroReportesUtilizacion getFiltros() {
		return filtros;
	}

	public void setFiltros(FiltroReportesUtilizacion filtros) {
		this.filtros = filtros;
	}

	public GeneradorOficiosBean getGeneradorOficiosBean() {
		return generadorOficiosBean;
	}

	public void setGeneradorOficiosBean(GeneradorOficiosBean generadorOficiosBean) {
		this.generadorOficiosBean = generadorOficiosBean;
	}

	public String getConsecutivo() {
		return consecutivo;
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

	/**
	 * @return the fechaSolicitudDesde
	 */
	public Date getFechaSolicitudDesde() {
		return fechaSolicitudDesde;
	}

	/**
	 * @param fechaSolicitudDesde the fechaSolicitudDesde to set
	 */
	public void setFechaSolicitudDesde(Date fechaSolicitudDesde) {
		this.fechaSolicitudDesde = fechaSolicitudDesde;
	}

	/**
	 * @return the fechaSolicitudHasta
	 */
	public Date getFechaSolicitudHasta() {
		return fechaSolicitudHasta;
	}

	/**
	 * @param fechaSolicitudHasta the fechaSolicitudHasta to set
	 */
	public void setFechaSolicitudHasta(Date fechaSolicitudHasta) {
		this.fechaSolicitudHasta = fechaSolicitudHasta;
	}


	/**
	 * @return the fechaReporteHasta
	 */
	public Date getFechaReporteHasta() {
		return fechaReporteHasta;
	}

	/**
	 * @param fechaReporteHasta the fechaReporteHasta to set
	 */
	public void setFechaReporteHasta(Date fechaReporteHasta) {
		this.fechaReporteHasta = fechaReporteHasta;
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

	public String getBimestre() {
		return bimestre;
	}

	public void setBimestre(String bimestre) {
		this.bimestre = bimestre;
	}

	public String getMes() {
		return mes;
	}

	public void setMes(String mes) {
		this.mes = mes;
	}

	public String getTipoReporte() {
		return tipoReporte;
	}

	public void setTipoReporte(String tipoReporte) {
		this.tipoReporte = tipoReporte;
	}

	public SolicitudReporteUtilizacionNnConsultaLazyModel getSolicitudesReportesUtilizacionModel() {
		return solicitudesReportesUtilizacionModel;
	}

	public void setSolicitudesReportesUtilizacionModel(
			SolicitudReporteUtilizacionNnConsultaLazyModel solicitudesReportesUtilizacionModel) {
		this.solicitudesReportesUtilizacionModel = solicitudesReportesUtilizacionModel;
	}

	public DetalleConsultaReporteUtilizacionNn getSolicitudSeleccionada() {
		return solicitudSeleccionada;
	}

	public void setSolicitudSeleccionada(DetalleConsultaReporteUtilizacionNn solicitudSeleccionada) {
		this.solicitudSeleccionada = solicitudSeleccionada;
	}

	public SolicitudReporteUtilizacionNnBean getSolicitudAsignacionBean() {
		return solicitudAsignacionBean;
	}

	public void setSolicitudAsignacionBean(SolicitudReporteUtilizacionNnBean solicitudAsignacionBean) {
		this.solicitudAsignacionBean = solicitudAsignacionBean;
	}

	/**
	 * @return the fechaReporteDesde
	 */
	public Date getFechaReporteDesde() {
		return fechaReporteDesde;
	}

	/**
	 * @param fechaReporteDesde the fechaReporteDesde to set
	 */
	public void setFechaReporteDesde(Date fechaReporteDesde) {
		this.fechaReporteDesde = fechaReporteDesde;
	}

	public ConsultaArchivoDesconocidoBean getArchivoDesconocidoBean() {
		return archivoDesconocidoBean;
	}

	public void setArchivoDesconocidoBean(ConsultaArchivoDesconocidoBean archivoDesconocidoBean) {
		this.archivoDesconocidoBean = archivoDesconocidoBean;
	}


	
}
