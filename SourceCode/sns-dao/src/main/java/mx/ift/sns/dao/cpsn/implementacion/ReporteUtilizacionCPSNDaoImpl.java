package mx.ift.sns.dao.cpsn.implementacion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.From;
import javax.persistence.criteria.ParameterExpression;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.cpsn.IReporteUtilizacionCPSNDao;
import mx.ift.sns.dao.pst.IProveedorDao;
import mx.ift.sns.dao.solicitud.ISolicitudDao;
import mx.ift.sns.modelo.cpsn.ArchivoTramiteH6H1;
import mx.ift.sns.modelo.cpsn.ReporteErrorUtilH3106H1CPSN;
import mx.ift.sns.modelo.cpsn.ReporteUtilH3106H1CPSN;
import mx.ift.sns.modelo.filtros.FiltroBusqueda;
import mx.ift.sns.modelo.filtros.FiltroBusquedaSolicitudesCpsn;
import mx.ift.sns.modelo.ng.CatErrorReporteUtil;
import mx.ift.sns.modelo.nng.ArchivoTramiteH3;
import mx.ift.sns.modelo.nng.ArchivoTramiteH5;
import mx.ift.sns.modelo.solicitud.Solicitud;

public class ReporteUtilizacionCPSNDaoImpl extends BaseDAO<ArchivoTramiteH6H1> implements IReporteUtilizacionCPSNDao{

	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory.getLogger(ReporteUtilizacionCPSNDaoImpl.class);
	
	@Inject
	private ISolicitudDao solicitudDao;
	
	@Inject
	private IProveedorDao proveedorDao;
	
	@Override
	public List<ArchivoTramiteH6H1> findH3106H1CPSN(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud, String tipoTramite) {
		
		List<ArchivoTramiteH6H1> result = null;
    	try {
    		// Filtros de Búsqueda
            ArrayList<FiltroBusqueda> pFiltros = pFiltrosSolicitud.getListaFiltrosSolicitudReportesUtilizacionCpsn();

            // Criteria Builder
            CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

            // Query SELECT sl FROM SolicitudRedistribucionNng sl LEFT JOIN RedistribucionSolicitadaNng rs
            CriteriaQuery<ArchivoTramiteH6H1> cQueyData = cb.createQuery(ArchivoTramiteH6H1.class);
            CriteriaQuery<BigDecimal> cQueryIds = cb.createQuery(BigDecimal.class);
            Root<ArchivoTramiteH6H1> sl = cQueyData.from(ArchivoTramiteH6H1.class);
  
            // WHERE
            Predicate wherePredicate = cb.conjunction();
			
			wherePredicate = cb.and(wherePredicate, cb.equal(sl.get("tipo"), tipoTramite));
            for (FiltroBusqueda filtro : pFiltros) {
                Predicate pred = null;	               
                    pred = this.getPredicateFromFiltro(filtro, sl, cb);
                
                wherePredicate = cb.and(wherePredicate, pred);
            }

            // Si hay que cruzar por varias tablas la paginación falla ya que se haría un
            // distinct sobre el resultado de la paginación y el resultado no sería válido.
            // Por eso, buscamos primero la lista de id's que cuadran y sobre ellos
            // hacemos la paginación para traer la información.

            // Primero seleccionamos todos los Identificadores de Solicitud que cumplen el WHERE
			cQueryIds.select(sl.<BigDecimal>get("idArchivo")).where(wherePredicate).distinct(true);
            cQueryIds.orderBy(cb.asc(sl.get("idArchivo")));
            
            TypedQuery<BigDecimal> tQueryIds = getEntityManager().createQuery(cQueryIds);

            // Lista de Solicitudes que cumplen los criterios de búsqueda.
            List<BigDecimal> listaIds = tQueryIds.getResultList();
            
            if (!listaIds.isEmpty()) {
                if (pFiltrosSolicitud.isUsarPaginacion()) {
                    // Seleccionamos los Ids de solicitud que entran dentro de la paginación.
                    int from = pFiltrosSolicitud.getNumeroPagina();
                    int to = (from + pFiltrosSolicitud.getResultadosPagina());
                    BigDecimal[] idsPaginados = Arrays.copyOfRange(
                            listaIds.toArray(new BigDecimal[listaIds.size()]), from, to);
                    listaIds = Arrays.asList(idsPaginados);
                }

                result = new ArrayList<ArchivoTramiteH6H1>();
                for( BigDecimal id: listaIds ) {
                	if(id != null) {
                		result.add(buscarPorIdArchivoSol(id));
                	}
					
				}
                
                if (LOGGER.isDebugEnabled()) {
                    StringBuffer sbTraza = new StringBuffer();
                    sbTraza.append("Solicitudes encontradas: ").append(result.size());
                    sbTraza.append(", paginación: ").append(pFiltrosSolicitud.isUsarPaginacion());
                    if (pFiltrosSolicitud.isUsarPaginacion()) {
                        sbTraza.append(" (Página: ").append(pFiltrosSolicitud.getNumeroPagina());
                        sbTraza.append(", MaxResult: ").append(pFiltrosSolicitud.getResultadosPagina()).append(")");
                    }
                    LOGGER.debug(sbTraza.toString());
                }

                return result;
            } else {
                return new ArrayList<ArchivoTramiteH6H1>(1);
            }

		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de findH3106H1CPSN, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}
        return result;
	}

