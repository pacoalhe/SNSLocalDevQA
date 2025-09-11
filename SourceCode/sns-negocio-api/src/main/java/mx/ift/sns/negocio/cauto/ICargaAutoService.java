package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cauto.CargaAutoIFTEntity;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.formatos.FormatoDTO;

/** Interfaz del dao de equipos de señalización. */
public interface ICargaAutoService {

	/**
	 * Consulta de todos los archivos en carga automatica
	 * 
	 * @return listado de ca_archivos
	 */
	List<CargaAutoEntity> findAll() throws Exception;

	/**
	 * Consulta de todos los archivos en carga automatica
	 * 
	 * @return listado de ca_archivos
	 */
	List<CargaAutoIFTEntity> findProcesados() throws Exception;

	/**
	 * Metodo que permite realizar el guardado de un archivo para carga automatica
	 * 
	 * @param objeto entidad
	 * @return objeto de ca_archivos
	 */
	CargaAutoEntity saveOrUpdateArchivo(CargaAutoEntity entidad) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general que no han sido procesados
	 * 
	 * @param objeto entidad
	 * @return objeto de ca_reportes_utilizacion
	 */
	List<CargaAutoIFTEntity> findNoProcesadosIFT() throws Exception;

	/**
	 * Metodo que permite realizar la busqueda por id
	 * 
	 * @param objeto id
	 * @return objeto de ca_reportes_utilizacion
	 */
	CargaAutoIFTEntity findByIdIFT(BigDecimal idSolicitud) throws Exception;

	/**
	 * Metodo que permite realizar el guardado de un archivo para carga masiva
	 * reportes de utilizacion
	 * 
	 * @param objeto entidad
	 * @return objeto de ca_reporte_utilizacion
	 */
	CargaAutoIFTEntity saveOrUpdateArchivoIFT(CargaAutoIFTEntity entidad) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general por el idarchivo
	 * 
	 * @param BigDecimal idArchivo
	 * @return objeto de ca_archivos
	 */
	CargaAutoEntity findByIdArchivo(BigDecimal idArchivo) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general por el idarchivo
	 * 
	 * @param BigDecimal idArchivo
	 * @return objeto de ca_archivos
	 */
	CargaAutoEntity findByIdSolicitud(BigDecimal idSolicitud) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general que no han sido procesados
	 * 
	 * @return listado objeto de ca_archivos
	 */
	List<CargaAutoEntity> findNoProcesados() throws Exception;

	/**
	 * Metodo que permite realizar la busqueda de un tipo de solicitud por su
	 * identificador
	 * 
	 * @param BigDecimal idTipoSolicitud
	 * @return objeto de TipoSolicitud
	 */
	TipoSolicitud findTipoSolicitudById(BigDecimal idTipoSolicitud) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda de un codigo de eFormato
	 * 
	 * @param String codigoEFormato
	 * @return objeto de TipoSolicitud
	 */
	TipoSolicitud findTipoSolicitudByCodigoEFormato(String codigoEFormato) throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general de todos los tipos de
	 * solicitudes
	 * 
	 * @return listado objeto de TipoSolicitud
	 */
	List<TipoSolicitud> findAllTipoSolicitudes() throws Exception;

	/**
	 * Metodo que permite realizar la busqueda en general de todos los archivos
	 * mediante query construida
	 * 
	 * @param Proveedor, TipoSolicitud, date fechaIni, date fechaFin, BigDecimal
	 *                   folioVE
	 * @return listado objeto de CargaAutoEntity
	 */
	List<CargaAutoEntity> findWithQuery(Proveedor prov, TipoSolicitud tipoSol, java.sql.Date fechaSolIni,
										java.sql.Date fechaFin, BigDecimal folioVE, EstadoSolicitud estadoSolicitud) throws Exception;

	/**
	 * Metodo que permite buscar la carga auto mediante el identificador la
	 * solicitud
	 * 
	 * @param idSolicitud
	 * @return true si existe y false si no
	 */
	boolean existCargaAutoByIdSolicitud(BigDecimal idSolicitud);

	FormatoDTO validarArchivoH3101Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception;

	FormatoDTO validarArchivoH3103Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception;

	FormatoDTO validarArchivoH3102Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception;

	FormatoDTO validarArchivoH3104Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception;

	FormatoDTO validarArchivoH3105Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception;

	FormatoDTO validarArchivoH3106H01Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception;

	FormatoDTO validarArchivoH3106H02Csv(ArrayList<String[]> file, Solicitud objSolicitud) throws Exception;

	/**
	 * Método que permite obtener el tipo de solicitud por el identificador del
	 * trámite
	 * 
	 * @param codigoTramite: identificador del trámite a buscar
	 * @return el tipo de solicitud encontrado
	 */
	TipoSolicitud getTipoSolicitudByCodigoTramite(String codigoTramite) throws Exception;
}
