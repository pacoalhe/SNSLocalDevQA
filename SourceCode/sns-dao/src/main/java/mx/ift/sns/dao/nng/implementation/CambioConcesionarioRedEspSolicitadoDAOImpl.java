package mx.ift.sns.dao.nng.implementation;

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
import mx.ift.sns.dao.nng.ICambioConcesionarioRedEspSolicitadoDAO;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesRedistNng;
import mx.ift.sns.modelo.nng.IntegracionCIRRedistribuidosRedEspNg;
import mx.ift.sns.modelo.nng.IntegracionCIRSolicitadosRedEspNng;
import mx.ift.sns.modelo.nng.SolicitudIntegracionCIRRedEspNng;
import mx.ift.sns.modelo.nng.cambiored.DetalleConsultaCambioRedEspNng;
import mx.ift.sns.modelo.oficios.Oficio;

/**
 * Implementación de los métodos para base de datos de Solicitudes de cambio concesionario de red NNG
 */
@Named
public class CambioConcesionarioRedEspSolicitadoDAOImpl extends BaseDAO<SolicitudIntegracionCIRRedEspNng> implements ICambioConcesionarioRedEspSolicitadoDAO {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(CambioConcesionarioRedEspSolicitadoDAOImpl.class);

    @Override
    public SolicitudIntegracionCIRRedEspNng getSolicitudIntegracionConcesionarioRedEspById(BigDecimal pConsecutivo) {
        return getEntityManager().find(SolicitudIntegracionCIRRedEspNng.class, pConsecutivo);
    }