	@Override
	public int findAllH3106H1CPSNCount(FiltroBusquedaSolicitudesCpsn pFiltrosSolicitud, String tipoTramite) {
        
        ArrayList<FiltroBusqueda> pFiltros = pFiltrosSolicitud.getListaFiltrosSolicitudReportesUtilizacionCpsn();

		try {
        // Query SELECT COUNT(sl) FROM SolicitudAsignacionCpsi sl
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<Long> cQuery = cb.createQuery(Long.class);
        Root<ArchivoTramiteH6H1> sl = cQuery.from(ArchivoTramiteH6H1.class);

        // Where
        Predicate wherePredicate = cb.conjunction();
        
        wherePredicate = cb.and(wherePredicate, cb.equal(sl.get("tipo"), tipoTramite));
        for (FiltroBusqueda filtro : pFiltros) {
            wherePredicate = cb.and(wherePredicate, this.getPredicateFromFiltro(filtro, sl, cb));
        }
        
        cQuery.select(cb.count(sl.get("idArchivo"))).where(wherePredicate);
        TypedQuery<Long> tQuery = getEntityManager().createQuery(cQuery);
        int rowCount = tQuery.getSingleResult().intValue();

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Solicitudes contadas: " + rowCount);
        }
        return rowCount;

		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de findAllH3106H1CPSNCount, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}
        return 0;
	}
	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private Predicate getPredicateFromFiltro(FiltroBusqueda pFiltro, From pFrom, CriteriaBuilder pCriteriaBuilder) {

		if (pFiltro.getClase().equals(Date.class)) {
			Path<Date> comparableDate = pFrom.get(pFiltro.getCampo());
			if (pFiltro.isFechaDesde()) {
				return pCriteriaBuilder.greaterThanOrEqualTo(comparableDate, (java.util.Date) pFiltro.getValor());
			} else if (pFiltro.isFechaHasta()) {
				return pCriteriaBuilder.lessThan(comparableDate, (java.util.Date) pFiltro.getValor());
			} else {
				return pCriteriaBuilder.equal(comparableDate, (java.util.Date) pFiltro.getValor());
			}
		} else {
			return pCriteriaBuilder.equal(pFrom.get(pFiltro.getCampo()), pFiltro.getValor());
		}
	}

    @SuppressWarnings("unused")
    @Override
    public ArchivoTramiteH6H1 getSolicitudReporteUtilEagerLoad(ArchivoTramiteH6H1 pArchivo) {
        // Select SL From SolicitudAsignacionCpsi
        CriteriaBuilder criteriaBuilder = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<ArchivoTramiteH6H1> cQuery = criteriaBuilder.createQuery(ArchivoTramiteH6H1.class);

        // Left Join
        Root<ArchivoTramiteH6H1> sl = cQuery.from(ArchivoTramiteH6H1.class);   

        // Where
        ParameterExpression<BigDecimal> idSol = criteriaBuilder.parameter(BigDecimal.class);

        cQuery.where(criteriaBuilder.equal(sl.get("idArchivo"), idSol)).distinct(true);
        cQuery.select(sl);

        TypedQuery<ArchivoTramiteH6H1> typedQuery = getEntityManager().createQuery(cQuery);
        typedQuery.setParameter(idSol, pArchivo.getIdArchivo());

        ArchivoTramiteH6H1 archivo = typedQuery.getSingleResult();
        
        archivo.setTotalRegAnalisado(countRegistro(archivo.getIdArchivo(), "RU_H3106H01"));
        archivo.setTotalRegError(countRegistroError(archivo.getIdArchivo(), "RU_H3106H01_ERRORES"));
        archivo.setReporteUtilH3106H1CPSN(getReporteUtilH3106H1Id(archivo.getIdArchivo()));
        archivo.setReporteErrorUtilH3106H1CPSN(getReporteUtilH3106H1ErrorId(archivo.getIdArchivo()));
        
        archivo.setErrorReporte(getErroresTramites(archivo.getIdArchivo()));
        
        return archivo;
    }
	
	@Override
	public ArchivoTramiteH6H1 getReportesH1ById(BigDecimal idArchivo) {
		return buscarPorIdArchivoSol(idArchivo);
	}

	@Override
	public List<CatErrorReporteUtil> getErroresTramites(BigDecimal idArchivo) {
		
		List<CatErrorReporteUtil> solicitud = null;
		try {
				String sql = "SELECT RCE.ID_ERROR, RCE.DESCRIPCION FROM RU_CAT_ERRORES RCE\r\n"
						+ "INNER JOIN RU_ERRORES RE ON RCE.ID_ERROR = RE.ID_ERROR\r\n"
						+ "INNER JOIN RU_ARCHIVOS RA ON RE.ID_ARCHIVO = RA.ID_ARCHIVO\r\n"
						+ "WHERE RA.ID_ARCHIVO = ?";
				solicitud = (List<CatErrorReporteUtil>) getEntityManager()
									.createNativeQuery(sql, CatErrorReporteUtil.class)
									.setParameter(1, idArchivo)
									.getResultList();

			
		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de getSolicitudIdTramControl, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}		
		
		return solicitud;
	}
	
	@Override
	public Integer countRegistro(BigDecimal idArchivo, String tabla) {
		Integer totalReg = null;
		try {
		        
				String sql = "SELECT COUNT(*) FROM "+tabla+" WHERE ID_ARCHIVO = ?";
				Object result = getEntityManager()
									.createNativeQuery(sql)
									.setParameter(1, idArchivo)
									.getSingleResult();
			totalReg = ((Number) result).intValue();
		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de countRegistro, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}
		
		return totalReg;
	}
	
	@Override
	public Integer countRegistroError(BigDecimal idArchivo, String tabla) {
		Integer totalReg = null;
		try {
		        
				String sql = "SELECT COUNT(*) FROM "+tabla+" WHERE ID_ARCHIVO = ?";
				Object result = getEntityManager()
									.createNativeQuery(sql)
									.setParameter(1, idArchivo)
									.getSingleResult();
				totalReg = ((Number) result).intValue();
		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de countRegistroError, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}
		
		return totalReg;
	}
	
	@Override
	public List<ReporteUtilH3106H1CPSN> getListIdArchivoCPSN(BigDecimal idArchivo) {
		
		List<ReporteUtilH3106H1CPSN> listReporteUtil = null;
		try {
			listReporteUtil = new ArrayList<ReporteUtilH3106H1CPSN>();
			TypedQuery<ReporteUtilH3106H1CPSN> query = getEntityManager().createQuery(
		            "SELECT rn6h1 FROM ReporteUtilH3106H1CPSN rn6h1 WHERE rn6h1.idArchivo = :idArchivo", ReporteUtilH3106H1CPSN.class);
		        query.setParameter("idArchivo", idArchivo);
		        listReporteUtil = query.getResultList();
			
			
		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de getListIdArchivoCPSN, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}
		
		return listReporteUtil;
	}
	
	@Override
	public List<ReporteUtilH3106H1CPSN> getReporteUtilH3106H1Id(BigDecimal idArchivo) {
		
		List<ReporteUtilH3106H1CPSN> listReporteUtil = null;
		try {
			listReporteUtil = new ArrayList<ReporteUtilH3106H1CPSN>();
			TypedQuery<ReporteUtilH3106H1CPSN> query = getEntityManager().createQuery(
		            "SELECT rn6h1 FROM ReporteUtilH3106H1CPSN rn6h1 WHERE rn6h1.idArchivo = :idArchivo", ReporteUtilH3106H1CPSN.class);
		        query.setParameter("idArchivo", idArchivo);
		        query.setMaxResults(100);
		        listReporteUtil = query.getResultList();
			
			
		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de getReporteUtilH3106H1Id, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}
		
		return listReporteUtil;
	}
	
	@Override
	public List<ReporteErrorUtilH3106H1CPSN> getReporteUtilH3106H1ErrorId(BigDecimal idArchivo) {

		List<ReporteErrorUtilH3106H1CPSN> listReporteError = null;
		try {
			listReporteError = new ArrayList<ReporteErrorUtilH3106H1CPSN>();
			TypedQuery<ReporteErrorUtilH3106H1CPSN> query = getEntityManager().createQuery(
		            "SELECT re6H1 FROM ReporteErrorUtilH3106H1CPSN re6H1 WHERE re6H1.idArchivo = :idArchivo", ReporteErrorUtilH3106H1CPSN.class);
		        query.setParameter("idArchivo", idArchivo);
		        query.setMaxResults(100);
		        listReporteError = query.getResultList();
			
			
		} catch (Exception e) {
			LOGGER.error("Existio un error en el metodo de getReporteUtilH3103ErrorId, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
		}
		
		return listReporteError;
	}
	
	public ArchivoTramiteH6H1 buscarPorIdArchivoSol(BigDecimal idArchivo) {
		ArchivoTramiteH6H1 archivo = null;
			try {
					String sql = "SELECT ID_ARCHIVO, ANIO_REPORTE, ESTATUS_ENTREGA, ESTATUS_VALIDACION, FECHA_VE, FECHA_VERIFICACION, FOLIO_VE, NOMBRE_ARCHIVO, PERIODO_REPORTE, TIPO, \r\n"
							+ " ID_PST, ID_SOL_SOLICITUD FROM RU_ARCHIVOS WHERE ID_ARCHIVO = ?";
					Object arch = getEntityManager()
										.createNativeQuery(sql)
										.setParameter(1, idArchivo)
										.getSingleResult();

				if(arch != null) {
					archivo = new ArchivoTramiteH6H1();
					Object[] row = (Object[]) arch;
					
					archivo.setIdArchivo(row[0] != null ? (BigDecimal) row[0] : null); // ID_ARCHIVO
					archivo.setAnioReporte(row[1] != null ? (BigDecimal) row[1] : null); // ANIO_REPORTE
					archivo.setEstatusEntrega(row[2] != null ? (BigDecimal) row[2] : null); // ESTATUS_ENTREGA
					archivo.setEstatusValidacion(row[3] != null ? (BigDecimal) row[3] : null); // ESTATUS_VALIDACION
					archivo.setFechaVentanilla(row[4] != null ? (Date) row[4] : null); // FECHA_VE
					archivo.setFechaVerificacion(row[5] != null ? (Date) row[5] : null); // FECHA_VERIFICACION
					archivo.setFolioVentanilla(row[6] != null ? (BigDecimal) row[6] : null); // FOLIO_VE
					archivo.setNombreArchivo(row[7] != null ? (String) row[7] : null); // NOMBRE_ARCHIVO
					archivo.setPeriodoReporte(row[8] != null ? (BigDecimal) row[8] : null); // PERIODO_REPORTE
					archivo.setTipo(row[9] != null ? (String) row[9] : null); // TIPO
					
					archivo.setProveedorSolicitante(proveedorDao.getProveedorById((BigDecimal) row[10]));// (row[10] != null ? (BigDecimal) row[10] : new BigDecimal(0)); // ID_PST
					
					archivo.setId(row[11] != null ? (BigDecimal) row[11] : null); // ID_SOL_SOLICITUD
					
					Solicitud sol = new Solicitud(); 
					sol = solicitudDao.getByIdSolicitud(archivo.getId());
					
					archivo.setCalculoSolicitudSemaforo(sol.getCalculoSolicitudSemaforo());
					
					archivo.setFET(sol.getFET());
					archivo.setFechaSolicitud(sol.getFechaSolicitud());
					archivo.setProveedorSolicitante(sol.getProveedorSolicitante());
					archivo.setRepresentanteLegal(sol.getRepresentanteLegal());
					archivo.setRepresentanteSuplente(sol.getRepresentanteSuplente());
					archivo.setReferencia(sol.getReferencia());
					
					archivo.setFechaIniUtilizacion(sol.getFechaIniUtilizacion());
					archivo.setFechaIniPruebas(sol.getFechaIniPruebas());
					archivo.setFechaAsignacion(sol.getFechaAsignacion());
					archivo.setTipoSolicitud(sol.getTipoSolicitud());
					archivo.setNumOficioSolicitante(sol.getNumOficioSolicitante());
					
					archivo.setFechaPrevencion(sol.getFechaPrevencion());
					archivo.setFechaRespuestaPrevencion(sol.getFechaRespuestaPrevencion());
					archivo.setFechaSolicitudProrroga(sol.getFechaSolicitudProrroga());
					archivo.setFechaRespuestaProrroga(sol.getFechaRespuestaProrroga());
					
					archivo.setFechaDesistimiento(sol.getFechaDesechamiento());
					archivo.setFechaDesechamiento(sol.getFechaDesechamiento());
					archivo.setFechaNegativa(sol.getFechaNegativa());
					
					archivo.setIdTramiteControl(sol.getIdTramiteControl());
					archivo.setComentarios(sol.getComentarios() != null ? sol.getComentarios() : "");
					archivo.setEstadoSolicitud(sol.getEstadoSolicitud());
				}

			} catch (Exception e) {
				LOGGER.error("Existio un error en el metodo de buscarPorIdArchivoSol, por la causa de "+e.getCause() +" el mensaje es "+e.getMessage());
			}		
			
			return archivo;
	  }
	
}
	