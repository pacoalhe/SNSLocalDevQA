package mx.ift.sns.dao.oficios;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.IComplementoPlantillaDao;
import mx.ift.sns.modelo.config.ComplementoPlantilla;
@Named
public class ComplementoPlantillaDaoImpl extends BaseDAO<ComplementoPlantilla>  implements IComplementoPlantillaDao{

	@Override
	public String getTramiteByTipoSolicitud(Integer idtipoSolicitud,String tipoOficio) {
		    String query = "SELECT p.descripcion FROM ComplementoPlantilla p where p.tipoSolicitud = :idtipoSolicitud and p.tipoOficio = :tipoOficio";
	        TypedQuery<String> tQuery = getEntityManager().createQuery(query, String.class);
	        tQuery.setParameter("idtipoSolicitud", idtipoSolicitud);
	        tQuery.setParameter("tipoOficio", tipoOficio);
	        return tQuery.getSingleResult();
	}

	@Override
	public String getNumeralByTipoSolicitud(Integer idtipoSolicitud,String tipoOficio) {
	    String query = "SELECT p.numeral FROM ComplementoPlantilla p where p.tipoSolicitud = :idtipoSolicitud and p.tipoOficio = :tipoOficio";
        TypedQuery<String> tQuery = getEntityManager().createQuery(query, String.class);
        tQuery.setParameter("idtipoSolicitud", idtipoSolicitud);
        tQuery.setParameter("tipoOficio", tipoOficio);
        return tQuery.getSingleResult();
	}
	
	@Override
	public String getPlanByTipoSolicitud(Integer idtipoSolicitud,String tipoOficio) {
	    String query = "SELECT p.plan FROM ComplementoPlantilla p where p.tipoSolicitud = :idtipoSolicitud and p.tipoOficio = :tipoOficio";
        TypedQuery<String> tQuery = getEntityManager().createQuery(query, String.class);
        tQuery.setParameter("idtipoSolicitud", idtipoSolicitud);
        tQuery.setParameter("tipoOficio", tipoOficio);
        return tQuery.getSingleResult();
	}
	

}