    @SuppressWarnings("unchecked")
	@Override
	public List<DetalleConsultaCambioRedEspNng> findAllSolicitudesCambioConRedEsp(
			FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception {

		List<DetalleConsultaCambioRedEspNng> listaResultado = new ArrayList<DetalleConsultaCambioRedEspNng>();
		
		//1.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de SOLICITUD_INTEGRACION_CIR_RED_BLO_NNG)
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudCambioConRedEspNng();

        //2.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO)
        ArrayList<FiltroBusqueda> subFiltros = pFiltrosSolicitud.getListaSubFiltrosSolicitudCambioConRedEspNng();

        //3.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de SOL_OFICIO)
        ArrayList<FiltroBusqueda> subFiltrosOficios = pFiltrosSolicitud.getListaSubFiltrosOficiosCambioCambioConRedEspNng();
        
        //4.- Definimos el query
        StringBuffer sbquery = new StringBuffer(" ");
        sbquery.append("SELECT sic.ID_SOL_SOLICITUD AS consecutivo, sl.ID_TRAMITE_CONTROL AS folioVE, cp.NOMBRE AS proveedor, ");
        sbquery.append("TO_CHAR(sl.FECHA_SOLICITUD,'DD/MM/YYYY') AS fechaSolicitud, sl.NUM_OFICIO_SOLICITANTE AS numOficio, ces.DESCRIPCION AS estatus, ");
        sbquery.append("CASE WHEN semafo.COLOR = 'V' THEN '/img/circulo_verde.png' ELSE CASE WHEN semafo.COLOR = 'R' THEN '/img/circulo_rojo.png' ELSE ");
        sbquery.append("CASE WHEN semafo.COLOR = 'A' THEN '/img/circulo_amarillo.png' ELSE '' END END END AS semaforo, ");
        sbquery.append("CASE WHEN ces.ID_ESTATUS_SOLICITUD = 'C' THEN 'false' ELSE 'true' END AS cancelarDisponible, ");
        sbquery.append("TO_CHAR(sl.FECHA_ASIGNACION,'DD/MM/YYYY') AS fechaResolucion, ");
        sbquery.append("CASE WHEN COUNT(selfechimpl.FECHA_IMPLEMENTACION) > 1 THEN 'multiple' ELSE ");
        sbquery.append("LISTAGG(selfechimpl.FECHA_IMPLEMENTACION, ',') WITHIN GROUP (ORDER BY selfechimpl.FECHA_IMPLEMENTACION) END AS fecha_implementacion, ");
        sbquery.append("CASE WHEN COUNT(seltipoof.TIPO_OFICIO) > 1 THEN 'multiple' ELSE ");
        sbquery.append("LISTAGG(seltipoof.TIPO_OFICIO, ',') WITHIN GROUP (ORDER BY seltipoof.TIPO_OFICIO) END AS TIPO_OFICIO, ");
        sbquery.append("TO_CHAR(sl.FECHA_PREVENCION,'DD/MM/YYY'), TO_CHAR(sl.FECHA_RESPUESTA_PREVENCION,'DD/MM/YYY'), TO_CHAR(sl.FECHA_SOLICITUD_PRORROGA,'DD/MM/YYY'), ");
        sbquery.append("TO_CHAR(sl.FECHA_RESPUESTA_PRORROGA,'DD/MM/YYY'), TO_CHAR(sl.FECHA_DESISTIMIENTO,'DD/MM/YYY'), TO_CHAR(sl.FECHA_NEGATIVA,'DD/MM/YYY') ");
        sbquery.append("FROM SOLICITUD_INTEGRACION_CIR_RED_ESP_NNG sic ");
        sbquery.append("INNER JOIN SOL_SOLICITUD sl ON sic.ID_SOL_SOLICITUD = sl.ID_SOL_SOLICITUD ");
        sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = sl.ID_PST_SOLICITANTE ");
        sbquery.append("INNER JOIN CAT_ESTATUS_SOLICITUD ces ON ces.ID_ESTATUS_SOLICITUD = sl.ID_ESTADO_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN PROC_CALCULO_SOLICITUD_SEMAFORO semafo ON semafo.ID_PROC_CALCULO_SEMAFORO = sl.ID_PROC_CALCULO_SEMAFORO ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT nics.ID_SOL_SOLICITUD, TO_CHAR(nics.FECHA_IMPLEMENTACION,'DD/MM/YYYY') AS FECHA_IMPLEMENTACION ");
        sbquery.append("FROM NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP nics ");
        sbquery.append("GROUP BY nics.ID_SOL_SOLICITUD, nics.FECHA_IMPLEMENTACION ");
        sbquery.append(") selfechimpl ON sic.ID_SOL_SOLICITUD = selfechimpl.ID_SOL_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT so.ID_SOL, ctd.DESCRIPCION AS TIPO_OFICIO ");
        sbquery.append("FROM SOL_OFICIO so ");
        sbquery.append("INNER JOIN CAT_TIPO_DESTINATARIO ctd ON so.ID_TIPO_DESTINATARIO = ctd.ID_TIPO_DESTINATARIO ");
        sbquery.append("WHERE ctd.ES_FILTRO_BUSQUEDA = 1 ");
        sbquery.append("GROUP BY so.ID_SOL, ctd.DESCRIPCION ");
        sbquery.append(") seltipoof ON sic.ID_SOL_SOLICITUD = seltipoof.ID_SOL ");
        
        //4.1.- Este join unicamente se utiliza si hay filtros hacia la tabla de NG_INTEGRACION_CIR_SOLICITADOS donde se guardan los códigos
        if (!subFiltros.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT mcs.ID_SOL_SOLICITUD ");
        	sbquery.append("FROM NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP mcs ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltros) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY mcs.ID_SOL_SOLICITUD");
        	sbquery.append(") mcs ON mcs.ID_SOL_SOLICITUD = sic.ID_SOL_SOLICITUD ");
        }
        
        //4.2.- Este join unicamente se utiliza si hay filtros hacia la tabla de SOL_OFICIOS donde se guardan los oficios generados
        if (!subFiltrosOficios.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT so.ID_SOL ");
        	sbquery.append("FROM SOL_OFICIO so ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltrosOficios) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY so.ID_SOL");
        	sbquery.append(") so ON so.ID_SOL = sic.ID_SOL_SOLICITUD ");
        }

        //4.3.- Validaciones para el WHERE
        sbquery.append("WHERE 1 = 1 ");
        sbquery.append("AND sl.ID_ESTADO_SOLICITUD NOT IN ('I','X') ");
        for (FiltroBusqueda filtroBusqueda : filtros) {
        	sbquery.append(this.obtenerDefinicionValidacionQuey(filtroBusqueda));
		}

        //4.4.- Group by
        sbquery.append("GROUP BY sic.ID_SOL_SOLICITUD, sl.ID_TRAMITE_CONTROL, cp.NOMBRE, sl.FECHA_SOLICITUD, ");
        sbquery.append("sl.NUM_OFICIO_SOLICITANTE, ces.DESCRIPCION, sl.FECHA_ASIGNACION, semafo.COLOR, ces.ID_ESTATUS_SOLICITUD, ");
        sbquery.append("sl.FECHA_PREVENCION, sl.FECHA_RESPUESTA_PREVENCION, sl.FECHA_SOLICITUD_PRORROGA, sl.FECHA_RESPUESTA_PRORROGA, sl.FECHA_DESISTIMIENTO, sl.FECHA_NEGATIVA ");
        
        //4.5.- Paginación
        if (pFiltrosSolicitud.isUsarPaginacion()) {
        	sbquery.append(" OFFSET "+ pFiltrosSolicitud.getNumeroPagina()+" ROWS FETCH NEXT "+pFiltrosSolicitud.getResultadosPagina()+" ROWS ONLY ");
        }

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY solicitudes Cambio RED ESP NNG: " + sbquery.toString());
        }

        //5.- Generamos consulta
        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();
        
    	//6.- Transformamos el resultado a objetos DetalleConsultaAsignacionMNC
    	try {
	        for (Object[] fila : lista) {

	        	DetalleConsultaCambioRedEspNng registro = new DetalleConsultaCambioRedEspNng();
	        	registro.setConsecutivo(fila[0].toString());
	        	registro.setFolioVE(fila[1] != null ? fila[1].toString() : "");
	        	registro.setProveedor(fila[2].toString());
	        	registro.setFechaSolicitud(fila[3].toString());
	        	registro.setNumOficio(fila[4] != null ? fila[4].toString() : "");
	        	registro.setEstatus(fila[5].toString());
	        	registro.setSemaforo(fila[6] != null ? fila[6].toString() : "");
	        	registro.setCancelarDisponible(new Boolean(fila[7].toString()));
	        	registro.setFechaAsignacion(fila[8] != null ? fila[8].toString() : "");
	        	registro.setFechaImplementacion(fila[9] != null ? fila[9].toString() : "");
	        	registro.setTipoOficio(fila[10] != null ? fila[10].toString() : "");
	        	registro.setFechaPrevencion(fila[11] != null ? fila[11].toString() : "");
	        	registro.setFechaRespuestaPrevencion(fila[12] != null ? fila[12].toString() : "");
	        	registro.setFechaSolicitudProrroga(fila[13] != null ? fila[13].toString() : "");
	        	registro.setFechaRespuestaSolicitudProrroga(fila[14] != null ? fila[14].toString() : "");
	        	registro.setFechaDesistimiento(fila[15] != null ? fila[15].toString() : "");
	        	registro.setFechaNegativa(fila[16] != null ? fila[16].toString() : "");

	        	listaResultado.add(registro);
	        }
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a objetos DetalleConsultaCambioRedEspNng en el metodo findAllSolicitudesCambioConRedEsp",e);
        }
        
		return listaResultado;
	}

