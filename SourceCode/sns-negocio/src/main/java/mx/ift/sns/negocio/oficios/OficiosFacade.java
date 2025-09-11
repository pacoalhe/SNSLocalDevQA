package mx.ift.sns.negocio.oficios;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.cpsi.SolicitudAsignacionCpsi;
import mx.ift.sns.modelo.cpsi.SolicitudCesionCpsi;
import mx.ift.sns.modelo.cpsi.SolicitudCpsiUit;
import mx.ift.sns.modelo.cpsi.SolicitudLiberacionCpsi;
import mx.ift.sns.modelo.cpsn.SolicitudAsignacionCpsn;
import mx.ift.sns.modelo.cpsn.SolicitudCesionCPSN;
import mx.ift.sns.modelo.cpsn.SolicitudLiberacionCpsn;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.mnc.SolicitudCesionMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.ng.SolicitudAsignacion;
import mx.ift.sns.modelo.ng.SolicitudCesionNg;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRIdaNn;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRIdoNn;
import mx.ift.sns.modelo.ng.SolicitudIntegracionCIRRedNn;
import mx.ift.sns.modelo.ng.SolicitudLiberacionNg;
import mx.ift.sns.modelo.ng.SolicitudRedistribucionNg;
import mx.ift.sns.modelo.nng.SolicitudAsignacionBloqueNng;
import mx.ift.sns.modelo.nng.SolicitudAsignacionNng;
import mx.ift.sns.modelo.nng.SolicitudCesionEspecificosNng;
import mx.ift.sns.modelo.nng.SolicitudCesionNng;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedBloNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedEspNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionCancelacionNng;
import mx.ift.sns.modelo.nng.SolicitudLiberacionNng;
import mx.ift.sns.modelo.nng.SolicitudRedistribucionNng;
import mx.ift.sns.modelo.oficios.Oficio;
import mx.ift.sns.modelo.oficios.OficioBlob;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.SolicitudIntegracionCIR;
import mx.ift.sns.negocio.cauto.IMNCLiberacionService;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.cpsi.ISolicitudesCpsiService;
import mx.ift.sns.negocio.cpsn.ISolicitudesCpsnService;
import mx.ift.sns.negocio.mnc.ISolicitudesMNCService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;

/**
 * Facade de métodos comunes para la generación de oficios.
 * @author X53490DE
 */
@Stateless(name = "OficiosFacade", mappedName = "OficiosFacade")
@Remote(IOficiosFacade.class)
public class OficiosFacade implements IOficiosFacade {

    /** Servicio Oficios. */
    @EJB(name = "OficiosService")
    private IOficiosService oficiosService;

    /** Servicio de Solicitudes Numeración Geográfica. */
    @EJB(name = "SolicitudesService")
    private ISolicitudesService solicitudesNgService;

    /** Servicio de Solicitudes Numeración No Geográfica. */
    @EJB(name = "SolicitudesNngService")
    private ISolicitudesNngService solicitudesNngService;

    /** Servicio de Códigos CPSN. */
    @EJB(name = "SolicitudesCpsnService")
    private ISolicitudesCpsnService solicitudesCpsnService;

    /** Servicio de Códigos CPSI. */
    @EJB(name = "SolicitudesCpsiService")
    private ISolicitudesCpsiService solicitudesCpsiService;

    /** Servicio de Asignacion Códigos ID PST. */
    @EJB(name = "AsignacionCodigosPstService")
    private IAsignacionCodIdnService asignaCodIdnService;

    /** Servicio parametros. */
    @EJB(name = "ParametrosService")
    private IParametrosService paramService;

    /** Servicio de Solicitud Devolucion. */
    @EJB(name = "SolicitudDevolucionService")
    private ISolicitudDevolucionService devolucionService;

    /** Servicio de Códigos MNC. */
    @EJB(name = "SolicitudesMNCService")
    private ISolicitudesMNCService solicitudesMNCService;
    
    /** Servicio de Códigos MNC. */
    @EJB(name = "MNCLiberacionService")
    private IMNCLiberacionService solicitudLiberacionMNCService;

    /*************************************************************************************/

    @Override
    public String getParamByName(String name) {
        return paramService.getParamByName(name);
    }

    @Override
    public List<TipoDestinatario> findAllTiposDestinatario() {
        return oficiosService.findAllTiposDestinatario();
    }

    @Override
    public TipoDestinatario getTipoDestinatarioByCdg(String pCdgDestinatario) {
        return oficiosService.getTipoDestinatarioByCdg(pCdgDestinatario);
    }

