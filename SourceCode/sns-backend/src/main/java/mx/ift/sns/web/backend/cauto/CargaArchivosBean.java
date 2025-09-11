package mx.ift.sns.web.backend.cauto;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

import mx.ift.sns.modelo.solicitud.*;
import mx.ift.sns.negocio.semaforo.ISemaforoService;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracion;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdaNN;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionIdoNN;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedBloNNG;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedEspNNG;
import mx.ift.sns.modelo.cauto.CIRSolicitudIntegracionRedNN;
import mx.ift.sns.modelo.cauto.CPSIAutoAsignacion;
import mx.ift.sns.modelo.cauto.CPSIAutoCesion;
import mx.ift.sns.modelo.cauto.CPSIAutoLiberacion;
import mx.ift.sns.modelo.cauto.CPSNAutoAsignacion;
import mx.ift.sns.modelo.cauto.CPSNAutoCesion;
import mx.ift.sns.modelo.cauto.CPSNAutoLiberacion;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cauto.EstadoCargaArchivo;
import mx.ift.sns.modelo.cauto.MNCAutoAsignacion;
import mx.ift.sns.modelo.cauto.MNCAutoCesion;
import mx.ift.sns.modelo.cauto.MNCAutoLiberacion;
import mx.ift.sns.modelo.cauto.NgAutoRedistribucion;
import mx.ift.sns.modelo.cauto.NngSolcitudClaveServicio;
import mx.ift.sns.modelo.cauto.NngSolcitudLiberacion;
import mx.ift.sns.modelo.cauto.NngSolicitudAsignacion;
import mx.ift.sns.modelo.cauto.NumAutoCesion;
import mx.ift.sns.modelo.cauto.NumAutoCesionEspecificosNngM;
import mx.ift.sns.modelo.cauto.NumAutoCesionNngM;
import mx.ift.sns.modelo.cauto.NumAutoLiberacion;
import mx.ift.sns.modelo.cauto.SolicitudAutoAsignacion;
import mx.ift.sns.modelo.cauto.SolicitudAutoDevolucionLiberacion;
import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.cidn.AsignacionesCodigoIdn;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.nng.TipoAsignacion;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.DomicilioProveedor;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.TipoContacto;
import mx.ift.sns.modelo.pst.TipoProveedor;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.pst.TipoServicio;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.calendario.ICalendarioService;
import mx.ift.sns.negocio.cauto.ICIRIntegracionIdaNnService;
import mx.ift.sns.negocio.cauto.ICIRIntegracionIdoNnService;
import mx.ift.sns.negocio.cauto.ICIRIntegracionIdoService;
import mx.ift.sns.negocio.cauto.ICIRIntegracionRedBloNngService;
import mx.ift.sns.negocio.cauto.ICIRIntegracionRedEspNngService;
import mx.ift.sns.negocio.cauto.ICIRIntegracionRedNnService;
import mx.ift.sns.negocio.cauto.ICPSIAsignacionService;
import mx.ift.sns.negocio.cauto.ICPSICesionService;
import mx.ift.sns.negocio.cauto.ICPSILiberacionService;
import mx.ift.sns.negocio.cauto.ICPSNAsignacionService;
import mx.ift.sns.negocio.cauto.ICPSNCesionService;
import mx.ift.sns.negocio.cauto.ICPSNLiberacionService;
import mx.ift.sns.negocio.cauto.ICargaAutoService;
import mx.ift.sns.negocio.cauto.IClasificacionArchivisticaService;
import mx.ift.sns.negocio.cauto.IMNCAsignacionService;
import mx.ift.sns.negocio.cauto.IMNCCesionService;
import mx.ift.sns.negocio.cauto.IMNCLiberacionService;
import mx.ift.sns.negocio.cauto.INngSolicitudAsignacionService;
import mx.ift.sns.negocio.cauto.INngSolicitudClaveServicioService;
import mx.ift.sns.negocio.cauto.INngSolicitudLiberacionService;
import mx.ift.sns.negocio.cauto.INumCesionEspecificosNngService;
import mx.ift.sns.negocio.cauto.INumCesionNngService;
import mx.ift.sns.negocio.cauto.INumCesionService;
import mx.ift.sns.negocio.cauto.INumLiberacionService;
import mx.ift.sns.negocio.cauto.INumRedistribucionService;
import mx.ift.sns.negocio.cauto.ISolicitudAutoAsignacionService;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudAutoDevolucionService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.rpc.IRegistroPublicoService;
import mx.ift.sns.negocio.rpc.modelo.Concesion;
import mx.ift.sns.negocio.rpc.modelo.ResponseInformacionRPC;
import mx.ift.sns.negocio.rpc.modelo.ResponseObtenerToken;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.web.backend.common.MensajesBean;

@ManagedBean(name = "cargaArchivosBean")
@ViewScoped
public class CargaArchivosBean implements Serializable {

