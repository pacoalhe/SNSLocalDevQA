package mx.ift.sns.negocio.cauto;

import java.util.List;

import mx.ift.sns.modelo.cauto.LiberacionSolicitadaEntity;

public interface ILiberacionSolicitadaService {

    List<LiberacionSolicitadaEntity> findAll() throws Exception;

    LiberacionSolicitadaEntity saveOrUpdateLiberacion(LiberacionSolicitadaEntity entidad) throws Exception;

}