	@Override
	public int findAllSolicitudesCambioConRedEspCount(FiltroBusquedaSolicitudesRedistNng pFiltrosSolicitud) throws Exception {

		//1.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de SOLICITUD_INTEGRACION_CIR_RED_BLO_NNG)
        ArrayList<FiltroBusqueda> filtros = pFiltrosSolicitud.getListaFiltrosSolicitudCambioConRedEspNng();

        //2.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de NNG_INTEGRACION_CIR_SOLICITADOS_RED_BLO)
        ArrayList<FiltroBusqueda> subFiltros = pFiltrosSolicitud.getListaSubFiltrosSolicitudCambioConRedEspNng();

        //3.- Obtenemos los filtros de búsqueda enviados desde el front (enfocados al query principal en base a la tabla de SOL_OFICIO)
        ArrayList<FiltroBusqueda> subFiltrosOficios = pFiltrosSolicitud.getListaSubFiltrosOficiosCambioCambioConRedEspNng();
        
        //4.- Definimos el query
        StringBuffer sbquery = new StringBuffer(" ");
        sbquery.append("SELECT COUNT(*) FROM ( ");
        sbquery.append("SELECT sic.ID_SOL_SOLICITUD ");
        sbquery.append("FROM SOLICITUD_INTEGRACION_CIR_RED_ESP_NNG sic ");
        sbquery.append("INNER JOIN SOL_SOLICITUD sl ON sic.ID_SOL_SOLICITUD = sl.ID_SOL_SOLICITUD ");
        sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = sl.ID_PST_SOLICITANTE ");
        sbquery.append("INNER JOIN CAT_ESTATUS_SOLICITUD ces ON ces.ID_ESTATUS_SOLICITUD = sl.ID_ESTADO_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN PROC_CALCULO_SOLICITUD_SEMAFORO semafo ON semafo.ID_PROC_CALCULO_SEMAFORO = sl.ID_PROC_CALCULO_SEMAFORO ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT nics.ID_SOL_SOLICITUD, TO_CHAR(nics.FECHA_IMPLEMENTACION,'DD/MM/YYYY') AS FECHA_IMPLEMENTACION ");
        sbquery.append("FROM NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP nics ");
        sbquery.append("GROUP BY nics.ID_SOL_SOLICITUD, nics.FECHA_IMPLEMENTACION ");
        sbquery.append(") selfechimpl ON sic.ID_SOL_SOLICITUD = selfechimpl.ID_SOL_SOLICITUD ");
        sbquery.append("LEFT OUTER JOIN ( ");
        sbquery.append("SELECT so.ID_SOL, ctd.DESCRIPCION AS TIPO_OFICIO ");
        sbquery.append("FROM SOL_OFICIO so ");
        sbquery.append("INNER JOIN CAT_TIPO_DESTINATARIO ctd ON so.ID_TIPO_DESTINATARIO = ctd.ID_TIPO_DESTINATARIO ");
        sbquery.append("WHERE ctd.ES_FILTRO_BUSQUEDA = 1 ");
        sbquery.append("GROUP BY so.ID_SOL, ctd.DESCRIPCION ");
        sbquery.append(") seltipoof ON sic.ID_SOL_SOLICITUD = seltipoof.ID_SOL ");
        
        //4.1.- Este join unicamente se utiliza si hay filtros hacia la tabla de NG_INTEGRACION_CIR_SOLICITADOS donde se guardan los códigos
        if (!subFiltros.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT mcs.ID_SOL_SOLICITUD ");
        	sbquery.append("FROM NNG_INTEGRACION_CIR_SOLICITADOS_RED_ESP mcs ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltros) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY mcs.ID_SOL_SOLICITUD");
        	sbquery.append(") mcs ON mcs.ID_SOL_SOLICITUD = sic.ID_SOL_SOLICITUD ");
        }

        //4.2.- Este join unicamente se utiliza si hay filtros hacia la tabla de SOL_OFICIOS donde se guardan los oficios generados
        if (!subFiltrosOficios.isEmpty()) {
        	sbquery.append("INNER JOIN (");
        	sbquery.append("SELECT so.ID_SOL ");
        	sbquery.append("FROM SOL_OFICIO so ");
        	sbquery.append("WHERE 1 = 1 ");
        	for (FiltroBusqueda subFiltroBusqueda : subFiltrosOficios) {
        		sbquery.append(this.obtenerDefinicionValidacionQuey(subFiltroBusqueda));
			}
        	sbquery.append("GROUP BY so.ID_SOL");
        	sbquery.append(") so ON so.ID_SOL = sic.ID_SOL_SOLICITUD ");
        }

        //4.3.- Validaciones para el WHERE
        sbquery.append("WHERE 1 = 1 ");
        sbquery.append("AND sl.ID_ESTADO_SOLICITUD NOT IN ('I','X') ");
        for (FiltroBusqueda filtroBusqueda : filtros) {
        	sbquery.append(this.obtenerDefinicionValidacionQuey(filtroBusqueda));
		}

        //4.4.- Group by
        sbquery.append("GROUP BY sic.ID_SOL_SOLICITUD");
        sbquery.append(")a ");

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY COUNT solicitudes Cambio RED ESP NNG: " + sbquery.toString());
        }

