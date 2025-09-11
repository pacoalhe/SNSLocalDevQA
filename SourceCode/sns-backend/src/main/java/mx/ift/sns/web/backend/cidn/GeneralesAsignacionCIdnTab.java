package mx.ift.sns.web.backend.cidn;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.sun.javafx.util.Utils;
import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.negocio.IBitacoraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;
import mx.ift.sns.modelo.cidn.EstatusAsignacionCidn;
import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.DomicilioProveedor;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoProveedorRPC;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.pst.TipoServicio;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.exceptions.RegistroModificadoException;
import mx.ift.sns.negocio.rpc.IRegistroPublicoService;
import mx.ift.sns.negocio.rpc.modelo.Concesion;
import mx.ift.sns.negocio.rpc.modelo.ResponseInformacionRPC;
import mx.ift.sns.negocio.rpc.modelo.ResponseObtenerToken;
import mx.ift.sns.utils.date.FechasUtils;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

import javax.ejb.EJB;

public class GeneralesAsignacionCIdnTab extends TabWizard {

    /** Serialización. */
    private static final long serialVersionUID = 1L;
    private static final int MAX_LENGTH_SHORT_NAME = 35;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesAsignacionCIdnTab.class);

    /** Id del campo de errores. */
    private static final String MSG_ID = "MSG_GeneralesAsign";

    /** Información de la petición de Solicitud. */
    private SolicitudAsignacionCodIdn solicitud;

    /** Servicio de Asginacion de Codigos PST. */
    private IAsignacionCodIdnService serviceAsignacion;

    /** Clase Pojo para los datos de tab generales Asignacion */
    private GeneralesAsignacionDatos datosGenAsignacion;

    /** Indica si se se ha de habilitar el botón de 'Guardar'. */
    private boolean salvarHabilitado;

    /** Indica si se ha de expandir el panel de información de Proveedor. */
    private boolean expandirPST = false;

    /** Indica si se ha de expandir el panel de información de Represenatante Legal. */
    private boolean expandirRepresentante = false;

    /** Indica si ya existe información para el trámite. */
    private boolean solicitudIniciada = false;
    
    /** Indica si el PST es nuevo. */
    private boolean nuevoPstRPC = false;

    private IRegistroPublicoService serviceRPC;

    private List<Proveedor> listaProveedores;

    /** Lista de representantes legales del proveedor. */
    private List<Contacto> listaRepresentantes;

    /** Lista de representantes suplentes del proveedor. */
    private List<Contacto> listaSuplentes;


    /** Servicio de BitacoraService. */
    private IBitacoraService bitacoraService;


    /**
     * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
     * @param pWizard Referencia a la clase Wizard que instancia este Tab
     * @param pNgService Servicio de Asignacion de Códigos IDn
     */
    public GeneralesAsignacionCIdnTab(Wizard pWizard, IAsignacionCodIdnService asignacionService, IBitacoraService bitacoraService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);
        setIdMensajes(MSG_ID);

        // Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudAsignacionCodIdn) getWizard().getSolicitud();

        // Asociamos el Servicio
        serviceAsignacion = asignacionService;
        this.bitacoraService = bitacoraService;
    }

    /**
     * Constructor de la clase con servicio RPC para el tab/pestaña de 'Generales'.
     * @param pWizard
     * @param asignacionService
     * @param serviceRPC
     */
    public GeneralesAsignacionCIdnTab(Wizard pWizard, IAsignacionCodIdnService asignacionService,
            IRegistroPublicoService rpcService, IBitacoraService bitacoraService) {
        // Asociamos el Wizard padre a la pestaña que reprsenta este Tab
        setWizard(pWizard);
        setIdMensajes(MSG_ID);

        // Asociamos la solicitud que usaremos en todo el Wizard
        solicitud = (SolicitudAsignacionCodIdn) getWizard().getSolicitud();

        // Asociamos el Servicio
        serviceAsignacion = asignacionService;

        // Asociamos el Servicio para RPC
        serviceRPC = rpcService;
        this.bitacoraService = bitacoraService;
    }

    @Override
    public boolean isAvanzar() {
        // TODO Auto-generated method stub
        boolean resp = false;

        // Si el tab no está habilitado para edición permitimos pasar
        // directamente a la siguiente pestaña.
        if (this.isTabHabilitado()) {
            if (isGuardado() || solicitud.getId() != null) {
                resp = validarDatosAsignacion();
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

    /**
     * Metodo para iniciar valores del proceso de generales asignacion
     */
    private void iniciarValores() {
        // inicializar valores o variables.
        datosGenAsignacion = new GeneralesAsignacionDatos();
        salvarHabilitado = true;
        expandirPST = false;
        expandirRepresentante = false;
        solicitudIniciada = false;
    }

    @Override
    public void actualizaCampos() {
        // La solicitud del Wizard ha cambiado de instancia desde que se generó en
        // el constructor. Es necesario actualizar la referecnia en el tab.
        solicitud = (SolicitudAsignacionCodIdn) getWizard().getSolicitud();
        iniciarValores();

        // Se rellena información de listas en componentes para la vista xhtml
        try {
            datosGenAsignacion.setListaProveedores(serviceAsignacion.findAllProveedoresActivosAux());
            datosGenAsignacion
                    .setListaClasificacionArchivistica(serviceAsignacion.findAllClasificacionesArchivisticas());

            if (solicitud.getId() != null && solicitud.getProveedorSolicitante() != null) {
                datosGenAsignacion.setListaRepresentantes(new ArrayList<Contacto>(1));
                datosGenAsignacion.setProvSeleccionado(serviceAsignacion.getProveedorByFET(solicitud.getFET()));
                datosGenAsignacion.setListaRepresentantes(serviceAsignacion.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId()));

                if (!datosGenAsignacion.getListaRepresentantes().isEmpty()){
                    solicitud.setRepresentanteLegal(datosGenAsignacion.getListaRepresentantes().get(0));
                }else {
                    MensajesBean.addWarningMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.representanteLegal"), "");
                }


                // Bloque de información de Proveedor
                expandirPST = true;
                habilitarSalvarBoton();

            } else {
                salvarHabilitado = true;
                expandirPST = false;
            }

            // Deshabilitamos el combo de selección de proveedor si ya se han grabado movimientos.
            if (solicitud.getAsignacionesSolicitadas() != null)
                solicitudIniciada = (!solicitud.getAsignacionesSolicitadas().isEmpty());

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    /** Método que va invocar el consumo del servicio para RPC */
    public void consultarServicioByFETRPC() {
        if (solicitud.getFET() != null && !solicitud.getFET().isEmpty()) {

            Proveedor provFET = serviceAsignacion.getProveedorByFET(solicitud.getFET().trim());
            if (provFET != null) {
                datosGenAsignacion.setProvSeleccionado(provFET);
                seleccionProveedor();
                //asignarCodigoSolicitud(false);
                MensajesBean.addInfoMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.exito.busquedaDB")," ");
            } else {
                try {
                    ResponseObtenerToken token = serviceRPC.generarToken();
                    if (token != null) {
                        ResponseInformacionRPC response = serviceRPC.buscarInformacionConcesionario(
                                solicitud.getFET().trim(), token.getToken());

                        if (response.getSuccessInfo() != null
                                && response.getErrorDescription().equalsIgnoreCase("succesfull")) {

                            try {
                            	Concesion concesionario = response.getSuccessInfo().getConcesion().get(0);
                            	
                            	if (concesionario != null) {
	                            	
	                            	String tipo = "";
	                            	String uso = "";
	                            	String tipoConcesion = "";
	                            	try {
	                            		tipo = concesionario.getTipo() != null ? concesionario.getTipo().trim() : "";
	                            	}catch(NullPointerException npe) {
			                            LOGGER.debug("NO EXISTE INFO TIPO DEL PROVEEDOR ::::: ");
		                            }	
	                                
	                            	try {
	                            		uso = concesionario.getUso() != null ? concesionario.getUso().trim() : "";
	                            	}catch(NullPointerException npe) {
			                            LOGGER.debug("NO EXISTE INFO USO DEL PROVEEDOR ::::: ");
		                            }	
	                            	
	                            	try {
	                            		tipoConcesion = concesionario.getTipoConcesion() != null
	                                            ? concesionario.getTipoConcesion().trim()
	                                            : "";
	                            	}catch(NullPointerException npe) {
			                            LOGGER.debug("NO EXISTE TIPO DE CONCESIÓN DEL PROVEEDOR ::::: ");
		                            }	
	                            	
	                            	TipoProveedorRPC tipoProveedorRPC = serviceRPC.obtenerTipoProveedorRPC(tipo, uso,
	                                    tipoConcesion);
	                            	
		                            Proveedor provWS = new Proveedor();
		
		                            provWS.setId(new BigDecimal(-1L));
		                            provWS.setNombre(concesionario.getRazonSocial().trim());
                                    if (Objects.nonNull(concesionario.getNombreCorto()) && concesionario.getNombreCorto().length() > MAX_LENGTH_SHORT_NAME){
                                        MensajesBean.addErrorMsg(MSG_ID, "Nombre corto demasiado grande", "");
                                        return;
                                    }
		                            provWS.setNombreCorto(concesionario.getNombreCorto() != null ? concesionario.getNombreCorto().trim():"");
		                            provWS.setTipoProveedor(tipoProveedorRPC.getTipoProveedor());
		                            provWS.setCdgPst(new BigDecimal(0));
		                            
		                            TipoServicio tipoServicio = new TipoServicio();
		                            tipoServicio.setCdg("A");
		                            
		                            provWS.setTipoServicio(tipoServicio);
		                            
		                            
		                            TipoRed tipoRed = new TipoRed();
		                            tipoRed.setCdg("A");
		                            
		                            provWS.setTipoRed(tipoRed);
		                            provWS.setTipoRedOriginal(tipoRed);
		                            
		                            CatalogoCodigosPst codigoPST =  new CatalogoCodigosPst();
		                            
		                            provWS.setFet(concesionario.getCadenaFet());

		                            codigoPST.setId(new BigDecimal(-1L));
		                            codigoPST.setFet(concesionario.getCadenaFet());
		                            CatalogoTipoCodigo catTipoCodigo = new CatalogoTipoCodigo();

		                            if (tipoProveedorRPC.getTipoProveedor().getCdg().equals(TipoProveedor.COMERCIALIZADORA)) {
		                            	catTipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDA_ID));
		                            }else {
		                            	catTipoCodigo.setId(new BigDecimal(CatalogoTipoCodigo.IDO_ID));
		                            }
		                            
		                            String idEstatus = concesionario.getEstatus().equals("ACTIVO") ? Estatus.ACTIVO
		                                    : Estatus.INACTIVO;
		                            
		                            codigoPST.setCodigo(new BigDecimal(0));
		                            codigoPST.setTipoCodigo(catTipoCodigo);
		                            codigoPST.setConcesionVigente(idEstatus.equals(Estatus.ACTIVO) ? true : false);
		                            codigoPST.setTipo(tipo);
		                            codigoPST.setUso(uso);
		                            codigoPST.setTipoConcesion(tipoConcesion);
		                            
		                            List<CatalogoCodigosPst> cdgsPst = new ArrayList<CatalogoCodigosPst>();
		                            cdgsPst.add(codigoPST);
		                            provWS.setCodigosPst(cdgsPst);
		                            		
		                            Estatus estatus = serviceRPC.obtenerEstausPorId(idEstatus);
		
		                            provWS.setEstatus(estatus);
		                            
		                            
		                            try {
			                            if (concesionario.getContacto() != null) {
			                            	
				                            Contacto contactoProveedor = new Contacto();
				                            List<Contacto> contactos = new ArrayList<Contacto>();
				                            provWS.setContactos(contactos);
				                            
				                            contactoProveedor.setId(new BigDecimal(0L));
				                            contactoProveedor.setNombre(concesionario.getContacto().getNombreCompleto() != null ? concesionario.getContacto().getNombreCompleto() : "");
				                            TipoContacto tipoContacto = new TipoContacto();
				                            tipoContacto.setCdg(TipoContacto.REPRESENTANTE_LEGAL);
			
				                            contactoProveedor.setTipoContacto(tipoContacto);
				                            contactoProveedor.setEmail(concesionario.getContacto().getCorreo() != null ? concesionario.getContacto().getCorreo() : "");
				                            contactoProveedor.setTelefono1(concesionario.getContacto().getTelefono() != null ? concesionario.getContacto().getTelefono() : "");
				                            
				                            provWS.addContacto(contactoProveedor);
				                            datosGenAsignacion.setListaRepresentantes(provWS.getContactos());
				                            solicitud.setRepresentanteLegal(contactoProveedor);
			                            }else {
			                            	datosGenAsignacion.getListaRepresentantes().clear();
			                            	solicitud.setRepresentanteLegal(null);
			                            	MensajesBean.addWarningMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.representanteLegal"), "");
			                            }
		                            }catch(NullPointerException npe) {
		                            	MensajesBean.addWarningMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.representanteLegal"), "");
		                            }
		                            
		                            try {
			                            if (concesionario.getDomicilio() != null) {
			                            	
				                            DomicilioProveedor domicilioProveedor = new DomicilioProveedor();
				                            List<DomicilioProveedor> domiciliosProveedor = new ArrayList<DomicilioProveedor>();
				                            provWS.setDomiciliosProveedor(domiciliosProveedor);
				
				                            domicilioProveedor.setCalle(concesionario.getDomicilio().getCalle() != null ? concesionario.getDomicilio().getCalle() : "");
				                            provWS.setCalle(concesionario.getDomicilio().getCalle() != null ? concesionario.getDomicilio().getCalle() : "");
				                            domicilioProveedor.setNumInt(concesionario.getDomicilio().getNumInterior() != null ? concesionario.getDomicilio().getNumInterior() : "");
				                            provWS.setNumInt(concesionario.getDomicilio().getNumInterior() != null ? concesionario.getDomicilio().getNumInterior() : "");
				                            domicilioProveedor.setNumExt(concesionario.getDomicilio().getNumExterior() != null ? concesionario.getDomicilio().getNumExterior() : "");
				                            provWS.setNumExt(concesionario.getDomicilio().getNumExterior() != null ? concesionario.getDomicilio().getNumExterior() : "");
				                            domicilioProveedor.setColonia(concesionario.getDomicilio().getColonia() != null ? concesionario.getDomicilio().getColonia() : "");
				                            provWS.setColonia(concesionario.getDomicilio().getColonia() != null ? concesionario.getDomicilio().getColonia() : "");
				                            domicilioProveedor.setCp(concesionario.getDomicilio().getCodigoPostal() != null ? concesionario.getDomicilio().getCodigoPostal() : "");
				                            provWS.setCp(concesionario.getDomicilio().getCodigoPostal() != null ? concesionario.getDomicilio().getCodigoPostal() : "");
				                            domicilioProveedor.setCiudad(concesionario.getDomicilio().getCiudad() != null ? concesionario.getDomicilio().getCiudad() : "");
				                            provWS.setCiudad(concesionario.getDomicilio().getCiudad() != null ? concesionario.getDomicilio().getCiudad() : "");

                                            String estadoName = concesionario.getDomicilio().getEstado();
                                            String cadenaNormalize = Normalizer.normalize(estadoName, Normalizer.Form.NFD);
                                            String estadoSinAcentos = cadenaNormalize.replaceAll("[^\\p{ASCII}]", "");

				                            Estado estado = serviceRPC.obtenerEstadoPorNombre(estadoSinAcentos);
                                            if(Objects.isNull(estado)) {
                                                estado = serviceRPC.obtenerEstadoPorNombre("CIUDAD DE MÉXICO");
                                            }
				
				                            domicilioProveedor.setEstado(estado);
				                            provWS.setEstado(estado);
				                            
				                            domicilioProveedor.setDomicilioPrincipal(true);
				                            
				                            provWS.addDomicilioProveedor(domicilioProveedor);
			                            }else {
			                            	MensajesBean.addWarningMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.domicilioLegal"), "");
			                            }
		                            
		                            }catch(NullPointerException npe) {
		                            	MensajesBean.addWarningMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.domicilioLegal"), "");
		                            }
		
		                            // NOTA: Se debe considerar realizar el seteo de todas las propiedades obtenidas del objeto
		                            // response en un objeto Proveedor nuevo, ya que al traer la información desde el RPC
		                            // significa que el PST en cuestión es nuevo y debe ser dado de alta en el SNS
		
		                            // Proveedor provWS = serviceAsignacion.findProveedorByNombre(provRazonSoc);
		                            // buscar el proveedor mediante el nombre y colocarlo para visualizar sus datos
		                            
		                            datosGenAsignacion.getListaProveedores().add(provWS);
		                            datosGenAsignacion.setProvSeleccionado(provWS);
		                            
		                            solicitud.setProveedorSolicitante(datosGenAsignacion.getProvSeleccionado());
		                            expandirPST = true;
		                            expandirRepresentante = true;
		                            nuevoPstRPC = true;
		                            //asignarCodigoSolicitud(true);

		                            salvarHabilitado = false;
		                            
		                            MensajesBean.addInfoMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.exito.busquedaRpc")," ");
                            	}else {
	                            	
	                            	MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.error.noEncontradoRpc"), "");
	                            }
                            }catch (Exception e){
                            	datosGenAsignacion.setProvSeleccionado(null);
                                if (Objects.nonNull(datosGenAsignacion.getListaRepresentantes()))
                                    datosGenAsignacion.getListaRepresentantes().clear();
                            	MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.error.concesionValida"), "");
                            }

                        }else {
                        	datosGenAsignacion.setProvSeleccionado(null);
                            datosGenAsignacion.getListaRepresentantes().clear();
                        	MensajesBean.addErrorMsg(MSG_ID,MensajesBean.getTextoResource("manual.generales.error.busquedaRpc"), "");
                        }
                    }
                } catch (Exception e) {
                    MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.error.servicioRpc"), "");
                    LOGGER.error("ERROR en servicio RPC: " + e.getMessage());
                }
            }

        } else {
            MensajesBean.addWarningMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.busquedaIngresarFet"), "");
        }
    }

    /**
     * Metodo para asignar el codigo de solicitud asignaciones solicitadas
     * @param isRPT
     */
    private void asignarCodigoSolicitud(boolean isRPT) {
        CodAsignacionSolicitada asignSolicitada = new CodAsignacionSolicitada();
        asignSolicitada.setSolicitudAsignacion(solicitud);
        asignSolicitada.setConcesionario_publico(!isRPT);
        asignSolicitada.setConcesionario_rpt(isRPT);
        EstatusAsignacionCidn edoAsign = new EstatusAsignacionCidn();
        edoAsign.setCodigo(EstatusAsignacionCidn.ASIGNADO);
        edoAsign.setDescripcion(EstatusAsignacionCidn.TXT_ASIGNADO);
        asignSolicitada.setEstatus(edoAsign);
        
        try {
			List<CatalogoCodigosPst> codigosPst = serviceAsignacion.findCodigosPstByIdProvedor(datosGenAsignacion.getProvSeleccionado().getId());
			datosGenAsignacion.getProvSeleccionado().setCodigosPst(codigosPst);
			
		} catch (Exception e) {
			
		}
        
        asignSolicitada.setProveedorSolicitante(datosGenAsignacion.getProvSeleccionado());

        List<CodAsignacionSolicitada> listAsigSols = new ArrayList<CodAsignacionSolicitada>();
        listAsigSols.add(asignSolicitada);

        solicitud.setAsignacionesSolicitadas(listAsigSols);
    }

    /** Método invocado al seleccionar un proveedor del combo de proveedores. */
    public void seleccionProveedor() {
        try {
            if (datosGenAsignacion.getProvSeleccionado() != null) {
                solicitud.setProveedorSolicitante(datosGenAsignacion.getProvSeleccionado());
                // consultar representantes mediante el PST o proveedor seleccionado
                List<Contacto> lisRepresentantes = serviceAsignacion.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());
                if (lisRepresentantes.isEmpty())
                    MensajesBean.addWarningMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.representanteLegal"), "");
                datosGenAsignacion.setListaRepresentantes(lisRepresentantes);
            }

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
        expandirRepresentante = (solicitud.getRepresentanteLegal() != null);
        expandirPST = false;
    }

    /** Metodo para mandar a guardar la solicitud de manera manual dando clic en el boton Guardar */
    public void guardarCambiosAsignacionesManual() {

    	// Guardamos los cambios realizados en la solicitud.
        if (this.guardarCambiosAsignacion()) {
            // Mensaje de información al usuario.
            StringBuffer sBuf = new StringBuffer();
            sBuf.append(MensajesBean.getTextoResource("manual.generales.exito.guardar"));
            sBuf.append(": " + solicitud.getId());
            MensajesBean.addInfoMsg(MSG_ID, sBuf.toString(), MSG_ID);
        }
    }

    /**
     * Metodo para mandar a guardar la solicitud de manera automatica dando clic en el boton Guardar o al dar siguiente
     */
    public boolean guardarCambiosAsignacion() {
    	
        if (validarDatosAsignacion()) {
            // datos validos puede guardar solicitud
            try {
                // si la solicitud es nueva colocar el estatus y tipo de solicitud
                // si la solicitud viene del CRON ya tendrá los valores regitrados o precargados
            	
                if (solicitud.getId() == null) {
                    EstadoSolicitud estado = new EstadoSolicitud();
                    estado.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
                    solicitud.setEstadoSolicitud(estado);

                    if (solicitud.getTipoSolicitud() == null) {
                        TipoSolicitud tipoSol = new TipoSolicitud();
                        tipoSol.setCdg(TipoSolicitud.ASIGNACION_CODIGOS_PST);
                        solicitud.setTipoSolicitud(tipoSol);
                    }
                }
                
                // Se valida si se debe guardar la solicitud junto al nuevo PST proveniente desde el RPC
                if (nuevoPstRPC) {
                    //valida que el nombre no exista
                    //valida que el nombre no exista
                    Proveedor proveedorNombre =  serviceAsignacion.findProveedorByNombre(solicitud.getProveedorSolicitante().getNombre());
                    if (Objects.nonNull(proveedorNombre)) {
                        MensajesBean.addErrorMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.nombre.existente.fet"), "");
                        return false;
                    }
                	solicitud = serviceAsignacion.saveSolicitudAsignacionCodigoRPC((SolicitudAsignacionCodIdn) solicitud);
                    datosGenAsignacion.getListaRepresentantes().clear();
                    datosGenAsignacion.getListaRepresentantes().addAll(solicitud.getProveedorSolicitante().getContactos());
                }

                // Guardamos la Solicitud de un PST existente
                solicitud = serviceAsignacion
                        .saveOrUpdateSolicitudAsignacionCodigo((SolicitudAsignacionCodIdn) solicitud);
                
                // Actualizamos la nueva instancia en el Wizard padre.
                getWizard().setSolicitud(solicitud);
                setGuardado(true);

                bitacoraService.add("Se guarda la solicitud ID:"+solicitud.getId(),
                        CatalogoModulo.CODIGOS_DE_IDENTIFICACION, solicitud.getProveedorSolicitante().getId(), CatalogoSubmodulo.ASIGNACION_CODIGO_IDENTIFICACION_A_PST);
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
            if(Objects.isNull(solicitud.getFET()) || (solicitud.getFET() != null && solicitud.getFET().isEmpty())){
                MensajesBean.addWarningMsg(MSG_ID, MensajesBean.getTextoResource("manual.generales.advertencia.busquedaIngresarFet"), "");
                return  false;
            }
            // Provedor Concesionario/Ambos ha de tener IDO
            if (!solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
                    .equals(TipoProveedor.COMERCIALIZADORA)) {
            	Boolean codigoIdoEncontrado = false;
                boolean tieneCodigos = false;
            	for (CatalogoCodigosPst codigoPst:solicitud.getProveedorSolicitante().getCodigosPst()) {
            		if (Objects.nonNull(codigoPst.getTipoCodigo()) && codigoPst.getTipoCodigo().getId().intValue() == CatalogoTipoCodigo.IDO_ID.intValue())
            			codigoIdoEncontrado = true;
                    if (Objects.nonNull(codigoPst.getTipoCodigo()))
                        tieneCodigos = true;
            	}
                if (!codigoIdoEncontrado && tieneCodigos) {
                    MensajesBean.addErrorMsg(MSG_ID,
                            MensajesBean.getTextoResource("manual.generales.error.pst.ido"), "");
                    return false;
                }
            }

            // Proveedor Comercializadora ha de tener IDA
            if (solicitud.getProveedorSolicitante().getTipoProveedor().getCdg()
                    .equals(TipoProveedor.COMERCIALIZADORA)) {
                
            	Boolean codigoIdaEncontrado = false;
                boolean tieneCodigos = false;
            	for (CatalogoCodigosPst codigoPst:solicitud.getProveedorSolicitante().getCodigosPst()) {
            		if (Objects.nonNull(codigoPst.getTipoCodigo()) && codigoPst.getTipoCodigo().getId().intValue() == CatalogoTipoCodigo.IDA_ID.intValue())
            			codigoIdaEncontrado = true;
                    if (Objects.nonNull(codigoPst.getTipoCodigo()))
                        tieneCodigos = true;
            	}
                if (!codigoIdaEncontrado && tieneCodigos) {
                    MensajesBean.addErrorMsg(MSG_ID,
                            MensajesBean.getTextoResource("manual.generales.error.pst.ida"), "");
                    return false;
                }
            }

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
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
            return false;
        }
    }

    /** Habilita el botón de Guardar. */
    public void habilitarSalvarBoton() {
        if (solicitud.getProveedorSolicitante() != null && solicitud.getFechaSolicitud() != null)
            salvarHabilitado = false;
    }

    @Override
    public void resetTab() {
        if (this.isIniciado()) {
            salvarHabilitado = false;
            expandirPST = false;

            datosGenAsignacion.setProvSeleccionado(null);
            datosGenAsignacion.getListaProveedores().clear();
            datosGenAsignacion.getListaClasificacionArchivistica().clear();
            if (datosGenAsignacion.getListaRepresentantes() != null
                    && !datosGenAsignacion.getListaRepresentantes().isEmpty())
                datosGenAsignacion.getListaRepresentantes().clear();
            expandirRepresentante = false;
        }
    }

    /**
     * Método invocado al salir de la modal de Edición de Proveedores para actualizar el formulario con los cambios.
     */
    public void actualizarEdicionProveedor() {
        try {
            // Se actualiza la lista de proveedores
            listaProveedores = serviceAsignacion.findAllProveedoresActivos();

            if (solicitud.getProveedorSolicitante() != null) {
                // Actualizamos el Proveedor Seleccionado
                int index = listaProveedores.indexOf(solicitud.getProveedorSolicitante());
                solicitud.setProveedorSolicitante(serviceAsignacion.findProveedorById(listaProveedores.get(index).getId()));

                // Se actualiza la Lista de Reprensentantes
                listaRepresentantes = serviceAsignacion.getRepresentantesLegales(
                        TipoContacto.REPRESENTANTE_LEGAL, solicitud.getProveedorSolicitante().getId());
                datosGenAsignacion.setListaRepresentantes(listaRepresentantes);

                listaSuplentes = serviceAsignacion.getRepresentantesLegales(
                        TipoContacto.OTROS_REPRESENTANTES_LEGALES, solicitud.getProveedorSolicitante().getId());

                // Actualizamos el representante Legal seleccionado
                if (solicitud.getRepresentanteLegal() != null) {
                    index = listaRepresentantes.indexOf(solicitud.getRepresentanteLegal());
                    solicitud.setRepresentanteLegal(listaRepresentantes.get(index));
                }

                // Actualizamos el representante Suplente seleccionado
                if (solicitud.getRepresentanteSuplente() != null) {
                    index = listaSuplentes.indexOf(solicitud.getRepresentanteSuplente());
                    solicitud.setRepresentanteSuplente(listaSuplentes.get(index));
                }
            }

            MensajesBean.addInfoMsg(MSG_ID, "Información de Proveedor y Representantes Legales actualizada", "");

        } catch (Exception e) {
            LOGGER.error("Error inesperado", e);
            MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
        }
    }

    // GETTERS Y SETTERS

    public Solicitud getSolicitud() {
        return solicitud;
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

    public GeneralesAsignacionDatos getDatosGenAsignacion() {
        return datosGenAsignacion;
    }

    public void setDatosGenAsignacion(GeneralesAsignacionDatos datosGenAsignacion) {
        this.datosGenAsignacion = datosGenAsignacion;
    }

	public boolean isNuevoPstRPC() {
		return nuevoPstRPC;
	}

	public void setNuevoPstRPC(boolean nuevoPstRPC) {
		this.nuevoPstRPC = nuevoPstRPC;
	}
    
}
