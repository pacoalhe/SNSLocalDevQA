package mx.ift.sns.dao.mnc.implementation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Fetch;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.ParameterExpression;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.mnc.ISolicitudAsignacionMNCDao;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.AsignacionCodigoAsignadoMNC;
import mx.ift.sns.modelo.mnc.SolicitudAsignacionMNC;
import mx.ift.sns.modelo.mnc.asignacion.DetalleConsultaAsignacionMNC;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.modelo.oficios.Oficio;

/**
 * Implementación de los métodos para base de datos de Solicitudes de Asignación.
 */
@Named
public class SolicitudAsignacionMNCDaoImpl extends BaseDAO<SolicitudAsignacionMNC> implements ISolicitudAsignacionMNCDao {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudAsignacionMNCDaoImpl.class);
    
    @Override
    public SolicitudAsignacionMNC getSolicitudAsignacionById(BigDecimal pConsecutivo) {
        return getEntityManager().find(SolicitudAsignacionMNC.class, pConsecutivo);
    }

    @SuppressWarnings("unused")
    @Override
    public SolicitudAsignacionMNC getSolicitudAsignacionAndAsignacionesSolicitadasById(BigDecimal pConsecutivo) {

    	// Select SL From SolicitudAsignacionMNC
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudAsignacionMNC> cQuery = criteriaBuilder.createQuery(SolicitudAsignacionMNC.class);

        // Left Join
        Root<SolicitudAsignacionMNC> sl = cQuery.from(SolicitudAsignacionMNC.class);
		Fetch<SolicitudAsignacionMNC, AsignacionCodigoAsignadoMNC> joinAsigMNCSol = sl.fetch("asignacionesSolicitadas", JoinType.LEFT);
        Fetch<SolicitudAsignacionMNC, Oficio> fetchOfi = sl.fetch("oficios", JoinType.LEFT);
        Fetch<SolicitudAsignacionMNC, RangoSerieNng> fetchRango = sl.fetch("rangosMnc", JoinType.LEFT);
        
        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);

        TypedQuery<SolicitudAsignacionMNC> typedQuery = getEntityManager().createQuery(cQuery.select(sl));
        typedQuery.setParameter(idSol, pConsecutivo);

        // Distinct = true
        SolicitudAsignacionMNC solicitud = typedQuery.getSingleResult();
        getEntityManager().refresh(solicitud);
        
        return solicitud;
    }
    

	@SuppressWarnings("unchecked")
	@Override
    public List<DetalleConsultaAsignacionMNC> findAllSolicitudesAsignacion(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception {

		List<DetalleConsultaAsignacionMNC> listaResultado = new ArrayList<DetalleConsultaAsignacionMNC>();

		//1.- Obtenemos los filtros de búsqueda enviados desde el front
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudAsignacionMNC();

        //2.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de SOL_OFICIO)
        ArrayList<FiltroBusqueda> subFiltrosAsignacionOficio = pFiltrosSolicitud.getListaSubFiltrosAsignacionOficiosMNC();
        
        //3.- Definimos el query
        StringBuffer sbquery = new StringBuffer(" ");
        sbquery.append("SELECT msa.ID_SOL_SOLICITUD AS consecutivo, sl.ID_TRAMITE_CONTROL AS folioVE, cp.NOMBRE AS proveedor, ");
        sbquery.append("TO_CHAR(sl.FECHA_SOLICITUD,'DD/MM/YYYY') AS fechaSolicitud, sl.NUM_OFICIO_SOLICITANTE AS numOficio, ces.DESCRIPCION AS estatus, ");
        sbquery.append("CASE WHEN semafo.COLOR = 'V' THEN '/img/circulo_verde.png' ELSE CASE WHEN semafo.COLOR = 'R' THEN '/img/circulo_rojo.png' ELSE ");
        sbquery.append("CASE WHEN semafo.COLOR = 'A' THEN '/img/circulo_amarillo.png' ELSE '' END END END AS semaforo, ");
        sbquery.append("CASE WHEN ces.ID_ESTATUS_SOLICITUD = 'C' THEN 'false' ELSE 'true' END AS cancelarDisponible, ");
        sbquery.append("TO_CHAR(sl.FECHA_ASIGNACION,'DD/MM/YYYY') AS fechaAsignacion, ");
        sbquery.append("CASE WHEN COUNT(seltipoof.TIPO_OFICIO) > 1 THEN 'multiple' ELSE ");
        sbquery.append("LISTAGG(seltipoof.TIPO_OFICIO, ',') WITHIN GROUP (ORDER BY seltipoof.TIPO_OFICIO) END AS TIPO_OFICIO, ");
        sbquery.append("TO_CHAR(sl.FECHA_PREVENCION,'DD/MM/YYY'), TO_CHAR(sl.FECHA_RESPUESTA_PREVENCION,'DD/MM/YYY'), TO_CHAR(sl.FECHA_SOLICITUD_PRORROGA,'DD/MM/YYY'), ");
        sbquery.append("TO_CHAR(sl.FECHA_RESPUESTA_PRORROGA,'DD/MM/YYY'), TO_CHAR(sl.FECHA_DESISTIMIENTO,'DD/MM/YYY'), TO_CHAR(sl.FECHA_NEGATIVA,'DD/MM/YYY') ");
        sbquery.append("FROM MNC_SOLICITUD_ASIGNACION msa ");
        sbquery.append("INNER JOIN SOL_SOLICITUD sl ON msa.ID_SOL_SOLICITUD = sl.ID_SOL_SOLICITUD ");
        sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = sl.ID_PST_SOLICITANTE ");
        sbquery.append("INNER JOIN CAT_ESTATUS_SOLICITUD ces ON ces.ID_ESTATUS_SOLICITUD = sl.ID_ESTADO_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN PROC_CALCULO_SOLICITUD_SEMAFORO semafo ON semafo.ID_PROC_CALCULO_SEMAFORO = sl.ID_PROC_CALCULO_SEMAFORO ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT so.ID_SOL, ctd.DESCRIPCION AS TIPO_OFICIO ");
        sbquery.append("FROM SOL_OFICIO so ");
        sbquery.append("INNER JOIN CAT_TIPO_DESTINATARIO ctd ON so.ID_TIPO_DESTINATARIO = ctd.ID_TIPO_DESTINATARIO ");
        sbquery.append("WHERE ctd.ES_FILTRO_BUSQUEDA = 1 ");
        sbquery.append("GROUP BY so.ID_SOL, ctd.DESCRIPCION ");
        sbquery.append(") seltipoof ON msa.ID_SOL_SOLICITUD = seltipoof.ID_SOL ");

        //3.1.- Este join unicamente se utiliza si hay filtros hacia la tabla de SOL_OFICIOS donde se guardan los oficios generados
        if (!subFiltrosAsignacionOficio.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT so.ID_SOL ");
        	sbquery.append("FROM SOL_OFICIO so ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltrosAsignacionOficio) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY so.ID_SOL");
        	sbquery.append(") so ON so.ID_SOL = msa.ID_SOL_SOLICITUD ");
        }

        //3.2.- Validaciones para el WHERE
        sbquery.append("WHERE 1 = 1 ");
        sbquery.append("AND sl.ID_ESTADO_SOLICITUD NOT IN ('I','X') ");
        for (FiltroBusqueda filtroBusqueda : filtros) {
        	sbquery.append(this.obtenerDefinicionValidacionQuey(filtroBusqueda));
		}
        
        //3.3.- Group by
        sbquery.append("GROUP BY msa.ID_SOL_SOLICITUD, sl.ID_TRAMITE_CONTROL, cp.NOMBRE, sl.FECHA_SOLICITUD, ");
        sbquery.append("sl.NUM_OFICIO_SOLICITANTE, ces.DESCRIPCION, sl.FECHA_ASIGNACION, semafo.COLOR, ces.ID_ESTATUS_SOLICITUD, ");
        sbquery.append("sl.FECHA_PREVENCION, sl.FECHA_RESPUESTA_PREVENCION, sl.FECHA_SOLICITUD_PRORROGA, sl.FECHA_RESPUESTA_PRORROGA, sl.FECHA_DESISTIMIENTO, sl.FECHA_NEGATIVA ");

        //3.4.- Paginación
        if (pFiltrosSolicitud.isUsarPaginacion()) {
        	sbquery.append(" OFFSET "+ pFiltrosSolicitud.getNumeroPagina()+" ROWS FETCH NEXT "+pFiltrosSolicitud.getResultadosPagina()+" ROWS ONLY ");
        }

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY solicitudes asignacion MNC: " + sbquery.toString());
        }

        //4.- Generamos consulta
        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	//5.- Transformamos el resultado a objetos DetalleConsultaAsignacionMNC
    	try {
	        for (Object[] fila : lista) {

	        	DetalleConsultaAsignacionMNC registro = new DetalleConsultaAsignacionMNC();
	        	registro.setConsecutivo(fila[0].toString());
	        	registro.setFolioVE(fila[1] != null ? fila[1].toString() : "");
	        	registro.setProveedor(fila[2].toString());
	        	registro.setFechaSolicitud(fila[3].toString());
	        	registro.setNumOficio(fila[4] != null ? fila[4].toString() : "");
	        	registro.setEstatus(fila[5].toString());
	        	registro.setSemaforo(fila[6] != null ? fila[6].toString() : "");
	        	registro.setCancelarDisponible(new Boolean(fila[7].toString()));
	        	registro.setFechaAsignacion(fila[8] != null ? fila[8].toString() : "");
	        	registro.setTipoOficio(fila[9] != null ? fila[9].toString() : "");
	        	registro.setFechaPrevencion(fila[10] != null ? fila[10].toString() : "");
	        	registro.setFechaRespuestaPrevencion(fila[11] != null ? fila[11].toString() : "");
	        	registro.setFechaSolicitudProrroga(fila[12] != null ? fila[12].toString() : "");
	        	registro.setFechaRespuestaSolicitudProrroga(fila[13] != null ? fila[13].toString() : "");
	        	registro.setFechaDesistimiento(fila[14] != null ? fila[14].toString() : "");
	        	registro.setFechaNegativa(fila[15] != null ? fila[15].toString() : "");

	        	listaResultado.add(registro);
	        }
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a objetos DetalleConsultaAsignacionMNC en el metodo findAllSolicitudesAsignacion",e);
        }
        
        return listaResultado;
	}

	@Override
    public int findAllSolicitudesAsignacionCount(FiltroBusquedaSolicitudesMNC pFiltrosSolicitud) throws Exception {
		
		//1.- Obtenemos los filtros de búsqueda enviados desde el front
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudAsignacionMNC();

        //2.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de SOL_OFICIO)
        ArrayList<FiltroBusqueda> subFiltrosAsignacionOficio = pFiltrosSolicitud.getListaSubFiltrosAsignacionOficiosMNC();

		//3.- Definimos el query
        StringBuffer sbquery = new StringBuffer(" ");
        sbquery.append("SELECT count(msa.ID_SOL_SOLICITUD) ");
        sbquery.append("FROM MNC_SOLICITUD_ASIGNACION msa ");
        sbquery.append("INNER JOIN SOL_SOLICITUD sl ON msa.ID_SOL_SOLICITUD = sl.ID_SOL_SOLICITUD ");
        sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = sl.ID_PST_SOLICITANTE ");
        sbquery.append("INNER JOIN CAT_ESTATUS_SOLICITUD ces ON ces.ID_ESTATUS_SOLICITUD = sl.ID_ESTADO_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN PROC_CALCULO_SOLICITUD_SEMAFORO semafo ON semafo.ID_PROC_CALCULO_SEMAFORO = sl.ID_PROC_CALCULO_SEMAFORO ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT so.ID_SOL, ctd.DESCRIPCION AS TIPO_OFICIO ");
        sbquery.append("FROM SOL_OFICIO so ");
        sbquery.append("INNER JOIN CAT_TIPO_DESTINATARIO ctd ON so.ID_TIPO_DESTINATARIO = ctd.ID_TIPO_DESTINATARIO ");
        sbquery.append("WHERE ctd.ES_FILTRO_BUSQUEDA = 1 ");
        sbquery.append("GROUP BY so.ID_SOL, ctd.DESCRIPCION ");
        sbquery.append(") seltipoof ON msa.ID_SOL_SOLICITUD = seltipoof.ID_SOL ");
 
        //3.1.- Este join unicamente se utiliza si hay filtros hacia la tabla de SOL_OFICIOS donde se guardan los oficios generados
        if (!subFiltrosAsignacionOficio.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT so.ID_SOL ");
        	sbquery.append("FROM SOL_OFICIO so ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltrosAsignacionOficio) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY so.ID_SOL");
        	sbquery.append(") so ON so.ID_SOL = msa.ID_SOL_SOLICITUD ");
        }
        
        //3.2.- Validaciones para el WHERE
        sbquery.append("WHERE 1 = 1 ");
        sbquery.append("AND sl.ID_ESTADO_SOLICITUD NOT IN ('I','X') ");
        for (FiltroBusqueda filtroBusqueda : filtros) {
        	sbquery.append(this.obtenerDefinicionValidacionQuey(filtroBusqueda));
		}
        
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY COUNT solicitudes asignacion MNC: " + sbquery.toString());
        }

        //4.- Generamos consulta
        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
        
        return ((BigDecimal) tquery.getSingleResult()).intValue();
	}

	/**
	 * Método para generar la parte de los "AND" en el "WHERE" a partir del filtro
	 * que se manda en la pantalla
	 * 
	 * @param filtroBusqueda: Objeto con la información del filtro
	 * @return cadena con el "AND" generada
	 */
	private String obtenerDefinicionValidacionQuey(FiltroBusqueda filtroBusqueda) {
		
		StringBuffer sbqueryAND = new StringBuffer(" ");

		//1.- Definicion del AND con su campo y prefijo
		if (!filtroBusqueda.isFechaHasta()) {
			
			sbqueryAND.append("AND ");
			
			if (!filtroBusqueda.isToDate()) {
				sbqueryAND.append(filtroBusqueda.getPrefijo());
				sbqueryAND.append(".");
				sbqueryAND.append(filtroBusqueda.getCampo());
			} else {
				sbqueryAND.append("TO_DATE(");
				sbqueryAND.append(filtroBusqueda.getPrefijo());
				sbqueryAND.append(".");
				sbqueryAND.append(filtroBusqueda.getCampo());
				sbqueryAND.append(", 'DD/MM/YYYY') ");
			}
    	}

		//2.- Definición de la parte con la que se iguala el AND (a partir del '=' )
		if (filtroBusqueda.getClase().equals(String.class)) {
			sbqueryAND.append(" = '" + filtroBusqueda.getValor() + "' ");
		} else if (filtroBusqueda.getClase().equals(java.util.Date.class)) {

			if (filtroBusqueda.isFechaDesde()) {
				sbqueryAND.append(" BETWEEN TO_DATE('" + filtroBusqueda.getValor() + "', 'DD/MM/YYYY') AND ");
			} else	if (filtroBusqueda.isFechaHasta()) {
				sbqueryAND.append(" TO_DATE('" + filtroBusqueda.getValor() + "', 'DD/MM/YYYY') ");
			} else {
				sbqueryAND.append(" = TO_DATE('" + filtroBusqueda.getValor() + "', 'DD/MM/YYYY') ");
			}

		} else if (filtroBusqueda.getClase().equals(Integer.class)) {
			sbqueryAND.append(" = " + filtroBusqueda.getValor() + " ");
		}
		
		return sbqueryAND.toString();
	}
}
