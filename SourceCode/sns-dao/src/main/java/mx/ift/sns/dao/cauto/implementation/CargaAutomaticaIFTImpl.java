package mx.ift.sns.dao.cauto.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cauto.ICargaAutoIFTDao;
import mx.ift.sns.modelo.cauto.CargaAutoIFTEntity;

@Named
public class CargaAutomaticaIFTImpl extends BaseDAO<CargaAutoIFTEntity> implements ICargaAutoIFTDao {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CargaAutomaticaIFTImpl.class);
    
    @Override
    public List<CargaAutoIFTEntity> findProcesados() {
        String query = "SELECT t FROM CargaAutoIFTEntity t WHERE t.isProcesado = 1";

        TypedQuery<CargaAutoIFTEntity> consulta = getEntityManager().createQuery(query, CargaAutoIFTEntity.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CargaAutoIFTEntity> listado = consulta.getResultList();

        return listado;

    }

    @Override
    public CargaAutoIFTEntity saveOrUpdateArchivoIFT(CargaAutoIFTEntity entidad) {
        return this.saveOrUpdate(entidad);
    }
    
    
    @Override
    public List<CargaAutoIFTEntity> findNoProcesadosIFT() {
        String query = "SELECT t FROM CargaAutoIFTEntity t WHERE t.isProcesado = 0";

        TypedQuery<CargaAutoIFTEntity> consulta = getEntityManager().createQuery(query, CargaAutoIFTEntity.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CargaAutoIFTEntity> listado = consulta.getResultList();

        return listado;
    }
    
    

    @Override
    public CargaAutoIFTEntity findByIdIFT(BigDecimal idSolicitud) {
    	String query = "SELECT t FROM CargaAutoIFTEntity t WHERE t.solicitud.id = :idSolicitud";

        TypedQuery<CargaAutoIFTEntity> consulta = getEntityManager().createQuery(query,
        		CargaAutoIFTEntity.class);
        consulta.setParameter("idSolicitud", idSolicitud);
        LOGGER.info("Query=> " + consulta.toString());
        CargaAutoIFTEntity listado = consulta.getSingleResult();

        return listado;
    }

}
