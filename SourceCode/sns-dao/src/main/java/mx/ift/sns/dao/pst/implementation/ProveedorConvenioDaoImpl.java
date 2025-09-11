package mx.ift.sns.dao.pst.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.ParameterExpression;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.pst.IProveedorConvenioDao;
import mx.ift.sns.modelo.pst.EstadoConvenio;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.pst.ProveedorConvenio;
import mx.ift.sns.modelo.pst.TipoRed;
import mx.ift.sns.modelo.pst.dto.DTOConcesionarioRedistribucion;
import mx.ift.sns.modelo.pst.dto.DTOIdoRedistribucion;

/**
 * Implementación de los métodos para base de datos de convenios de proveedor.
 */
@Named
public class ProveedorConvenioDaoImpl extends BaseDAO<ProveedorConvenio> implements IProveedorConvenioDao {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ProveedorConvenioDaoImpl.class);

    @Override
    public ProveedorConvenio getConvenioById(BigDecimal pId) {
        return getEntityManager().find(ProveedorConvenio.class, pId);
    }

    @Override
    public List<ProveedorConvenio> findAllConveniosByProveedor(BigDecimal pCodPstComercializador) {

        String query = "SELECT p FROM ProveedorConvenio p WHERE p.proveedorConvenio.id =:codPst";

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + query);
        }

        Query consulta = getEntityManager().createQuery(query);
        consulta.setParameter("codPst", pCodPstComercializador);

        @SuppressWarnings("unchecked")
        List<ProveedorConvenio> resultado = consulta.getResultList();
        return resultado;
    }

    @Override
    public List<ProveedorConvenio> findAllConveniosByProveedor(Proveedor pComercializador, TipoRed pTipoRedConvenio) {

        // CriteriaQuery
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<ProveedorConvenio> cQuery = cb.createQuery(ProveedorConvenio.class);
        Root<ProveedorConvenio> pc = cQuery.from(ProveedorConvenio.class);

        // Parámetros comúnes
        ParameterExpression<Proveedor> pstComer = cb.parameter(Proveedor.class);
        ParameterExpression<EstadoConvenio> statusActivo = cb.parameter(EstadoConvenio.class);

        // Estatus Convenio Activo
        EstadoConvenio ecActivo = new EstadoConvenio();
        ecActivo.setCdg(EstadoConvenio.VIGENTE);

        TypedQuery<ProveedorConvenio> tQuery = null;
        if (pTipoRedConvenio.getCdg().equals(TipoRed.AMBAS)) {
            cQuery.where(
                    cb.equal(pc.get("proveedorConvenio"), pstComer),
                    cb.and(cb.equal(pc.get("estatus"), statusActivo)));

            tQuery = getEntityManager().createQuery(cQuery.select(pc));
            tQuery.setParameter(pstComer, pComercializador);
            tQuery.setParameter(statusActivo, ecActivo);

        } else {
            // Parámetros
            ParameterExpression<TipoRed> tipoRedPst = cb.parameter(TipoRed.class);
            ParameterExpression<TipoRed> tipoRedAmbas = cb.parameter(TipoRed.class);

            cQuery.where(
                    cb.equal(pc.get("proveedorConvenio"), pstComer),
                    cb.and(cb.equal(pc.get("estatus"), statusActivo)),
                    cb.and(cb.or(
                            cb.equal(pc.get("tipoRed"), tipoRedPst),
                            cb.equal(pc.get("tipoRed"), tipoRedAmbas))));

            // Tipo de Red Ambas
            TipoRed trAmbas = new TipoRed();
            trAmbas.setCdg(TipoRed.AMBAS);

            tQuery = getEntityManager().createQuery(cQuery.select(pc));
            tQuery.setParameter(tipoRedPst, pTipoRedConvenio);
            tQuery.setParameter(tipoRedAmbas, trAmbas);
            tQuery.setParameter(pstComer, pComercializador);
            tQuery.setParameter(statusActivo, ecActivo);
        }

        List<ProveedorConvenio> list = tQuery.getResultList();

        // if (LOGGER.isDebugEnabled()) {
        // // Específico para EclipseLink. Hay que habilitar la dependencia con la libería en el POM
        // String sqlString = tQuery.unwrap(org.eclipse.persistence.jpa.JpaQuery.class).getDatabaseQuery()
        // .getSQLString();
        // LOGGER.debug("Criteria SqlString: " + sqlString);
        // }

        return list;
    }

    @Override
    public List<Proveedor> findAllConcesionariosByComercializador(TipoRed tipoRed, Proveedor comercializador) {

        StringBuffer sbQuery = new StringBuffer();
        sbQuery.append("SELECT DISTINCT(p.proveedorConcesionario) FROM ProveedorConvenio p ");
        sbQuery.append("WHERE p.proveedorConvenio = :comercializador AND p.proveedorConcesionario.ido IS NOT NULL ");
        sbQuery.append("AND p.proveedorConcesionario <> p.proveedorConvenio ");

        // Control TipoRed 'Ambas'
        if (!tipoRed.getCdg().equals(TipoRed.AMBAS)) {
            sbQuery.append("AND (p.tipoRed = :tipoRed OR p.tipoRed.cdg = :ambas) ");
        } else {
            sbQuery.append("AND p.tipoRed = :tipoRed");
        }

        sbQuery.append("ORDER BY p.proveedorConcesionario.nombre");

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Buscando Concesionarios para el Comercializador {} con para tipo de red {}",
                    comercializador.getNombreCorto(), tipoRed.getDescripcion());
        }

        TypedQuery<Proveedor> tQuery = getEntityManager().createQuery(sbQuery.toString(), Proveedor.class);
        tQuery.setParameter("comercializador", comercializador);
        tQuery.setParameter("tipoRed", tipoRed);
        if (!tipoRed.getCdg().equals(TipoRed.AMBAS)) {
            tQuery.setParameter("ambas", TipoRed.AMBAS);
        }

        List<Proveedor> resultado = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Concesionarios encontrados: {}", resultado.size());
        }

        return resultado;
    }

    @Override
    public boolean existConvenio(Proveedor concesionario, Proveedor comercializador) {

        String query = "SELECT p.proveedorConcesionario FROM ProveedorConvenio p "
                + "WHERE p.proveedorConvenio = :comercializador AND p.proveedorConcesionario = :concesionario";

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + query);
        }

        Query consulta = getEntityManager().createQuery(query);
        consulta.setParameter("comercializador", comercializador);
        consulta.setParameter("concesionario", concesionario);

        @SuppressWarnings("unchecked")
        List<Proveedor> resultado = consulta.getResultList();

        if (resultado.isEmpty()) {
            return false;
        } else {
            return true;
        }
    }

    @Override
    public boolean existeConcesionarioConvenioConBcd(Proveedor proveedor) {

        StringBuffer sbquery = new StringBuffer("SELECT count(1) FROM ProveedorConvenio c ");
        sbquery.append("WHERE c.proveedorConcesionario.bcd IS NOT NULL AND c.proveedorConvenio = :proveedor");

        TypedQuery<Long> tQuery = getEntityManager().createQuery(sbquery.toString(), Long.class);
        tQuery.setParameter("proveedor", proveedor);

        Long resultado = tQuery.getSingleResult();

        return (resultado != null && resultado > 0);
    }

    @Override
    public List<Proveedor> findAllConcesonarioConvenioNng(Proveedor proveedor) {
        StringBuffer sbquery = new StringBuffer("SELECT DISTINCT(c.proveedorConcesionario) FROM ProveedorConvenio c ");
        sbquery.append("WHERE c.proveedorConcesionario.bcd IS NOT NULL AND c.proveedorConvenio = :proveedor ");
        sbquery.append("AND c.proveedorConcesionario <> :proveedor");

        TypedQuery<Proveedor> tQuery = getEntityManager().createQuery(sbquery.toString(), Proveedor.class);
        tQuery.setParameter("proveedor", proveedor);

        return tQuery.getResultList();

    }

    @Override
    public ProveedorConvenio saveOrUpdateProveedorConvenio(ProveedorConvenio entity) {
        return this.saveOrUpdate(entity);
    }

    @Override
    @SuppressWarnings("unchecked")
	public List<DTOConcesionarioRedistribucion> findAllConcesionariosParaRedistribucionNn(BigDecimal idPstConvenio) {

    	List<DTOConcesionarioRedistribucion> listaConcesionarios = new ArrayList<DTOConcesionarioRedistribucion>();

    	StringBuffer sbquery = new StringBuffer("");
    	sbquery.append("SELECT NOMBRE, ID_PST_CONCESIONARIO, ");
    	sbquery.append("CASE WHEN REGEXP_LIKE(LISTA_REDES, 'A') OR (REGEXP_LIKE(LISTA_REDES, 'M') AND REGEXP_LIKE(LISTA_REDES, 'F')) THEN 'A' ");
    	sbquery.append("     WHEN REGEXP_LIKE(LISTA_REDES, 'M') THEN 'M' ");
    	sbquery.append("     WHEN REGEXP_LIKE(LISTA_REDES, 'F') THEN 'F' ELSE '' END AS TIPO_RED_CONVENIO ");
    	sbquery.append("FROM ( ");
    	sbquery.append(" SELECT cp.NOMBRE, pc.ID_PST_CONCESIONARIO, LISTAGG(DISTINCT pc.ID_TIPO_RED, ',') AS LISTA_REDES ");
    	sbquery.append(" FROM PST_CONVENIO pc ");
    	sbquery.append(" INNER JOIN CAT_PST cp ON cp.ID_PST = pc.ID_PST_CONCESIONARIO ");
    	sbquery.append(" WHERE 1=1 ");
    	sbquery.append(" AND pc.ID_ESTATUS_CONVENIO = 'V' ");
    	sbquery.append(" AND pc.ID_PST_CONVENIO != pc.ID_PST_CONCESIONARIO ");
    	sbquery.append(" AND pc.ID_PST_CONVENIO = ").append(idPstConvenio);
    	sbquery.append(" GROUP BY cp.NOMBRE, pc.ID_PST_CONCESIONARIO ");
    	sbquery.append(")conv ");
    	sbquery.append("ORDER BY NOMBRE ");

    	if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY obtener concesionarios para redistribucion: " + sbquery.toString());
        }

    	Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {
	        for (Object[] fila : lista) {

	        	DTOConcesionarioRedistribucion registro = new DTOConcesionarioRedistribucion();
	        	registro.setNombre(fila[0].toString());
	        	registro.setIdPst(new BigDecimal(fila[1].toString()));
	        	registro.setTipoRedConvenio(fila[2].toString());

	        	listaConcesionarios.add(registro);
	        }
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a objetos " +
        				"DTOConcesionarioRedistribucion en el metodo findAllConcesionariosParaRedistribucionNn",e);
        }

        return listaConcesionarios;
    }

    @Override
    @SuppressWarnings("unchecked")
	public List<DTOIdoRedistribucion> findAllIdoConcesionariosParaRedistribucionNn(BigDecimal idPstConvenio, BigDecimal idPstConcesionario) {

    	List<DTOIdoRedistribucion> listaConcesionarios = new ArrayList<DTOIdoRedistribucion>();

    	StringBuffer sbquery = new StringBuffer("");
    	sbquery.append("SELECT ID_CODIGO_PST_CONCESIONARIO, IDO, ");
    	sbquery.append("CASE WHEN REGEXP_LIKE(LISTA_REDES, 'A') OR (REGEXP_LIKE(LISTA_REDES, 'M') AND REGEXP_LIKE(LISTA_REDES, 'F')) THEN 'A' ");
    	sbquery.append("WHEN REGEXP_LIKE(LISTA_REDES, 'M') THEN 'M' ");
    	sbquery.append("WHEN REGEXP_LIKE(LISTA_REDES, 'F') THEN 'F' ELSE '' END AS TIPO_RED_CONVENIO ");
    	sbquery.append("FROM ( ");
    	sbquery.append("   SELECT pc.ID_CODIGO_PST_CONCESIONARIO, ccp.CODIGO AS IDO, LISTAGG(DISTINCT pc.ID_TIPO_RED, ',') AS LISTA_REDES ");
    	sbquery.append("   FROM PST_CONVENIO pc ");
    	sbquery.append("   INNER JOIN CAT_PST cp ON cp.ID_PST = pc.ID_PST_CONCESIONARIO ");
    	sbquery.append("   INNER JOIN CAT_CODIGOS_PST ccp ON ccp.ID_PST = pc.ID_PST_CONCESIONARIO AND ccp.ID_CODIGO_PST = pc.ID_CODIGO_PST_CONCESIONARIO AND ccp.ID_TIPO_CODIGO = 1 ");
    	sbquery.append("   WHERE 1=1 ");
    	sbquery.append("   AND pc.ID_ESTATUS_CONVENIO = 'V' ");
    	sbquery.append("   AND pc.ID_PST_CONVENIO != pc.ID_PST_CONCESIONARIO ");
    	sbquery.append("   AND pc.ID_PST_CONVENIO = ").append(idPstConvenio);
    	sbquery.append("   AND pc.ID_PST_CONCESIONARIO = ").append(idPstConcesionario);
    	sbquery.append("   GROUP BY pc.ID_CODIGO_PST_CONCESIONARIO, ccp.CODIGO ");
    	sbquery.append("   ORDER BY ccp.CODIGO ");
    	sbquery.append(")conv ");
    	sbquery.append("ORDER BY IDO ");


    	if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY obtener IDO´s concesionario para redistribucion: " + sbquery.toString());
        }

    	Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {
	        for (Object[] fila : lista) {

	        	DTOIdoRedistribucion registro = new DTOIdoRedistribucion();
	        	registro.setIdCodigoPst(new BigDecimal(fila[0].toString()));
	        	registro.setIdoConcesionario(new Integer(fila[1].toString()));
	        	registro.setTipoRedConvenio(fila[2].toString());

	        	listaConcesionarios.add(registro);
	        }
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a objetos " +
        				"DTOIdoRedistribucion en el metodo findAllIdoConcesionariosParaRedistribucionNn",e);
        }

        return listaConcesionarios;
    }

    @Override
    @SuppressWarnings("unchecked")
	public List<DTOConcesionarioRedistribucion> findAllConcesionariosParaRedistribucionNng(BigDecimal idPstConvenio) {

    	List<DTOConcesionarioRedistribucion> listaConcesionarios = new ArrayList<DTOConcesionarioRedistribucion>();

    	StringBuffer sbquery = new StringBuffer("");
    	sbquery.append("SELECT cp.NOMBRE, pc.ID_PST_CONCESIONARIO ");
    	sbquery.append("FROM PST_CONVENIO pc ");
    	sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = pc.ID_PST_CONCESIONARIO ");
    	sbquery.append("WHERE 1=1 ");
    	sbquery.append("AND pc.ID_ESTATUS_CONVENIO = 'V' ");
    	sbquery.append("AND pc.ID_PST_CONVENIO != pc.ID_PST_CONCESIONARIO ");
    	sbquery.append("AND pc.ID_PST_CONVENIO = ").append(idPstConvenio).append(" ");
    	sbquery.append("GROUP BY cp.NOMBRE, pc.ID_PST_CONCESIONARIO ");
    	sbquery.append("ORDER BY NOMBRE  ");


    	if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY obtener concesionarios para redistribucion en NNG: " + sbquery.toString());
        }

    	Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {
	        for (Object[] fila : lista) {

	        	DTOConcesionarioRedistribucion registro = new DTOConcesionarioRedistribucion();
	        	registro.setNombre(fila[0].toString());
	        	registro.setIdPst(new BigDecimal(fila[1].toString()));

	        	listaConcesionarios.add(registro);
	        }
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a objetos " +
        				"DTOConcesionarioRedistribucion en el metodo findAllConcesionariosParaRedistribucionNn",e);
        }

        return listaConcesionarios;
    }

    @Override
    @SuppressWarnings("unchecked")
	public List<DTOIdoRedistribucion> findAllIdoConcesionariosParaRedistribucionNng(BigDecimal idPstConvenio, BigDecimal idPstConcesionario) {

    	List<DTOIdoRedistribucion> listaConcesionarios = new ArrayList<DTOIdoRedistribucion>();

    	StringBuffer sbquery = new StringBuffer("");
    	sbquery.append("SELECT pc.ID_CODIGO_PST_CONCESIONARIO, ccp.CODIGO AS IDO ");
    	sbquery.append("FROM PST_CONVENIO pc ");
    	sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = pc.ID_PST_CONCESIONARIO ");
    	sbquery.append("INNER JOIN CAT_CODIGOS_PST ccp ON ccp.ID_PST = pc.ID_PST_CONCESIONARIO AND ccp.ID_CODIGO_PST = pc.ID_CODIGO_PST_CONCESIONARIO AND ccp.ID_TIPO_CODIGO = 1 ");
    	sbquery.append("WHERE 1=1 ");
    	sbquery.append("AND pc.ID_ESTATUS_CONVENIO = 'V' ");
    	sbquery.append("AND pc.ID_PST_CONVENIO != pc.ID_PST_CONCESIONARIO ");
    	sbquery.append("AND pc.ID_PST_CONVENIO = ").append(idPstConvenio).append(" ");
    	sbquery.append("AND pc.ID_PST_CONCESIONARIO = ").append(idPstConcesionario).append(" ");
    	sbquery.append("GROUP BY pc.ID_CODIGO_PST_CONCESIONARIO, ccp.CODIGO ");
    	sbquery.append("ORDER BY ccp.CODIGO ");


    	if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY obtener IDO´s concesionario para redistribucion: " + sbquery.toString());
        }

    	Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {
	        for (Object[] fila : lista) {

	        	DTOIdoRedistribucion registro = new DTOIdoRedistribucion();
	        	registro.setIdCodigoPst(new BigDecimal(fila[0].toString()));
	        	registro.setIdoConcesionario(new Integer(fila[1].toString()));

	        	listaConcesionarios.add(registro);
	        }
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a objetos " +
        				"DTOIdoRedistribucion en el metodo findAllIdoConcesionariosParaRedistribucionNn",e);
        }

        return listaConcesionarios;
    }

	@Override
	@SuppressWarnings("unchecked")
    public List<ProveedorConvenio> findConveniosByComercializadorAndConcesionario(Proveedor concesionario, Proveedor comercializador) {

        String query = "SELECT p FROM ProveedorConvenio p " +
        			   "WHERE p.proveedorConvenio = :comercializador " +
        			   "AND p.proveedorConcesionario = :concesionario " +
        			   "AND p.estatus.cdg = 'V' ";

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + query);
        }

        Query consulta = getEntityManager().createQuery(query);
        consulta.setParameter("comercializador", comercializador);
        consulta.setParameter("concesionario", concesionario);

        return consulta.getResultList();
    }
	
	@Override
	@SuppressWarnings("unchecked")
    public List<ProveedorConvenio> findConveniosH3120(Proveedor solicitante) {

        String query = "SELECT p FROM ProveedorConvenio p " +
        			   "WHERE p.proveedorConvenio = :solicitante "  +
        			   "AND p.estatus.cdg = 'V' ";

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Query: " + query);
        }

        Query consulta = getEntityManager().createQuery(query);
        consulta.setParameter("solicitante", solicitante);

        return consulta.getResultList();
    }

}
