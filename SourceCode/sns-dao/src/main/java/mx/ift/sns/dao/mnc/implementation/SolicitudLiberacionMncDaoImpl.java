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
import mx.ift.sns.dao.mnc.ISolicitudLiberacionMncDao;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesMNC;
import mx.ift.sns.modelo.mnc.LiberacionSolicitadaMnc;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.mnc.SolicitudLiberacionMnc;
import mx.ift.sns.modelo.mnc.liberacion.DetalleConsultaLiberacionMNC;
import mx.ift.sns.modelo.oficios.Oficio;

/**
 * Implementación del DAO de SolicitudLiberacionMnc que apoya en la consulta de base de datos de los MNC.
 * @author MAVO
 * @since 19 de septiembre de 2023
 * @version 1.0
 */
@Named
public class SolicitudLiberacionMncDaoImpl extends BaseDAO<SolicitudLiberacionMnc> implements ISolicitudLiberacionMncDao {

	/** Logger de la clase. */
    private static final Logger log = LoggerFactory.getLogger(SolicitudLiberacionMncDaoImpl.class);

    @Override
	public SolicitudLiberacionMnc getSolicitudLiberacionById(BigDecimal pConsecutivo) {
		return getEntityManager().find(SolicitudLiberacionMnc.class,pConsecutivo);
	}
    
