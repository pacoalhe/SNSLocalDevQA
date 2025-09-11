package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;

/** Interfaz del dao de equipos de señalización. */
public interface ICargaAutoDao extends IBaseDAO<CargaAutoEntity> {

	List<CargaAutoEntity> findAll();

	CargaAutoEntity saveOrUpdateArchivo(CargaAutoEntity entity);

	CargaAutoEntity findByIdArchivo(BigDecimal idArchivo);

	CargaAutoEntity findByIdSolicitud(BigDecimal idSolicitud);

	// List<CargaAutoEntity> findByNombreArchivo(String nombreArchivo);

	// List<CargaAutoEntity> findByFechas(Date fechaInicial, Date fechaFinal);

	// List<CargaAutoEntity> findByNombreAndFechas(String nombre, Date fechaInicial,
	// Date fechaFinal);

	List<CargaAutoEntity> findNoProcesados();

	TipoSolicitud findTipoSolicitudById(BigDecimal idTipoSolicitud);

	TipoSolicitud findTipoSolicitudByCodigoEFormato(String codigoFormato) throws Exception;

	List<TipoSolicitud> findAllTipoSolicitudes();

	List<CargaAutoEntity> findWithQuery(Proveedor prov, TipoSolicitud tipoSol, java.sql.Date fechaSolIni,
			java.sql.Date fechaSolFin, BigDecimal folioVE, EstadoSolicitud estadoSolicitud);

	boolean existCargaAutoByIdSolicitud(BigDecimal idSolicitud);
}
