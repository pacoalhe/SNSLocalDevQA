package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.SolicitudAutoEntity;
import mx.ift.sns.modelo.solicitud.Solicitud;

public interface ISolicitudAutoDao extends IBaseDAO<SolicitudAutoEntity> {

    List<Solicitud> findAll();

    // SolicitudAutoEntity findByIdArchivo(BigDecimal idArchivo);

    SolicitudAutoEntity saveOrUpdateSolicitud(SolicitudAutoEntity entidad);

    SolicitudAutoEntity findByFolioVE(BigDecimal idFolio);

    boolean existSolByFolioVE(BigDecimal idFolio);

    boolean existSolByFolioVEAndDiferentSolicitud(BigDecimal idFolio, BigDecimal idSolicitud);
}
