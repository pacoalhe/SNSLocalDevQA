package mx.ift.sns.dao.cauto;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.LiberacionSolicitadaEntity;

public interface ILiberacionSolicitadaDao extends IBaseDAO<LiberacionSolicitadaEntity> {

    List<LiberacionSolicitadaEntity> findAll();

    LiberacionSolicitadaEntity saveOrUpdateLiberacion(LiberacionSolicitadaEntity entidad);

}
