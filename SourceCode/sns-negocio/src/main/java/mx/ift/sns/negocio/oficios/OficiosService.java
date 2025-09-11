package mx.ift.sns.negocio.oficios;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpSession;

import mx.ift.sns.dao.ng.IParametroDao;
import mx.ift.sns.dao.oficios.IOficioBlobDao;
import mx.ift.sns.dao.oficios.IOficioDao;
import mx.ift.sns.dao.oficios.IPlantillaDao;
import mx.ift.sns.dao.oficios.ITipoDestinatarioDao;
import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.constants.OficiosConstant;
import mx.ift.sns.modelo.filtros.FiltroBusquedaPlantillas;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.OficioBlob;
import mx.ift.sns.modelo.oficios.Plantilla;
import mx.ift.sns.modelo.oficios.PlantillaPK;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.IBitacoraService;
import mx.ift.sns.negocio.ac.ExportConsultaCatalogoPlantillas;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.oficios.common.GeneradorOficiosCommon;
import mx.ift.sns.negocio.usu.IUsuariosService;
import mx.ift.sns.negocio.utils.excel.ExportarExcel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Servicio para Generación de Oficios. */
@Stateless(mappedName = "OficiosService")
@Remote(IOficiosService.class)
public class OficiosService implements IOficiosService {

	private static final Logger LOGGER = LoggerFactory.getLogger(OficiosService.class);

    /** Servicio parametros. */
    @EJB
    private IParametrosService paramService;

    /** Servicio de usuarios. */
    @EJB
    private IUsuariosService usuariosService;

    /** Servicio de Códigos CPSI. */
    @EJB
    private ICodigoCPSIService codigosCpsiService;

    /** Servicio de Series de Numeración No Geográfica. */
    @EJB
    private ISeriesNngService seriesNngService;

    /** DAO para Generación de Oficios. */
    @Inject
    private IOficioDao oficioDAO;

    /** DAO de Plantillas de Oficios. */
    @Inject
    private IPlantillaDao plantillaDAO;

    /** DAO para Generación de BLOBS. */
    @Inject
    private IOficioBlobDao oficioBlobDAO;

    /** DAO para los Tipos de Destinatario. */
    @Inject
    private ITipoDestinatarioDao tipoDestinatarioDAO;

    /** DAO Rangos Serie. */
    @Inject
    private IParametroDao parametroDao;

	/** Uid del usuario en sesión. */
    private String uid;

	/** Usuario en sesión */
    private Usuario user;


	/** Servicio de Solicitudes. */
	@EJB(mappedName = "SolicitudesService")
	private ISolicitudesService solicitudService;

