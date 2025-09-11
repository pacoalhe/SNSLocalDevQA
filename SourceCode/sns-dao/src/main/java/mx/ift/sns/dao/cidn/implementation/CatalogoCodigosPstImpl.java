package mx.ift.sns.dao.cidn.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Fetch;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cidn.ICatalogoCodigoPst;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;
import mx.ift.sns.modelo.pst.Proveedor;

@Named
public class CatalogoCodigosPstImpl extends BaseDAO<CatalogoCodigosPst> implements ICatalogoCodigoPst {

    /** Logger. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CatalogoCodigosPstImpl.class);

    @Override
    public List<CatalogoCodigosPst> findAll() {
        String query = "SELECT t FROM CatalogoCodigosPst t";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoCodigosPst> listado = consulta.getResultList();

        return listado;
    }

    @Override
    public CatalogoCodigosPst saveOrUpdateCatCodigoPst(CatalogoCodigosPst entidad) {
        return this.saveOrUpdate(entidad);
    }

    @Override
    public List<CatalogoCodigosPst> findCodigosPstByIdProveedor(BigDecimal idProveedor) {
        String query = "SELECT t FROM CatalogoCodigosPst t WHERE t.pst.id = :idProv";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        consulta.setParameter("idProv", idProveedor);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoCodigosPst> objeto = consulta.getResultList();

        return objeto;
    }

  

    @Override
    public CatalogoCodigosPst findCodigoPstByCodigoAndProv(BigDecimal codigoLibre, BigDecimal idProveedor) {
        String query = "SELECT t FROM CatalogoCodigosPst t WHERE t.codigo = :codeLibre AND t.pst.id = :prov";
        try{
            TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
            consulta.setParameter("codeLibre", codigoLibre);
            consulta.setParameter("prov", idProveedor);
            LOGGER.info("Query=> " + consulta.toString());
            return consulta.getSingleResult();
        }catch (Exception e){
            LOGGER.error(e.getMessage());
            return null;
        }
    }

    @Override
    public Boolean eliminarCodigoPst(BigDecimal idCodigoPst) {
        boolean eliminado = false;
        String strQuery = "DELETE FROM CatalogoCodigosPst p WHERE p.id = :idCodigo";

        try {
            Query query = getEntityManager().createQuery(strQuery);
            query.setParameter("idCodigo", idCodigoPst);
            LOGGER.info("Query=> " + query);
            query.executeUpdate();
            eliminado = true;
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR: " + e.getMessage());
        }

        return eliminado;
    }

    @Override
    public boolean existeCodigoId(BigDecimal codigoReq, BigDecimal pstReq) {
        String squery = "SELECT COUNT(cod) FROM CatalogoCodigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "WHERE cod.codigo = :codigoReq "
                + "AND pst.id = :pstSolicitante ";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("codigoReq", codigoReq);
        query.setParameter("pstSolicitante", pstReq);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    @Override
    public boolean isCodigoActivo(BigDecimal codigoReq, String estatusReq, BigDecimal pstReq) {
        String squery = "SELECT COUNT(cod) FROM CatalogoCodigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "INNER JOIN pst.estatus est "
                + "WHERE cod.codigo = :codigoReq "
                + "AND est.cdg = :estadoCodigo "
                + "AND pst.id = :pstSolicitante ";
        TypedQuery<Long> query = getEntityManager().createQuery(squery, Long.class);
        query.setParameter("codigoReq", codigoReq);
        query.setParameter("estadoCodigo", estatusReq);
        query.setParameter("pstSolicitante", pstReq);

        Long result = query.getSingleResult();
        return (result != null && result > 0);
    }

    // test
    @Override
    public List<CatalogoCodigosPst> findCodigosPstByCodigo(BigDecimal codigoReq) {
        String query = "SELECT c FROM CatalogoCodigosPst c "
                + "INNER JOIN c.pst prov WHERE c.codigo = :codigoReq";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        consulta.setParameter("codigoReq", codigoReq);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoCodigosPst> result = consulta.getResultList();

        return result;
    }

    @Override
    public CatalogoCodigosPst findCodigoPstByCodigo(BigDecimal codigoReq) {
        String query = "SELECT c FROM CatalogoCodigosPst c WHERE c.codigo = :codigoReq and c.fet is not null";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        consulta.setParameter("codigoReq", codigoReq);
        LOGGER.info("Query=> " + consulta.toString());
        CatalogoCodigosPst result = null;
        try {
            List<CatalogoCodigosPst> resultQuery = consulta.getResultList();
            if (!resultQuery.isEmpty()){
                result = consulta.getResultList().get(0);
            }
        } catch (NoResultException nre) {
            // Si no hay resultados devolvemos un null
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("CodigosPst Id: " + codigoReq + " inexistente.");
            }
        }
        return result;
    }
    
    @Override
    public CatalogoCodigosPst findCodigoPstByIdAndFetIsNotNull(BigDecimal id) {
        String query = "SELECT c FROM CatalogoCodigosPst c WHERE c.id = :id and c.fet is not null";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        consulta.setParameter("id", id);
        LOGGER.info("Query=> " + consulta.toString());
        CatalogoCodigosPst result = null;
        try {
            List<CatalogoCodigosPst> resultQuery = consulta.getResultList();
            if (!resultQuery.isEmpty()){
                result = consulta.getResultList().get(0);
            }
        } catch (NoResultException nre) {
            // Si no hay resultados devolvemos un null
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("CodigosPst Id: " + id + " inexistente.");
            }
        }
        return result;
    }

    @Override
    public CatalogoCodigosPst findCodigoPstByCodigo(BigDecimal codigoIdReq, BigDecimal codigoReq) {
        String query = "SELECT c FROM CatalogoCodigosPst c "
                + "WHERE c.id = :codigoId "
                + "AND c.codigo = :codigoReq";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        consulta.setParameter("codigoId", codigoIdReq);
        consulta.setParameter("codigoReq", codigoReq);
        LOGGER.info("Query=> " + consulta.toString());
        CatalogoCodigosPst result = null;
        try {
            result = consulta.getSingleResult();
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("CodigosPst Id: " + codigoIdReq + ", Codigo: " + codigoReq);
            }
        } catch (NoResultException nre) {
            // Si no hay resultados devolvemos un null
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("CodigosPst Id: " + codigoIdReq + " inexistente.");
            }
        }

        return result;
    }

    @Override
    public List<CatalogoCodigosPst> findCodigosIdentificacionByCodeAndPst(
            BigDecimal codigoSelect, String estadoCodigoId, BigDecimal proveedorSolicitante) {

        String query = "SELECT cod FROM CatalogoCodigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "WHERE cod.codigo = :codigoReq "
                + "INNER JOIN pst.estatus est "
                + "AND est.cdg = :estadoCodigo "
                + "AND pst.id = :pstSolicitante ";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query,
                CatalogoCodigosPst.class);

        consulta.setParameter("codigoReq", codigoSelect);
        consulta.setParameter("estadoCodigo", estadoCodigoId);
        consulta.setParameter("pstSolicitante", proveedorSolicitante);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoCodigosPst> result = consulta.getResultList();

        return result;
    }

    @Override
    public List<CatalogoCodigosPst> findCodigosByPst(BigDecimal pstReq, String estatus) {
        String query = "SELECT cod FROM CatalogoCodigosPst cod "
                + "INNER JOIN cod.pst pst "
                + "INNER JOIN pst.estatus est "
                + "WHERE est.cdg = :estadoCodigo "
                + "AND pst.id = :pstSolicitante ";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);

        consulta.setParameter("pstSolicitante", pstReq);
        consulta.setParameter("estadoCodigo", estatus);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoCodigosPst> result = consulta.getResultList();

        return result;
    }

    @Override
    public CatalogoCodigosPst getCodigoByPst(BigDecimal pst, BigDecimal codigo) {
        String query = "SELECT c FROM CatalogoCodigosPst c "
                + "WHERE c.pst.id = :pstId "
                + "AND c.codigo = :code";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        consulta.setParameter("pstId", pst);
        consulta.setParameter("code", codigo);
        LOGGER.debug("Query=> " + consulta.toString());
        CatalogoCodigosPst objeto = consulta.getSingleResult();

        return objeto;
    }
    
    @Override
    public List<CatalogoCodigosPst> findCodigosPstByIdProveedorAndTipo(BigDecimal idProveedor, BigDecimal tipoCodigo ) {
        String query = "SELECT t FROM CatalogoCodigosPst t WHERE t.pst.id = :idProv and t.tipoCodigo.id = :tipoCodigo";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        consulta.setParameter("idProv", idProveedor);
        consulta.setParameter("tipoCodigo", tipoCodigo);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoCodigosPst> objeto = consulta.getResultList();

        return objeto;
    }

	@Override
	public List<CatalogoCodigosPst> getListaIdosAgrupada(Proveedor proveedor, int tipoCodigo) {
		  
		List<CatalogoCodigosPst> resultado;
		StringBuffer query = new StringBuffer();
		query.append(" SELECT cod FROM CatalogoCodigosPst cod  ");
		query.append(" INNER JOIN cod.pst pst ");
		query.append(" LEFT JOIN pst.catalogoPstAgrupacion agp ");
		query.append(" WHERE");
		query.append(" cod.tipoCodigo.id = :tipoCodigo");
		query.append(" AND agp.idPstAgrupacion = :idAgrupacion ");

		TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query.toString(),
				CatalogoCodigosPst.class);
		consulta.setParameter("idAgrupacion", proveedor.getCatalogoPstAgrupacion().get(0).getIdPstAgrupacion());
		consulta.setParameter("tipoCodigo", tipoCodigo);
		LOGGER.info("Query=> " + consulta.toString());
		resultado = consulta.getResultList();

		return resultado;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CatalogoCodigosPst> findAllIdosByIdPst(BigDecimal idPst) {

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT ID_CODIGO_PST, CODIGO, ID_TIPO_CODIGO, ID_PST, FET ");
		sbquery.append("FROM CAT_CODIGOS_PST ccp ");
		sbquery.append("WHERE ccp.ID_PST = ").append(idPst.intValue()).append(" ");
		sbquery.append("AND ID_TIPO_CODIGO = 1 ");
		sbquery.append("AND ID_PST NOT IN ( ");
		sbquery.append(" SELECT ID_PST");
		sbquery.append(" FROM CAT_PST_AGRUPACION cpa");
		sbquery.append(" WHERE ID_PST = ").append(idPst.intValue()).append(" ");
		sbquery.append(") ");
		sbquery.append("UNION ");
		sbquery.append("SELECT ccp.ID_CODIGO_PST, ccp.CODIGO, ccp.ID_TIPO_CODIGO, ccp.ID_PST, ccp.FET ");
		sbquery.append("FROM CAT_CODIGOS_PST ccp ");
		sbquery.append("INNER JOIN CAT_PST_AGRUPACION cpa ON ccp.ID_PST = cpa.ID_PST ");
		sbquery.append("WHERE ID_TIPO_CODIGO = 1 ");
		sbquery.append("AND cpa.ID_PST_AGRUPACION = ( ");
		sbquery.append(" SELECT ID_PST_AGRUPACION ");
		sbquery.append(" FROM CAT_PST_AGRUPACION");
		sbquery.append(" WHERE ID_PST = ").append(idPst.intValue()).append(" ");
		sbquery.append(") ");
		sbquery.append("ORDER BY CODIGO ");
		
		if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY IDO´s para un PST: " + sbquery.toString());
        }

        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();
    	List<CatalogoCodigosPst> listaResultado = new ArrayList<CatalogoCodigosPst>();

    	try {
	        for (Object[] fila : lista) {

	        	CatalogoCodigosPst registro = new CatalogoCodigosPst();
	        	registro.setId(new BigDecimal(fila[0].toString()));
	        	registro.setCodigo(fila[1] != null ? new BigDecimal(fila[1].toString()) : null);
	        	CatalogoTipoCodigo tipoCodigo = new CatalogoTipoCodigo();
	        	tipoCodigo.setId(fila[2] != null ? new BigDecimal(fila[2].toString()) : null);
	        	registro.setTipoCodigo(tipoCodigo);
	        	Proveedor proveedor = new Proveedor();
	        	proveedor.setId(fila[3] != null ? new BigDecimal(fila[3].toString()) : null);
	        	registro.setPst(proveedor);
	        	registro.setFet(fila[4] != null ? fila[1].toString() : "");
	        	
	        	listaResultado.add(registro);
	        }
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a objetos CatalogoCodigosPst en el metodo findAllIdosByIdPst",e);
        }
    	
    	return listaResultado;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CatalogoCodigosPst> findAllIdasByIdPst(BigDecimal idPst) {

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT ID_CODIGO_PST, CODIGO, ID_TIPO_CODIGO, ID_PST, FET ");
		sbquery.append("FROM CAT_CODIGOS_PST ccp ");
		sbquery.append("WHERE ccp.ID_PST = ").append(idPst.intValue()).append(" ");
		sbquery.append("AND ID_TIPO_CODIGO = 2 ");
		sbquery.append("AND ID_PST NOT IN ( ");
		sbquery.append(" SELECT ID_PST");
		sbquery.append(" FROM CAT_PST_AGRUPACION cpa");
		sbquery.append(" WHERE ID_PST = ").append(idPst.intValue()).append(" ");
		sbquery.append(") ");
		sbquery.append("UNION ");
		sbquery.append("SELECT ccp.ID_CODIGO_PST, ccp.CODIGO, ccp.ID_TIPO_CODIGO, ccp.ID_PST, ccp.FET ");
		sbquery.append("FROM CAT_CODIGOS_PST ccp ");
		sbquery.append("INNER JOIN CAT_PST_AGRUPACION cpa ON ccp.ID_PST = cpa.ID_PST ");
		sbquery.append("WHERE ID_TIPO_CODIGO = 2 ");
		sbquery.append("AND cpa.ID_PST_AGRUPACION = ( ");
		sbquery.append(" SELECT ID_PST_AGRUPACION ");
		sbquery.append(" FROM CAT_PST_AGRUPACION");
		sbquery.append(" WHERE ID_PST = ").append(idPst.intValue()).append(" ");
		sbquery.append(") ");
		sbquery.append("ORDER BY CODIGO ");
		
		if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY IDO´s para un PST: " + sbquery.toString());
        }

        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();
    	List<CatalogoCodigosPst> listaResultado = new ArrayList<CatalogoCodigosPst>();

    	try {
	        for (Object[] fila : lista) {

	        	CatalogoCodigosPst registro = new CatalogoCodigosPst();
	        	registro.setId(new BigDecimal(fila[0].toString()));
	        	registro.setCodigo(fila[1] != null ? new BigDecimal(fila[1].toString()) : null);
	        	CatalogoTipoCodigo tipoCodigo = new CatalogoTipoCodigo();
	        	tipoCodigo.setId(fila[2] != null ? new BigDecimal(fila[2].toString()) : null);
	        	registro.setTipoCodigo(tipoCodigo);
	        	Proveedor proveedor = new Proveedor();
	        	proveedor.setId(fila[3] != null ? new BigDecimal(fila[3].toString()) : null);
	        	registro.setPst(proveedor);
	        	registro.setFet(fila[4] != null ? fila[1].toString() : "");
	        	
	        	listaResultado.add(registro);
	        }
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a objetos CatalogoCodigosPst en el metodo findAllIdasByIdPst",e);
        }
    	
    	return listaResultado;
	}

	@Override
	@SuppressWarnings("unused")
    public CatalogoCodigosPst getCodigoByCodigoTipoCodigo(BigDecimal codigo, BigDecimal tipoCodigo) {
        
		CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
		CriteriaQuery<CatalogoCodigosPst> cQuery = criteriaBuilder.createQuery(CatalogoCodigosPst.class);
		
		Root<CatalogoCodigosPst> sl = cQuery.from(CatalogoCodigosPst.class);
		Fetch<CatalogoCodigosPst, Proveedor> fetchRango = sl.fetch("pst", JoinType.INNER);
		
        cQuery.where(
        		criteriaBuilder.equal(sl.get("codigo"), codigo),
        		criteriaBuilder.equal(sl.get("tipoCodigo").get("id"), tipoCodigo)
        );

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(cQuery.select(sl));

        CatalogoCodigosPst resultado = null;

        try {
                  List<CatalogoCodigosPst> resultList =consulta.getResultList();
                  if (Objects.nonNull(resultList) && !resultList.isEmpty()) {
                      resultado = resultList.get(0);
                      if (LOGGER.isDebugEnabled()) {
                          LOGGER.debug("Codigo PST encontrado: {}", resultado);
                      }
                  }

        	//resultado = consulta.getSingleResult();
        	//resultado.getPst();
        	if (LOGGER.isDebugEnabled()) {
        		LOGGER.debug("Codigo PST encontrado: {}", resultado);
            }
        } catch (NoResultException nre) {
            if (LOGGER.isDebugEnabled()) {
            	LOGGER.debug("Codigo PST no encontrado. codigo {}, tipoCodigo", codigo, tipoCodigo);
            }
        }

        return resultado;
    }

	@Override
	@SuppressWarnings("unused")
    public CatalogoCodigosPst getCodigoByFETAndCodigo(String folioElectronico, BigDecimal codigo) {
        
		CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
		CriteriaQuery<CatalogoCodigosPst> cQuery = criteriaBuilder.createQuery(CatalogoCodigosPst.class);
		
		Root<CatalogoCodigosPst> sl = cQuery.from(CatalogoCodigosPst.class);
		Fetch<CatalogoCodigosPst, Proveedor> fetchRango = sl.fetch("pst", JoinType.INNER);
		
        cQuery.where(
        		criteriaBuilder.equal(sl.get("fet"), folioElectronico),
        		criteriaBuilder.equal(sl.get("codigo"), codigo)
        );

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(cQuery.select(sl));

        CatalogoCodigosPst resultado = null;

        try {
            List<CatalogoCodigosPst> resultList =consulta.getResultList();
            if (Objects.nonNull(resultList) && !resultList.isEmpty()) {
                resultado = resultList.get(0);
                if (LOGGER.isDebugEnabled()) {
                    LOGGER.debug("Codigo PST encontrado: {}", resultado);
                }
            }
        } catch (NoResultException nre) {
            if (LOGGER.isDebugEnabled()) {
            	LOGGER.debug("Codigo PST no encontrado. codigo {}, folioElectronico", codigo, folioElectronico);
            }
        }

        return resultado;
    }

    @Override
    public CatalogoCodigosPst findCodigoByFET(String folioElectronico) {
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<CatalogoCodigosPst> cQuery = criteriaBuilder.createQuery(CatalogoCodigosPst.class);

        Root<CatalogoCodigosPst> sl = cQuery.from(CatalogoCodigosPst.class);
        sl.fetch("pst", JoinType.INNER);

        cQuery.where(
                criteriaBuilder.equal(sl.get("fet"), folioElectronico)
        );

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(cQuery.select(sl));

        CatalogoCodigosPst catalogoCodigosPst = null;

        try {
            List<CatalogoCodigosPst> result = consulta.getResultList();
            //se agrega para buscar un codigo fet con los datos de uso, tipo y tipoConcecion
            if (!result.isEmpty()) {
                for (CatalogoCodigosPst catCodigoPst : result) {
                    if (Objects.nonNull(catCodigoPst.getTipo())) {
                        catalogoCodigosPst = catCodigoPst;
                        break;
                    }
                }
                if (Objects.isNull(catalogoCodigosPst)) {
                    catalogoCodigosPst = result.get(0);
                }
            }

            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Codigo PST encontrado: {}", catalogoCodigosPst);
            }
        } catch (NoResultException nre) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Codigo PST no encontrado.  folioElectronico {}", folioElectronico);
            }
        }

        return catalogoCodigosPst;
    }
    
    @Override
	@SuppressWarnings("unused")
    public CatalogoCodigosPst getCodigoByCodigo(BigDecimal codigo) {
        
		CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
		CriteriaQuery<CatalogoCodigosPst> cQuery = criteriaBuilder.createQuery(CatalogoCodigosPst.class);
		
		Root<CatalogoCodigosPst> sl = cQuery.from(CatalogoCodigosPst.class);
		Fetch<CatalogoCodigosPst, Proveedor> fetchRango = sl.fetch("pst", JoinType.INNER);
		
        cQuery.where(
        		criteriaBuilder.equal(sl.get("codigo"), codigo)
        );

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(cQuery.select(sl));

        CatalogoCodigosPst resultado = null;

        try {
                  List<CatalogoCodigosPst> resultList =consulta.getResultList();
                  if (Objects.nonNull(resultList) && !resultList.isEmpty()) {
                      resultado = resultList.get(0);
                      if (LOGGER.isDebugEnabled()) {
                          LOGGER.debug("Codigo PST encontrado: {}", resultado);
                      }
                  }

        	//resultado = consulta.getSingleResult();
        	//resultado.getPst();
        	if (LOGGER.isDebugEnabled()) {
        		LOGGER.debug("Codigo PST encontrado: {}", resultado);
            }
        } catch (NoResultException nre) {
            if (LOGGER.isDebugEnabled()) {
            	LOGGER.debug("Codigo PST no encontrado. codigo {}, tipoCodigo", codigo);
            }
        }

        return resultado;
    }


    @Override
    public CatalogoCodigosPst findCodigoByIdCodigo(Long idCodigo) {
        String query = "SELECT t FROM CatalogoCodigosPst t WHERE t.id = :idCodigo";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query, CatalogoCodigosPst.class);
        consulta.setParameter("idCodigo", idCodigo);
        LOGGER.info("Query=> " + consulta.toString());
        CatalogoCodigosPst catalogoCodigosPst = null;
        try{
            catalogoCodigosPst = consulta.getSingleResult();
        }catch (Exception e){
            LOGGER.debug(e.getMessage());
        }
        return catalogoCodigosPst;
    }

	@Override
	public List<CatalogoCodigosPst> getCodigoByFet(String fet) {
		String query = "SELECT t FROM CatalogoCodigosPst t WHERE t.fet = :fet AND t.concesionVigente = true";

        TypedQuery<CatalogoCodigosPst> consulta = getEntityManager().createQuery(query,
        		CatalogoCodigosPst.class);
        consulta.setParameter("fet", fet);
        LOGGER.info("Query=> " + consulta.toString());
        List<CatalogoCodigosPst> listado = consulta.getResultList();

        return listado;
	}


}

