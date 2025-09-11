package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.NngSolcitudClaveServicio;

public interface INngSolicitudClaveServicioDao extends IBaseDAO<NngSolcitudClaveServicio> {

    List<NngSolcitudClaveServicio> findAll();

    NngSolcitudClaveServicio saveOrUpdateSolClaveServicio(NngSolcitudClaveServicio entidad);

    List<NngSolcitudClaveServicio> findByIdSolicitud(BigDecimal idSolicitud);

}
