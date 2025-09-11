package mx.ift.sns.web.backend.claveser;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.web.common.session.LoginBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.series.EstadoRango;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.cauto.ICatClaveService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/**
 * Pestaña de asignaciones.
 */
public class ClaveServicioNngTab extends TabWizard {

    /** Serial uid. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ClaveServicioNngTab.class);

    /** Id de mensajes de error. */
    private static final String MSG_ID = "MSG_ClaveServicio";

    /** Facade de Servicios de Numeración No Geográfica. */
    private INumeracionNoGeograficaFacade nngFacade;

    private ICatClaveService nngClaveService;

    /** Campo solicitud asignación. */
    private SolicitudClaveServicioNng solicitud;
    
    /** Campo solicitud asignación. */
    private SolicitudClaveServicioNng solicitudTabla;

    /** Campo solicitud claveservicio. */
    private ClaveServicio claveSol;

    /** Campo solicitud claveservicio. */
    private ClaveServicio claveIngreso;

    /** Indica si se han asignado los rangos solicitados. */
    private boolean asignado = false;

    /** Proveedor Solicitante es Comercializador. */
    private boolean pstComercializador;

    /** Visible Web seleccionada. */
    private boolean visibleWeb = false;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado = false;

    /** Solicitud es de tipo Especifica. */
    private boolean especifica;

    /** Estado del rango. */
    private EstadoRango estadoRango;

    /** Se encarga de guardar el número de registros por página al cargar la misma. */
    private int registroPorPagina;

    /** Data model tabla resumen. */
    private ClaveServicioNngModel claveServicioModel;

    /** Lista de estatus de clave de servicio . */
    private List<Estatus> listaEstatusClave;