	/** Servicio de BitacoraService. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;

    @Override
    public Oficio crearOficio(ParametrosOficio pParametros) throws Exception {

        // Validaciones de entrada
        if (pParametros == null) {
            LOGGER.error("pParametros ES NULL");

            throw new IllegalArgumentException("pParametros es null");
        }
        LOGGER.info("pParametros OK");

        if (pParametros.getSolicitud() == null) {
            LOGGER.error("pParametros.getSolicitud() ES NULL");
            throw new IllegalArgumentException("Solicitud es null en pParametros");
        }
        LOGGER.info("Solicitud OK");

        if (pParametros.getSolicitud().getTipoSolicitud() == null) {
            LOGGER.error("pParametros.getSolicitud().getTipoSolicitud() ES NULL");
            throw new IllegalArgumentException("TipoSolicitud es null en Solicitud");
        }
        LOGGER.info("TipoSolicitud OK: {}", pParametros.getSolicitud().getTipoSolicitud().getDescripcion());

        if (pParametros.getTipoDestinatario() == null) {
            LOGGER.error("pParametros.getTipoDestinatario() ES NULL");
            throw new IllegalArgumentException("TipoDestinatario es null");
        }
        LOGGER.info("TipoDestinatario OK: {}", pParametros.getTipoDestinatario());

        // Nuevo objeto oficio
        Oficio oficio = new Oficio();
        oficio.setNumOficio(pParametros.getNumOficio());
        oficio.setSolicitud(pParametros.getSolicitud());
        oficio.setTipoDestinatario(pParametros.getTipoDestinatario());
        oficio.setFechaOficio(pParametros.getFechaOficio());
        // Plantilla
        Plantilla plantilla = plantillaDAO.getPlantilla(
                pParametros.getSolicitud().getTipoSolicitud(),
                pParametros.getTipoDestinatario(),
                pParametros.isEsVentanillaElectronica());

        if (plantilla == null) {
            LOGGER.error("La plantilla recuperada ES NULL. No se puede continuar.");
            throw new IllegalStateException("La plantilla recuperada es null");
        }
        LOGGER.debug("Antes de obtener bytes de plantilla");
        byte[] plantillaBytes = plantilla.getPlantilla();
        LOGGER.info("Después de obtener bytes de plantilla");

        if (plantillaBytes == null || plantillaBytes.length == 0) {
            LOGGER.error("El contenido de la plantilla ES NULL o está vacío.");
            throw new IllegalStateException("Contenido de plantilla null o vacío");
        }
        LOGGER.info("Plantilla recibida OK. Longitud: {}", plantillaBytes.length);

        // Oficio
        ITFGeneradorOficio generadorOficio = GeneradorOficio.getGeneradorOficio(pParametros);
        // Asociamos el Servicio de Parámetros necesario para algunos textos.
        generadorOficio.setParamService(paramService);
        // Asociamos el Servicio de Series de Numeración No Gegráfica para los oficios que requieren usar el histórico
        // de Series NNG.
        generadorOficio.setSeriesNngService(seriesNngService);
        // Asociamos el Servicio de Códigos CPSI para los oficios de Solicitudes UIT.
        generadorOficio.setCodigosCpsiService(codigosCpsiService);

        byte[] doc = generadorOficio.getDocumentoOficio(plantillaBytes);
        if (doc == null) {
            LOGGER.error("El documento generado ES NULL (error en generación o plantilla vacía)");
            throw new IllegalStateException("El documento generado es null");
        }
        if (doc.length == 0) {
            LOGGER.warn("El documento generado tiene longitud 0 (plantilla vacía o error en generación)");
        }
        LOGGER.info("Documento de oficio generado OK. Bytes: {}", doc.length);

        // Creamos el objeto OficioBlob con el documento serializado.
        OficioBlob oficioBlob = new OficioBlob();
        oficioBlob.setDocumento(doc);

        LOGGER.info("OficioBlob a guardar: {}", oficioBlob);
        if (oficioBlob.getDocumento() == null) {
            LOGGER.error("El campo documento de OficioBlob ES NULL antes de guardar");
            throw new IllegalStateException("El campo documento de OficioBlob es null");
        } else if (oficioBlob.getDocumento().length == 0) {
            LOGGER.warn("El campo documento de OficioBlob tiene longitud 0 antes de guardar");
        } else {
            LOGGER.info("Documento de OficioBlob tiene longitud: {}", oficioBlob.getDocumento().length);
        }
        oficioBlob = this.saveOficioBlob(oficioBlob);


        // El oficio se guarda al guardar la solicitud.
        oficio.setIdOficioBlob(oficioBlob.getId());
        Oficio oficioactualizado = this.saveOficio(oficio);
        if (pParametros.getTipoDestinatario().getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
        pParametros.setOficio(oficioactualizado);
        }
        actualizaEstadoSolicitud(pParametros);

        return oficio;
    }

    @Override
    public Oficio actualizarOficio(ParametrosOficio pParametros) throws Exception {

        // Plantilla
        Plantilla plantilla = plantillaDAO.getPlantilla(
                pParametros.getOficio().getSolicitud().getTipoSolicitud(),
                pParametros.getOficio().getTipoDestinatario(),
                pParametros.isEsVentanillaElectronica());

        // Oficio
        ITFGeneradorOficio generadorOficio = GeneradorOficio.getGeneradorOficio(pParametros);

        // Asociamos el Servicio de Parámetros necesario para algunos textos.
        generadorOficio.setParamService(paramService);

        // Asociamos el Servicio de Series de Numeración No Gegráfica para los oficios que requieren usar el histórico
        // de Series NNG.
        generadorOficio.setSeriesNngService(seriesNngService);

        // Asociamos el Servicio de Códigos CPSI para los oficios de Solicitudes UIT.
        generadorOficio.setCodigosCpsiService(codigosCpsiService);

        OficioBlob oficioBlob = oficioBlobDAO.getOficioBlob(pParametros.getOficio().getIdOficioBlob());
        oficioBlob.setDocumento(generadorOficio.getDocumentoOficio(plantilla.getPlantilla()));
        oficioBlob = this.saveOficioBlob(oficioBlob);

        // Actualizamos el registro del oficio por si tiene cambios
        Oficio oficioActualizado = this.saveOficio(pParametros.getOficio());
        if (pParametros.getTipoDestinatario().getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
        pParametros.setOficio(oficioActualizado);
        }
        actualizaEstadoSolicitud(pParametros);

        // Al guardar la solicitud se guarda la información del oficio.
        return oficioActualizado;
    }

    @Override
    public Oficio getOficio(BigDecimal pCodigoOficio) {
        return oficioDAO.getOficio(pCodigoOficio);
    }

    @Override
    public Oficio getOficio(BigDecimal pidSolicitud, String pCdgDestinatario) {
        TipoDestinatario dest = new TipoDestinatario();
        dest.setCdg(pCdgDestinatario);
        return oficioDAO.getOficio(pidSolicitud, dest);
    }

    @Override
    public void guardarPlantilla(TipoSolicitud pTipoSolicitud,
            TipoDestinatario pTipoDestinatario, byte[] pPlantillaSerializada, String pDescripcion) throws Exception {

        // Identificador de Plantilla
        PlantillaPK plantillaPK = new PlantillaPK();
        plantillaPK.setCdgTipoDestinatario(pTipoDestinatario.getCdg());
        plantillaPK.setCdgTipoSolicitud(pTipoSolicitud.getCdg());

        Plantilla plantilla = new Plantilla();
        plantilla.setId(plantillaPK);
        plantilla.setPlantilla(pPlantillaSerializada);
        plantilla.setTipoDestinatario(pTipoDestinatario);
        plantilla.setTipoSolicitud(pTipoSolicitud);
        plantilla.setDescripcion(pDescripcion);

        plantilla = this.savePlantilla(plantilla);
    }

    @Override
    public void removePlantilla(TipoSolicitud pTipoSolicitud, TipoDestinatario pTipoDestinatario) throws Exception {

        // Identificador de Plantilla
        PlantillaPK plantillaPK = new PlantillaPK();
        plantillaPK.setCdgTipoDestinatario(pTipoDestinatario.getCdg());
        plantillaPK.setCdgTipoSolicitud(pTipoSolicitud.getCdg());

        Plantilla plantilla = new Plantilla();
        plantilla.setId(plantillaPK);
        plantilla.setTipoDestinatario(pTipoDestinatario);
        plantilla.setTipoSolicitud(pTipoSolicitud);

        this.removePlantilla(plantilla);
    }

    @Override
    public List<TipoDestinatario> findAllTiposDestinatario() {
        return tipoDestinatarioDAO.findAllTiposDestinatario();
    }

    @Override
    public List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() {
        return tipoDestinatarioDAO.findAllTiposDestinatarioParaFiltros();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public TipoDestinatario getTipoDestinatarioByCdg(String pCdgDestinatario) {
        return tipoDestinatarioDAO.getTipoDestinatarioByCdg(pCdgDestinatario);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public int getOficiosCount() {
        return oficioDAO.getOficiosCount();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Oficio getOficioByNumOficio(String numOficio, TipoDestinatario pTipoDestinatario) {
        return oficioDAO.getOficioByNumOficio(numOficio, pTipoDestinatario);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Oficio saveOficio(Oficio pOficio) {
        return oficioDAO.saveOrUpdate(pOficio);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public OficioBlob getOficioBlob(BigDecimal pOficioBlobId) {
        return oficioBlobDAO.getOficioBlob(pOficioBlobId);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public OficioBlob saveOficioBlob(OficioBlob pOficioBlob) {
        return oficioBlobDAO.saveOrUpdate(pOficioBlob);
    }

    @Override
    public List<Plantilla> findAllPlantillas() {
        return plantillaDAO.findAllPlantillas();
    }

    @Override
    public List<Plantilla> findAllPlantillas(FiltroBusquedaPlantillas pFiltros) {
        return plantillaDAO.findAllPlantillas(pFiltros);
    }

    @Override
    public int findAllPlantillasCount(FiltroBusquedaPlantillas pFiltros) {
        return plantillaDAO.findAllPlantillasCount(pFiltros);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Plantilla savePlantilla(Plantilla pPlantilla) {
        // Se hace la Auditoría del registro
        pPlantilla.updateAuditableValues(usuariosService.getCurrentUser());
        return plantillaDAO.saveOrUpdate(pPlantilla);
    }

    @Override
    public Plantilla getPlantilla(TipoSolicitud pTipoSolicitud, TipoDestinatario pTipoDestinatario,
            boolean esVentanillaElectronica) {
        return plantillaDAO.getPlantilla(pTipoSolicitud, pTipoDestinatario, esVentanillaElectronica);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void removePlantilla(Plantilla pPlantilla) {
        plantillaDAO.delete(pPlantilla);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public byte[] getExportConsultaCatalogoPlantillas(List<Plantilla> pListaPlantillas) throws Exception {
        ExportConsultaCatalogoPlantillas eccp = new ExportConsultaCatalogoPlantillas(pListaPlantillas);
        ExportarExcel export = new ExportarExcel(parametroDao);
        return export.generarReporteExcel("Catálogo de Plantillas de Oficios", eccp);
    }

    @Override
    public boolean existeNumeroOficio(String numeroOficio) {
        return oficioDAO.existeNumeroOficio(numeroOficio);
    }

    @Override
    public List<Oficio> getOficiosBySolicitud(BigDecimal idSolicitud) {
        return oficioDAO.getOficiosBySolicitud(idSolicitud);
    }

    @Override
    public Oficio creaOficioComun(ParametrosOficio params) throws Exception {

        Oficio oficio = new Oficio();
        oficio.setNumOficio(params.getNumOficio());
        oficio.setSolicitud(params.getSolicitud());
        oficio.setTipoDestinatario(params.getTipoDestinatario());
        oficio.setFechaOficio(params.getFechaOficio());

        // obtiene Plantilla
        Plantilla plantilla = plantillaDAO.getPlantilla(
                params.getSolicitud().getTipoSolicitud(),
                params.getTipoDestinatario(),
                params.isEsVentanillaElectronica());

        if (plantilla == null) {
        	throw new Exception("NO_HAY_PLANTILLA");
        }
        // Generador de oficios comunes.
        ITFGeneradorOficio generadorOficio = GeneradorOficiosCommon.getGeneradorOficio(params);

        // Asociamos el Servicio de Parámetros necesario para algunos textos.
        generadorOficio.setParamService(paramService);

        // Creamos el objeto CargaAutoBlob con el documento serializado.
        OficioBlob oficioBlob = new OficioBlob();
        oficioBlob.setDocumento(generadorOficio.getDocumentoOficio(plantilla.getPlantilla()));
        oficioBlob = this.saveOficioBlob(oficioBlob);

        // Se guarda el blob.
        oficio.setIdOficioBlob(oficioBlob.getId());

        return oficio;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Solicitud findSolicitudByIdArchivo(CargaAutoEntity cargaAuto) {
        return oficioDAO.findSolicitudOficioByIdArchivo(cargaAuto);
    }

    @Override
    public Oficio actualizarOficioComun(ParametrosOficio parametros) throws Exception {

        // Plantilla
        // Plantilla plantilla = plantillaDAO.getPlantillaCargaAuto(parametros.getTipoDestinatario());
        Plantilla plantilla = plantillaDAO.getPlantilla(
                parametros.getSolicitud().getTipoSolicitud(),
                parametros.getTipoDestinatario(),
                parametros.isEsVentanillaElectronica());

        // Oficio
        ITFGeneradorOficio generadorOficio = GeneradorOficiosCommon.getGeneradorOficio(parametros);

        // Asociamos el Servicio de Parámetros necesario para algunos textos.
        generadorOficio.setParamService(paramService);

        OficioBlob oficioBlob = oficioBlobDAO.getOficioBlob(parametros.getOficio().getIdOficioBlob());
        oficioBlob.setDocumento(generadorOficio.getDocumentoOficio(plantilla.getPlantilla()));
        oficioBlob = this.saveOficioBlob(oficioBlob);

        // Se guarda la información del oficio.
        return parametros.getOficio();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Solicitud findSolicitudById(BigDecimal solicitudId) {
        Solicitud solicitud = new Solicitud();
        solicitud.setId(solicitudId);
        return oficioDAO.findSolicitudOficioById(solicitud);
    }

    @Override
    public List<TipoDestinatario> getListaDestinatarios() {
        return tipoDestinatarioDAO.getTiposDestinatario();
    }

    @Override
    public Oficio creaOficioErrores(ParametrosOficio params) throws Exception {
        Oficio oficio = new Oficio();
        oficio.setNumOficio(params.getNumOficio());
        oficio.setSolicitud(params.getSolicitud());
        oficio.setTipoDestinatario(params.getTipoDestinatario());
        oficio.setFechaOficio(params.getFechaOficio());

        // obtiene Plantilla
        Plantilla plantilla = getPlantillaCargaMasiva(
                params.getSolicitud().getTipoSolicitud(),
                params.getTipoDestinatario());

        // Generador de oficios comunes.
        ITFGeneradorOficio generadorOficio = GeneradorOficiosCommon.getGeneradorOficio(params);

        // Asociamos el Servicio de Parámetros necesario para algunos textos.
        generadorOficio.setParamService(paramService);

        if (plantilla != null) {
            // Creamos el objeto CargaAutoBlob con el documento serializado.
            OficioBlob oficioBlob = new OficioBlob();
            oficioBlob.setDocumento(generadorOficio.getDocumentoOficio(plantilla.getPlantilla()));
            oficioBlob = this.saveOficioBlob(oficioBlob);

            // Se guarda el blob.
            oficio.setIdOficioBlob(oficioBlob.getId());
        }

        return oficio;
    }

    @Override
    public Oficio actualizarOficioErrores(ParametrosOficio parametros) throws Exception {
        // Plantilla
        Plantilla plantilla = getPlantillaCargaMasiva(
                parametros.getSolicitud().getTipoSolicitud(),
                parametros.getTipoDestinatario());

        // Oficio
        ITFGeneradorOficio generadorOficio = GeneradorOficiosCommon.getGeneradorOficio(parametros);

        // Asociamos el Servicio de Parámetros necesario para algunos textos.
        generadorOficio.setParamService(paramService);

        OficioBlob oficioBlob = oficioBlobDAO.getOficioBlob(parametros.getOficio().getIdOficioBlob());
        oficioBlob.setDocumento(generadorOficio.getDocumentoOficio(plantilla.getPlantilla()));
        oficioBlob = this.saveOficioBlob(oficioBlob);

        // Se guarda la información del oficio.
        return parametros.getOficio();
    }

    @Override
    public Plantilla getPlantillaCargaMasiva(TipoSolicitud tipoSolicitud, TipoDestinatario tipoDestinatario) {
        return plantillaDAO.getPlantillaCargaAuto(
                tipoSolicitud, tipoDestinatario);
    }

    @Override
    public List<Integer> findIdTipoOficiosPlantillasVE() {
    	return plantillaDAO.findIdTipoOficiosPlantillasVE();
    }

    /** Actualiza el estado de la solicitud.
     * @param pParametros */
 	private void actualizaEstadoSolicitud(ParametrosOficio pParametros) throws Exception {
 		try {
 			ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
 	        HttpSession session = (HttpSession) ec.getSession(false);
 	        uid = (String) session.getAttribute("uid");
 	        user = usuariosService.findUsuario(uid);

     		LOGGER.error("useruseruseruseruser"  + user);

 			CatalogoSubmodulo submodulo = bitacoraService.findSubmoduloTramiteByTipoSolicitud(pParametros.getSolicitud().getTipoSolicitud().getCdg());

 			Date currentDate = new Date();

 			// Solicitud actual en Tramite e ingresa la fecha actual al estatus
 			// afectado "En caso de que lo solicite el requerimiento".
 			if (pParametros.getTipoDestinatario().getCdg().equals(TipoDestinatario.PST_SOLICITANTE)) {
 				solicitudService.actualizaEstadoBySolicitudStatusNum(pParametros.getSolicitud().getId(),pParametros.getSolicitud().getFechaIniUtilizacion(),pParametros.getOficio().getNumOficio(), OficiosConstant.TERMINADO,
							currentDate);
 					if(pParametros.getSolicitud().getIdTramiteControl() !=null) {
 						String mensaje = "Se efectuó la generación del oficio de Pst Solicitante para el trámite con folio " + pParametros.getSolicitud().getIdTramiteControl() + " del tipo " + pParametros.getSolicitud().getTipoSolicitud().getDescripcion();
 						bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), pParametros.getSolicitud().getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
 					}else {
 						String mensaje = "Se efectuó la generación del oficio de Pst Solicitante para el trámite con consecutivo " + pParametros.getSolicitud().getId() + " del tipo " + pParametros.getSolicitud().getTipoSolicitud().getDescripcion();
 	 					bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), pParametros.getSolicitud().getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
 					}

 					} else if (pParametros.getTipoDestinatario().getCdg().equals(TipoDestinatario.AVISO_PST)) {
 						solicitudService.actualizaEstadoBySolicitudStatusNum(pParametros.getSolicitud().getId(),pParametros.getSolicitud().getFechaIniUtilizacion(),null, OficiosConstant.TERMINADO,
 								currentDate);
 	 					if(pParametros.getSolicitud().getIdTramiteControl() !=null) {
 	 						String mensaje = "Se efectuó la generación del oficio de Aviso PST para el trámite con folio " + pParametros.getSolicitud().getIdTramiteControl() + " del tipo " + pParametros.getSolicitud().getTipoSolicitud().getDescripcion();
 	 						bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), pParametros.getSolicitud().getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());
 	 					}else {
 	 						String mensaje = "Se efectuó la generación del oficio de Aviso PST para el trámite con consecutivo " + pParametros.getSolicitud().getId() + " del tipo " + pParametros.getSolicitud().getTipoSolicitud().getDescripcion();
 	 						bitacoraService.add(user, mensaje, submodulo.getModulo().getIdModulo(), pParametros.getSolicitud().getProveedorSolicitante().getId(), submodulo.getIdSubmodulo());

 	 					}
 			 }
 		} catch (Exception e) {
     		LOGGER.error("Error inesperado", e);
     		LOGGER.error("printStackTraceprintStackTraceprintStackTrace ");
     		e.printStackTrace();
             }
 	}

}
