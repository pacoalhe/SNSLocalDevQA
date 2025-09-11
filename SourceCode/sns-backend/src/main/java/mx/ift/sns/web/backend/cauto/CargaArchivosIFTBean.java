package mx.ift.sns.web.backend.cauto;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

import org.apache.commons.io.FilenameUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.bitacora.CatalogoModulo;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.cauto.CPSISolcititudRu;
import mx.ift.sns.modelo.cauto.CPSNSolicitudRu;
import mx.ift.sns.modelo.cauto.CargaAutoIFTEntity;
import mx.ift.sns.modelo.cauto.EstadoCargaArchivo;
import mx.ift.sns.modelo.cauto.NgSolicitudReportesUtil;
import mx.ift.sns.modelo.cauto.NngSolicitudProvista;
import mx.ift.sns.modelo.cauto.NngSolicitudReportesUtil;
import mx.ift.sns.modelo.cauto.NngSolicitudRuEspecificos;
import mx.ift.sns.modelo.cauto.NngSolicitudRuProvista;
import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.cauto.ICPSISolicitudRuService;
import mx.ift.sns.negocio.cauto.ICPSNSolicitudRuService;
import mx.ift.sns.negocio.cauto.ICargaAutoService;
import mx.ift.sns.negocio.cauto.INngSolicitudAsignacionService;
import mx.ift.sns.negocio.cauto.INngSolicitudClaveServicioService;
import mx.ift.sns.negocio.cauto.INngSolicitudLiberacionService;
import mx.ift.sns.negocio.cauto.INumCesionEspecificosNngService;
import mx.ift.sns.negocio.cauto.INumCesionNngService;
import mx.ift.sns.negocio.cauto.INumCesionService;
import mx.ift.sns.negocio.cauto.INumLiberacionService;
import mx.ift.sns.negocio.cauto.INumRedistribucionService;
import mx.ift.sns.negocio.cauto.ISolicitudAutoAsignacionService;
import mx.ift.sns.negocio.cauto.ISolicitudProvistaNngService;
import mx.ift.sns.negocio.cauto.ISolicitudReportesUtilNgService;
import mx.ift.sns.negocio.cauto.ISolicitudReportesUtilNngService;
import mx.ift.sns.negocio.cauto.ISolicitudRuEspecificosService;
import mx.ift.sns.negocio.cauto.ISolicitudRuProvistaNngService;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.web.backend.common.MensajesBean;

@ManagedBean(name = "cargaArchivosIFTBean")
@ViewScoped
public class CargaArchivosIFTBean implements Serializable {

	/**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CargaArchivosIFTBean.class);

    /** Id del mensajes. */
    private static final String MSG_ID = "MSG_Cargararchivo";
    
    /** Posiciones de los valores en el nombre del archivo */
    private static final int POSICION_CODIGO_FORMATO = 0;
    private static final int POSICION_FET = 1;
    private static final int POSICION_FECHA = 2;
    private static final int POSICION_FOLIO_VE = 3;

    /** Ruta temporal del fichero a tratar. */
    private String ruta;

    private int banCSV = 0;

    /** Nombre del ficheroCVS. */
    private String fileNameCSV;

    /** Nombre del formatName. */
    private String formatName;

    /** comentarios */
    private String comentarios;

    private boolean desabilitarAccion;
    
    /** Uid del usuario en sesión. */
    private String uid;
    
    /** Usuario en sesión **/
    private Usuario user;
    
    /** Proveedor solicitante **/
    private Proveedor prov;
    
    /** Codigo del formato de cambio de IDO */
    private static final String CODIGO_FORMATO_CAMBIO_IDO = "H3121";

    /** Posicion de la columna G */
	private static final int COLUMNA_G = 6;
	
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

    @EJB(mappedName = "SolicitudReportesUtilNgService")
    private ISolicitudReportesUtilNgService reportesUtilService;

    @EJB(mappedName = "SolicitudReportesUtilNngService")
    private ISolicitudReportesUtilNngService reportesUtilNngService;

    @EJB(mappedName = "NngSolicitudRuProvistaService")
    private ISolicitudRuProvistaNngService reportesRuProvistaNngService;

