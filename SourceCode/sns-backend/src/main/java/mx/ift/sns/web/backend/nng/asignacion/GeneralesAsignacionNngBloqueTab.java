package mx.ift.sns.web.backend.nng.asignacion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.web.backend.ApplicationException;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

/**
 * Clase que implementa la pestaña de Datos Generales de una asignacion NNG.
 * @author X36155QU
 */
public class GeneralesAsignacionNngBloqueTab extends TabWizard {

    /**
     * Serial UID.
     */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesAsignacionNngBloqueTab.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_Generales";

    /** Servicio de Numeración No Geográfica. */
    private INumeracionNoGeograficaFacade nngFacade;
    
    /** Solicitud de asignación. */
    private SolicitudAsignacionBloqueNng solicitudBloque;

    /** Lista de proveedores disponibles para seleccionar. */
    private List<Proveedor> listaProveedores;

    /** Lista de representantes legales del proveedor. */
    private List<Contacto> listaRepresentantes;
    
    /** Lista de valores para la clasificación archivistica que provienen del catálogo de CAT_CLASIFICACION_ARCHIVISTICA */
    private List<ClasificacionArchivistica> listaClasificacionArchivistica;

    /** Indica si se ha de expandir el panel de información de Proveedor. */
    private boolean expandirPST = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal. */
    private boolean expandirRepresentante = false;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado = false;

    /** Muestra los campos de identificación de un Proveedor de Tipo 'Comercializadora'. */
    private boolean pstComercializadora = false;

    /** Muestra los campos de identificación de un Proveedor de Tipo 'Concesionario'. */
    private boolean pstConcesionario = false;

    /** Indica si se puede modificar el tipo de asignacion. */
    private boolean modificarTipo = false;

    /** Lista de tipos de asignacion. */
    private List<TipoAsignacion> listaTipoAsignacion;

    /** Indica si existen movimientos para el trámite. */
    private boolean solicitudIniciada = false;
    
    ClasificacionArchivistica clasif;

    private BigDecimal clasificacionArchivistica = ClasificacionArchivistica.ASIGNACION_NNG_BLOQUE;
    


    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param pWizard Wizard
     * @param facade INumeracionNoGeograficaFacade
     */
    public GeneralesAsignacionNngBloqueTab(Wizard pWizard, INumeracionNoGeograficaFacade facade) {
        try {
        	LOGGER.debug("Entra al constructor del GeneralesAsignacionNngBloqueTab");
            // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
            setWizard(pWizard);
            setIdMensajes(MSG_ID);

            // Asociamos la solicitud que usaremos en todo el Wizard
            solicitudBloque = (SolicitudAsignacionBloqueNng) getWizard().getSolicitud();

            // Asociamos el Servicio
            nngFacade = facade;

            // Iniciamos valores
            listaRepresentantes = new ArrayList<Contacto>(1);

            // Cargamos el combo de proveedores
            listaProveedores = nngFacade.findAllProveedores();

            // Cargamos el combo de tipos de asigancion
            listaTipoAsignacion = nngFacade.findAllTipoAsignacion();
            
            // Catálogo de Clasificaciones Archivisticas
            listaClasificacionArchivistica = nngFacade.findAllClasificacionesArchivisticas();
            agregaClasificacionDefault(solicitudBloque);
            //Date fechaHoy = new Date();
            //solicitudBloque.setFechaSolicitud(fechaHoy);
            expandirPST = false;
            expandirRepresentante = false;
            salvarHabilitado = false;
            pstComercializadora = false;
            pstConcesionario = false;

        } catch (Exception e) {
            LOGGER.error(e.getMessage());
            throw new ApplicationException();
        }
    }

