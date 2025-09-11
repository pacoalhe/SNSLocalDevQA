package mx.ift.sns.dao.mnc;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.RangoMNC;
import mx.ift.sns.modelo.pst.Proveedor;

/**
 * Interfaz RangoMNC DAO.
 */
public interface IRangoMNCDao extends IBaseDAO<RangoMNC> {

	/**
	 * Método que busca un código de red móvil por su identificador y el proveedor asignado
	 * 
	 * NOTA: Se agrega la búsqueda por el proveedor para que si se esta validando que el proveedor que
	 * se esta enviando tenga efectivamente el codigo, en caso de no tenerlo, regrese nulo
	 * 
	 * @param idMNC: Identificador del MNC
	 * @param pProveedor: Objeto con la información del proveedor asignado
	 * @return MNC encontrado
	 */
	RangoMNC findCodigoRedMovilPorIDyPorProveedor(BigDecimal idMNC, Proveedor pProveedor);
	
	
	/**
	 * Método que busca un código de red móvil por su identificador
	 * 
	 * NOTA: la busqueda solo se hara por codigo sin necesidad de 
	 * tener un provedoor, para el H3124
	 * @param idMNC: Identificador del MNC
	 * @param pProveedor: Objeto con la información del proveedor asignado
	 * @return MNC encontrado
	 */
	RangoMNC findCodigoRedMovilPorID(BigDecimal idMNC);
	
	/**
	 * Método que busca una solicitud por su identificador
	 * 
	 * NOTA: la busqueda solo se hara para la solicitud, para el H3124
	 * @param idMNC: Identificador del MNC
	 * @param pProveedor: Objeto con la información del proveedor asignado
	 * @return MNC encontrado
	 */
	boolean findRangoMNCbyIdAndsolicitud(BigDecimal idMNC, BigDecimal idSolicitud);
	
	/**
	 * Método que busca una solicitud por su identificador
	 * 
	 * NOTA: la busqueda solo se hara para la solicitud, para el H3124, dado que las tablas no estan conectadas por alguna FK
	 * @param idMNC: Identificador del MNC
	 * @param pProveedor: Objeto con la información del proveedor asignado
	 * @return MNC encontrado
	 */
	Integer getSolicitudByIdMnc(BigDecimal idMNC);

	
	/**
	 * Método que busca los rangos de códigos de red móvil por el proveedor asignado
	 * 
	 * NOTA: Se agrega la búsqueda por el proveedor para que si se esta validando que el proveedor que
	 * se esta enviando tenga efectivamente el codigo, en caso de no tenerlo, regrese nulo
	 * 
	 * @param idMNC: Identificador del MNC
	 * @param pProveedor: Objeto con la información del proveedor asignado
	 * @return MNC encontrado
	 */
	List<RangoMNC> findCodigoRedMovilPorProveedor(Proveedor pProveedor);
	
	/**
	 * Método que permite saber si un MNC está registrado en la tabla de rango
	 * @param mnc. Código de red móvil a consultar
	 * @return true cueando está asignado.
	 */
	 boolean existeRangoMncAsigado(MNC mnc, BigDecimal idProveedor)throws Exception;
	 
	 /**
	 * Método que permite saber si un MNC está registrado  en la tabla de rango para un PST específico
	 * @param pst. pst al que deberá estar asignado
	 * @return true cueando está asignado.
	 */
	 boolean existeRangoMncAsigadoPorProveedor(Proveedor pst)throws Exception;
	
    /**
     * Método que obtiene el registro de un rango_mnc por el mnc relacionado
     * @param MNC con el que se hará la consulta y se utilizara de parámetro en el where
     * @return registro encontrado
     * @throws Exception
     */
     RangoMNC obtenerRangoMNCPorMNC(MNC mnc) throws Exception;
     
     /**
      * Recupera el Rango original donde esta contenida la fracción indicada por los parámetros.
      * @param mcc Identificador de país.
      * @param mnc Indentificador del código.
      * @param pNumInicial Inicio de rango
      * @param pNumFinal Fin de rango
      * @param proveedor Asignatario del rango.
      * @return RangoMNC
      */
     RangoMNC getRangoMncParametros(BigDecimal mcc, BigDecimal mnc, String msinInicio,
 	        String msinFinal, Proveedor proveedor);

     /**
      * Recupera un Rango en función de los parámetros dados.
      * @param pClaveServicio Identificador de la Clave de Servicio.
      * @param pSna Indentificador de la Serie.
      * @param pNumInicial Inicio del Rango.
      * @param pAsignatario Asignatario del rango.
      * @return RangoSerieNng
      */
     RangoMNC getDataRangoMnc(BigDecimal mcc, BigDecimal mnc, String msinInicio, Proveedor proveedor) ;
     
     /**
      * Recupera un el id tipo de solicitud de la tabla RANGO_MNC.
      * @param idMNC: Identificador del MNC
      * @param idSolicitud: Identificador de la solicitud
      * @return Integer encontrado
      */
     Integer recuperaIdTipoSolicitudByIdmncAndIdSolicitud(BigDecimal idMNC, BigDecimal idSolicitud);
     
}