	@SuppressWarnings("unchecked")
	@Override
    public List<DetalleConsultaLiberacionMNC> getListSolicitudesLiberacionMnc(FiltroBusquedaSolicitudesMNC filtros)throws Exception{
    	
		List<DetalleConsultaLiberacionMNC> listaResultado = new ArrayList<DetalleConsultaLiberacionMNC>();

		//1.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de MNC_SOLICITUD_CESION)
        ArrayList<FiltroBusqueda> qfiltros = filtros.getListaFiltrosSolicitudLiberacionMNC();
        
        //2.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de MNC_CESION_SOLICITADA)
        ArrayList<FiltroBusqueda> subFiltros = filtros.getListaSubFiltrosLiberacionSolicitadaMNC();

        //3.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de SOL_OFICIO)
        ArrayList<FiltroBusqueda> subFiltrosOficio = filtros.getListaSubFiltrosLiberacionOficiosMNC();
        
        //4.- Definimos el query
        StringBuffer sbquery = new StringBuffer(" ");
        sbquery.append("SELECT msl.ID_SOL_SOLICITUD AS consecutivo, sl.ID_TRAMITE_CONTROL AS folioVE, cp.NOMBRE AS cedente,  ");
        sbquery.append("TO_CHAR(sl.FECHA_SOLICITUD,'DD/MM/YYYY') AS fechaSolicitud, sl.NUM_OFICIO_SOLICITANTE AS numOficio,  ");
        sbquery.append("ces.DESCRIPCION AS estatus, ces.ID_ESTATUS_SOLICITUD AS idEstatus,  ");
        sbquery.append("CASE WHEN COUNT(selfechimpl.FECHA_IMPLEMENTACION) > 1 THEN 'multiple' ELSE ");
        sbquery.append("LISTAGG(selfechimpl.FECHA_IMPLEMENTACION, ',') WITHIN GROUP (ORDER BY selfechimpl.FECHA_IMPLEMENTACION) END AS fecha_implementacion, ");
        sbquery.append("TO_CHAR(sl.FECHA_ASIGNACION,'DD/MM/YYYY') AS fechaAsignacion, ");
        sbquery.append("CASE WHEN semafo.COLOR = 'V' THEN '/img/circulo_verde.png' ELSE CASE WHEN semafo.COLOR = 'R' THEN '/img/circulo_rojo.png' ELSE ");
        sbquery.append("CASE WHEN semafo.COLOR = 'A' THEN '/img/circulo_amarillo.png' ELSE '' END END END AS semaforo, ");
        sbquery.append("CASE WHEN ces.ID_ESTATUS_SOLICITUD = 'C' THEN 'false' ELSE 'true' END AS cancelarDisponible, ");
        sbquery.append("CASE WHEN COUNT(seltipoof.TIPO_OFICIO) > 1 THEN 'multiple' ELSE ");
        sbquery.append("LISTAGG(seltipoof.TIPO_OFICIO, ',') WITHIN GROUP (ORDER BY seltipoof.TIPO_OFICIO) END AS TIPO_OFICIO, ");
        sbquery.append("TO_CHAR(sl.FECHA_PREVENCION,'DD/MM/YYY'), TO_CHAR(sl.FECHA_RESPUESTA_PREVENCION,'DD/MM/YYY'), TO_CHAR(sl.FECHA_SOLICITUD_PRORROGA,'DD/MM/YYY'), ");
        sbquery.append("TO_CHAR(sl.FECHA_RESPUESTA_PRORROGA,'DD/MM/YYY'), TO_CHAR(sl.FECHA_DESISTIMIENTO,'DD/MM/YYY'), TO_CHAR(sl.FECHA_NEGATIVA,'DD/MM/YYY') ");
        sbquery.append("FROM MNC_SOLICITUD_LIBERACION msl ");
        sbquery.append("INNER JOIN SOL_SOLICITUD sl ON msl.ID_SOL_SOLICITUD = sl.ID_SOL_SOLICITUD ");
        sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = sl.ID_PST_SOLICITANTE ");
        sbquery.append("INNER JOIN CAT_ESTATUS_SOLICITUD ces ON ces.ID_ESTATUS_SOLICITUD = sl.ID_ESTADO_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN PROC_CALCULO_SOLICITUD_SEMAFORO semafo ON semafo.ID_PROC_CALCULO_SEMAFORO = sl.ID_PROC_CALCULO_SEMAFORO ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT mls.ID_SOL_SOLICITUD, TO_CHAR(mls.FECHA_IMPLEMENTACION,'DD/MM/YYYY') AS FECHA_IMPLEMENTACION ");
        sbquery.append("FROM MNC_LIBERACION_SOLICITADA mls ");
        sbquery.append("GROUP BY mls.ID_SOL_SOLICITUD, mls.FECHA_IMPLEMENTACION ");
        sbquery.append(") selfechimpl ON msl.ID_SOL_SOLICITUD = selfechimpl.ID_SOL_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT so.ID_SOL, ctd.DESCRIPCION AS TIPO_OFICIO ");
        sbquery.append("FROM SOL_OFICIO so ");
        sbquery.append("INNER JOIN CAT_TIPO_DESTINATARIO ctd ON so.ID_TIPO_DESTINATARIO = ctd.ID_TIPO_DESTINATARIO ");
        sbquery.append("WHERE ctd.ES_FILTRO_BUSQUEDA = 1 ");
        sbquery.append("GROUP BY so.ID_SOL, ctd.DESCRIPCION ");
        sbquery.append(") seltipoof ON msl.ID_SOL_SOLICITUD = seltipoof.ID_SOL ");
        //4.1.- Este join unicamente se utiliza si hay filtros hacia la tabla de MNC_LIBERACION_SOLICITADA donde se guardan los códigos
        if (!subFiltros.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT mls.ID_SOL_SOLICITUD ");
        	sbquery.append("FROM MNC_LIBERACION_SOLICITADA mls ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltros) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        
        	sbquery.append("GROUP BY mls.ID_SOL_SOLICITUD");
        	sbquery.append(") mls ON mls.ID_SOL_SOLICITUD = msl.ID_SOL_SOLICITUD ");
        }
        //4.2.- Este join unicamente se utiliza si hay filtros hacia la tabla de SOL_OFICIOS donde se guardan los oficios generados
        if (!subFiltrosOficio.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT so.ID_SOL ");
        	sbquery.append("FROM SOL_OFICIO so ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltrosOficio) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY so.ID_SOL");
        	sbquery.append(") so ON so.ID_SOL = msl.ID_SOL_SOLICITUD ");
        }
        
        //4.3.- Validaciones para el WHERE
        sbquery.append("WHERE 1 = 1 ");
        sbquery.append("AND sl.ID_ESTADO_SOLICITUD NOT IN ('I','X') ");
        for (FiltroBusqueda filtroBusqueda : qfiltros) {
        	sbquery.append(this.obtenerDefinicionValidacionQuey(filtroBusqueda));
		}
   
        //4.4.- Group by
        sbquery.append("GROUP BY msl.ID_SOL_SOLICITUD, sl.ID_TRAMITE_CONTROL, cp.NOMBRE, sl.FECHA_SOLICITUD, sl.NUM_OFICIO_SOLICITANTE, ");
        sbquery.append("ces.DESCRIPCION, ces.ID_ESTATUS_SOLICITUD, sl.FECHA_ASIGNACION, semafo.COLOR, ");
        sbquery.append("sl.FECHA_PREVENCION, sl.FECHA_RESPUESTA_PREVENCION, sl.FECHA_SOLICITUD_PRORROGA, sl.FECHA_RESPUESTA_PRORROGA, sl.FECHA_DESISTIMIENTO, sl.FECHA_NEGATIVA ");
        
        //4.5.- Paginación
        if (filtros.isUsarPaginacion()) {
        	sbquery.append(" OFFSET "+ filtros.getNumeroPagina()+" ROWS FETCH NEXT "+filtros.getResultadosPagina()+" ROWS ONLY ");
        }

        if (log.isDebugEnabled()) {
            log.debug("QUERY solicitudes liberacion MNC: " + sbquery.toString());
        }

        //5.- Generamos consulta
        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();
    	
    	//6.- Transformamos el resultado a objetos DetalleConsultaAsignacionMNC
    	try {
	        for (Object[] fila : lista) {

	        	DetalleConsultaLiberacionMNC registro = new DetalleConsultaLiberacionMNC();
	        	registro.setConsecutivo(fila[0].toString());
	        	registro.setFolioVE(fila[1] != null ? fila[1].toString() : "");
	        	registro.setProveedor(fila[2].toString());
	        	registro.setFechaSolicitud(fila[3].toString());
	        	registro.setNumOficio(fila[4] != null ? fila[4].toString() : "");
	        	registro.setEstatus(fila[5].toString());
	        	registro.setIdEstatus(fila[6] != null ? fila[6].toString() : "");
	        	registro.setFechaImplementacion(fila[7] != null ? fila[7].toString() : "");
	        	registro.setFechaAsignacion(fila[8] != null ? fila[8].toString() : "");
	        	registro.setSemaforo(fila[9] != null ? fila[9].toString() : "");
	        	registro.setCancelarDisponible(new Boolean(fila[10].toString()));
	        	registro.setTipoOficio(fila[11] != null ? fila[11].toString() : "");
	        	registro.setFechaPrevencion(fila[12] != null ? fila[12].toString() : "");
	        	registro.setFechaRespuestaPrevencion(fila[13] != null ? fila[13].toString() : "");
	        	registro.setFechaSolicitudProrroga(fila[14] != null ? fila[14].toString() : "");
	        	registro.setFechaRespuestaSolicitudProrroga(fila[15] != null ? fila[15].toString() : "");
	        	registro.setFechaDesistimiento(fila[16] != null ? fila[16].toString() : "");
	        	registro.setFechaNegativa(fila[17] != null ? fila[17].toString() : "");

	        	listaResultado.add(registro);
	        }
    	} catch (Exception e) {
        	log.error("Ocurrio un error al transformar la lista resultado del query a objetos DetalleConsultaLiberacionMNC en el metodo findAllSolicitudesAsignacion",e);
        }
        
		return listaResultado;
    	
    }
    
	@Override
    public Integer findAllSolicitudesLiberacioMnCCount (FiltroBusquedaSolicitudesMNC filtros)throws Exception {

		//1.- Obtenemos los filtros de búsqueda enviados desde el front
        ArrayList<FiltroBusqueda> qfiltros = filtros.getListaFiltrosSolicitudLiberacionMNC();
        
        //2.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de MNC_CESION_SOLICITADA)
        ArrayList<FiltroBusqueda> subFiltros = filtros.getListaSubFiltrosLiberacionSolicitadaMNC();

      //3.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de SOL_OFICIO)
        ArrayList<FiltroBusqueda> subFiltrosOficio = filtros.getListaSubFiltrosLiberacionOficiosMNC();
        
        //3.- Definimos el query
        StringBuffer sbquery = new StringBuffer(" ");
        sbquery.append("SELECT COUNT(*) FROM ( ");
        sbquery.append("SELECT msl.ID_SOL_SOLICITUD ");
        sbquery.append("FROM MNC_SOLICITUD_LIBERACION msl ");
        sbquery.append("INNER JOIN SOL_SOLICITUD sl ON msl.ID_SOL_SOLICITUD = sl.ID_SOL_SOLICITUD ");
        sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = sl.ID_PST_SOLICITANTE ");
        sbquery.append("INNER JOIN CAT_ESTATUS_SOLICITUD ces ON ces.ID_ESTATUS_SOLICITUD = sl.ID_ESTADO_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN PROC_CALCULO_SOLICITUD_SEMAFORO semafo ON semafo.ID_PROC_CALCULO_SEMAFORO = sl.ID_PROC_CALCULO_SEMAFORO ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT mls.ID_SOL_SOLICITUD, TO_CHAR(mls.FECHA_IMPLEMENTACION,'DD/MM/YYYY') AS FECHA_IMPLEMENTACION ");
        sbquery.append("FROM MNC_LIBERACION_SOLICITADA mls ");
        sbquery.append("GROUP BY mls.ID_SOL_SOLICITUD, mls.FECHA_IMPLEMENTACION ");
        sbquery.append(") selfechimpl ON msl.ID_SOL_SOLICITUD = selfechimpl.ID_SOL_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT so.ID_SOL, ctd.DESCRIPCION AS TIPO_OFICIO ");
        sbquery.append("FROM SOL_OFICIO so ");
        sbquery.append("INNER JOIN CAT_TIPO_DESTINATARIO ctd ON so.ID_TIPO_DESTINATARIO = ctd.ID_TIPO_DESTINATARIO ");
        sbquery.append("WHERE ctd.ES_FILTRO_BUSQUEDA = 1 ");
        sbquery.append("GROUP BY so.ID_SOL, ctd.DESCRIPCION ");
        sbquery.append(") seltipoof ON msl.ID_SOL_SOLICITUD = seltipoof.ID_SOL ");
        //3.1.- Este join unicamente se utiliza si hay filtros hacia la tabla de MNC_LIBERACION_SOLICITADA donde se guardan los códigos
        if (!subFiltros.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT mls.ID_SOL_SOLICITUD ");
        	sbquery.append("FROM MNC_LIBERACION_SOLICITADA mls ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltros) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY mls.ID_SOL_SOLICITUD");
        	sbquery.append(") mls ON mls.ID_SOL_SOLICITUD = msl.ID_SOL_SOLICITUD ");
        }
        //3.2.- Este join unicamente se utiliza si hay filtros hacia la tabla de SOL_OFICIOS donde se guardan los oficios generados
        if (!subFiltrosOficio.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT so.ID_SOL ");
        	sbquery.append("FROM SOL_OFICIO so ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltrosOficio) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY so.ID_SOL");
        	sbquery.append(") so ON so.ID_SOL = msl.ID_SOL_SOLICITUD ");
        }
        
        //3.3.- Validaciones para el WHERE
        sbquery.append("WHERE 1 = 1 ");
        sbquery.append("AND sl.ID_ESTADO_SOLICITUD NOT IN ('I','X') ");
        for (FiltroBusqueda filtroBusqueda : qfiltros) {
        	sbquery.append(this.obtenerDefinicionValidacionQuey(filtroBusqueda));
		}
        
        //3.4.- Group by
        sbquery.append("GROUP BY msl.ID_SOL_SOLICITUD");
        sbquery.append(")a ");

        if (log.isDebugEnabled()) {
            log.debug("QUERY COUNT solicitudes de liberación MNC: " + sbquery.toString());
        }
		
        //4.- Generamos consulta
        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
        
        return ((BigDecimal) tquery.getSingleResult()).intValue();
    }
    
	@SuppressWarnings("unused")
	@Override
    public SolicitudLiberacionMnc getSolicitudLiberacionMncEagerLoad (BigDecimal pConsecutivo)throws Exception{
	
		 // Select SL From Solicitud  de liberación MNC
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudLiberacionMnc> cQuery = criteriaBuilder.createQuery(SolicitudLiberacionMnc.class);

        // Left Join
        Root<SolicitudLiberacionMnc> sl = cQuery.from(SolicitudLiberacionMnc.class);
        Fetch<SolicitudLiberacionMnc, LiberacionSolicitadaMnc> libSolMnc = sl.fetch("liberacionesSolicitadas",JoinType.LEFT);
        Fetch<LiberacionSolicitadaMnc, MNC> qMnc = libSolMnc.fetch("mnc",JoinType.LEFT);
        Fetch<SolicitudLiberacionMnc, RangoMNC> qRangMnc = qMnc.fetch("rangoMNC", JoinType.LEFT);
        Fetch<SolicitudLiberacionMnc, Oficio> qOfiMnc = sl.fetch("oficios", JoinType.LEFT);

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);
        
        TypedQuery<SolicitudLiberacionMnc> typedQuery = getEntityManager().createQuery(cQuery);
        typedQuery.setParameter(idSol, pConsecutivo);

        List<SolicitudLiberacionMnc> results = typedQuery.getResultList();
        
        if (log.isDebugEnabled()) {
        	 log.debug("-.-.-..-.-.-.-.-.-.----typedQuer:"+typedQuery.toString());
            log.debug("Solicitudes contadas: " + results.size());
        }
        return results.get(0);
		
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
