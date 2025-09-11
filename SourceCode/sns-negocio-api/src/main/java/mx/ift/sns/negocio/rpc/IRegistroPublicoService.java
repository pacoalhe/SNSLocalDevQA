package mx.ift.sns.negocio.rpc;

import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.TipoProveedorRPC;
import mx.ift.sns.negocio.rpc.modelo.ResponseInformacionRPC;
import mx.ift.sns.negocio.rpc.modelo.ResponseObtenerToken;

/**
 * Interfaz del Servicio de Registro Público de Concesiones.
 */
public interface IRegistroPublicoService {
	
	
	/**
     * Obtiene el token.
     * @throws Exception error
     */
	public ResponseObtenerToken generarToken() throws Exception;
	
	/**
     * Obtiene los datos de un concesionario mediante el FET.
     * @throws Exception error
     */
	ResponseInformacionRPC buscarInformacionConcesionario(String fetBusqueda, String token) throws Exception;
	
	TipoProveedorRPC obtenerTipoProveedorRPC(String tipo, String uso, String tipoConcesion);
	
	Estado obtenerEstadoPorNombre(String estado);
	
	Estatus obtenerEstausPorId(String idEstatus);

}
