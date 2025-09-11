package mx.ift.sns.dao.cidn.devolucion;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;

public interface ISolicitudDevolucionDao extends IBaseDAO<SolicitudDevolucionCodId> {

    List<SolicitudDevolucionCodId> getDevolucionesCodigo(FiltrosBusquedaSolicitudesCodigoIdaIdo filter);

    SolicitudDevolucionCodId saveOrUpdateCodigoDev(SolicitudDevolucionCodId solicitudDev);

    Integer getAllSolicitudesDevolucionCodigosCount(FiltrosBusquedaSolicitudesCodigoIdaIdo filtrosSolicitud);

    Integer getAllDevolucionesCodigoCount(FiltrosBusquedaSolicitudesCodigoIdaIdo filter) throws Exception;

    SolicitudDevolucionCodId findDevolucionesById(BigDecimal consecutivo);

    SolicitudDevolucionCodId getSolicitudDevolucionLiberacionEagerLoad(SolicitudDevolucionCodId solicitud);

    SolicitudDevolucionCodId aplicaDevolucionCodigosAsignados(SolicitudDevolucionCodId solicitud);

    List<DevolucionSolicitud> findAllDevolucionesLiberacion(BigDecimal id);

    SolicitudDevolucionCodId findCodigosIdByCodigoId(BigDecimal codigoId);

    List<DevolucionSolicitud> findAllDevolucionesLiberacionSolicitadas(BigDecimal idSolicitud);

    SolicitudDevolucionCodId cancelaSolcitudDevolucion(SolicitudDevolucionCodId solicitud);

    List<SolicitudDevolucionCodId> findCodigosIdentificacionByCodeStatusAndPst(BigDecimal codigoSelect,
            String estadoCodigoId, BigDecimal proveedorSolicitante);

    List<DevolucionSolicitud> findCodigosIdentificacionByCodeStatusAndPstDos(BigDecimal codigoSelect,
            String estadoCodigoId, BigDecimal proveedorSolicitante);

    SolicitudDevolucionCodId findSolicitudDevolucionById(BigDecimal solicitudId);

}
