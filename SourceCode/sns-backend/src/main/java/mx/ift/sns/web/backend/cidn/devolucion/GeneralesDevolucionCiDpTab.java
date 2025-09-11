package mx.ift.sns.web.backend.cidn.devolucion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.rpc.IRegistroPublicoService;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

public class GeneralesDevolucionCiDpTab extends TabWizard {

    /** Serialización. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(GeneralesDevolucionCiDpTab.class);

    /** Id de mensajes. */
    private static final String MSG_ID = "MSG_GeneralesDevolucion";

    /** Estatus de la Asignacion a un Tramite de un codigo en especial. */
    private static final String PENDIENTE = "P";

    /** Liberacion con valor habilitada por default. */
    private static final String HABILITADA = "1";

    /** Solicitud Devolucion. */
    private SolicitudDevolucionCodId solicitud;

    /** Servicio de Solicitud Devolucion. */
    private ISolicitudDevolucionService devolucionService;

    /** Clase plana y de base para datos de Devolucion. */
    private GeneralesDevolucionDatos generalesDevolucionDatos;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado;

    /** Indica si se ha de expandir el panel de información de Proveedor. */
    private boolean expandirPST = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal. */
    private boolean expandirRepresentante = false;

    /** Indica si ya existe información para el trámite. */
    private boolean solicitudIniciada = false;

    /** Es solicitud de IFT. */
    private String solicitudIFT;

    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param wizard Referencia a la clase Wizard que instancia este Tab
     * @param devService Servicio de Devolucion de Códigos ID Pst
     */
    public GeneralesDevolucionCiDpTab(Wizard wizard, ISolicitudDevolucionService devService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(wizard);
        setIdMensajes(MSG_ID);

        // Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudDevolucionCodId) getWizard().getSolicitud();

        // Asociamos el Servicio
        devolucionService = devService;
    }

    /**
     * Constructor de la clase con servicio RPC para el tab/pestaña de 'Generales'.
     * @param wizard
     * @param asignacionService
     * @param serviceRPC
     */
    public GeneralesDevolucionCiDpTab(Wizard wizard, ISolicitudDevolucionService devService,
            IRegistroPublicoService rpcService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(wizard);
        setIdMensajes(MSG_ID);

        // Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudDevolucionCodId) getWizard().getSolicitud();

        // Asociamos el Servicio
        devolucionService = devService;
    }

    @Override
    public boolean isAvanzar() {
        log.debug("Inicia isAvanzar......");
        boolean resp = false;

        // Si el tab no está habilitado para edición permitimos pasar
        // directamente a la siguiente pestaña.
        if (this.isTabHabilitado()) {
            if (isGuardado() || solicitud.getId() != null) {
                resp = validarDatosDev();
            } else {
                this.setSummaryError(Errores.getDescripcionError(Errores.ERROR_0008));
                resp = false;
            }
        } else {
            // No se puede tocar el tab, dejamos pasar a la siguiente pestaña.
            resp = true;
        }

        return resp;
    }