    @Override
    public Oficio crearOficio(ParametrosOficio pParametros) throws Exception {
        return oficiosService.crearOficio(pParametros);
    }

    @Override
    public Oficio getOficio(BigDecimal pidSolicitud, String pCdgTipoDestinatario) {
        return oficiosService.getOficio(pidSolicitud, pCdgTipoDestinatario);
    }

    @Override
    public Oficio saveOficio(Oficio pOficio) {
        return oficiosService.saveOficio(pOficio);
    }

    @Override
    public OficioBlob getOficioBlob(BigDecimal pOficioBlobId) {
        return oficiosService.getOficioBlob(pOficioBlobId);
    }

    @Override
    public OficioBlob saveOficioBlob(OficioBlob pOficioBlob) {
        return oficiosService.saveOficioBlob(pOficioBlob);
    }

    @Override
    public Oficio getOficioByNumOficio(String numOficio, TipoDestinatario pTipoDestinatario) {
        return oficiosService.getOficioByNumOficio(numOficio, pTipoDestinatario);
    }

    @Override
    public Oficio actualizarOficio(ParametrosOficio pParametros) throws Exception {
        return oficiosService.actualizarOficio(pParametros);
    }

    @Override
    public boolean existeNumeroOficio(String numeroOficio) {
        return oficiosService.existeNumeroOficio(numeroOficio);
    }

    @Override
    public SolicitudAsignacion saveSolicitudAsignacion(SolicitudAsignacion solicitudAsignacion) throws Exception {
        return solicitudesNgService.saveSolicitudAsignacion(solicitudAsignacion);
    }

    @Override
    public SolicitudCesionNg saveSolicitudCesion(SolicitudCesionNg solicitudCesion) throws Exception {
        return solicitudesNgService.saveSolicitudCesion(solicitudCesion);
    }

    @Override
    public SolicitudLiberacionNg saveSolicitudLiberacion(SolicitudLiberacionNg pSolicitud) throws Exception {
        return solicitudesNgService.saveSolicitudLiberacion(pSolicitud);
    }

    @Override
    public SolicitudRedistribucionNg saveSolicitudRedistribucion(SolicitudRedistribucionNg pSolicitud) {
        return solicitudesNgService.saveSolicitudRedistribucion(pSolicitud);
    }

    @Override
    public SolicitudCesionNng saveSolicitudCesion(SolicitudCesionNng pSolicitudCesion) {
        return solicitudesNngService.saveSolicitudCesion(pSolicitudCesion);
    }
    @Override
    public SolicitudIntegracionCIR saveSolicitudIntegracionCIR(SolicitudIntegracionCIR pSolicitud) throws Exception {
        return solicitudesNngService.saveSolicitudCambioIdoBloque(pSolicitud);
    }

    @Override
    public SolicitudCesionEspecificosNng saveSolicitudCesionEspecifica(SolicitudCesionEspecificosNng pSolicitudCesion) {
        return solicitudesNngService.saveSolicitudCesionEspecificos(pSolicitudCesion);
    }

