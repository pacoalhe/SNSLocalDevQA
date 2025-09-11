package mx.ift.sns.dao.cidn;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.filtros.FiltrosBusquedaSolicitudesCodigoIdaIdo;

public interface IAsignacionCodigo {

    List<SolicitudAsignacionCodIdn> findAllSolicitudesAsignacionCodigos(FiltrosBusquedaSolicitudesCodigoIdaIdo pFiltrosSolicitud);

    int findAllSolicitudesAsignacionCodigosCount(FiltrosBusquedaSolicitudesCodigoIdaIdo pFiltrosSolicitud);

    SolicitudAsignacionCodIdn saveOrUpdateCodigoAsignacion(SolicitudAsignacionCodIdn entidad);

    SolicitudAsignacionCodIdn findSolicitudAsignacionCodById(BigDecimal pConsecutivo);

    SolicitudAsignacionCodIdn getSolicitudAsignacionCdgEagerLoad(SolicitudAsignacionCodIdn pSolicitud);

    SolicitudAsignacionCodIdn cancelSolicitudAsignacionCodIdn(SolicitudAsignacionCodIdn pSolicitud);

    SolicitudAsignacionCodIdn applyAsignacionesAsignadas(SolicitudAsignacionCodIdn pSolicitud);

}
