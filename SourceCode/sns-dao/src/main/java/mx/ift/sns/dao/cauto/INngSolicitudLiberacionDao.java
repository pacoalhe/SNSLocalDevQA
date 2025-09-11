package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NngSolcitudLiberacion;

public interface INngSolicitudLiberacionDao extends IBaseDAO<NngSolcitudLiberacion> {

    List<NngSolcitudLiberacion> findAll();

    NngSolcitudLiberacion saveOrUpdateSolLiberacion(NngSolcitudLiberacion entidad);

    List<NngSolcitudLiberacion> findByIdSolicitud(BigDecimal idSolicitud);

}
