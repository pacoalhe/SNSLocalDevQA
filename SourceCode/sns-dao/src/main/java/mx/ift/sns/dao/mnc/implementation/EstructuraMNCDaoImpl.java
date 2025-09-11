package mx.ift.sns.dao.mnc.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.mnc.IEstructuraMNCDao;
import mx.ift.sns.modelo.mnc.EstructuraMNC;

/**
 * Implementación de los métodos para base de datos de estructura de códigos de red moviles.
 */
@Named
public class EstructuraMNCDaoImpl extends BaseDAO<EstructuraMNC> implements IEstructuraMNCDao {

	@Override
	public EstructuraMNC getTipoEstructuraById(BigDecimal idEstructuraMNC) {
		return getEntityManager().find(EstructuraMNC.class, idEstructuraMNC);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<EstructuraMNC> findAllTiposEstructuras() {
		return this.getEntityManager().createQuery("SELECT em FROM EstructuraMNC em ORDER BY em.idEstructuraMnc").getResultList();
	}

}
