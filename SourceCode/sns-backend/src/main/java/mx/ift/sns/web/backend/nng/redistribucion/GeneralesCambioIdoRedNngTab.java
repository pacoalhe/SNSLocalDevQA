package mx.ift.sns.web.backend.nng.redistribucion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

public class GeneralesCambioIdoRedNngTab extends TabWizard {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesCambioIdoRedNngTab.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_GeneralesCambioIdoRedTab";

    // /** Información de la petición de Solicitud. */
    // private SolicitudAsignacionCodIdn solicitud;

    /** Servicio de Numeracion No Geografica. */
    private INumeracionNoGeograficaFacade nngService;

    // /** Clase Pojo para los datos de tab generales cambio ido red */
    // private GeneralesAsignacionDatos datosGenAsignacion;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado;

    /** Indica si se ha de expandir el panel de información de Proveedor. */
    private boolean expandirPST = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal. */
    private boolean expandirRepresentante = false;

    /** Indica si ya existe información para el trámite. */
    private boolean solicitudIniciada = false;

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Asignacion de Códigos IDn
     */
    public GeneralesCambioIdoRedNngTab(Wizard pWizard, INumeracionNoGeograficaFacade serviceNNG) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);
        setIdMensajes(MSG_ID);

        // Asociamos la solicitud que usaremos en todo el Wizard
        // TODO ASIGNAR CUANDO LA SOLICITUD Y ENTIDAD PERSISTENCIA ESTE OK
        // solicitud = (SolicitudAsignacionCodIdn) getWizard().getSolicitud();

        // Asociamos el Servicio
        nngService = serviceNNG;
    }

    @Override
    public boolean isAvanzar() {
        // TODO Auto-generated method stub
        LOGGER.debug("ENTRO en isAvanzar()");
        boolean resp = false;

        // // Si el tab no está habilitado para edición permitimos pasar
        // // directamente a la siguiente pestaña.
        // if (this.isTabHabilitado()) {
        // if (isGuardado() || solicitud.getId() != null) {
        // resp = validarDatosAsignacion();
        // } else {
        // this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0008));
        // resp = false;
        // }
        // } else {
        // // No se puede tocar el tab, dejamos pasar a la siguiente pestaña.
        // resp = true;
        // }

        return true;
    }

    /**
     * Metodo para iniciar valores del proceso de generales asignacion
     */
    private void iniciarValores() {
        // inicializar valores o variables.
        // datosGenerales = new GeneralesAsignacionDatos();
        salvarHabilitado = true;
        expandirPST = false;
        expandirRepresentante = false;
        solicitudIniciada = false;
    }

    @Override
    public void actualizaCampos() {
        LOGGER.debug("ENTRO en actualizaCampos()");

        // La solicitud del Wizard ha cambiado de instancia desde que se generó en
        // el constructor. Es necesario actualizar la referecnia en el tab.
        // TODO DESCOMENTAR CUANDO ENTIDAD Y PERSISTENCIA ESTE OK
        // solicitud = (SolicitudAsignacionCodIdn) getWizard().getSolicitud();
        // LOGGER.debug("solicitudTAB=> " + solicitud);
        iniciarValores();

        // Se rellena información de listas en componentes para la vista xhtml
        try {
            // datosGenAsignacion.setListaProveedores(ngService.findAllProveedoresActivos());
            // datosGenAsignacion
            // .setListaClasificacionArchivistica(ngService.findAllClasificacionesArchivisticas());

            // SI YA EXISTE CONTIENE CONSECUTIVO Y TIENE UN PROVEEDOR ASIGNADO
            // if (solicitud.getId() != null && solicitud.getProveedorSolicitante() != null) {
            // datosGenAsignacion.setListaRepresentantes(new ArrayList<Contacto>(1));
            // // la solicitud no es nueva ya esta asignada y va editarse
            // LOGGER.debug("YA TIENE PROVEDOR ASIGNADO EN BASE DE DATOS");
            //
            // datosGenAsignacion.setProvSeleccionado(solicitud.getProveedorSolicitante());
            // // ngService.findProvById(solicitud.getProveedorSolicitante().getId()));
            // datosGenAsignacion.setListaRepresentantes(ngService.getRepresentantesLegales(
            // TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId()));
            //
            // if (datosGenAsignacion.getListaRepresentantes().size() > 0)
            // solicitud.setRepresentanteLegal(datosGenAsignacion.getListaRepresentantes().get(0));
            //
            // // Bloque de información de Proveedor
            // expandirPST = true;
            // habilitarSalvarBoton();
            //
            // } else {
            // LOGGER.debug("LA SOLICITUD ES NUEVA");
            // // la solicitud a registrar va ser nueva
            // // pstComercializadora = false;
            // // pstConcesionario = false;
            // salvarHabilitado = true;
            // expandirPST = false;
            // }
            //
            // // Deshabilitamos el combo de selección de proveedor si ya se han grabado movimientos.
            // if (solicitud.getAsignacionesSolicitadas() != null) {
            // solicitudIniciada = (!solicitud.getAsignacionesSolicitadas().isEmpty());
            // LOGGER.debug("solicitudIniciada=> " + solicitudIniciada);
            // }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al seleccionar un proveedor del combo de proveedores. */
    public void seleccionProveedor() {
        try {
            // if (datosGenAsignacion.getProvSeleccionado() != null) {
            // LOGGER.debug("provedor seleccionado=> " + datosGenAsignacion.getProvSeleccionado().toString());
            // // ES NECESARIO ENVÍAR EL ID PARA PASAR DE PROVEEDORENTITY A UN OBJETO PROVEEDOR
            // // Proveedor provSolicitante = ngService
            // // .findProveedorById(datosGenAsignacion.getProvSeleccionado().getId());
            // solicitud.setProveedorSolicitante(datosGenAsignacion.getProvSeleccionado());
            // LOGGER.debug("getProveedorSolicitante=> " + solicitud.getProveedorSolicitante().toString());
            //
            // // consultar representantes mediante el PST o proveedor seleccionado
            // datosGenAsignacion.setListaRepresentantes(ngService.getRepresentantesLegales(
            // TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId()));
            // }

            // Bloque de información de representante
            expandirRepresentante = false;

            habilitarSalvarBoton();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al seleccionar un tipo de representante del combo de representantes legales. */
    public void seleccionRepresentante() {
        // expandirRepresentante = (solicitud.getRepresentanteLegal() != null);
        expandirPST = false;
    }

    /** Metodo para mandar a guardar la solicitud de manera manual dando clic en el boton Guardar */
    public void guardarCambiosAsignacionesManual() {
        LOGGER.debug("ENTRO en guardarCambiosAsginacionesManual()...");
        // Guardamos los cambios realizados en la solicitud.
        // if (this.guardarCambiosAsignacion()) {
        // // Mensaje de información al usuario.
        // StringBuffer sBuf = new StringBuffer();
        // sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar"));
        // sBuf.append(": " + solicitud.getId());
        // MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), MSG_ID);
        // }
    }

    /**
     * Metodo para mandar a guardar la solicitud de manera automatica dando clic en el boton Guardar o al dar siguiente
     */
    public boolean guardarCambiosAsignacion() {
        LOGGER.debug("ENTRO en guardarCambiosAsignacion()...");
        if (validarDatosAsignacion()) {
            // datos validos puede guardar solicitud
            // LOGGER.debug("GUARDAR- ASIGNACION_SOLICITUD MANUAL..." + solicitud.getId());

            try {
                // // TODO si la solicitud es nueva colocar el estatus y tipo de solicitud
                // // si la solicitud viene del CRON ya tendrá los valores regitrados o precargados
                // if (solicitud.getId() == null) {
                // LOGGER.debug("GUARDANDO--NUEVA SOLICITUD");
                // EstadoSolicitud estado = new EstadoSolicitud();
                // estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
                // solicitud.setEstadoSolicitud(estado);
                //
                // if (solicitud.getTipoSolicitud() == null) {
                // TipoSolicitud tipoSol = new TipoSolicitud();
                // tipoSol.setCdg(TipoSolicitud.ASIGNACION_CODIGOS_PST);
                // solicitud.setTipoSolicitud(tipoSol);
                // }
                // }
                //
                // // Guardamos la Solicitud
                // solicitud = ngService
                // .saveOrUpdateSolicitudAsignacionCodigo((SolicitudAsignacionCodIdn) solicitud);
                //
                // // Actualizamos la nueva instancia en el Wizard padre.
                // getWizard().setSolicitud(solicitud);
                // setGuardado(true);
                return true;

            } catch (RegistroModificadoException rme) {
                MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
                return false;
            } catch (Exception e) {
                LOGGER.error("Error inesperado", e);
                MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
                return false;
            }

        } else {
            return false;
        }
    }

    /**
     * Método que válida datos generales.
     * @return boolean bandera
     */
    public boolean validarDatosAsignacion() {
        try {
            // // Provedor Concesionario/Ambos ha de tener IDO
            // if (!solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
            // .equals(TipoProveedor.COMERCIALIZADORA)) {
            // if (solicitud.getProveedorSolicitante().getIdo() == null) {
            // MensajesBean.addErrorMsg(MSG_ID,
            // MensajesBean.getTextoResource("manual.generales.error.pst.ido"), "");
            // return false;
            // }
            // }
            //
            // // Proveedor Comercializadora ha de tener IDA
            // if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
            // .equals(TipoProveedor.COMERCIALIZADORA)) {
            // if (solicitud.getProveedorSolicitante().getIda() == null) {
            // MensajesBean.addErrorMsg(MSG_ID,
            // MensajesBean.getTextoResource("manual.generales.error.pst.ida"), "");
            // return false;
            // }
            // }
            //
            // // Fecha de Solicitud requerida.
            // if (solicitud.getFechaSolicitud() == null) {
            // MensajesBean.addErrorMsg(MSG_ID,
            // MensajesBean.getTextoResource("manual.generales.error.fechasol.required"), "");
            // return false;
            // }
            //
            // // Fecha de solicitud debe ser igual o menor a la fecha del día en curso
            // if (solicitud.getFechaSolicitud().after(FechasUtils.getFechaHoy())) {
            // MensajesBean.addErrorMsg(MSG_ID,
            // MensajesBean.getTextoResource("manual.generales.error.fechasol.menor"), "");
            // return false;
            // }

            // Si ha pasado todas las validaciones
            return true;

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            return false;
        }
    }

    /** Habilita el botón de Guardar. */
    public void habilitarSalvarBoton() {
        // if (solicitud.getProveedorSolicitante() != null && solicitud.getFechaSolicitud() != null)
        // salvarHabilitado = false;
    }

    @Override
    public void resetTab() {
        LOGGER.debug("ENTRO en resetTab() 1");
        if (this.isIniciado()) {
            salvarHabilitado = false;
            expandirPST = false;

            // datosGenAsignacion.setProvSeleccionado(null);
            // datosGenAsignacion.getListaProveedores().clear();
            // datosGenAsignacion.getListaClasificacionArchivistica().clear();
            // if (datosGenAsignacion.getListaRepresentantes() != null
            // && !datosGenAsignacion.getListaRepresentantes().isEmpty())
            // datosGenAsignacion.getListaRepresentantes().clear();
            expandirRepresentante = false;
        }
    }

    // GETTERS Y SETTERS

    // public Solicitud getSolicitud() {
    // return solicitud;
    // }

    public boolean isSalvarHabilitado() {
        return salvarHabilitado;
    }

    public void setSalvarHabilitado(boolean salvarHabilitado) {
        this.salvarHabilitado = salvarHabilitado;
    }

    public boolean isExpandirPST() {
        return expandirPST;
    }

    public void setExpandirPST(boolean expandirPST) {
        this.expandirPST = expandirPST;
    }

    public boolean isExpandirRepresentante() {
        return expandirRepresentante;
    }

    public void setExpandirRepresentante(boolean expandirRepresentante) {
        this.expandirRepresentante = expandirRepresentante;
    }

    public boolean isSolicitudIniciada() {
        return solicitudIniciada;
    }

    public void setSolicitudIniciada(boolean solicitudIniciada) {
        this.solicitudIniciada = solicitudIniciada;
    }
    //
    // public GeneralesAsignacionDatos getDatosGenAsignacion() {
    // return datosGenAsignacion;
    // }
    //
    // public void setDatosGenAsignacion(GeneralesAsignacionDatos datosGenAsignacion) {
    // this.datosGenAsignacion = datosGenAsignacion;
    // }

}