    @Override
    public void actualizaCampos() {
        log.debug("Inicia actualizaCampos.......");

        // La solicitud del Wizard ha cambiado de instancia desde que se generó en
        // el constructor. Es necesario actualizar la referecnia en el tab.
        solicitud = (SolicitudDevolucionCodId) getWizard().getSolicitud();
        log.debug("solicitudTAB=> " + solicitud);
        iniciarValores();

        // Se rellena información de listas en componentes para la vista xhtml
        try {
            generalesDevolucionDatos.setListaProveedores(devolucionService.findAllProveedores());
            generalesDevolucionDatos
                    .setListaClasificacionArchivistica(devolucionService.findAllClasificacionesArchivo());
            if(solicitud.getIdTramiteControl()==null) {
                List<DevolucionSolicitud> devolucionesLiberacionSolicitadas = devolucionService.getDevolucionesLiberacionSolicitadas(solicitud.getId());
                if (!devolucionesLiberacionSolicitadas.isEmpty()) {
                    generalesDevolucionDatos.setCodigoSeleccionado(devolucionesLiberacionSolicitadas.get(0).getCodigosPst());
                }
            }

            if (solicitud.getId() != null && solicitud.getProveedorSolicitante() != null) {
                generalesDevolucionDatos.setListaRepresentantes(new ArrayList<Contacto>(1));

                generalesDevolucionDatos.setListaFets(new ArrayList<CatalogoCodigosPst>());
                // la solicitud no es nueva ya esta asignada y va editarse
                log.debug("YA TIENE PROVEDOR ASIGNADO EN BASE DE DATOS");

                generalesDevolucionDatos.setProvSeleccionado(solicitud.getProveedorSolicitante());
                generalesDevolucionDatos.setListaRepresentantes(devolucionService.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId()));
                generalesDevolucionDatos.setListaFets(devolucionService.findFetsByIdPst(
                        solicitud.getProveedorSolicitante().getId().longValue()));

                if (generalesDevolucionDatos.getListaRepresentantes().size() > 0)
                    solicitud.setRepresentanteLegal(generalesDevolucionDatos.getListaRepresentantes().get(0));

                generalesDevolucionDatos.setSolicitudIFT(solicitud.getEsSolicitudIFT());

                generalesDevolucionDatos.setSolicitud(solicitud);

                // Bloque de información de Proveedor
                expandirPST = true;
                habilitarSalvarBoton();

            } else {
                log.debug("LA SOLICITUD ES NUEVA");
                salvarHabilitado = true;
                expandirPST = false;
            }

            // Deshabilitamos el combo de selección de proveedor si ya se han grabado movimientos.
            if (solicitud.getDevolucionesSolicitadas() != null) {
                solicitudIniciada = (!solicitud.getDevolucionesSolicitadas().isEmpty());
                log.debug("solicitudIniciada=> " + solicitudIniciada);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al seleccionar un proveedor del combo de proveedores. */
    public void seleccionProveedor() {
        try {
            if (generalesDevolucionDatos.getProvSeleccionado() != null) {
                log.debug("provedor seleccionado=> " + generalesDevolucionDatos.getProvSeleccionado().toString());
                // ES NECESARIO ENVÍAR EL ID PARA PASAR DE PROVEEDORENTITY A UN OBJETO PROVEEDOR
                solicitud.setProveedorSolicitante(generalesDevolucionDatos.getProvSeleccionado());
                log.debug("getProveedorSolicitante=> " + solicitud.getProveedorSolicitante().toString());

                // consultar representantes mediante el PST o proveedor seleccionado
                generalesDevolucionDatos.setListaRepresentantes(devolucionService.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId()));

                generalesDevolucionDatos.setListaFets(devolucionService.findFetsByIdPst(solicitud.getProveedorSolicitante().getId().longValue()));

                log.debug("Lista FETs size ::::::::::::::: " + generalesDevolucionDatos.getListaFets().size());
            }

            // Bloque de información de representante
            expandirRepresentante = false;

            habilitarSalvarBoton();

        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    /** Método invocado al seleccionar un proveedor del combo de proveedores. */
    public void seleccionCodigo() {
        try {
            if (generalesDevolucionDatos.getCodigoSeleccionado() != null) {
               if (generalesDevolucionDatos.getCodigoSeleccionado().getTipoCodigo().getId().intValue() == CatalogoTipoCodigo.IDA_ID.intValue()) {
            	   solicitud.getProveedorSolicitante().setIda(generalesDevolucionDatos.getCodigoSeleccionado().getCodigo());
            	   solicitud.getProveedorSolicitante().setIdo(null);
               } else if (generalesDevolucionDatos.getCodigoSeleccionado().getTipoCodigo().getId().intValue() == CatalogoTipoCodigo.IDO_ID.intValue()) {
            	   solicitud.getProveedorSolicitante().setIdo(generalesDevolucionDatos.getCodigoSeleccionado().getCodigo());
            	   solicitud.getProveedorSolicitante().setIda(null);
               }
               
               solicitud.getProveedorSolicitante().setFet(generalesDevolucionDatos.getCodigoSeleccionado().getFet());
            }


            log.debug("Código seleccionado::::::::::::::::::::::::::: " + generalesDevolucionDatos.getCodigoSeleccionado());

        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método invocado al seleccionar un tipo de representante del combo de representantes legales. */
    public void seleccionRepresentante() {
        expandirRepresentante = (solicitud.getRepresentanteLegal() != null);
        expandirPST = false;
    }

    public void guardarCambiosDevolucionManual() {
        // Guardamos los cambios realizados en la solicitud.
        if (this.guardarCambios()) {
            // Mensaje de información al usuario.
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
            sBuf.append(solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
        }
    }

    /**
     * Metodo para mandar a guardar la solicitud de manera automatica dando clic en el boton Guardar o al dar siguiente
     */
    public boolean guardarCambios() {
        log.debug("ENTRO en guardarCambios...................");
        if (validarDatosDev()) {

            try {
                // Solicitud en trámite
                EstadoSolicitud estado = new EstadoSolicitud();
                estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
                solicitud.setEstadoSolicitud(estado);

                if (solicitud.getTipoSolicitud() == null) {
                    TipoSolicitud tipoSol = new TipoSolicitud();
                    tipoSol.setCdg(TipoSolicitud.DEVOLUCION_LIBERACION_CODIGOS_IDENTIFICACION_PSTS);
                    solicitud.setTipoSolicitud(tipoSol);
                }

                solicitud.setVersion(1);

                if (generalesDevolucionDatos.getSolicitudIFT() != null) {
                    log.debug("Solcitud IFT: " + generalesDevolucionDatos.getSolicitudIFT());
                    solicitudIFT = generalesDevolucionDatos.getSolicitudIFT();
                    solicitud.setEsSolicitudIFT(solicitudIFT);
                }

                DevolucionSolicitud devolucion = new DevolucionSolicitud();
                EstadoLiberacionSolicitada estatus = new EstadoLiberacionSolicitada();

                if (solicitud.getProveedorSolicitante().getId() != null) {

                    if (generalesDevolucionDatos.getCodigoSeleccionado() != null) {
                        if (generalesDevolucionDatos.getCodigoSeleccionado().getCodigo() != null) {

                            estatus.setCodigo(PENDIENTE);
                            devolucion.setProveedorSolicitante(solicitud.getProveedorSolicitante());
                            devolucion.setSolicitudDevolucion(solicitud);
                            devolucion.setEstatus(estatus);
                            devolucion.setCodigosPst(generalesDevolucionDatos.getCodigoSeleccionado());
                            devolucion.setManifestacion(DevolucionSolicitud.MANIFIESTO);
                            devolucion.setLiberacionHabilitada(HABILITADA);
                            devolucion.setNuevoRegistro(true);

                            solicitud.setDevolucionesSolicitadas(Arrays.asList(devolucion));

                            // Guardamos la Solicitud
                            solicitud = devolucionService.saveOrUpdateSolicitudDevolucionCodigo(solicitud);
                        }

                    }

                }

                // Actualizamos la nueva instancia en el Wizard padre.
                getWizard().setSolicitud(solicitud);
                setGuardado(true);

                return true;
            } catch (RegistroModificadoException rme) {
                MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0015);
                return false;
            } catch (Exception e) {
                log.error("Error inesperado", e);
                MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
                return false;
            }

        } else {
            return false;
        }
    }

    /**
     * Metodo para iniciar valores del proceso de generales.
     */
    private void iniciarValores() {
        generalesDevolucionDatos = new GeneralesDevolucionDatos();
        solicitudIFT = "";
        salvarHabilitado = true;
        expandirPST = false;
        expandirRepresentante = false;
        solicitudIniciada = false;
    }

    /** Habilita el botón de Guardar. */
    public void habilitarSalvarBoton() {
        if (solicitud.getProveedorSolicitante() != null && solicitud.getFechaSolicitud() != null)
            salvarHabilitado = false;
    }

    /**
     * Método que válida datos generales.
     * @return boolean
     */
    public boolean validarDatosDev() {
        try {
            // Fecha de Solicitud requerida.
            if (solicitud.getFechaSolicitud() == null) {
                MensajesBean.addErrorMsg(MSG_ID,
                        MensajesBean.getTextoResource("manual.generales.error.fechasol.required"), "");
                return false;
            }

            // Fecha de solicitud debe ser igual o menor a la fecha del día en curso
            if (solicitud.getFechaSolicitud().after(FechasUtils.getFechaHoy())) {
                MensajesBean.addErrorMsg(MSG_ID,
                        MensajesBean.getTextoResource("manual.generales.error.fechasol.menor"), "");
                return false;
            }

            // Si ha pasado todas las validaciones
            return true;

        } catch (Exception e) {
            log.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            return false;
        }
    }

    @Override
    public void resetTab() {
        log.debug("Inicio resetTab Uno............!");
        if (this.isIniciado()) {
            salvarHabilitado = false;
            expandirPST = false;

            generalesDevolucionDatos.setProvSeleccionado(null);
            generalesDevolucionDatos.getListaProveedores().clear();
            if (generalesDevolucionDatos.getListaFets() != null
                    && !generalesDevolucionDatos.getListaFets().isEmpty())
                generalesDevolucionDatos.getListaFets().clear();
            generalesDevolucionDatos.setCodigoSeleccionado(null);
            generalesDevolucionDatos.getListaClasificacionArchivistica().clear();
            if (generalesDevolucionDatos.getListaRepresentantes() != null
                    && !generalesDevolucionDatos.getListaRepresentantes().isEmpty())
                generalesDevolucionDatos.getListaRepresentantes().clear();
            expandirRepresentante = false;
        }
    }

    public SolicitudDevolucionCodId getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(SolicitudDevolucionCodId solicitud) {
        this.solicitud = solicitud;
    }

    public GeneralesDevolucionDatos getGeneralesDevolucionDatos() {
        return generalesDevolucionDatos;
    }

    public void setGeneralesDevolucionDatos(GeneralesDevolucionDatos generalesDevolucionDatos) {
        this.generalesDevolucionDatos = generalesDevolucionDatos;
    }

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

    public String getSolicitudIFT() {
        return solicitudIFT;
    }

    public void setSolicitudIFT(String solicitudIFT) {
        this.solicitudIFT = solicitudIFT;
    }

}
