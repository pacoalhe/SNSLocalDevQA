package mx.ift.sns.dao.cauto;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.SolicitudAutoAsignacion;

public interface ISolicitudAutoAsignacionDao extends IBaseDAO<SolicitudAutoAsignacion> {

    List<SolicitudAutoAsignacion> findAll();

    SolicitudAutoAsignacion saveOrUpdateSolAsignacion(SolicitudAutoAsignacion entidad);

}