    @EJB(mappedName = "NngSolicitudProvistaService")
    private ISolicitudProvistaNngService reportesProvistaNngService;

    @EJB(mappedName = "CPSNSolicitudRuService")
    private ICPSNSolicitudRuService reportesUtilCpsnService;

    @EJB(mappedName = "CPSISolicitudRuService")
    private ICPSISolicitudRuService reportesUtilCpsiService;

    @EJB(mappedName = "NngSolicitudRuEspecificosService")
    private ISolicitudRuEspecificosService reportesRuEspecificosService;

    /** Servicio de NngSolicitudLiberacion. */
    @EJB(mappedName = "NngSolicitudClaveServicio")
    private INngSolicitudClaveServicioService nngSolicitudClaveServicio;

    /** Servicio de AsignacionCodigosPstService. */
    @EJB(mappedName = "AsignacionCodigosPstService")
    private IAsignacionCodIdnService asignacionesCodigoService;
    
    /** Servicio de BitacoraService. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;
    
    /** Servicio de UsuarioService. */
    @EJB(mappedName = "UsuariosService")
    private IUsuariosService usuariosService;

    /** Constructor. */
    public CargaArchivosIFTBean() {

    }

    /** Inicializa el Bean. */
    @PostConstruct
    public void init() {
        LOGGER.debug("--------------------iniciando bean cargaArchivosController...");
        comentarios = null;
        fileNameCSV = null;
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
    public void handleFileUploadIFT(FileUploadEvent event) {
        LOGGER.debug("-----------------entro en handleFileUploadIFT...");
        ruta = "/app/sns/temporales/cargasauto/";
        File directorio = new File(ruta);
        if (!directorio.exists()) {
            if (directorio.mkdirs()) {
            } else
                LOGGER.error("Error al crear directorio => " + ruta);
        }

        UploadedFile uploadedFile = event.getFile();
        if (uploadedFile.getContentType().equals("text/csv")) {
            fileNameCSV = uploadedFile.getFileName();
            if (fileNameCSV != null && fileNameCSV.length() > 0) {
                int index = -1;
                for (int i = fileNameCSV.length() - 1; i >= 0; i--) {
                    if (fileNameCSV.charAt(i) == '.') {
                        index = i;
                        break;
                    }
                }
                if (index >= 0 && index < fileNameCSV.length() - 1) {
                    formatName = fileNameCSV.substring(index + 1).toUpperCase();
                    if (formatName.equals("CSV")) {
                        banCSV = 1;
                    }
                }
            }
        }else {
            MensajesBean.addErrorMsg(MSG_ID,
                    "Error: El archivo a subir debe ser extensión CSV",
                    MSG_ID);
        }
        byte[] contents = uploadedFile.getContents();

        try {
            if (banCSV == 1) {

                FileOutputStream fosCSV = new FileOutputStream(ruta + fileNameCSV.replace(" ", ""));
                fosCSV.write(contents);
                fosCSV.close();

                desabilitarAccion = false;
                MensajesBean.addInfoMsg(MSG_ID,
                        "Mensaje: Se cargo el archivo correctamente, se puede continuar o no añadir un comentario. ",
                        MSG_ID);
            } else {
                MensajesBean.addErrorMsg(MSG_ID,
                        "2-Error: La combinacion de archivos no cumple las reglas de carga. (CSV)",
                        MSG_ID);
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("3-Error: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, "3-Error: " + e.getMessage(), MSG_ID);
        }

    }

    public void guardarCargaArchivo() {

    	try {
            	
    		// 1.- Validación para la nomenclatura del archivo
            if (!validarNomenclaturaArchivoCarga()) {
                MensajesBean.addErrorMsg(MSG_ID, "Error: El archivo cargado no contiene un formato de nombre permitido, "
                		+ "debe tener la estructura ClaveTramite_FET_FechaHoraSolicitud_FolioVE.xlsx. "
                		+ "Verifique si el archivo que está intentando cargar fue previamente procesado en la Ventanilla Electrónica.",
                        MSG_ID);
                return;
            }
            	
            /**
             * Posición 0 - id tipo solicitud, Posición 1 - id PST, Posición 2 - Fecha y hora de solicitud, Posición
             * 3 - id tramite VE
             */
            String[] arrDataArchCSV = obtenerValoresArchivo();
            Date dateRegistroCSV = obtenerFechaParseada(arrDataArchCSV[POSICION_FECHA]);

            // 2.- Validación para el formato de la fecha
            if (dateRegistroCSV == null) {

            	 MensajesBean.addErrorMsg(
            			 MSG_ID,
                         "El archivo que se intenta cargar no contiene un formato fecha de solicitud valido, verifique que el formato sea ddMMaaaaHHmmss.",
                         MSG_ID);
            	 return;
            }
            
            LOGGER.debug("Buscando eFormato: " + arrDataArchCSV[POSICION_CODIGO_FORMATO].trim());
            String bdEformato = arrDataArchCSV[POSICION_CODIGO_FORMATO].trim();

            // 4.- Se busca la solicitud para saber si se genera un nuevo registro o actualice el que ya existe
            BigDecimal bdFolio = new BigDecimal(arrDataArchCSV[POSICION_FOLIO_VE].trim());
            boolean existSolicitud = solicitudesService.existSolByFolioVE(bdFolio);
            LOGGER.debug("existSolicitud FolioVE: " + existSolicitud);

            if (existSolicitud) {
 
                // Solicitud solicitud = solicitudesService.findByFolioVE(bdFolio);
                SolicitudAutoEntity solicitud = solicitudAutoService.findByFolioVE(bdFolio);
                LOGGER.debug("EXISTE SOLICITUD..." + solicitud.toString());

                if (solicitud.getTipoSolicitud().getCodigoTramite().equals(bdEformato)) {
                    // si existe la solicitud entonces asignarla y poner el procesado a false para que
                    // el cron analize de nuevo el archivo
                    boolean actualizado = actualizarCargaArchivo(solicitud);
                    if (actualizado)
                        MensajesBean.addInfoMsg(MSG_ID,
                                "1.Mensaje: Se actualizó la carga correctamente. ",
                                MSG_ID);
                } else {
                    MensajesBean.addInfoMsg(MSG_ID,
                            "Mensaje: Ya existe un formato de carga tipo: "
                                    + solicitud.getTipoSolicitud().getCodigoTramite()
                                    + " con el folio: " + bdFolio + ". ",
                            MSG_ID);
                }
            } else {

                LOGGER.debug("NO EXISTE SOLICITUD...");
                // si no existe la solicitud registrar como nueva
                boolean registrado = registrarCargaSolicitudArchivo(
                		arrDataArchCSV[POSICION_CODIGO_FORMATO].trim(),
                		arrDataArchCSV[POSICION_FET].trim(),
                		dateRegistroCSV,
                        arrDataArchCSV[POSICION_FOLIO_VE].trim());

                if (registrado) {

                	bitacoraService.add(user, "Se almacena archivo para su procesamiento: " + fileNameCSV, 
                			CatalogoModulo.CARGA_MASIVA, null, CatalogoSubmodulo.CARGA_REPORTES_UTILIZACION);
                	MensajesBean.addInfoMsg(MSG_ID, "Mensaje: Se registró la carga correctamente. ",
                        MSG_ID);
                } else {
                	MensajesBean.addErrorMsg(MSG_ID,"Mensaje: Error al cargar el archivo, contacte al administrador.",MSG_ID);
                	return;
                }
            }

            desabilitarAccion = true;
            comentarios = null;


        } catch (Exception e) {
            e.getStackTrace();
            LOGGER.error("Error: CargaArchivosIFTBean",e);
            MensajesBean.addErrorMsg(MSG_ID,"Mensaje: Error al cargar el archivo, contacte al administrador.",MSG_ID);
        }

    }

    private boolean actualizarCargaArchivo(SolicitudAutoEntity solicitud) throws Exception {
        // buscar mediante idSolicitud en CA_REPORTE_UTILIZACION
        LOGGER.debug("---------entro en actualizarCargaArchivo..." + solicitud.toString());
        boolean actualizado = false;

        CargaAutoIFTEntity cautoCSV = cargaAutoService.findByIdIFT(solicitud.getId());

        boolean conErrores = false;

        if (cautoCSV != null) {
            if (cautoCSV.isProcesado()) {
                conErrores = (cautoCSV.getEstatusCarga().getEstatus()
                        .equals(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR));
                if (cautoCSV.getEstatusCarga().getEstatus().equals(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR)) {
                    LOGGER.debug("CON ERRORES SOLICITUD => " + EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR);

                    EstadoCargaArchivo edoSol = new EstadoCargaArchivo();
                    edoSol.setId(EstadoCargaArchivo.SOLICITUD_INICIADA);
                    edoSol.setEstatus(EstadoCargaArchivo.SOLICITUD_INICIADA_STR);
                    cautoCSV.setEstatusCarga(edoSol);
                    cautoCSV.setEstatusCarga(edoSol);
                    actualizado = true;
                } else if (cautoCSV.getSolicitud() != null
                        && cautoCSV.getSolicitud().getEstadoSolicitud().getCodigo()
                                .equals(EstadoSolicitud.SOLICITUD_PREVENIDA)
                        && !conErrores) {
                    LOGGER.debug("SIN ERRORES SOLICITUD => " + EstadoSolicitud.SOLICITUD_PREVENIDA_STR);
                    // pasa a un estatus subsanado
                    // guarda fecha de respuesta prevencion en SOL_SOLICITUD del Eformato
                    // EstadoSolicitud edoSol = new EstadoSolicitud();
                    // edoSol.setCodigo(EstadoSolicitud.SOLICITUD_SUBSANADA);
                    // edoSol.setDescripcion(EstadoSolicitud.SOLICITUD_SUBSANADA_STR);
                    // cauto.getSolicitud().setEstadoSolicitud(edoSol);
                    // Date dateFormato = obtenerFechaParseada(arrDataArch[2]);
                    // cauto.getSolicitud().setFechaPrevencion(dateFormato);

                    EstadoCargaArchivo edoSol = new EstadoCargaArchivo();
                    edoSol.setId(EstadoCargaArchivo.SOLICITUD_INICIADA);
                    edoSol.setEstatus(EstadoCargaArchivo.SOLICITUD_INICIADA_STR);
                    cautoCSV.setEstatusCarga(edoSol);;
                    actualizado = true;
                } else if (cautoCSV.getSolicitud() != null
                        && cautoCSV.getSolicitud().getEstadoSolicitud().getCodigo()
                                .equals(EstadoSolicitud.REPORTE_NO_ENTREGADO)
                        && conErrores) {
                    LOGGER.debug("TIENE ERRORES SOLICITUD => " + EstadoSolicitud.SOLICITUD_PREVENIDA_STR);
                    // pasa a un estatus desechado
                    // guarda fecha negativa en SOL_SOLICITUD del Eformato
                    // EstadoSolicitud edoSol = new EstadoSolicitud();
                    // edoSol.setCodigo(EstadoSolicitud.SOLICITUD_DESECHADO);
                    // edoSol.setDescripcion(EstadoSolicitud.SOLICITUD_DESECHADO_STR);
                    // cauto.getSolicitud().setEstadoSolicitud(edoSol);
                    // Date dateFormato = obtenerFechaParseada(arrDataArch[2]);
                    // cauto.getSolicitud().setFechaNegativa(dateFormato);

                    EstadoCargaArchivo edoSol = new EstadoCargaArchivo();
                    edoSol.setId(EstadoCargaArchivo.SOLICITUD_INICIADA);
                    edoSol.setEstatus(EstadoCargaArchivo.SOLICITUD_INICIADA_STR);
                    cautoCSV.setEstatusCarga(edoSol);
                    actualizado = true;
                } else {
                    LOGGER.error("Mensaje: El archivo no puede editarse porque ya esta en proceso de trámite.");
                    MensajesBean.addInfoMsg(MSG_ID,
                            "Mensaje: El archivo no puede editarse porque ya esta en proceso de trámite.", MSG_ID);
                }
            } else {
                LOGGER.error(
                        "Mensaje: El archivo ya fue cargado anteriormente y no ha sido procesado por el CRON no es posible actualizarse.");
                MensajesBean.addInfoMsg(MSG_ID,
                        "Mensaje: El archivo ya fue cargado anteriormente y no ha sido procesado por el CRON no es posible actualizarse..",
                        MSG_ID);
            }

        } else {
            LOGGER.error("Mensaje: No se encontro el archivo cargado previamente para actualizar.");
            MensajesBean.addInfoMsg(MSG_ID,
                    "Mensaje: No se encontro el archivo cargado previamente para actualizar.", MSG_ID);
        }

        if (actualizado) {
            cautoCSV.setRutaArchivo(ruta);
            cautoCSV.setNombreArchivo(fileNameCSV);
            cautoCSV.setFechaEdicion(new Date());
            cautoCSV.setProcesado(false);

            if (conErrores && !cautoCSV.getSolicitud().getEstadoSolicitud().getCodigo()
                    .equals(EstadoSolicitud.SOLICITUD_DESECHADO)) {
            	cautoCSV.setErrorJson(null);
                cautoCSV.setProcesado(false);
            }
            cautoCSV.setComentarios(comentarios);
            cautoCSV.setComentarios(comentarios);

            CargaAutoIFTEntity cUpdatedcsv = cargaAutoService.saveOrUpdateArchivoIFT(cautoCSV);
            LOGGER.debug("Registro actualizado: cUpdated => " + cUpdatedcsv.toString());
        }

        return actualizado;
    }

    private boolean registrarCargaSolicitudArchivo(String codigoFormato, String idPST, Date dateRegistro,
            String folioVE) {
        LOGGER.debug("---------entro en registrarCargaSolicitudArchivo...");
        SolicitudAutoEntity sNew = null;
        CargaAutoIFTEntity rcAuto = null;
        try {
            sNew = registrarSolicitudArchivo(sNew, codigoFormato, idPST, dateRegistro, folioVE);
            if (sNew != null) {
            	rcAuto = registrarCargaArchivo(dateRegistro, sNew, "CSV");
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error ",e);
        }

        return (rcAuto != null && sNew != null);
    }

    private SolicitudAutoEntity registrarSolicitudArchivo(SolicitudAutoEntity sNew, String codigoFormato, String idPST, Date dateRegistro,
            String folioVE) throws Exception {
        LOGGER.debug("---------entro en registrarSolicitudArchivo...");

        SolicitudAutoEntity solicitudAux = new SolicitudAutoEntity();
        
        //Busqueda del PST mediante el FET, descomentar y eliminar la línea anterior al contar con toda la relación de FETs en CAT_PST
        prov = proveedoresService.getProveedorByFET(idPST);
        
        if (prov == null) {
        	MensajesBean.addErrorMsg(MSG_ID,
                    "El proveedor con identificador: " + idPST.toString().trim()
                            + ", no se encuentra registrado en el cátalogo de proveedores.",
                    MSG_ID);
        	return sNew;
        }
        
        solicitudAux.setProveedorSolicitante(prov);
        solicitudAux.setTipoSolicitud(this.obtenerTipoSolicitud(codigoFormato));
        solicitudAux.setIdTramiteControl(new BigDecimal(folioVE));
        EstadoSolicitud edoSol = new EstadoSolicitud();
        edoSol.setCodigo(EstadoSolicitud.REPORTE_EN_PROCESO);
        solicitudAux.setEstadoSolicitud(edoSol);
        solicitudAux.setFechaSolicitud(dateRegistro);
        /* relaciones FK - estos se desconoce de donde se tomarian al registrar */
        List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL",
                solicitudAux.getProveedorSolicitante().getId());
        solicitudAux.setIdRepresenanteLegal(representanteLegal.get(0).getId().intValue());

        sNew = solicitudAutoService.saveOrUpdateSolicitud(solicitudAux);
        LOGGER.debug("Registro exitoso: sNew => " + sNew.toString());

        // realizar el registro a tablas alternas
        registrosAlternos(sNew);
        return sNew;
    }
    
    private TipoSolicitud obtenerTipoSolicitud(String codigoFormato) throws Exception {
    	
    	//Si no es el formato H3121 lo buscamos normal 
    	//Solo el H3121 (al momento) genera más de un tipo de solicitud
    	if (!codigoFormato.equalsIgnoreCase(CODIGO_FORMATO_CAMBIO_IDO)) {
    		return cargaAutoService.findTipoSolicitudByCodigoEFormato(codigoFormato);
    	} else {

    		FileInputStream fileGen = new FileInputStream(new File(ruta + fileNameCSV));
    		@SuppressWarnings("resource")
			Workbook archivo = new XSSFWorkbook(fileGen);
    		Sheet primerHoja = archivo.getSheetAt(0);
    		Cell celdaG7 = primerHoja.getRow(FILA_DATOS).getCell(COLUMNA_G);
    		String cadenaTipoNum = celdaG7.getStringCellValue();
    		
    		if (cadenaTipoNum.trim().equalsIgnoreCase("NUMERACION NO GEOGRAFICA")) {
    			return cargaAutoService.findTipoSolicitudById(new BigDecimal(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD));
    		} else if (cadenaTipoNum.trim().equalsIgnoreCase("NUMERACION NACIONAL")) {
    			return cargaAutoService.findTipoSolicitudById(new BigDecimal(TipoSolicitud.INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD_NN));
    		} else {
    			throw new Exception("Error el formato H3121 no tiene seleccionado el tipo de numeracion, no se puede procesar");
    		}
    	}
    }

    private CargaAutoIFTEntity registrarCargaArchivo(Date dateRegistro, SolicitudAutoEntity solicitud,
            String tipoArchivo) throws Exception {
        LOGGER.debug("---------entro en registrarCargaArchivo..." + solicitud.toString());

        CargaAutoIFTEntity cauto = new CargaAutoIFTEntity();
        cauto.setComentarios(comentarios);
        cauto.setErrorJson(null);
        cauto.setFechaEdicion(null);
        cauto.setFechaRegistro(dateRegistro);
        cauto.setProcesado(false);
        cauto.setNombreArchivo(fileNameCSV);
        cauto.setRutaArchivo(ruta);
        EstadoCargaArchivo edoSol = new EstadoCargaArchivo();
        edoSol.setId(EstadoCargaArchivo.SOLICITUD_INICIADA);
        edoSol.setEstatus(EstadoCargaArchivo.SOLICITUD_INICIADA_STR);
        cauto.setEstatusCarga(edoSol);
        Solicitud solAux = new Solicitud();
        solAux.setId(solicitud.getId());
        cauto.setSolicitud(solAux);

        CargaAutoIFTEntity cNew = cargaAutoService.saveOrUpdateArchivoIFT(cauto);
        LOGGER.debug("Registro exitoso: cNew => " + cNew.toString());

        return cNew;
    }

    private void registrosAlternos(SolicitudAutoEntity solicitud) {
        LOGGER.debug("---------entro en registrosAlternos()...");
        try {
            switch (solicitud.getTipoSolicitud().getCdg()) {
            case 31: // carga masica reportes de utilizacion H3101
                NgSolicitudReportesUtil nrs = new NgSolicitudReportesUtil();
                nrs.setId(solicitud.getId());
                // crear save para tabla NG_SOLICITUD_REPORTES_UTIL
                reportesUtilService.saveOrUpdateSolAsignacion(nrs);
                break;

            case 32: // carga masica reportes de utilizacion H3102
                NngSolicitudRuProvista nngRu = new NngSolicitudRuProvista();
                nngRu.setIdSolicitud(solicitud.getId());
                // crear save para tabla NNG_SOLICITUD_RU_PROVISTA
                reportesRuProvistaNngService.saveOrUpdateSolicitudRuProvistaNng(nngRu);
                break;

            case 33: // carga masica reportes de utilizacion H3103
                NngSolicitudReportesUtil nnrs = new NngSolicitudReportesUtil();
                nnrs.setIdSolicitud(solicitud.getId());
                // crear save para tabla NG_SOLICITUD_REPORTES_UTIL
                reportesUtilNngService.saveOrUpdateSolReportesUtil(nnrs);
                break;

            case 34: // carga masica reportes de utilizacion H3103
                NngSolicitudRuEspecificos nngEspecifico = new NngSolicitudRuEspecificos();
                nngEspecifico.setIdSolicitud(solicitud.getId());
                // crear save para tabla NNG_SOLICITUD_RU_ESPECIFICOS
                reportesRuEspecificosService.saveOrUpdateSolicitudRuEspecificosNng(nngEspecifico);
                break;

            case 35: // carga masica reportes de utilizacion H3103
                NngSolicitudProvista nnProvista = new NngSolicitudProvista();
                nnProvista.setIdSolicitud(solicitud.getId());
                // crear save para tabla NNG_SOLICITUD_PROVISTA
                reportesProvistaNngService.saveOrUpdateSolicitudProvistaNng(nnProvista);
                break;

            case 36: // carga masica reportes de utilizacion H3103
                CPSNSolicitudRu CpsnSolicitud = new CPSNSolicitudRu();
                CpsnSolicitud.setIdSolicitud(solicitud.getId());
                // crear save para tabla NNG_SOLICITUD_PROVISTA
                reportesUtilCpsnService.saveOrUpdateCpsnSolicitudRu(CpsnSolicitud);
                break;

            case 37: // carga masica reportes de utilizacion H3103
                CPSISolcititudRu CpsiSolicitud = new CPSISolcititudRu();
                CpsiSolicitud.setIdSolicitud(solicitud.getId());
                // crear save para tabla NNG_SOLICITUD_PROVISTA
                reportesUtilCpsiService.saveOrUpdateCpsiSolicitudRu(CpsiSolicitud);
                break;

            default:
                LOGGER.debug("Implementación de registrosAlternos no soportada...");
                break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("7-Error: " + e.getMessage());
            MensajesBean.addErrorMsg(MSG_ID, "7-Error: En registros alternos " + e.getMessage(), MSG_ID);
        }
    }

    private Date obtenerFechaParseada(String dateInString) {
        SimpleDateFormat formatter = new SimpleDateFormat("ddMMyyyyHHmm");
        Date date = null;
        try {
            date = formatter.parse(dateInString);
        } catch (ParseException e) {
            e.printStackTrace();
            LOGGER.error("Error: " + e.getMessage());
        }

        return date;
    }

    private String[] obtenerValoresArchivo() throws Exception {

        String[] arrArchivo = null;

        try {
            String fileAux;

            fileAux = fileNameCSV;
            
            String fe = FilenameUtils.getExtension(fileAux);
            fileAux = fileAux.replaceAll("." + fe, "");
            arrArchivo = fileAux.trim().split("_");
            
        } catch (Exception e) {
        	throw new Exception(
        			"El nombre del archivo no es válido, debe tener la estructura ClaveTramite_FechaHoraSolicitud_FolioVE.xlsx. Verifique si el archivo que está intentando cargar fue previamente procesado en la Ventanilla Electrónica.");
        }

        if (arrArchivo.length != 4) {
        	throw new Exception("El nombre del archivo no es válido, debe tener la estructura ClaveTramite_FechaHoraSolicitud_FolioVE.xlsx. Verifique si el archivo que está intentando cargar fue previamente procesado en la Ventanilla Electrónica.");
        }
        
        try {
            new BigDecimal(arrArchivo[POSICION_FOLIO_VE]);
        } catch (NumberFormatException e) {
        	throw new Exception(
        			"El nombre del archivo no es válido, debe tener la estructura ClaveTramite_FechaHoraSolicitud_FolioVE.xlsx. Verifique si el archivo que está intentando cargar fue previamente procesado en la Ventanilla Electrónica.");
        }
        
        return arrArchivo;
    }

    private boolean validarNomenclaturaArchivoCarga() {

        boolean resp = false;
        String specialCharacters = "!#$%&'()*+,/:;<=>?@[]^`{|}~";
    	
    	String[] caracteresArchivo = fileNameCSV.split("");
    	
    	//Se valida que el nombre del archivo no contenga caracteres especiales no permitidos
    	for (String caracter:caracteresArchivo) {
    		if (specialCharacters.contains(caracter))
    			return resp;
    	}

        try {
        	if (fileNameCSV.contains("_")) {
                String[] arrArchivo = fileNameCSV.trim().split("_");
                if (arrArchivo.length == 4) {
                    /*
                     * podria incorporarse más validaciones para confirmar que la posicion 0 es string, que la posicion
                     * 1 es integer, que la posicion 2 es date, que la posicion 4 es integer
                     */
                    resp = true;
                }else {
                	return false;
                }
            }else {
            	return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp = false;
        }

        return resp;
    }

    /** SETTERS Y GETTERS **/
    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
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