    @Override
    public boolean isAvanzar() {

        boolean r = false;

        // Si el tab no está habilitado para edición permitimos pasar
        // directamente a la siguiente pestaña.
        LOGGER.debug("Entró a isAvanzar" + isTabHabilitado());
        if (isTabHabilitado()) {

            if (isGuardado() || solicitudBloque.getId() != null) {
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

        LOGGER.debug("pasa a la siguiente pestaña:", r);

        return r;
    }

    
   private void agregaClasificacionDefault(SolicitudAsignacionBloqueNng solicitud) {
	   clasif = new ClasificacionArchivistica();
       clasif.setId(clasificacionArchivistica);
       solicitudBloque.setClasificacionArchivistica(clasif);
   }

    @Override
    public void actualizaCampos() {
        try {
        	solicitudBloque = (SolicitudAsignacionBloqueNng) getWizard().getSolicitud();
        	            
            agregaClasificacionDefault(solicitudBloque);
            
            // Representantes
            if (solicitudBloque.getProveedorSolicitante() != null) {
                listaRepresentantes = nngFacade.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitudBloque.getProveedorSolicitante().getId());

                // Referencia de Solicitud
                salvarHabilitado = (!StringUtils.isEmpty(this.solicitudBloque.getReferencia()));

                // Tipo de Proveedor
                String tipoProveedor = solicitudBloque.getProveedorSolicitante().getTipoProveedor().getCdg();
                pstComercializadora = (tipoProveedor.equals(TipoProveedor.COMERCIALIZADORA));
                pstConcesionario = ((tipoProveedor.equals(TipoProveedor.CONCESIONARIO))
                        || (tipoProveedor.equals(TipoProveedor.AMBOS)));

                // Bloque de información de Proveedor
                expandirPST = true;

                modificarTipo = solicitudBloque.getNumeracionesSolicitadas().isEmpty()
                        || solicitudBloque.getTipoAsignacion() == null;

            } else {
                pstComercializadora = false;
                pstConcesionario = false;
                salvarHabilitado = false;
                expandirPST = false;
            }

            // Deshabilitamos el combo de selección de proveedor si ya se han grabado movimientos.
            if (solicitudBloque.getNumeracionesSolicitadas() != null) {
                solicitudIniciada = (!solicitudBloque.getNumeracionesSolicitadas().isEmpty());
            }
            // Habilitamos el botón de guardar.
            this.habilitarSalvarBoton();

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }
    
    @Override
    public void resetTab() {
        solicitudBloque = new SolicitudAsignacionBloqueNng();
        setGuardado(false);
        listaRepresentantes = new ArrayList<Contacto>(1);
        expandirPST = false;
        expandirRepresentante = false;
        salvarHabilitado = false;
        pstComercializadora = false;
        pstConcesionario = false;
        modificarTipo = false;
        solicitudIniciada = false;
        agregaClasificacionDefault(solicitudBloque);
        //Date fechaHoy = new Date();
        //solicitudBloque.setFechaSolicitud(fechaHoy);
    }

    /**
     * Método invocado al salir de la modal de Edición de Proveedores para actualizar el formulario con los cambios.
     */
    public void actualizarEdicionProveedor() {
        try {
            // Se actualiza la lista de proveedores
            listaProveedores = nngFacade.findAllProveedores();

            if (solicitudBloque.getProveedorSolicitante() != null) {
                // Actualizamos el Proveedor Seleccionado
                int index = listaProveedores.indexOf(solicitudBloque.getProveedorSolicitante());
                solicitudBloque.setProveedorSolicitante(listaProveedores.get(index));

                // Se actualiza la Lista de Reprensentantes
                listaRepresentantes = nngFacade.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitudBloque.getProveedorSolicitante().getId());

                // Actualizamos el representante Legal seleccionado
                if (solicitudBloque.getRepresentanteLegal() != null) {
                    index = listaRepresentantes.indexOf(solicitudBloque.getRepresentanteLegal());
                    solicitudBloque.setRepresentanteLegal(listaRepresentantes.get(index));
                }
            }

            MensajesBean.addInfoMsg(MSG_ID, "Información de Proveedor y Representantes Legales actualizada", "");

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /**
     * Acciones al seleccionar el proveedor.
     */
    public void seleccionProveedor() {
        if (validaProveedor()) {
            // Representantes
            listaRepresentantes = nngFacade.getRepresentantesLegales(
                    TipoContacto.REPRESENTANTE_LEGAL, solicitudBloque.getProveedorSolicitante().getId());

            // Tipo de Proveedor
            String tipoProveedor = solicitudBloque.getProveedorSolicitante().getTipoProveedor().getCdg();
            pstComercializadora = (tipoProveedor.equals(TipoProveedor.COMERCIALIZADORA));
            pstConcesionario = ((tipoProveedor.equals(TipoProveedor.CONCESIONARIO))
                    || (tipoProveedor.equals(TipoProveedor.AMBOS)));

            // Bloque de información de Proveedor
            expandirPST = true;
            solicitudBloque.setRepresentanteLegal(null);

            habilitarSalvarBoton();
        } else {
            solicitudBloque.setProveedorSolicitante(null);
        }
    }

    /** Método invocado al seleccionar un tipo de representante del combo de representantes legales. */
    public void seleccionRepresentante() {
        expandirRepresentante = (solicitudBloque.getRepresentanteLegal() != null);
        expandirPST = false;
        habilitarSalvarBoton();

    }

    /**
     * Habilita el boton de guardar.
     */
    public void habilitarSalvarBoton() {
        salvarHabilitado = false;
        if (solicitudBloque.getProveedorSolicitante() != null && solicitudBloque.getFechaSolicitud() != null
                && solicitudBloque.getRepresentanteLegal() != null) {
        	salvarHabilitado = true;
        	 
        }

    }

    /**
     * Guarda los cambios realizados hasta el momento en el trámite.
     * @return 'True' si se ha podido guardar correctamente.
     */
    private boolean guardarCambios() {
        try {
        	LOGGER.debug("Entró a guardarCambios");
        	agregaClasificacionDefault(solicitudBloque);
            if (validaGeneral()) {
                if (solicitudBloque.getEstadoSolicitud() == null) {
                    // Solicitud en trámite
                    EstadoSolicitud estado = new EstadoSolicitud();
                    estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
                    
                    TipoAsignacion tipoAsignacionC = new TipoAsignacion();
                    tipoAsignacionC.setCdg(String.valueOf(TipoAsignacion.SERIES));
                    
                    solicitudBloque.setTipoAsignacion(tipoAsignacionC);;
                    solicitudBloque.setEstadoSolicitud(estado);
                }
                solicitudBloque = nngFacade.saveSolicitudAsignacionBloque(solicitudBloque);

                // Actualizamos la nueva instancia en el Wizard padre.
                getWizard().setSolicitud(solicitudBloque);
                setGuardado(true);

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
     * Método invocado al pulsar sobre el botón 'Guardar'.
     */
    public void guardarCambiosManual() {
        // Guardamos los cambios realizados en la solicitud.
    	LOGGER.debug("Entró a guardar cambios manual");
        if (this.guardarCambios()) {
            // Mensaje de información al usuario.
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar")).append(" ");
            sBuf.append(solicitudBloque.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), "");
        }
    }

    /**
     * Valida los datos de la pestaña.
     * @return true/false
     */
    private boolean validaGeneral() {
        boolean fechaCorrecta = true;
        Date fechaHoy = new Date();
        LOGGER.debug("Entró a validaGeneral ");
        if (solicitudBloque.getFechaSolicitud() != null) {

            if (solicitudBloque.getFechaSolicitud().after(fechaHoy)) {
                MensajesBean.addErrorMsg(MSG_ID,
                        MensajesBean.getTextoResource("manual.generales.error.fechasol.menor"), "");
                fechaCorrecta = false;
            }
        } else {
            MensajesBean.addErrorMsg(MSG_ID,
                    MensajesBean.getTextoResource("manual.generales.error.fechasol.required"), "");
            fechaCorrecta = false;
        }

        return validaProveedor() && fechaCorrecta;
    }

    /**
     * Valida el proveedor seleccionado.
     * @return boolean
     */
    private boolean validaProveedor() {

        boolean proveedorCorrecto = true;

        if (solicitudBloque.getProveedorSolicitante() != null) {
            if (solicitudBloque.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.CONCESIONARIO)) {
                if (solicitudBloque.getProveedorSolicitante().getBcd() == null) {
                    proveedorCorrecto = false;
                    MensajesBean.addErrorMsg(MSG_ID, "El proveedor seleccionado no tiene BCD", "");
                }
            } else if (solicitudBloque.getProveedorSolicitante().getTipoProveedor().getCdg()
                    .equals(TipoProveedor.COMERCIALIZADORA)) {
                if (solicitudBloque.getProveedorSolicitante().getIda() == null
                        || !nngFacade.existeConcesionarioConvenioConBcd(solicitudBloque.getProveedorSolicitante())) {
                    MensajesBean.addErrorMsg(MSG_ID,
                            "El PST seleccionado no tiene IDA o no tiene un convenio con un concesionario con BCD", "");
                }
            } else if (solicitudBloque.getProveedorSolicitante().getTipoProveedor().getCdg().equals(TipoProveedor.AMBOS)) {
                if (solicitudBloque.getProveedorSolicitante().getBcd() == null) {
                    proveedorCorrecto = false;
                    MensajesBean.addErrorMsg(MSG_ID, "El proveedor seleccionado no tiene BCD", "");
                }
            }
        } else {
            proveedorCorrecto = false;
        }
        return proveedorCorrecto;

    }

    /**
     * @return the nngFacade
     */
    public INumeracionNoGeograficaFacade getNngFacade() {
        return nngFacade;
    }

    /**
     * @param nngFacade the nngFacade to set
     */
    public void setNngFacade(INumeracionNoGeograficaFacade nngFacade) {
        this.nngFacade = nngFacade;
    }

    /**
     * @return the listaProveedores
     */
    public List<Proveedor> getListaProveedores() {
        return listaProveedores;
    }

    /**
     * @param listaProveedores the listaProveedores to set
     */
    public void setListaProveedores(List<Proveedor> listaProveedores) {
        this.listaProveedores = listaProveedores;
    }

    /**
     * @return the listaRepresentantes
     */
    public List<Contacto> getListaRepresentantes() {
        return listaRepresentantes;
    }

    /**
     * @param listaRepresentantes the listaRepresentantes to set
     */
    public void setListaRepresentantes(List<Contacto> listaRepresentantes) {
        this.listaRepresentantes = listaRepresentantes;
    }

   

    /**
     * @return the expandirPST
     */
    public boolean isExpandirPST() {
        return expandirPST;
    }

    /**
     * @param expandirPST the expandirPST to set
     */
    public void setExpandirPST(boolean expandirPST) {
        this.expandirPST = expandirPST;
    }

    /**
     * @return the expandirRepresentante
     */
    public boolean isExpandirRepresentante() {
        return expandirRepresentante;
    }

    /**
     * @param expandirRepresentante the expandirRepresentante to set
     */
    public void setExpandirRepresentante(boolean expandirRepresentante) {
        this.expandirRepresentante = expandirRepresentante;
    }

    /**
     * @return the salvarHabilitado
     */
    public boolean isSalvarHabilitado() {
        return salvarHabilitado;
    }

    /**
     * @param salvarHabilitado the salvarHabilitado to set
     */
    public void setSalvarHabilitado(boolean salvarHabilitado) {
        this.salvarHabilitado = salvarHabilitado;
    }

    /**
     * @return the pstComercializadora
     */
    public boolean isPstComercializadora() {
        return pstComercializadora;
    }

    /**
     * @param pstComercializadora the pstComercializadora to set
     */
    public void setPstComercializadora(boolean pstComercializadora) {
        this.pstComercializadora = pstComercializadora;
    }

    /**
     * @return the pstConcesionario
     */
    public boolean isPstConcesionario() {
        return pstConcesionario;
    }

    /**
     * @param pstConcesionario the pstConcesionario to set
     */
    public void setPstConcesionario(boolean pstConcesionario) {
        this.pstConcesionario = pstConcesionario;
    }

    /**
     * @return the listaTipoAsignacion
     */
    public List<TipoAsignacion> getListaTipoAsignacion() {
        return listaTipoAsignacion;
    }

    /**
     * @param listaTipoAsignacion the listaTipoAsignacion to set
     */
    public void setListaTipoAsignacion(List<TipoAsignacion> listaTipoAsignacion) {
        this.listaTipoAsignacion = listaTipoAsignacion;
    }

    /**
     * @return the modificarTipo
     */
    public boolean isModificarTipo() {
        return modificarTipo;
    }

    /**
     * @param modificarTipo the modificarTipo to set
     */
    public void setModificarTipo(boolean modificarTipo) {
        this.modificarTipo = modificarTipo;
    }

    /**
     * Indica si existen movimientos para el trámite.
     * @return the solicitudIniciada
     */
    public boolean isSolicitudIniciada() {
        return solicitudIniciada;
    }
    
    /**
	 * @return the listaClasificacionArchivistica
	 */
	public List<ClasificacionArchivistica> getListaClasificacionArchivistica() {
		return listaClasificacionArchivistica;
	}

	/**
	 * @param listaClasificacionArchivistica the listaClasificacionArchivistica to set
	 */
	public void setListaClasificacionArchivistica(List<ClasificacionArchivistica> listaClasificacionArchivistica) {
		this.listaClasificacionArchivistica = listaClasificacionArchivistica;
	}

	public SolicitudAsignacionBloqueNng getSolicitudBloque() {
		return solicitudBloque;
	}

	public void setSolicitudBloque(SolicitudAsignacionBloqueNng solicitudBloque) {
		this.solicitudBloque = solicitudBloque;
	}

	public void setSolicitudIniciada(boolean solicitudIniciada) {
		this.solicitudIniciada = solicitudIniciada;
	}

}