    private LoginBean loginBean;


    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Asignación'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param facade Facade de Numeración no Geográfica
     */
    public ClaveServicioNngTab(Wizard pWizard, INumeracionNoGeograficaFacade facade, LoginBean login) {
        try {
            this.nngFacade = facade;
            this.loginBean= login;
           
            // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
            setWizard(pWizard);

            // Inicializaciones.
            solicitud = (SolicitudClaveServicioNng) getWizard().getSolicitud();
            claveServicioModel = new ClaveServicioNngModel(new CatClaveServicio());
            setSolicitudTabla(null);
            claveSol = new ClaveServicio();
            claveIngreso = new ClaveServicio();
            LOGGER.info("CLAVE SOL" + claveSol);
            // Iniciamos valores
            listaEstatusClave = nngFacade.findAllEstatus();
            
            visibleWeb = false;

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0004));
        }

    }
    /** Inicializa el Bean. */
    @PostConstruct
    public void init() {
    	visibleWeb = false;
    	setSolicitudTabla(null);
    }
    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean asignarAction() {
        try {
        	 
            if (validaGeneral()) {
                Date fechaHoy = new Date();
                claveSol.setCodigo(solicitud.getClaveSolicitada().getCodigo());
                claveSol.setDescripcion(solicitud.getClaveSolicitada().getDescripcion());
                Estatus estatus = new Estatus();
                estatus.setCdg(Estatus.EN_TRAMITE);
                claveSol.setEstatus(estatus);
                Usuario usuarioCreacion = new Usuario();
                Usuario usuarioModificacion = new Usuario();
                if(solicitud.getIdTramiteControl()==null) {
                    usuarioCreacion.setId(loginBean.getUsuario().getId());
                    usuarioModificacion.setId(loginBean.getUsuario().getId());
                    claveSol.setFechaCreacion(fechaHoy);
                }
                else{
                    usuarioCreacion.setId(BigDecimal.valueOf(1));
                    usuarioModificacion.setId(loginBean.getUsuario().getId());
                }
                claveSol.setUsuarioCreacion(usuarioCreacion);
                claveSol.setUsuarioModificacion(usuarioModificacion);
                claveSol.setVisibleWeb(solicitud.getClaveSolicitada().getVisibleWeb());

                if (solicitud.getClaveSolicitada().getFechaCreacion() == null) {
                    claveSol.setFechaCreacion(fechaHoy);
                }

                claveSol.setSolicitudClaveServicio(solicitud);

                solicitud.setClaveSolicitada(claveSol);


                return true;
            } else {
                return false;
            }
        } catch (RegistroModificadoException rme) {
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
            return false;
        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            return false;
        }
    }
    

    /**
     * Agrega numeraciones solicitadas.
     */
    public void validarClaveServicio() {
        LOGGER.info("---validarClaveServicio");
    }



    /**
     * Método invocado al pulsar sobre el botón 'Guardar'.
     */
    public void guardarCambiosManual() {

        if (this.asignarAction()) {
            solicitud = nngFacade.saveSolicitudClaveServicio(solicitud);

            claveSol= solicitud.getClaveSolicitada();
            claveSol.setSolicitudClaveServicio(solicitud);
            getWizard().setSolicitud(solicitud);
            setGuardado(true);
        	setSolicitudTabla(solicitud);
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
        }
    }
    
    /**
     * Método invocado al pulsar sobre el botón 'Crear'.
     */
    public void guardarCambiosMl() {
    	try {
            claveSol.setCodigo(solicitud.getClaveSolicitada().getCodigo());
            claveSol.setDescripcion(solicitud.getClaveSolicitada().getDescripcion());
            solicitud.setComentarios(solicitud.getComentarios());
            solicitud.setClaveSolicitada(claveSol);
            claveSol.setFechaModificacion(new Date());
            setSolicitudTabla(solicitud);
    	}catch (Exception e) {
            LOGGER.debug("Error inesperado: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
        }

    }
    
    public void reiniciarClave() {
    	try {
    		setSolicitudTabla(null);
    	}catch (Exception e) {
            LOGGER.debug("Error inesperado: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
        }

    }
    
    /**
     * Método invocado al pulsar sobre el botón 'Aplicar'.
     */
    public void aplicarCambios() {
    	try {
            if (this.asignarAction()) {
                EstadoSolicitud estadoSolicitud= new EstadoSolicitud();
                estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_TERMINADA);
                Estatus estatusClave= new Estatus();
                estatusClave.setCdg("1");
                solicitud.getClaveSolicitada().setEstatus(estatusClave);
                solicitud.setEstadoSolicitud(estadoSolicitud);
                solicitud = nngFacade.saveSolicitudClaveServicio(solicitud);
                claveSol= solicitud.getClaveSolicitada();
                setSolicitudTabla(solicitud);
                getWizard().setSolicitud(solicitud);
                setGuardado(true);
                setTabHabilitado(false);

                StringBuffer sBuf = new StringBuffer();
                sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
                sBuf.append(solicitud.getId());
                MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
            }

    	}catch (Exception e) {
            LOGGER.debug("Error inesperado: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, Errores.getDescripcionError(Errores.ERROR_0004), "");
        }

    }

    @Override
    public boolean isAvanzar() {
        boolean r = false;

        // Si el tab no está habilitado para edición permitimos pasar
        // directamente a la siguiente pestaña.
        if (isTabHabilitado()) {
            if (isGuardado() || solicitud.getId() != null) {
                r = validaGeneral();
            } else {
                this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0008));
                r = false;
            }
        } else {
            // No se puede tocar el tab, dejamos pasar a la siguiente
            // pestaña.
            r = true;
        }
        LOGGER.debug("r={}", r);

        return r;

    }

    /**
     * Valida los datos de la pestaña.
     * @return true/false
     */
    private boolean validaGeneral() {
        boolean claveNva = true;

        if (claveSol.getCodigo() == null) {

            MensajesBean.addErrorMsg(MSG_ID, "Clave de Servicio no puede estar vacia", "");

            claveNva = false;
        }
        return claveNva;
    }

    @Override
    public void actualizaCampos() {
        try {
            solicitud = (SolicitudClaveServicioNng) getWizard().getSolicitud();
            if(solicitud.getClaveSolicitada()!=null){
                claveSol= solicitud.getClaveSolicitada();
            }
            else {
                claveSol = new ClaveServicio();
            }
            listaEstatusClave = new ArrayList<>();
            listaEstatusClave = nngFacade.findAllEstatus();

            solicitud.setClaveSolicitada(claveSol);
            if (solicitud.getClaveSolicitada() != null) {
                salvarHabilitado = true;
            } else {
                salvarHabilitado = false;
            }
            if(solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)){
                setSolicitudTabla(solicitud);
            }
            // Habilitamos el botón de guardar.
            this.habilitarSalvarBoton();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Habilita el boton de guardar.
     */
    public void habilitarSalvarBoton() {
        salvarHabilitado = false;
        if (solicitud.getClaveSolicitada() != null) {
            salvarHabilitado = true;
        }
    }

    /*
     * Habilita el boton de guardar.
     */
    public void validarClave() {

        if (String.valueOf(solicitud.getClaveSolicitada().getCodigo()) != null) {
            try {

            } catch (NullPointerException ew) {
                LOGGER.error("Error inesperado NullPointerException validarClave()" + ew);

            }
        }

    }

    @Override
    public void resetTab() {

        // solicitudCS = new ArrayList<SolicitudClaveServicioNng>();
        // asignado = false;
        salvarHabilitado = false;
    }

    @Override
    public boolean isRetroceder() {
        if(solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {
            getWizard().getPasosWizard().get(0).setTabHabilitado(false);
        }
        // Al retroceder reseteamos la variable asignado para que se vuelva a habilitar
        // el botón de "Asignar"
        asignado = false;
        return super.isRetroceder();
    }

    /**
     * Indica si se han asignado los rangos solicitados.
     * @return boolean
     */
    public boolean isAsignado() {

        return asignado;
    }

    /**
     * Campo solicitud asignación.
     * @return solicitud
     */
    public SolicitudClaveServicioNng getSolicitud() {
        return solicitud;
    }

    /**
     * Indica si se han asignado los rangos solicitados.
     * @param asignado asignado to set
     */
    public void setAsignado(boolean asignado) {
        this.asignado = asignado;
    }

    /**
     * @return pstComercializador
     */
    public boolean isPstComercializador() {
        return pstComercializador;
    }

    /**
     * Proveedor Solicitante es Comercializador.
     * @param pstComercializador pstComercializador to set
     */
    public void setPstComercializador(boolean pstComercializador) {
        this.pstComercializador = pstComercializador;
    }


    /**
     * Solicitud es de tipo Especifica.
     * @return especifica
     */
    public boolean isEspecifica() {
        return especifica;
    }

    /**
     * Solicitud es de tipo Especifica.
     * @param especifica especifica to set
     */
    public void setEspecifica(boolean especifica) {
        this.especifica = especifica;
    }

    /**
     * @return the registroPorPagina
     */
    public int getRegistroPorPagina() {
        return registroPorPagina;
    }

    public INumeracionNoGeograficaFacade getNngFacade() {
        return nngFacade;
    }

    public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
        this.nngFacade = nngFacade;
    }

    public EstadoRango getEstadoRango() {
        return estadoRango;
    }

    public void setEstadoRango(EstadoRango estadoRango) {
        this.estadoRango = estadoRango;
    }

    public void setSolicitud(SolicitudClaveServicioNng solicitud) {
        this.solicitud = solicitud;
    }

    public boolean isSalvarHabilitado() {
        return salvarHabilitado;
    }

    public void setSalvarHabilitado(boolean salvarHabilitado) {
        this.salvarHabilitado = salvarHabilitado;
    }

    public ICatClaveService getNngClaveService() {
        return nngClaveService;
    }

    public void setNngClaveService(ICatClaveService nngClaveService) {
        this.nngClaveService = nngClaveService;
    }

    public ClaveServicio getClaveSol() {
        return claveSol;
    }

    public void setClaveSol(ClaveServicio claveSol) {
        this.claveSol = claveSol;
    }

    public boolean isVisibleWeb() {
        return visibleWeb;
    }

    public void setVisibleWeb(boolean visibleWeb) {
        this.visibleWeb = visibleWeb;
    }

    public ClaveServicioNngModel getClaveServicioModel() {
        return claveServicioModel;
    }

    public void setClaveServicioModel(ClaveServicioNngModel claveServicioModel) {
        this.claveServicioModel = claveServicioModel;
    }

    public List<Estatus> getListaEstatusClave() {
        return listaEstatusClave;
    }

    public void setListaEstatusClave(List<Estatus> listaEstatusClave) {
        this.listaEstatusClave = listaEstatusClave;
    }

    public ClaveServicio getClaveIngreso() {
        return claveIngreso;
    }

    public void setClaveIngreso(ClaveServicio claveIngreso) {
        this.claveIngreso = claveIngreso;
    }

    /**
     * @param registroPorPagina the registroPorPagina to set
     */
    public void setRegistroPorPagina(int registroPorPagina) {
        this.registroPorPagina = registroPorPagina;
    }
	public SolicitudClaveServicioNng getSolicitudTabla() {
		return solicitudTabla;
	}
	public void setSolicitudTabla(SolicitudClaveServicioNng solicitudTabla) {
		this.solicitudTabla = solicitudTabla;
	}

}
