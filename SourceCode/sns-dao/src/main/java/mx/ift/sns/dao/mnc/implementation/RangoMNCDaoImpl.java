package mx.ift.sns.dao.mnc.implementation;
import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.mnc.IRangoMNCDao;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.pst.Proveedor;

/**
 * Implementación de los métodos para base de datos del rango de códigos de red moviles.
 */
@Named
public class RangoMNCDaoImpl extends BaseDAO<RangoMNC> implements IRangoMNCDao {
	
	/** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(RangoMNCDaoImpl.class);
	 
	@Override
	public RangoMNC findCodigoRedMovilPorIDyPorProveedor(BigDecimal idMNC, Proveedor pProveedor) {
		
		StringBuilder sbQuery = new StringBuilder();
        sbQuery.append("SELECT ran FROM RangoMNC ran WHERE ran.id.idMNC = :idMNC ");
        sbQuery.append("AND ran.asignatario.id = :idProveedor");
		
        
        TypedQuery<RangoMNC> tQuery = getEntityManager().createQuery(sbQuery.toString(), RangoMNC.class);
        tQuery.setParameter("idMNC", idMNC);
        tQuery.setParameter("idProveedor", pProveedor.getId());
        
        RangoMNC rango = null;
        
        try {
        	rango = tQuery.getSingleResult();
            if (log.isDebugEnabled()) {
                log.debug("Rango encontrado: {}", rango);
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
            	log.debug("Rango no encontrado. Identificador {}, Pst {}", rango, pProveedor.getNombre());
            }
        }
		
		return rango;
	}

	
	//Inicio -- Metodo	para la solicitud
		@Override
		public boolean findRangoMNCbyIdAndsolicitud(BigDecimal idMNC, BigDecimal idSolicitud) {
			
			String squery = "SELECT COUNT(1) " + 
					"FROM RANGO_MNC " + 
					"INNER JOIN SOL_SOLICITUD ON SOL_SOLICITUD.ID_SOL_SOLICITUD = RANGO_MNC.ID_SOL_SOLICITUD " + 
					"WHERE RANGO_MNC.ID_MNC = ? AND SOL_SOLICITUD.ID_SOL_SOLICITUD = ? ";
			
			Query query = getEntityManager().createNativeQuery(squery.toString());
	    	query.setParameter(1, idMNC);
	    	query.setParameter(2, idSolicitud);
	    	
	    	return ((BigDecimal) query.getSingleResult()).intValue() > 0;

		}
		
		@Override
		public Integer getSolicitudByIdMnc(BigDecimal idMNC) {
			String squery = "SELECT ID_SOL_SOLICITUD " + 
					"FROM RANGO_MNC " + 
					"WHERE ID_MNC = ? ";
			Query query = getEntityManager().createNativeQuery(squery.toString());
	    	query.setParameter(1, idMNC);
	    	return ((BigDecimal) query.getSingleResult()).intValue();
	 
		}
	//Fin -- Metodo	para la solicitud	
		
//Inicio -- Metodo	para el codigo Red Movil
	@Override
	public RangoMNC findCodigoRedMovilPorID(BigDecimal idMNC) {
	String jpql = "SELECT ran FROM RangoMNC ran WHERE ran.id.idMNC = :idMNC";
	
	    TypedQuery<RangoMNC> query = getEntityManager().createQuery(jpql, RangoMNC.class);
	    query.setParameter("idMNC", idMNC);
	    RangoMNC rango = null;
	    try {
	        rango = query.getSingleResult();
	        if (log.isDebugEnabled()) {
	            log.debug("Rango encontrado sin proveedor: {}", rango);
	        }
	    } catch (NoResultException nre) {
	        if (log.isDebugEnabled()) {
	            log.debug("Rango no encontrado. ID MNC: {}", idMNC);
	        }
	    }
	    return rango;
	}
//Fin -- Metodo	para el codigo Red Movil
	
	@Override
	public List<RangoMNC> findCodigoRedMovilPorProveedor(Proveedor pProveedor) {
		
		StringBuilder sbQuery = new StringBuilder();
        sbQuery.append("SELECT ran FROM RangoMNC ran WHERE ran.asignatario.id = :idProveedor ");
		
        
        TypedQuery<RangoMNC> tQuery = getEntityManager().createQuery(sbQuery.toString(), RangoMNC.class);
        tQuery.setParameter("idProveedor", pProveedor.getId());
        
        List<RangoMNC> rangos = null;
        
        try {
        	rangos = tQuery.getResultList();
            if (log.isDebugEnabled()) {
                log.debug("Rangos encontrados: {}", rangos.size());
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
            	log.debug("Rangos no encontrado. tamaño {}, Pst {}", rangos.size(), pProveedor.getNombre());
            }
        }
		
		return rangos;
	}
	
    @Override
	public boolean existeRangoMncAsigado(MNC mnc, BigDecimal idProveedor) throws Exception{

		  String hql = "SELECT count(1) FROM RangoMNC rmnc "
	               + "WHERE rmnc.asignatario IS NOT NULL "
	               + "AND rmnc.id.idMNC = :codigoBuscado "
	               + "AND rmnc.asignatario.id = :idProveedor";

        TypedQuery<Long> tQuery = getEntityManager().createQuery(hql, Long.class);
        tQuery.setParameter("codigoBuscado", mnc.getId().getIdMNC());
        tQuery.setParameter("idProveedor", idProveedor);
        
        Long resultado = tQuery.getSingleResult();
        
        if (resultado != null && resultado != 0) {
            return true;
        } else {
            return false;
        }
	}
    
    @Override
   	public boolean existeRangoMncAsigadoPorProveedor(Proveedor pst) throws Exception{

   		String hql = "SELECT count(1) FROM RangoMNC rmnc WHERE rmnc.asignatario.id = :pst";

           TypedQuery<Long> tQuery = getEntityManager().createQuery(hql, Long.class);
           tQuery.setParameter("pst", pst.getId());

           Long resultado = tQuery.getSingleResult();
           
           if (resultado != null && resultado != 0) {
               return true;
           } else {
               return false;
           }
   	}

    @Override
	public RangoMNC obtenerRangoMNCPorMNC(MNC mnc) throws Exception{

    	String hql = "SELECT rmnc FROM RangoMNC rmnc WHERE rmnc.mnc.id.idMNC =:mnc";
	
        TypedQuery<RangoMNC> tQuery = getEntityManager().createQuery(hql, RangoMNC.class);
        tQuery.setParameter("mnc", mnc.getId().getIdMNC());

        RangoMNC rango = null;

        try {
        	rango = tQuery.getSingleResult();
            if (log.isDebugEnabled()) {
                log.debug("Rango encontrado: {}", rango.getId().getIdRangoMNC()+" corresponde al mnc "+ rango.getId().getIdMNC());
                log.debug("id otr", rango.getId().getIdRangoMNC());
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
            	log.debug("Rango no encontrado por MNC. El id del MNC fue {}", mnc.getId());
            }
        }
		
		return rango;
        
	}
    
    @Override
    public RangoMNC getRangoMncParametros(BigDecimal mcc, BigDecimal mnc, String pNumInicial,
            String pNumFinal, Proveedor proveedor) {

        StringBuffer sbQuery = new StringBuffer("SELECT r FROM RangoMNC r WHERE ");
        sbQuery.append("r.mnc.id.idMCC = :mcc").append(" AND ");
        sbQuery.append("r.mnc.id.idMNC = :mnc").append(" AND ");
        sbQuery.append("CAST(r.msinInicio AS NUMERIC(9,0)) <= :msinInicio").append(" AND ");
        sbQuery.append("CAST(r.msinFin AS NUMERIC(9,0)) >= :msinFin");
       
        TypedQuery<RangoMNC> query = getEntityManager().createQuery(sbQuery.toString(), RangoMNC.class);
        query.setParameter("mcc", mcc);
        query.setParameter("mnc", mnc);
        query.setParameter("msinInicio", Integer.valueOf(pNumInicial));
        query.setParameter("msinFin", Integer.valueOf(pNumFinal));
        RangoMNC rango = null;
        try {
            rango = query.getSingleResult();
            if (log.isDebugEnabled()) {
                log.debug("RangoNng encontrado: " + rango.toString());
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
                log.debug("RangoMNC no encontrado encontrado: Pst {}, MCC {}, MNC {}, Ini {}, Fin {}",
                        proveedor.getCdgPst(), mcc, mnc, pNumInicial, pNumFinal);
            }
        }

        return rango;
    }
    
    @Override
    public RangoMNC getDataRangoMnc(BigDecimal mcc, BigDecimal mnc, String msinInicio, Proveedor proveedor){

        StringBuffer sbQuery = new StringBuffer("SELECT r FROM RangoMNC r WHERE ");
        sbQuery.append("r.mnc.id.idMCC = :mcc").append(" AND ");
        sbQuery.append("r.mnc.id.idMNC = :mnc").append(" AND ");
        sbQuery.append("r.msinInicio = :msinInicio");

        TypedQuery<RangoMNC> query = getEntityManager().createQuery(sbQuery.toString(), RangoMNC.class);
        query.setParameter("mcc", mcc);
        query.setParameter("mnc", mnc);
        query.setParameter("msinInicio", msinInicio);

        RangoMNC rango = null;
        try {
            rango = query.getSingleResult();
            if (log.isDebugEnabled()) {
            	log.debug("RangoMNC encontrado: " + rango.toString());
            }
        } catch (NoResultException nre) {
            if (log.isDebugEnabled()) {
            	log.debug("RangoMNC no encontrado encontrado: Pst {}, MCC {}, MNC {}, Ini {}",
                        proveedor.getCdgPst(), mcc, mnc, msinInicio);
            }
        }

        return rango;
    }
    
    @Override
	public Integer recuperaIdTipoSolicitudByIdmncAndIdSolicitud(BigDecimal idMNC, BigDecimal idSolicitud) {
		
		Integer valor = null;
		
		String squery = "SELECT ID_TIPO_SOLICITUD " + 
				" FROM RANGO_MNC " + 
				" INNER JOIN SOL_SOLICITUD ON SOL_SOLICITUD.ID_SOL_SOLICITUD = RANGO_MNC.ID_SOL_SOLICITUD " + 
				" WHERE RANGO_MNC.ID_MNC = ? " + 
				" AND SOL_SOLICITUD.ID_SOL_SOLICITUD = ? ";
		Query query = getEntityManager().createNativeQuery(squery.toString());
    	query.setParameter(1, idMNC);
    	query.setParameter(2, idSolicitud);
    	
    	if(((BigDecimal) query.getSingleResult()).intValue() > 0) {
    		valor = ((BigDecimal) query.getSingleResult()).intValue();
    	}
    	
    	return valor;

    
	}
    
}