    @Override
    public SolicitudAsignacionNng saveSolicitudAsignacion(SolicitudAsignacionNng pSolicitud) {
        try {
            return solicitudesNngService.saveSolicitudAsignacion(pSolicitud);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public SolicitudAsignacionBloqueNng saveSolicitudAsignacion(SolicitudAsignacionBloqueNng pSolicitud) {
        try {
            return solicitudesNngService.saveSolicitudAsignacionBloque(pSolicitud);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public SolicitudLiberacionNng saveSolicitudLiberacion(SolicitudLiberacionNng pSolicitud) {
        return solicitudesNngService.saveSolicitudLiberacion(pSolicitud);
    }

    @Override
    public SolicitudLiberacionCancelacionNng saveSolicitudLiberacionCancelacion(
            SolicitudLiberacionCancelacionNng pSolicitud) {
        return solicitudesNngService.saveSolicitudLiberacionCancelacion(pSolicitud);
    }

    @Override
    public SolicitudRedistribucionNng saveSolicitudRedistribucion(SolicitudRedistribucionNng pSolicitud) {
        return solicitudesNngService.saveSolicitudRedistribucion(pSolicitud);
    }

    @Override
    public SolicitudClaveServicioNng saveSolicitudClaveServicio(SolicitudClaveServicioNng pSolicitud) {
        return solicitudesNngService.saveSolicitudClaveServicio(pSolicitud);
    }

    @Override
    public SolicitudLiberacionCpsn saveSolicitudLiberacion(SolicitudLiberacionCpsn pSolicitud) {
        return solicitudesCpsnService.saveSolicitudLiberacion(pSolicitud);
    }

    @Override
    public SolicitudAsignacionCpsn saveSolicitudAsignacion(SolicitudAsignacionCpsn solicitudAsignacion)
            throws Exception {
        return solicitudesCpsnService.saveSolicitudAsignacion(solicitudAsignacion);
    }

    @Override
    public SolicitudCesionCPSN saveSolicitudCesion(SolicitudCesionCPSN solicitudCesion) throws Exception {
        return solicitudesCpsnService.saveSolicitudCesion(solicitudCesion);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudLiberacionCpsi saveSolicitudLiberacion(SolicitudLiberacionCpsi pSolicitud) {
        return solicitudesCpsiService.saveSolicitudLiberacion(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudAsignacionCpsi saveSolicitudAsignacion(SolicitudAsignacionCpsi pSolicitud) {
        return solicitudesCpsiService.saveSolicitudAsignacion(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudCesionCpsi saveSolicitudCesion(SolicitudCesionCpsi pSolicitud) {
        return solicitudesCpsiService.saveSolicitudCesion(pSolicitud);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudCpsiUit saveSolicitudCpsiUit(SolicitudCpsiUit pSolicitud) {
        return solicitudesCpsiService.saveSolicitudCpsiUit(pSolicitud);
    }

    @Override
    public SolicitudAsignacionCodIdn saveSolicitudAsignacionCodIdn(SolicitudAsignacionCodIdn pSolicitud)
            throws Exception {
        return asignaCodIdnService.saveOrUpdateSolicitudAsignacionCodigo(pSolicitud);
    }

    @Override
    public SolicitudDevolucionCodId saveSolicitudDevolucionCodIdPst(SolicitudDevolucionCodId solicitud)
            throws Exception {
        return devolucionService.saveOrUpdateSolicitudDevolucionCodigo(solicitud);
    }

    @Override
    public DevolucionSolicitud getDevolucion(BigDecimal id) {
        return devolucionService.getLiberacionRealizada(id);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudAsignacionMNC saveSolicitudAsignacion(SolicitudAsignacionMNC pSolicitud) {
        return solicitudesMNCService.saveSolicitudAsignacion(pSolicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudLiberacionMnc saveSolicitudLiberacion(SolicitudLiberacionMnc solicitud) throws Exception{
        return solicitudLiberacionMNCService.saveSolicitudLiberacion(solicitud);
    }
    
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SolicitudCesionMNC saveSolicitudCesion(SolicitudCesionMNC pSolicitud) {
        return solicitudesMNCService.saveSolicitudCesion(pSolicitud);
    }

    @Override
    public List<Integer> findIdTipoOficiosPlantillasVE() {
    	return oficiosService.findIdTipoOficiosPlantillasVE();
    }

    @Override
    public SolicitudIntegracionCIRIdoNn saveSolicitudIntegracionCIRIdoNn(SolicitudIntegracionCIRIdoNn pSolicitud) throws Exception {
        return solicitudesNgService.saveSolicitudIntegracionCIRIdoNn(pSolicitud);
    }

    @Override
    public SolicitudIntegracionCIRIdaNn saveSolicitudIntegracionCIRIdaNn(SolicitudIntegracionCIRIdaNn pSolicitud) throws Exception {
        return solicitudesNgService.saveSolicitudIntegracionCIRIdaNn(pSolicitud);
    }

    @Override
    public SolicitudIntegracionCIRRedNn saveSolicitudIntegracionCIRRedNn(SolicitudIntegracionCIRRedNn pSolicitud) throws Exception {
        return solicitudesNgService.saveSolicitudIntegracionCIRRedNn(pSolicitud);
    }

    @Override
    public SolicitudIntegracionCIRRedEspNng saveSolicitudIntegracionCIRRedEspNng(SolicitudIntegracionCIRRedEspNng pSolicitud) throws Exception {
    	return solicitudesNngService.saveSolicitudIntegracionCIRRedEspNng(pSolicitud);
    }

    @Override
    public SolicitudIntegracionCIRRedBloNng saveSolicitudIntegracionCIRRedBloNng(SolicitudIntegracionCIRRedBloNng pSolicitud) throws Exception {
    	return solicitudesNngService.saveSolicitudIntegracionCIRRedBloNng(pSolicitud);
    }
}