        //5.- Generamos consulta
        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());

        return ((BigDecimal) tquery.getSingleResult()).intValue();
	}

	@SuppressWarnings("unused")
    @Override
	public SolicitudIntegracionCIRRedEspNng getSolicitudCambioConRedEspNngById(BigDecimal pConsecutivo) {

		// Select SL From SolicitudIntegracionCIRRedEspNng
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<SolicitudIntegracionCIRRedEspNng> cQuery = criteriaBuilder.createQuery(SolicitudIntegracionCIRRedEspNng.class);

        // Left Join
        Root<SolicitudIntegracionCIRRedEspNng> sl = cQuery.from(SolicitudIntegracionCIRRedEspNng.class);
        Fetch<SolicitudIntegracionCIRRedEspNng, IntegracionCIRSolicitadosRedEspNng> joinNumeracionesSol = sl.fetch("integracionCIRSolicitadosRedEspNng", JoinType.LEFT);
        Fetch<SolicitudIntegracionCIRRedEspNng, IntegracionCIRRedistribuidosRedEspNg> joinRedistribucionesSol = sl.fetch("integracionesCIRRedistribuidasRedEspNng", JoinType.LEFT);
        Fetch<SolicitudIntegracionCIRRedEspNng, Oficio> fetchOfi = sl.fetch("oficios", JoinType.LEFT);

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);
        cQuery.where(criteriaBuilder.equal(sl.get("id"), idSol)).distinct(true);

        TypedQuery<SolicitudIntegracionCIRRedEspNng> typedQuery = getEntityManager().createQuery(cQuery.select(sl));
        typedQuery.setParameter(idSol, pConsecutivo);

        // Distinct = true
        SolicitudIntegracionCIRRedEspNng solicitud = typedQuery.getSingleResult();
        getEntityManager().refresh(solicitud);

        return solicitud;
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