	/**
	 * Identificador único de objeto de clase
	 */
	private static final long serialVersionUID = -3505398171793948229L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CargaArchivosBean.class);

    /** Id del mensajes. */
    private static final String MSG_ID = "MSG_Cargararchivo";
    
    /** Posiciones de los valores en el nombre del archivo */
    private static final int POSICION_CODIGO_FORMATO = 0;
    private static final int POSICION_FET = 1;
    private static final int POSICION_FECHA = 2;
    private static final int POSICION_FOLIO_VE = 3;
    private static final int MAX_LENGTH_SHORT_NAME = 35;

    /** Ruta temporal del fichero a tratar. */
    private String ruta;

    /** Nombre del fichero. */
    private String fileName;

    /** comentarios */
    private String comentarios;
    
    /** Uid del usuario en sesión. */
    private String uid;
    
    /** Usuario en sesión **/
    private Usuario user;
    
    /** Proveedor solicitante **/
    private Proveedor prov;

    /** desabilitar accion de carga */
    private boolean desabilitarAccion;

    /** Codigo del formato de cambio de Concesionario de red */
    private static final String CODIGO_FORMATO_CAMBIO_RED = "H3120";
    
    /** Codigo del formato de cambio de IDO e IDA */
    private static final String CODIGO_FORMATO_CAMBIO_IDO_IDA = "H3121";

    /** Valor en el eFormato para las numeraciones no geograficas*/
    private static final String NUMERACION_NO_GEOGRAFICA = "NUMERACION NO GEOGRAFICA";

    /** Valor en el eFormato para las numeraciones nacionales*/
    private static final String NUMERACION_NACIONAL = "NUMERACION NACIONAL";

    /** Posicion de la columna G */
	private static final int COLUMNA_G = 6;
	
    /** Posicion de la columna J */
	private static final int COLUMNA_J = 9;
	
	/** Datos de la fila en hoja 1 eformato */
    private static final int FILA_DATOS = 6;


    /** Servicio de CargaAutomaticaService. */
    @EJB(mappedName = "CargaAutomaticaService")
    private ICargaAutoService cargaAutoService;

    /** Servicio de SolicitudesArchivosService. */
    @EJB(mappedName = "SolicitudesArchivosService")
    private ISolicitudService solicitudAutoService;

    @EJB(mappedName = "SolicitudesService")
    private ISolicitudesService solicitudesService;

    /** Servicio de ProveedoresService. */
    @EJB(mappedName = "ProveedoresService")
    private IProveedoresService proveedoresService;

    /* OTROS EJBS Para registros Alternos */
    @EJB(mappedName = "SolicitudAutoAsignacionService")
    private ISolicitudAutoAsignacionService solAsignacionService;

    @EJB(mappedName = "NumCesionService")
    private INumCesionService numCesionService;

    @EJB(mappedName = "NumCesionNngService")
    private INumCesionNngService numCesionNngService;

    @EJB(mappedName = "NumCesionEspecificosNngService")
    private INumCesionEspecificosNngService numCesionEspecificosNngService;

    @EJB(mappedName = "NumRedistribucionService")
    private INumRedistribucionService numRedistribucionService;

    @EJB(mappedName = "NumLiberacionService")
    private INumLiberacionService numLiberacionService;

    @EJB(mappedName = "NngSolicitudAsignacionService")
    private INngSolicitudAsignacionService nngSolicitudAsignacion;

    /** Servicio de NngSolicitudLiberacion. */
    @EJB(mappedName = "NngSolicitudLiberacion")
    private INngSolicitudLiberacionService nngSolicitudLiberacion;

    /** Servicio de NngSolicitudLiberacion. */
    @EJB(mappedName = "NngSolicitudClaveServicio")
    private INngSolicitudClaveServicioService nngSolicitudClaveServicio;

    /** Servicio de AsignacionCodigosPstService. */
    @EJB(mappedName = "AsignacionCodigosPstService")
    private IAsignacionCodIdnService asignacionesCodigoService;

    /** Servicio de cpsn cesion. */
    @EJB(mappedName = "CPSNCesionService")
    private ICPSNCesionService cpsnCesionService;

    /** Servicio de cpsi cesion. */
    @EJB(mappedName = "CPSICesionService")
    private ICPSICesionService cpsiCesionService;

    /** Servicio de cpsn asignacion. */
    @EJB(mappedName = "CPSNAsignacionService")
    private ICPSNAsignacionService cpsnAsignacionService;

    /** Servicio de cpsn asignacion. */
    @EJB(mappedName = "CPSIAsignacionService")
    private ICPSIAsignacionService cpsiAsignacionService;

    /** Servicio de cpsn asignacion. */
    @EJB(mappedName = "CPSNLiberacionService")
    private ICPSNLiberacionService cpsnLiberacionService;

    /** Servicio de cpsn asignacion. */
    @EJB(mappedName = "CPSILiberacionService")
    private ICPSILiberacionService cpsiLiberacionService;
    
    /** Servicio de MNC asignacion. */
    @EJB(mappedName = "MNCAsignacionService")
    private IMNCAsignacionService mncAsignacionService;
    
    /** Servicio de MNC asignacion. */
    @EJB(mappedName = "MNCCesionService")
    private IMNCCesionService mncCesionService;
    
    /**Servicio de MNC liberacion*/
    @EJB(mappedName = "MNCLiberacionService")
    private IMNCLiberacionService mncLiberacionService;

    /** Servicio de clasificacion archivistica. */
    @EJB(mappedName = "ClasificacionArchivisticaService")
    private IClasificacionArchivisticaService clasifArchService;

    /** Servicio de SolicitudAutoDevolucionService. */
    @EJB(mappedName = "SolicitudAutoDevolucionService")
    private ISolicitudAutoDevolucionService devolucionAutoService;
    
    /** Servicio de CIRIntegracionIdoService. */
    @EJB(mappedName = "CIRIntegracionIdoService")
    private ICIRIntegracionIdoService cirIntegracionIdoService;

    /** Servicio de CIRIntegracionIdoNnService. */
    @EJB(mappedName = "CIRIntegracionIdoNnService")
    private ICIRIntegracionIdoNnService cirIntegracionIdoNnService;

    /** Servicio de CIRIntegracionIdaNnService. */
    @EJB(mappedName = "CIRIntegracionIdaNnService")
    private ICIRIntegracionIdaNnService cirIntegracionIdaNnService;

    /** Servicio de CIRIntegracionRedNnService. */
    @EJB(mappedName = "CIRIntegracionRedNnService")
    private ICIRIntegracionRedNnService cirIntegracionRedNnService;
    
    /** Servicio de CIRIntegracionRedEspNngService. */
    @EJB(mappedName = "CIRIntegracionRedEspNngService")
    private ICIRIntegracionRedEspNngService cirIntegracionRedEspNngService;

    /** Servicio de CIRIntegracionRedBloNngService. */
    @EJB(mappedName = "CIRIntegracionRedBloNngService")
    private ICIRIntegracionRedBloNngService cirIntegracionRedBloNngService;

    /** Servicio de BitacoraService. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;
    
    /** Servicio de UsuarioService. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;
    
	@EJB(mappedName = "CalendarioService")
	private ICalendarioService calendarioService;

    @EJB(mappedName = "SemaforoService")
    private ISemaforoService semaforoService;
    
    @EJB(mappedName = "RegistroPublicoService")
    private IRegistroPublicoService registroPublicoService;
    
    
    private static final String FORMATO_H3119="H3119";
    private static final String COD_AMBOS="A";
    private static final String COD_ESTATUS_ACTIVO="1";
    
    /** Constructor. */
    public CargaArchivosBean() {

    }

    /** Inicializa el Bean. */
    @PostConstruct
    public void init() {
        LOGGER.debug("iniciando bean cargaArchivosController...");
        comentarios = null;
        fileName = null;
        desabilitarAccion = true;
        
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpSession session = (HttpSession) ec.getSession(false);
        uid = (String) session.getAttribute("uid");
        user = usuariosService.findUsuario(uid);
    }

    /**
     * Metodo que sube el fichero al servidor a una ruta temporal.
     * @param event evento.
     */
    public void handleFileUpload(FileUploadEvent event) {
        LOGGER.debug("entro en handleFileUpload...");

        /*
         * aquí esta ruta es en SO linux para ambiente develop o productivo. ej: /app/sns/temporales/cargasauto/
         * entonces si se requiere probar en SO windows de forma local es necesario cambiar el path como por ej:
         * C:\cargasauto\
         */
        ruta = "/app/sns/temporales/cargasauto/";
        File directorio = new File(ruta);
        if (!directorio.exists()) {
            if (directorio.mkdirs()) {
            } else
                LOGGER.error("Error al crear directorio => " + ruta);
        }

        UploadedFile uploadedFile = event.getFile();
        fileName = uploadedFile.getFileName();
        byte[] contents = uploadedFile.getContents();

        try {
            FileOutputStream fos = new FileOutputStream(ruta + fileName.replace(" ", ""));
            fos.write(contents);
            fos.close();

            desabilitarAccion = false;
            MensajesBean.addInfoMsg(MSG_ID,
                    "Mensaje: Se agregó el archivo correctamente, se puede agregar un comentario o dar clic en el botón Guardar carga para precargar el archivo para su posterior procesamiento.",
                    MSG_ID);
        } catch (Exception e) {
            LOGGER.error("Error: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, "Error: " + e.getMessage(), MSG_ID);
        }

    }

    public void guardarCargaArchivo() {

        try {

        	// 1.- Validación para la nomenclatura del archivo
            if (!validarNomenclaturaArchivoCarga()) {
                return;
            }

            //obtener los valores del nombre del ardchivo
            String[] arrDataArch = obtenerValoresArchivo();
            Date dateRegistro = obtenerFechaParseada(arrDataArch[POSICION_FECHA]);

            // 3.- Validación para que no carguen reportes de utilización
            LOGGER.debug("Buscando eFormato: " + arrDataArch[POSICION_CODIGO_FORMATO].trim());
            String bdEformato = arrDataArch[POSICION_CODIGO_FORMATO].trim();
           
            if (bdEformato.equalsIgnoreCase("H3101") || bdEformato.equalsIgnoreCase("H3102") || bdEformato.equalsIgnoreCase("H31013") 
            || bdEformato.equalsIgnoreCase("H3104") || bdEformato.equalsIgnoreCase("H3105") || bdEformato.equalsIgnoreCase("H3106H01") 
            || bdEformato.equalsIgnoreCase("H3106H02")){
            	
                MensajesBean.addErrorMsg(MSG_ID, 
                		"Error: El eFormato corresponde a un reporte de utilización, favor de realizar la carga del mismo en el módulo correspondiente.", 
                		MSG_ID);
                return;
            }

            // 4.- Se busca la solicitud para saber si se genera un nuevo registro o actualice el que ya existe
            BigDecimal bdFolio = new BigDecimal(arrDataArch[POSICION_FOLIO_VE].trim());
            boolean existSolicitud = solicitudesService.existSolByFolioVE(bdFolio);
            LOGGER.debug("existSolicitud FolioVE: " + existSolicitud);

            if (existSolicitud) {

                SolicitudAutoEntity solicitud = solicitudAutoService.findByFolioVE(bdFolio);
                LOGGER.debug("EXISTE SOLICITUD..." + solicitud.toString());

                if (!solicitud.getTipoSolicitud().getCodigoTramite().equals(bdEformato)) {
                	MensajesBean.addInfoMsg(MSG_ID,
                            "Mensaje: Ya existe un formato de carga tipo: "
                                    + solicitud.getTipoSolicitud().getCodigoTramite()
                                    + " con el folio: " + bdFolio + ".",
                            MSG_ID);
                	return;
                }

                // si la solicitud ya esta en un estatus terminal no se puede avanzar (cancelada, desechada, desistida, con negativa o terminada)
                if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_CANCELADA) 
                || solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_DESECHADO) 
                || solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_DESISTIDA) 
                || solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_NEGATIVA) 
                || solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_TERMINADA)) {

                	MensajesBean.addInfoMsg(MSG_ID,
                            "Mensaje: No se puede precargar el archivo, ya que la solicitud referida en el archivo ya se encuentra en un estado terminal en el sistema.",
                            MSG_ID);
                	return;
                }
 
                // si existe la solicitud entonces asignarla y poner el procesado a false para que el
                // cron analize de nuevo el archivo
                boolean actualizado = actualizarCargaArchivo(solicitud);
                
                if (!solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA) 
                && !solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PRORROGA)
                && !solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_EN_TRAMITE)) {

                	// poner nuevamente en tramite la solcitud
                    EstadoSolicitud edoSol = new EstadoSolicitud();
                    edoSol.setCodigo(EstadoSolicitud.SOLICITUD_INICIADA);
                    edoSol.setDescripcion(EstadoSolicitud.SOLICITUD_INICIADA_STR);
                    solicitud.setEstadoSolicitud(edoSol);
                    solicitudAutoService.saveOrUpdateSolicitud(solicitud);
                }
                
                if (actualizado) {
                	bitacoraService.add(user, "Se precarga archivo para su procesamiento: " + fileName, 
                			CatalogoModulo.CARGA_MASIVA, solicitud.getProveedorSolicitante().getId(), CatalogoSubmodulo.CARGA_SOLICITUDES_TRAMITE);                            	
                    MensajesBean.addInfoMsg(MSG_ID, "Mensaje: Se actualizó el archivo precargado correctamente.",
                            MSG_ID);
                }

            } else {

                LOGGER.debug("NO EXISTE SOLICITUD...");
                // si no existe la solicitud registrar como nueva
                boolean registrado = registrarCargaSolicitudArchivo(
                		arrDataArch[POSICION_CODIGO_FORMATO].trim(),
                        arrDataArch[POSICION_FET].trim(),
                        dateRegistro,
                        arrDataArch[POSICION_FOLIO_VE].trim());

                if (registrado) {
                    
                    bitacoraService.add(user, "Se almacena archivo para su procesamiento: " + fileName, 
                    		CatalogoModulo.CARGA_MASIVA, prov.getId(), CatalogoSubmodulo.CARGA_SOLICITUDES_TRAMITE);
                    MensajesBean.addInfoMsg(MSG_ID, "Mensaje: El archivo ha sido precargado correctamente. "
                    		+ "Revise el estatus en la consulta de carga de archivos de VE para verificar si fue procesado correctamente.", MSG_ID);
                } else {
                	MensajesBean.addErrorMsg(MSG_ID,"Mensaje: Error al cargar el archivo, contacte al administrador.",MSG_ID);
                	return;
                }
            }

            desabilitarAccion = true;
            comentarios = null;

        } catch (Exception e) {
            LOGGER.error("Error CargaArchivosBean: ",e);
            MensajesBean.addErrorMsg(MSG_ID,"Mensaje: Error al cargar el archivo, contacte al administrador.",MSG_ID);
        }

    }

    private boolean actualizarCargaArchivo(SolicitudAutoEntity solicitud) throws Exception {
        // buscar mediante idSolicitud en CA_ARCHIVOS
        LOGGER.debug("entro en actualizarCargaArchivo..." + solicitud.toString());
        boolean actualizado = false;

        CargaAutoEntity cauto = cargaAutoService.findByIdSolicitud(solicitud.getId());
        boolean conErrores = false;

        if (cauto != null) {
            if (cauto.isProcesado()) {
                conErrores = (cauto.getEstatusCarga().getEstatus()
                        .equals(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR));
                if (cauto.getEstatusCarga().getEstatus().equals(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR)) {
                    LOGGER.debug("CON ERRORES SOLICITUD => " + EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR);

                    EstadoCargaArchivo edoSol = new EstadoCargaArchivo();
                    edoSol.setId(EstadoCargaArchivo.SOLICITUD_INICIADA);
                    edoSol.setEstatus(EstadoCargaArchivo.SOLICITUD_INICIADA_STR);
                    cauto.setEstatusCarga(edoSol);

                    actualizado = true;
                } else if (cauto.getSolicitud() != null
                        && cauto.getSolicitud().getEstadoSolicitud().getCodigo()
                                .equals(EstadoSolicitud.SOLICITUD_PREVENIDA)
                        && !conErrores) {
                    LOGGER.debug("SIN ERRORES SOLICITUD => " + EstadoSolicitud.SOLICITUD_PREVENIDA_STR);

                    actualizado = true;
                } else if (cauto.getSolicitud() != null
                        && cauto.getSolicitud().getEstadoSolicitud().getCodigo()
                                .equals(EstadoSolicitud.SOLICITUD_PRORROGA)
                        && !conErrores) {
                    LOGGER.debug("SIN ERRORES SOLICITUD => " + EstadoSolicitud.SOLICITUD_PRORROGA_STR);

                    actualizado = true;
                } else if (cauto.getSolicitud() != null
                        && cauto.getSolicitud().getEstadoSolicitud().getCodigo()
                                .equals(EstadoSolicitud.SOLICITUD_PREVENIDA)
                        && conErrores) {
                    LOGGER.debug("TIENE ERRORES SOLICITUD => " + EstadoSolicitud.SOLICITUD_PREVENIDA_STR);

                    actualizado = true;
                } else {
                    LOGGER.error("Mensaje: El archivo no puede ser cargado nuevamente, debido a que ya se encuentra en proceso de trámite.");
                    MensajesBean.addInfoMsg(MSG_ID,
                            "Mensaje: El archivo no puede ser cargado nuevamente, debido a que ya se encuentra en proceso de trámite.", MSG_ID);
                }
            } else {
                LOGGER.error(
                        "Mensaje: El archivo ya fue cargado anteriormente y no ha sido procesado por el CRON no es posible actualizarse.");
                MensajesBean.addInfoMsg(MSG_ID,
                        "Mensaje: El archivo ya fue cargado anteriormente y no ha sido procesado por el CRON no es posible actualizarse.",
                        MSG_ID);
            }

        } else {
            LOGGER.error("Mensaje: No se encontró el archivo cargado previamente para actualizar.");
            MensajesBean.addInfoMsg(MSG_ID,
                    "Mensaje: No se encontró el archivo cargado previamente para actualizar.", MSG_ID);
        }

        if (actualizado) {
            cauto.setRutaArchivo(ruta);
            cauto.setNombreArchivo(fileName);
            cauto.setFechaEdicion(new Date());
            cauto.setProcesado(false);
            if (conErrores && Objects.nonNull(cauto.getSolicitud()) && !cauto.getSolicitud().getEstadoSolicitud().getCodigo()
                    .equals(EstadoSolicitud.SOLICITUD_DESECHADO)) {
                cauto.setErrorJson(null);
            }
            cauto.setComentarios(comentarios);

            CargaAutoEntity cUpdated = cargaAutoService.saveOrUpdateArchivo(cauto);
            LOGGER.debug("Registro actualizado: cUpdated => " + cUpdated.toString());
        }

        return actualizado;
    }

    private boolean registrarCargaSolicitudArchivo(String codigoFormato, String idPST, Date dateRegistro,
            String folioVE) {
        LOGGER.debug("entro en registrarCargaSolicitudArchivo...");
        SolicitudAutoEntity sNew = null;
        CargaAutoEntity rcAuto = null;
        try {
            sNew = registrarSolicitudArchivo(sNew, codigoFormato, idPST, dateRegistro, folioVE);
            if (sNew != null) {
                rcAuto = registrarCargaArchivo(dateRegistro, sNew);
            }
        } catch (Exception e) {
            LOGGER.error("Error: ",e);
        }

        return (rcAuto != null && sNew != null);
    }
    
    private TipoProveedor procesarTipoProveedor(Concesion concesion ) {
    	//CONCESION PPUBLICO O SOCIAL =C
    	String tipo=concesion.getTipo();
    	String uso=concesion.getUso();
    	String tipoC= concesion.getTipoConcesion();
    	if(StringUtils.stripAccents(tipo).equals("CONCESION") && 	(uso.equals("PUBLICO") || uso.equals("SOCIAL"))) {
    		return proveedoresService.getTipoProveedorByCdg("C");
    	}
    	if(tipo.equals("PERMISO")||StringUtils.stripAccents(tipo).equals("AUTORIZACION") &&
    			tipoC.equals("COMERCIALIZADORA")) {
    		return proveedoresService.getTipoProveedorByCdg("Z");
    	}
    	return proveedoresService.getTipoProveedorByName(tipo, uso, tipoC);
    	
    	
    }
    
    public boolean obtenerPSTDeRPC(String FET,String token, Date fechaRegistro)  {
		try {
			ResponseInformacionRPC response = registroPublicoService.buscarInformacionConcesionario(FET, token);
			if (response.getSuccessInfo() != null && response.getErrorDescription().equalsIgnoreCase("succesfull")) {
                if (Objects.isNull(response.getSuccessInfo().getConcesion()) || response.getSuccessInfo().getConcesion().isEmpty()){
                    MensajesBean.addErrorMsg(MSG_ID,
                            "El proveedor con folio: " + FET
                                    + ", no se encuentra registrado en el cátalogo de proveedores. Adicional no se encontro información en el RPC.",
                            MSG_ID);
                    return false;
                }
				Concesion concesion = response.getSuccessInfo().getConcesion().get(0);
				Proveedor prov = new Proveedor();
				prov.setCdgPst(new BigDecimal(0));
                TipoProveedor tipoProveedor = procesarTipoProveedor(concesion);
                if (Objects.isNull(tipoProveedor)) {
                    MensajesBean.addErrorMsg(MSG_ID,
                            "El proveedor no tiene una concesión válida para trámites de numeración y señalización. Favor de validar sus datos de concesión.",
                            MSG_ID);
                    return false;
                }
                prov.setTipoProveedor(tipoProveedor);
				prov.setEstado(proveedoresService.findEstadoByName(concesion.getDomicilio().getEstado()));
				if(prov.getEstado()==null) {
					prov.setEstado(proveedoresService.findEstadoByName("CIUDAD DE MÉXICO"));
				}
				prov.setNombre(concesion.getRazonSocial());
                if (Objects.nonNull(concesion.getNombreCorto()) && concesion.getNombreCorto().length() > MAX_LENGTH_SHORT_NAME ){
                    MensajesBean.addErrorMsg(MSG_ID,
                            "Nombre corto demasiado grande",
                            MSG_ID);
                    return false;
                }
				prov.setNombreCorto(concesion.getNombreCorto());
				if (concesion.getDomicilio() != null) {
					prov.setCalle(concesion.getDomicilio().getCalle());
					prov.setNumInt(concesion.getDomicilio().getNumInterior());
					prov.setNumExt(concesion.getDomicilio().getNumExterior());
					prov.setColonia(concesion.getDomicilio().getColonia());
					prov.setCp(concesion.getDomicilio().getCodigoPostal());
					prov.setCiudad(concesion.getDomicilio().getCiudad());
					TipoServicio tServicio = new TipoServicio();
					tServicio.setCdg(COD_AMBOS);
					prov.setTipoServicio(tServicio);
					TipoRed tipoRed = new TipoRed();
					tipoRed.setCdg(COD_AMBOS);
					prov.setTipoRed(tipoRed);
					prov.setTipoRedOriginal(tipoRed);
					Estatus estatus = new Estatus();
					estatus.setCdg(COD_ESTATUS_ACTIVO);
					prov.setEstatus(estatus);
					prov.setFechaCreacion(fechaRegistro);
					prov.setPrincpal(0);

				}
				CatalogoCodigosPst codPst = new CatalogoCodigosPst();
				codPst.setFet(concesion.getCadenaFet());
				codPst.setConcesionVigente(concesion.getEstatus().equals(COD_ESTATUS_ACTIVO));
				codPst.setTipo(concesion.getTipo());
				codPst.setUso(concesion.getUso());
				codPst.setTipoConcesion(concesion.getTipoConcesion());
                Contacto contacto = null;
                if (Objects.nonNull(concesion.getContacto())){
                    contacto = new Contacto();
                    TipoContacto tipoContacto = new TipoContacto();
                    tipoContacto.setCdg("RL");
                    contacto.setTipoContacto(tipoContacto);
                    contacto.setNombre(concesion.getContacto().getNombreCompleto());
                    contacto.setFechaCreacion(new Date());
                }
                proveedoresService.savePstFromRCP(prov, codPst, contacto);
				return true;

			}
			throw new IllegalArgumentException("el RPC no respondió correctamente "); 
		} catch (Exception e) {
			throw new IllegalArgumentException("el RPC no respondió correctamente");
		}
    
    }

    private SolicitudAutoEntity registrarSolicitudArchivo(SolicitudAutoEntity sNew, String codigoFormato, String idPST,
            Date dateRegistro, String folioVE) throws Exception {
        LOGGER.debug("entro en registrarSolicitudArchivo...");

        SolicitudAutoEntity solicitudAux = new SolicitudAutoEntity();

        //Busqueda del PST mediante el FET, descomentar y eliminar la línea anterior al contar con toda la relación de FETs en CAT_PST
        prov = proveedoresService.getProveedorByFET(idPST);
        
        if (prov == null) {
        	//validamos si es el trámite H3119, de serlo se intenta recupear el PST del RPC
        	if(codigoFormato.equals(FORMATO_H3119)){
        		try {
        			ResponseObtenerToken tokenResp  = registroPublicoService.generarToken();
        			if(tokenResp==null) {
        				throw new IllegalArgumentException("No se pudo obener el token");
        			}
        		    obtenerPSTDeRPC(idPST, tokenResp.getToken(), dateRegistro);
        			prov = proveedoresService.getProveedorByFET(idPST);
        		    }
        		catch(IllegalArgumentException e) {
        			MensajesBean.addErrorMsg(MSG_ID,
                            "El proveedor con identificador: " + idPST.toString().trim()
                                    + ", no se encuentra registrado en el cátalogo de proveedores. Adicional hubo un problema "
                                    + "con la comunicación con el RPC para intentar recuperarlo.",
                            MSG_ID);
                	return sNew;
        		}
        	}
        	else {
        	MensajesBean.addErrorMsg(MSG_ID,
                    "El proveedor con identificador: " + idPST.toString().trim()
                            + ", no se encuentra registrado en el cátalogo de proveedores.",
                    MSG_ID);
        	return sNew;
        	}
        }
        
        solicitudAux.setProveedorSolicitante(prov);
        solicitudAux.setTipoSolicitud(this.obtenerTipoSolicitud(codigoFormato, prov.getTipoProveedor().getCdg()));
        solicitudAux.setIdTramiteControl(new BigDecimal(folioVE));
        EstadoSolicitud edoSol = new EstadoSolicitud();
        edoSol.setCodigo(EstadoSolicitud.SOLICITUD_INICIADA);
        solicitudAux.setEstadoSolicitud(edoSol);
        //Se ajusta la fecha de registro de la solicitud en caso de que provenga de la VE dentro de un día inhábil
        solicitudAux.setFechaSolicitud(recorreFechaInhabil(dateRegistro));
        /* relaciones FK - estos se desconoce de donde se tomarian al registrar */
        List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL",
                solicitudAux.getProveedorSolicitante().getId());
        solicitudAux.setIdRepresenanteLegal((representanteLegal.isEmpty() ? null : representanteLegal.get(0).getId().intValue()));
        solicitudAux.setCalculoSolicitudSemaforo(semaforoService.createCalculoSemaforo(solicitudAux.getTipoSolicitud()));
        sNew = solicitudAutoService.saveOrUpdateSolicitud(solicitudAux);
        LOGGER.debug("Registro exitoso: sNew => " + sNew.toString());

        // realizar el registro a tablas alternas
        registrosAlternos(sNew);
        return sNew;
    }

    private TipoSolicitud obtenerTipoSolicitud(String codigoFormato, String codigoTipoProveedor) throws Exception {
    	
    	if (codigoFormato.equalsIgnoreCase(CODIGO_FORMATO_CAMBIO_IDO_IDA)) {
    		FileInputStream fileGen = new FileInputStream(new File(ruta + fileName));
    		@SuppressWarnings("resource")
			Workbook archivo = new XSSFWorkbook(fileGen);
    		Sheet primerHoja = archivo.getSheetAt(0);
    		Cell celdaG7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_G);
    		String cadenaTipoNum = celdaG7.getStringCellValue();
    		
    		if (cadenaTipoNum.trim().equalsIgnoreCase(NUMERACION_NO_GEOGRAFICA)) {
    			return cargaAutoService.findTipoSolicitudById(new BigDecimal(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD));
    		} else if (cadenaTipoNum.trim().equalsIgnoreCase(NUMERACION_NACIONAL) && !codigoTipoProveedor.equalsIgnoreCase(TipoProveedor.COMERCIALIZADORA)) {
    			return cargaAutoService.findTipoSolicitudById(new BigDecimal(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD_NN));
    		} else {
                MensajesBean.addErrorMsg(MSG_ID,
                        "Error el formato H3121 no tiene seleccionado el tipo de numeracion, no se puede procesar",
                        MSG_ID);
    			throw new Exception("Error el formato H3121 no tiene seleccionado el tipo de numeracion, no se puede procesar");
    		}
    	} else if (codigoFormato.equalsIgnoreCase(CODIGO_FORMATO_CAMBIO_RED)) {
    		FileInputStream fileGen = new FileInputStream(new File(ruta + fileName));
    		@SuppressWarnings("resource")
			Workbook archivo = new XSSFWorkbook(fileGen);
    		Sheet primerHoja = archivo.getSheetAt(0);
    		Sheet terceraHoja = archivo.getSheetAt(2);
    		Cell celdaJ7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_J);
    		String cadenaTipoNum = celdaJ7.getStringCellValue();
    		
    		if (cadenaTipoNum.trim().equalsIgnoreCase(NUMERACION_NACIONAL)) {
    			return cargaAutoService.findTipoSolicitudById(new BigDecimal(TipoSolicitud.CAMBIO_CODIGO_IDO_ASOCIADO_NUMERACION_ASIGNADA));
    		} else if (cadenaTipoNum.trim().equalsIgnoreCase(NUMERACION_NO_GEOGRAFICA)) {
    			
    			Row filaTres = terceraHoja.getRow(2);
    			
    			/*if(filaTres.getCell(1)!=null && filaTres.getCell(2)!=null) {
    				if (filaTres.getCell(1).getCellType() == Cell.CELL_TYPE_BLANK ||
    						filaTres.getCell(2).getCellType() == Cell.CELL_TYPE_BLANK) {
    						throw new Exception("Error el formato H3120 tiene numeraciones sin capturar en la fila 3, no se puede procesar");
    				}
    			}else {
                    MensajesBean.addErrorMsg(MSG_ID,
                            "Error el formato H3120 tiene numeraciones sin capturar en la fila 3, no se puede procesar",
                            MSG_ID);
                    return null;
    			}
    			*/
    			if(filaTres.getCell(1)!=null && filaTres.getCell(2)!=null) {
    				if (filaTres.getCell(1).getNumericCellValue() == filaTres.getCell(2).getNumericCellValue()) {
    					return cargaAutoService.findTipoSolicitudById(new BigDecimal(TipoSolicitud.CAMBIO_CONCESIONARIO_RED_ESPECIFICAS_NNG));
    				} else {
    					return cargaAutoService.findTipoSolicitudById(new BigDecimal(TipoSolicitud.CAMBIO_CONCESIONARIO_RED_BLOQUE_NNG));
    				}
    			}else {
    				return cargaAutoService.findTipoSolicitudById(new BigDecimal(TipoSolicitud.CAMBIO_CONCESIONARIO_RED_BLOQUE_NNG));
    			}
    			
    		} else {
    			throw new Exception("Error el formato H3120 no tiene seleccionado el tipo de numeracion, no se puede procesar");
    		}
    		
    	} else {
    		return cargaAutoService.findTipoSolicitudByCodigoEFormato(codigoFormato);
    	}
    }

    private CargaAutoEntity registrarCargaArchivo(Date dateRegistro, SolicitudAutoEntity solicitud) throws Exception {
        LOGGER.debug("entro en registrarCargaArchivo..." + solicitud.toString());

        CargaAutoEntity cauto = new CargaAutoEntity();
        cauto.setRutaArchivo(ruta);
        cauto.setNombreArchivo(fileName);
        cauto.setFechaEdicion(null);
        EstadoCargaArchivo edoSol = new EstadoCargaArchivo();
        edoSol.setId(EstadoCargaArchivo.SOLICITUD_INICIADA);
        edoSol.setEstatus(EstadoCargaArchivo.SOLICITUD_INICIADA_STR);
        cauto.setEstatusCarga(edoSol);
        cauto.setProcesado(false);
        cauto.setComentarios(comentarios);
        cauto.setFechaRegistro(recorreFechaInhabil(dateRegistro));
        cauto.setErrorJson(null);
        Solicitud solAux = new Solicitud();
        solAux.setId(solicitud.getId());
        cauto.setSolicitud(solAux);

        CargaAutoEntity cNew = cargaAutoService.saveOrUpdateArchivo(cauto);
        LOGGER.debug("Registro exitoso: cNew => " + cNew.toString());

        return cNew;
    }

    private void registrosAlternos(SolicitudAutoEntity solicitud) {
        LOGGER.debug("entro en registrosAlternos()...");
        ClasificacionArchivistica cArchACidn = null;
        try {
            switch (solicitud.getTipoSolicitud().getCdg()) {
            case 1: // caso asignacion numeracion 107
                SolicitudAutoAsignacion saa = new SolicitudAutoAsignacion();
                saa.setIdSolicitud(solicitud.getId());
                saa.setVersion(1);
                cArchACidn = clasifArchService.getClasificacionArchivisticaById(ClasificacionArchivistica.ASIGNACION_NN);
                saa.setClasificacionArchivistica(cArchACidn);
                solAsignacionService.saveOrUpdateSolAsignacion(saa);
                break;
            case 2: // caso cesion derecho 108
                NumAutoCesion nac = new NumAutoCesion();
                nac.setIdSolicitud(solicitud.getId());
                numCesionService.saveOrUpdateNumCesion(nac);
                break;
            case 3: // caso liberacion 110
                NumAutoLiberacion nal = new NumAutoLiberacion();
                nal.setIdSolicitud(solicitud.getId());
                numLiberacionService.saveOrUpdateNumLiberacion(nal);
                break;
            case 4: // caso redistribucion Cambio Modalidad - h3109
                NgAutoRedistribucion nar = new NgAutoRedistribucion();
                nar.setIdSolicitud(solicitud.getId());
                nar.setVersion(1);
                numRedistribucionService.saveOrUpdateNumRedistribucion(nar);
                break;
            case 7: // Asignación de Numeración NNG Especifica 113
                NngSolicitudAsignacion nngsa113 = new NngSolicitudAsignacion();
                nngsa113.setIdSolicitud(solicitud.getId());
                TipoAsignacion ta113 = new TipoAsignacion();
                ta113.setCdg(TipoAsignacion.ESPECIFICA);
                nngsa113.setIdTipoAsignacion(ta113);
                nngsa113.setVersion(1);
                nngSolicitudAsignacion.saveOrUpdateSolAsignacion(nngsa113);
                break;
            case 8: // caso cesion derecho 108
                NumAutoCesionNngM nngC = new NumAutoCesionNngM();
                nngC.setIdSolicitud(solicitud.getId());
                nngC.setIdProveedorSolicitante(Integer.valueOf(solicitud.getProveedorSolicitante().getId().toString()));
                nngC.setIdRepresenanteLegal(solicitud.getIdRepresenanteLegal());
                nngC.setIdRepresenanteLegalSuplente(solicitud.getIdRepresenanteLegal());
                numCesionNngService.saveOrUpdateNumCesion(nngC);
                break;
            case 9: // Asignación de Numeración NNG Bloque 112
                NngSolcitudLiberacion nngsl = new NngSolcitudLiberacion();
                nngsl.setIdSolicitud(solicitud.getId());
                nngsl.setVersion(1);
                nngSolicitudLiberacion.saveOrUpdateSolLiberacion(nngsl);
                break;
            case 11:
                CPSNAutoAsignacion cpsnAsignacion = new CPSNAutoAsignacion();
                cpsnAsignacion.setIdSolicitud(solicitud.getId());
                cpsnAsignacion.setVersion(0);
                cpsnAsignacionService.saveOrUpdateCPSNAsignacion(cpsnAsignacion);
                break;
            case 12:
                CPSNAutoCesion cpsnCesion = new CPSNAutoCesion();
                cpsnCesion.setIdSolicitud(solicitud.getId());
                cpsnCesion.setIdProveedorSolicitante(
                        Integer.valueOf(solicitud.getProveedorSolicitante().getId().toString()));
                cpsnCesion.setIdRepresenanteLegal(solicitud.getIdRepresenanteLegal());
                cpsnCesion.setIdRepresenanteLegalSuplente(solicitud.getIdRepresenanteLegal());
                cpsnCesion.setVersion(0);
                cpsnCesionService.saveOrUpdateCPSNCesion(cpsnCesion);
                break;
            case 13:
                CPSNAutoLiberacion cpsnLiberacion = new CPSNAutoLiberacion();
                cpsnLiberacion.setIdSolicitud(solicitud.getId());
                cpsnLiberacion.setVersion(0);
                cpsnLiberacionService.saveOrUpdateCPSNLiberacion(cpsnLiberacion);
                break;
            case 14:
                CPSIAutoAsignacion cpsiAsignacion = new CPSIAutoAsignacion();
                cpsiAsignacion.setIdSolicitud(solicitud.getId());
                cpsiAsignacion.setVersion(0);
                cpsiAsignacionService.saveOrUpdateCPSIAsignacion(cpsiAsignacion);
                break;
            case 15:
                CPSIAutoCesion cpsiCesion = new CPSIAutoCesion();
                cpsiCesion.setIdSolicitud(solicitud.getId());
                cpsiCesion.setIdProveedorSolicitante(
                        Integer.valueOf(solicitud.getProveedorSolicitante().getId().toString()));
                cpsiCesion.setIdRepresenanteLegal(solicitud.getIdRepresenanteLegal());
                cpsiCesion.setIdRepresenanteLegalSuplente(solicitud.getIdRepresenanteLegal());
                cpsiCesion.setVersion(0);
                cpsiCesionService.saveOrUpdateCPSICesion(cpsiCesion);
                break;
            case 16:
                CPSIAutoLiberacion cpsiLiberacion = new CPSIAutoLiberacion();
                cpsiLiberacion.setIdSolicitud(solicitud.getId());
                cpsiLiberacion.setVersion(0);
                cpsiLiberacionService.saveOrUpdateCPSILiberacion(cpsiLiberacion);
                break;
            case 19: // caso liberacion 110
                NngSolcitudClaveServicio nngCS = new NngSolcitudClaveServicio();
                nngCS.setIdSolicitud(solicitud.getId());
                nngCS.setVersion(0);
                nngSolicitudClaveServicio.saveOrUpdateSolClaveServicio(nngCS);
                break;
            case 20: // Asignación de Numeración NNG Bloque 112
                NngSolicitudAsignacion nngsa112 = new NngSolicitudAsignacion();
                nngsa112.setIdSolicitud(solicitud.getId());
                TipoAsignacion ta112 = new TipoAsignacion();
                ta112.setCdg(TipoAsignacion.SERIES);
                nngsa112.setIdTipoAsignacion(ta112);
                nngsa112.setVersion(1);
                nngSolicitudAsignacion.saveOrUpdateSolAsignacion(nngsa112);
                break;
            case 21: // Asignación de Numeración NNG Bloque 112
                NngSolcitudLiberacion nngsl114 = new NngSolcitudLiberacion();
                nngsl114.setIdSolicitud(solicitud.getId());
                nngsl114.setVersion(1);
                nngSolicitudLiberacion.saveOrUpdateSolLiberacion(nngsl114);
                break;
            case 22: // caso cesion derecho 116
                NumAutoCesionEspecificosNngM nngCE = new NumAutoCesionEspecificosNngM();
                nngCE.setIdSolicitud(solicitud.getId());
                nngCE.setIdProveedorSolicitante(Integer.valueOf(solicitud.getProveedorSolicitante().getId().toString()));
                nngCE.setIdRepresenanteLegal(solicitud.getIdRepresenanteLegal());
                nngCE.setIdRepresenanteLegalSuplente(solicitud.getIdRepresenanteLegal());
                numCesionEspecificosNngService.saveOrUpdateNumCesion(nngCE);
                break;
            case 24: // Asignación de Códigos de Identificación de Proveedores de Servicios de Telecomunicaciones H3119
                AsignacionesCodigoIdn aCIdn = new AsignacionesCodigoIdn();
                aCIdn.setIdSolicitud(solicitud.getId());
                aCIdn.setVersion(1);
                cArchACidn = clasifArchService.getClasificacionArchivisticaById(ClasificacionArchivistica.ASIGNACION_CIP);
                aCIdn.setClasificacionArchivistica(cArchACidn);
                asignacionesCodigoService.saveOrUpdateAsignacionCodigoIdn(aCIdn);
                break;
            case 25: // Cambio_Concesionario de red Asociado_Numeración_Asignada - H3120
            	//Integración de Códigos de Identificación de Red
            	CIRSolicitudIntegracionRedNN solicitudIntegracionRedNN = new CIRSolicitudIntegracionRedNN();
            	solicitudIntegracionRedNN.setIdSolicitud(solicitud.getId());
            	solicitudIntegracionRedNN.setVersion(0);
            	cirIntegracionRedNnService.saveOrUpdateCIRSolicitudIntegracion(solicitudIntegracionRedNN);
                break;
            case 26:
            	//Integración de Códigos de Identificación de Red
            	CIRSolicitudIntegracion solicitudIntegracion = new CIRSolicitudIntegracion();
            	solicitudIntegracion.setIdSolicitud(solicitud.getId());
            	solicitudIntegracion.setVersion(0);
                solicitudIntegracion.setTipoNumeracion(TipoNumeracionSol.NNGBLOQUE);
            	cirIntegracionIdoService.saveOrUpdateCIRSolicitudIntegracion(solicitudIntegracion);
            	break;
            case 27: // Devolucion de Códigos de Identificación de Proveedores de Servicios de Telecomunicaciones H3122.
                LOGGER.debug("Entro en Tramite Devolucion Codigos Id.");
                SolicitudAutoDevolucionLiberacion solicitudDevolucion = new SolicitudAutoDevolucionLiberacion();
                solicitudDevolucion.setIdSolicitud(solicitud.getId());
                solicitudDevolucion.setVersion(1);
                ClasificacionArchivistica clasif = clasifArchService
                        .getClasificacionArchivisticaById(new BigDecimal(22));
                solicitudDevolucion.setClasificacionArchivistica(clasif);
                solicitudDevolucion.setEsSolicitudIFT("0");
                devolucionAutoService.saveOrUptade(solicitudDevolucion);
                break;
            case 28:
                MNCAutoAsignacion mncAsignacion = new MNCAutoAsignacion();
                mncAsignacion.setIdSolicitud(solicitud.getId());
                mncAsignacion.setVersion(0);
                mncAsignacionService.saveOrUpdateMNCAsignacion(mncAsignacion);
                break;
            case 29:
            	MNCAutoCesion mncCesion = new MNCAutoCesion();
            	mncCesion.setIdSolicitud(solicitud.getId());
            	mncCesion.setIdProveedorSolicitante(
                        Integer.valueOf(solicitud.getProveedorSolicitante().getId().toString()));
            	mncCesion.setIdRepresenanteLegal(solicitud.getIdRepresenanteLegal());
            	mncCesion.setVersion(0);
                mncCesionService.saveOrUpdateMNCCesion(mncCesion);
                break;
            case 30:
            	MNCAutoLiberacion mncLiberacion = new MNCAutoLiberacion();
            	mncLiberacion.setIdSolicitud(solicitud.getId());
            
            	mncLiberacion.setVersion(0);
            	mncLiberacionService.saveOrUpdateMNCLiberacion(mncLiberacion);
                break;
            case 38:
            	//Integración de Códigos de Identificación de Red
            	CIRSolicitudIntegracionIdoNN solicitudIntegracionIdoNN = new CIRSolicitudIntegracionIdoNN();
            	solicitudIntegracionIdoNN.setIdSolicitud(solicitud.getId());
            	solicitudIntegracionIdoNN.setVersion(0);
            	cirIntegracionIdoNnService.saveOrUpdateCIRSolicitudIntegracion(solicitudIntegracionIdoNN);
            	break;
            case 39:
            	CIRSolicitudIntegracionRedEspNNG solicitudCambioRedEspNNG = new CIRSolicitudIntegracionRedEspNNG();
            	solicitudCambioRedEspNNG.setIdSolicitud(solicitud.getId());
            	solicitudCambioRedEspNNG.setVersion(0);
            	cirIntegracionRedEspNngService.saveOrUpdateCIRSolicitudIntegracion(solicitudCambioRedEspNNG);
            	break;
            case 40:
            	//Integración de Códigos de Identificación de Red
            	CIRSolicitudIntegracionIdaNN solicitudIntegracionIdaNN = new CIRSolicitudIntegracionIdaNN();
            	solicitudIntegracionIdaNN.setIdSolicitud(solicitud.getId());
            	solicitudIntegracionIdaNN.setVersion(0);
            	cirIntegracionIdaNnService.saveOrUpdateCIRSolicitudIntegracion(solicitudIntegracionIdaNN);
            	break;
            case 41:
            	CIRSolicitudIntegracionRedBloNNG solicitudCambioRedBloNNG = new CIRSolicitudIntegracionRedBloNNG();
            	solicitudCambioRedBloNNG.setIdSolicitud(solicitud.getId());
            	solicitudCambioRedBloNNG.setVersion(0);
            	cirIntegracionRedBloNngService.saveOrUpdateCIRSolicitudIntegracion(solicitudCambioRedBloNNG);
            	break;
            default:
                LOGGER.debug("Implementación de registrosAlternos no soportada...");
                break;
            }
        } catch (Exception e) {
            LOGGER.error("Error: ",e);
            MensajesBean.addErrorMsg(MSG_ID, "Error: En registros alternos " + e.getMessage(), MSG_ID);
        }
    }

    private Date obtenerFechaParseada(String dateInString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyyHHmmss");
        Date date = null;
        try {
            Instant localDate = LocalDateTime.parse(dateInString, formatter).atZone(ZoneId.systemDefault()).toInstant();
            date = Date.from(localDate);
        } catch (Exception e) {
            LOGGER.error("Error: " + e.getMessage());
        }

        return date;
    }

    private String[] obtenerValoresArchivo() throws Exception {

        String[] arrArchivo = null;

        try {
	        String fileAux = fileName;
	        String fe = FilenameUtils.getExtension(fileAux);
	        fileAux = fileAux.replaceAll("." + fe, "");
	        arrArchivo = fileAux.trim().split("_");
        } catch (Exception e) {
        	throw new Exception(
        			"El archivo cargado no contiene un formato de nombre permitido");
        }

        return arrArchivo;
    }

    private boolean validarNomenclaturaArchivoCarga() {

        boolean resp = true;
        String specialCharacters = "!#$%&'()*+,/:;<=>?@[]^`{|}~";

        String[] caracteresArchivo = fileName.split("");

        //Se valida que el nombre del archivo no contenga caracteres especiales no permitidos
        for (String caracter:caracteresArchivo) {
            if (specialCharacters.contains(caracter)){
                MensajesBean.addErrorMsg(MSG_ID,"Error: El nombre del archivo no es válido, debe tener la estructura ClaveTramite_FET_FechaHoraSolicitud_FolioVE.xlsx. Verifique si el archivo que está intentando cargar fue previamente procesado en la Ventanilla Electrónica.",MSG_ID);
                return false;
            }
        }

        try {
            String fileAux = fileName;
            String fe = FilenameUtils.getExtension(fileAux);
            fileAux = fileAux.replaceAll("." + fe, "");
            String [] arrArchivo = fileAux.trim().split("_");

            //valida que sea una estructura con 4 componentes
            if (!fileName.contains("_") || (arrArchivo.length != 4)) {
                MensajesBean.addErrorMsg(MSG_ID,"Error: El nombre del archivo no es válido, debe tener la estructura ClaveTramite_FET_FechaHoraSolicitud_FolioVE.xlsx. Verifique si el archivo que está intentando cargar fue previamente procesado en la Ventanilla Electrónica.",MSG_ID);
                return false;
            }

            //valida el el formato del archivo
            Pattern patternCodigoTramite = Pattern.compile("^H\\d{4}$");
            String codigoTramite = arrArchivo[POSICION_CODIGO_FORMATO];
            if (!patternCodigoTramite.matcher(codigoTramite).matches()){
                LOGGER.debug("ERROR CODIGO DE TRAMITE");
                MensajesBean.addErrorMsg(
                        MSG_ID,
                        "Error: El nombre del archivo no es válido, debe tener la estructura ClaveTramite_FET_FechaHoraSolicitud_FolioVE.xlsx. Verifique si el archivo que está intentando cargar fue previamente procesado en la Ventanilla Electrónica.",
                        MSG_ID);
                return false;
            }

            //valida el  formato del FET
            Pattern patternCodigoFET = Pattern.compile("^(FET|FER)\\d{6}(AU|PE|CO)-\\d{6}$");
            String fet = arrArchivo[POSICION_FET];
            if (!patternCodigoFET.matcher(fet).matches()){
                LOGGER.debug("ERROR CODIGO FET");
                MensajesBean.addErrorMsg(
                        MSG_ID,
                        "Error: El nombre del archivo no es válido, debe tener la estructura ClaveTramite_FET_FechaHoraSolicitud_FolioVE.xlsx. Verifique si el archivo que está intentando cargar fue previamente procesado en la Ventanilla Electrónica.",
                        MSG_ID);
                return false;
            }

            //valida el formato de fecha
            Date date = obtenerFechaParseada(arrArchivo[POSICION_FECHA]);
            if (Objects.isNull(date)) {
                MensajesBean.addErrorMsg(
                        MSG_ID,
                        "Error: El archivo que se intenta cargar no contiene un formato fecha de solicitud válido, verifique que el formato sea ddMMaaaaHHmmss",
                        MSG_ID);
                return false;
            }

            //valida el folio de ventanilla
            try {
                new BigDecimal(arrArchivo[POSICION_FOLIO_VE]);
            } catch (NumberFormatException e) {
                MensajesBean.addErrorMsg(MSG_ID,"Error: El archivo está mal nombrado, al final del nombre debe ser números únicamente (Después del guion bajo)",MSG_ID);
                return false;
            }

        } catch (Exception e) {
            LOGGER.error(e.getMessage());
            resp = false;
        }

        return resp;
    }
    
    //Método que devuelve el día dentro de una fecha hábil
  	private Date recorreFechaInhabil(Date fechaInicial) throws ParseException {
  		Boolean esInhabil = false;
  		Calendar cal = Calendar.getInstance();
  		cal.setTime(fechaInicial);
  		
  		if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                  cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY ||
                  calendarioService.diaInhabilExistente(fechaInicial)) {
  			esInhabil = true;
  		}else {
  			return fechaInicial;
  		}
  		
  		while (esInhabil) {
  			//Se agrega 1 día a la fecha y se vuelve a validar si es inhábil
  			fechaInicial = DateUtils.addDays(fechaInicial, 1);
  			cal.setTime(fechaInicial);
  			
  			//Se valida si la nueva fecha es un día del fin de semana o un día inhábil 
  			if (cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY &&
                      cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY &&
                      !calendarioService.diaInhabilExistente(fechaInicial)) {
  				esInhabil = false; 
  			}
  		}
  		
  		return fechaInicial;
  	}

    /** SETTERS Y GETTERS **/
    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }

    public boolean isDesabilitarAccion() {
        return desabilitarAccion;
    }

    public void setDesabilitarAccion(boolean desabilitarAccion) {
        this.desabilitarAccion = desabilitarAccion;
    }

}
