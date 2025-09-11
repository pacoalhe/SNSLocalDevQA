package mx.ift.sns.dao.reportes.implementation;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.reportes.IReportesCPSIDAO;
import mx.ift.sns.modelo.cpsi.CodigoCPSI;

/**
 * Implementación de los métodos para base de datos de los reportes de CPSI
 * @author Silvia Esther Miranda Bravo
 */
@Named
public class ReportesCPSIDAOImpl extends BaseDAO<CodigoCPSI> implements IReportesCPSIDAO {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ReportesCPSIDAOImpl.class);

    /** Número de Bits del Identificador de Región. */
    public static final byte ID_REGION_BITS = 3;

    /** Número de Bits del Identificador de Red. */
    public static final byte ID_RED_BITS = 8;

    /** Número de Bits del Identificador del Código CPSI. */
    public static final byte ID_CPSI_BITS = 3;
    
    /** Posibles valores del CPSI (14 Bits 16.384 valores). */
    public static final byte CPSI_MAX_BITS = ID_REGION_BITS + ID_RED_BITS + ID_CPSI_BITS;

    @SuppressWarnings("unchecked")
	@Override
	public StringBuilder obtenerReporteCPSIAsignadosParaPST() {

		StringBuffer sbquery = new StringBuffer(" ");
		sbquery.append("SELECT cc.ID_CPSI AS DECIMAL_TOTAL, cp.NOMBRE AS CONCESIONARIO, cec.DESCRIPCION ");
		sbquery.append("FROM CAT_CPSI cc ");
		sbquery.append("INNER JOIN CAT_PST cp ON cc.ID_PST = cp.ID_PST ");
		sbquery.append("INNER JOIN CAT_ESTATUS_CPSI cec ON cc.ID_ESTATUS_CPSI = cec.ID_ESTATUS_CPSI ");

		if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY reportes CPSI CSV No.1: " + sbquery.toString());
        }

		StringBuilder resultado = new StringBuilder(); 
		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();
    	
    	try {
    		//BOM (Byte Order Mark) al inicio del archivo CSV. Este BOM es reconocido por Excel y
    		//ayuda a interpretar correctamente los caracteres especiales
    		resultado.append("\uFEFF");

    		//Agregamos los titulos
    		resultado.append("Decimal segmentado").append(",").append("Decimal total").append(",")
    		.append("Binario total").append(",").append("Concesionario").append(",").append("Estatus").append("\n");
    		
	        for (Object[] fila : lista) {

	        	//Decimal segmentado
	        	resultado.append(this.getFormatoDecimal(fila[0].toString())).append(",");

	        	//Decimal total
	        	resultado.append(fila[0].toString()).append(",");

	        	//Binario total
	        	resultado.append("'" + this.getBinario(fila[0].toString())).append(",");

	        	//Concesionario
	        	resultado.append(fila[1].toString().replaceAll(",", "")).append(",");

	        	//Estatus
	        	resultado.append(fila[2].toString());

	        	resultado.append("\n");
	        }

    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a StringBuilder en el metodo obtenerReporteCPSIAsignadosParaPST",e);
        }

		return resultado;
	}

    @SuppressWarnings("unchecked")
    @Override
	public StringBuilder obtenerReporteCPSIAsignadosParaIFT() {
		
    	StringBuffer sbquery = new StringBuffer(" ");
    	sbquery.append("SELECT cc.ID_CPSI AS DECIMAL_TOTAL, equip.NOMBRE AS NOMBRE_EQUIPO, ");
    	sbquery.append("CASE WHEN equip.TIPO = '1' THEN 'SP' WHEN equip.TIPO = '2' THEN 'STP' WHEN equip.TIPO = '3' THEN 'SCP' END AS TIPO_EQUIPO, ");
    	sbquery.append("cp.NOMBRE AS CONCESIONARIO, cec.DESCRIPCION AS ESTATUS, ");
    	sbquery.append("CASE WHEN ss.ID_TIPO_SOLICITUD = 14 THEN ss.NUM_OFICIO_SOLICITANTE ELSE NULL END AS OFICIO_ASIGNACION, ");
    	sbquery.append("CASE WHEN ss.ID_TIPO_SOLICITUD = 14 THEN TO_CHAR(ss.FECHA_ASIGNACION,'DD/MM/YYYY') ELSE NULL END AS FECHA_ASIGNACION, ");
    	sbquery.append("CASE WHEN ss.ID_TIPO_SOLICITUD = 15 THEN ss.NUM_OFICIO_SOLICITANTE ELSE NULL END AS OFICIO_CESION, ");
    	sbquery.append("CASE WHEN ss.ID_TIPO_SOLICITUD = 15 THEN TO_CHAR(ss.FECHA_ASIGNACION,'DD/MM/YYYY') ELSE NULL END AS FECHA_CESION, ");
    	sbquery.append("lib.FECHA_LIBERACION, lib.OFICIO_LIBERACION, lib.FECHA_INICIO_RESERVA, lib.FECHA_FIN_RESERVA ");
    	sbquery.append("FROM CAT_CPSI cc ");
    	sbquery.append("INNER JOIN CAT_PST cp ON cc.ID_PST = cp.ID_PST ");
    	sbquery.append("INNER JOIN CAT_ESTATUS_CPSI cec ON cc.ID_ESTATUS_CPSI = cec.ID_ESTATUS_CPSI ");
    	sbquery.append("LEFT OUTER JOIN CAT_EQUIPO_SENAL_CPSI equip ON cc.ID_CPSI = equip.CPS ");
    	sbquery.append("LEFT OUTER JOIN SOL_SOLICITUD ss ON cc.ID_SOL_SOLICITUD = ss.ID_SOL_SOLICITUD ");
    	sbquery.append("LEFT OUTER JOIN ( ");
    	sbquery.append(" SELECT ID_CPSI, FECHA_ASIGNACION AS FECHA_LIBERACION, NUM_OFICIO_SOLICITANTE AS OFICIO_LIBERACION, ");
    	sbquery.append(" CASE WHEN FECHA_FIN_CUARENTENA IS NOT NULL THEN FECHA_IMPLEMENTACION ELSE NULL END AS FECHA_INICIO_RESERVA, ");
    	sbquery.append(" CASE WHEN FECHA_FIN_CUARENTENA IS NOT NULL THEN FECHA_FIN_CUARENTENA ELSE NULL END AS FECHA_FIN_RESERVA ");
    	sbquery.append(" FROM (");
    	sbquery.append("  SELECT cls.ID_CPSI, ss2.FECHA_ASIGNACION, ss2.NUM_OFICIO_SOLICITANTE, cls.FECHA_IMPLEMENTACION, cls.FECHA_FIN_CUARENTENA, ");
    	sbquery.append("  rank() over (partition by cls.ID_CPSI order by ss2.FECHA_ASIGNACION DESC) rnk ");
    	sbquery.append("  FROM CPSI_LIBERACION_SOLICITADA cls ");
    	sbquery.append("  INNER JOIN CPSI_SOLICITUD_LIBERACION csl ON cls.ID_SOL_SOLICITUD = csl.ID_SOL_SOLICITUD ");
    	sbquery.append("  INNER JOIN SOL_SOLICITUD ss2 ON cls.ID_SOL_SOLICITUD = ss2.ID_SOL_SOLICITUD ");
    	sbquery.append("  WHERE 1 = 1");
    	sbquery.append("  AND cls.ID_ESTATUS_LIBERACION != 'X'");
    	sbquery.append("  AND ss2.ID_ESTADO_SOLICITUD = 'T'");
    	sbquery.append(" ) a");
    	sbquery.append(" WHERE rnk = 1");
    	sbquery.append(") lib ON lib.ID_CPSI = cc.ID_CPSI ");
    	sbquery.append("ORDER BY cc.ID_CPSI ");

		if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY reportes CPSI CSV No.2: " + sbquery.toString());
        }

		StringBuilder resultado = new StringBuilder(); 
		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();
    	
    	try {
    		//BOM (Byte Order Mark) al inicio del archivo CSV. Este BOM es reconocido por Excel y
    		//ayuda a interpretar correctamente los caracteres especiales
    		resultado.append("\uFEFF");

    		//Agregamos los titulos
    		resultado.append("Decimal segmentado").append(",").append("Decimal total").append(",")
    		.append("Binario total").append(",").append("Nombre del equipo").append(",").append("Tipo de equipo").append(",")
    		.append("Concesionario").append(",").append("Estatus").append(",").append("Oficio de asignacion").append(",")
    		.append("Fecha de asignacion").append(",").append("Oficio de cesion").append(",").append("Fecha de cesion").append(",")
    		.append("Fecha liberacion").append(",").append("Oficio de liberacion").append(",").append("Fecha inicio reserva").append(",")
    		.append("Fecha fin reserva").append(",").append("Boletin UIT asignacion SANC").append("\n");

    		for (Object[] fila : lista) {

    			//Decimal segmentado
	        	resultado.append(this.getFormatoDecimal(fila[0].toString())).append(",");

	        	//Decimal total
	        	resultado.append(fila[0].toString()).append(",");

	        	//Binario total
	        	resultado.append("'" + this.getBinario(fila[0].toString())).append(",");
	        	
	        	//Nombre equipo
	        	resultado.append(fila[1] != null ? fila[1].toString() : "").append(",");
	        	
	        	//Tipo equipo
	        	resultado.append(fila[2] != null ? fila[2].toString() : "").append(",");

	        	//Concesionario
	        	resultado.append(fila[3].toString().replaceAll(",", "")).append(",");

	        	//Estatus
	        	resultado.append(fila[4].toString()).append(",");
	        	
	        	//Oficio asignacion
	        	resultado.append(fila[5] != null ? fila[5].toString() : "").append(",");
	        	
	        	//Fecha asignacion
	        	resultado.append(fila[6] != null ? fila[6].toString() : "").append(",");
	        	
	        	//Oficio cesion
	        	resultado.append(fila[7] != null ? fila[7].toString() : "").append(",");

	        	//Fecha cesion
	        	resultado.append(fila[8] != null ? fila[8].toString() : "").append(",");

	        	//Fecha liberacion
	        	resultado.append(fila[9] != null ? fila[9].toString() : "").append(",");

	        	//Oficio liberacion
	        	resultado.append(fila[10] != null ? fila[10].toString() : "").append(",");

	        	//Fecha inicio reserva
	        	resultado.append(fila[11] != null ? fila[11].toString() : "").append(",");

	        	//Fecha fin reserva
	        	resultado.append(fila[12] != null ? fila[12].toString() : "").append(",");

	        	//Boletin UIT asignacion SANC
	        	resultado.append(this.getFormatoBoletinUIT(fila[0].toString()));

	        	resultado.append("\n");
    		}
    	
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a StringBuilder en el metodo obtenerReporteCPSIAsignadosParaIFT",e);
        }

		return resultado;
	}

    @SuppressWarnings("unchecked")
    @Override
    public StringBuilder obtenerReporteCPSIEnReserva() {

    	StringBuffer sbquery = new StringBuffer(" ");
    	sbquery.append("SELECT PST, IDO, ID_CPSI, ESTATUS, OFICIO_LIBERACION, FECHA_LIBERACION ");
    	sbquery.append("FECHA_INICIO_RESERVA , FECHA_FIN_RESERVA  ");
    	sbquery.append("FROM ( ");
    	sbquery.append(" SELECT cp.NOMBRE AS PST, cp.IDO, cls.ID_CPSI, cel.DESCRIPCION AS ESTATUS, ss2.NUM_OFICIO_SOLICITANTE AS OFICIO_LIBERACION, ");
    	sbquery.append(" ss2.FECHA_ASIGNACION AS FECHA_LIBERACION, cls.FECHA_IMPLEMENTACION AS FECHA_INICIO_RESERVA, cls.FECHA_FIN_CUARENTENA AS FECHA_FIN_RESERVA, ");
    	sbquery.append(" rank() over (partition by cls.ID_CPSI order by ss2.FECHA_ASIGNACION DESC) rnk ");
    	sbquery.append(" FROM CPSI_LIBERACION_SOLICITADA cls ");
    	sbquery.append(" INNER JOIN CPSI_SOLICITUD_LIBERACION csl ON cls.ID_SOL_SOLICITUD = csl.ID_SOL_SOLICITUD ");
    	sbquery.append(" INNER JOIN SOL_SOLICITUD ss2 ON cls.ID_SOL_SOLICITUD = ss2.ID_SOL_SOLICITUD ");
    	sbquery.append(" INNER JOIN CAT_PST cp ON cp.ID_PST = ss2.ID_PST_SOLICITANTE ");
    	sbquery.append(" INNER JOIN CAT_ESTATUS_LIBERACION cel ON cel.ID_ESTATUS_LIBERACION = cls.ID_ESTATUS_LIBERACION ");
    	sbquery.append(" WHERE 1 = 1 ");
    	sbquery.append(" AND cls.ID_ESTATUS_LIBERACION != 'X' ");
    	sbquery.append(" AND ss2.ID_ESTADO_SOLICITUD IN ('T','E') ");
    	sbquery.append(" AND cls.FECHA_FIN_CUARENTENA IS NOT NULL ");
    	sbquery.append(") a");
    	sbquery.append(" WHERE rnk = 1");

    	if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY reportes CPSI CSV No.3: " + sbquery.toString());
        }

		StringBuilder resultado = new StringBuilder(); 
		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();
 
    	try {
    		//BOM (Byte Order Mark) al inicio del archivo CSV. Este BOM es reconocido por Excel y
    		//ayuda a interpretar correctamente los caracteres especiales
    		resultado.append("\uFEFF");

    		//Agregamos los titulos
    		resultado.append("PST").append(",").append("IDO").append(",").append("Decimal segmentado").append(",")
    		.append("Decimal total").append(",").append("Binario total").append(",").append("Estatus").append(",")
    		.append("Oficio Liberacion").append(",").append("Fecha Liberacion").append(",").append("Fecha de reserva").append(",")
    		.append("Fecha fin de reserva").append("\n");

	        for (Object[] fila : lista) {

	        	//PST
	        	resultado.append(fila[0].toString()).append(",");

	        	//IDO
	        	resultado.append(fila[1].toString()).append(",");

	        	//Decimal segmentado
	        	resultado.append(this.getFormatoDecimal(fila[2].toString())).append(",");

	        	//Decimal total
	        	resultado.append(fila[2].toString()).append(",");

	        	//Binario total
	        	resultado.append("'" + this.getBinario(fila[2].toString())).append(",");

	        	//Estatus
	        	resultado.append(fila[3].toString()).append(",");

	        	//Oficio liberacion
	        	resultado.append(fila[4] != null ? fila[4].toString() : "").append(",");

	        	//Fecha liberacion
	        	resultado.append(fila[5] != null ? fila[5].toString() : "").append(",");

	        	//Fecha reserva
	        	resultado.append(fila[6] != null ? fila[6].toString() : "").append(",");

	        	//Fecha fin reserva
	        	resultado.append(fila[7] != null ? fila[7].toString() : "").append(",");

	        	resultado.append("\n");
	        }

    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a StringBuilder en el metodo obtenerReporteCPSIAsignadosParaPST",e);
        }

		return resultado;
    }
    
    
    @SuppressWarnings("unchecked")
    @Override
    public StringBuilder obtenerReporteCPSILiberados(Date fechaInicioLiberacion, Date fechaFinLiberacion) {

    	StringBuffer sbquery = new StringBuffer(" ");
    	sbquery.append("SELECT cp.NOMBRE AS PST, cp.IDO, cls.ID_CPSI, cel.DESCRIPCION AS ESTATUS, ss2.NUM_OFICIO_SOLICITANTE AS OFICIO_LIBERACION, ");
    	sbquery.append("ss2.FECHA_ASIGNACION AS FECHA_LIBERACION, ");
    	sbquery.append("CASE WHEN cls.FECHA_FIN_CUARENTENA IS NOT NULL THEN cls.FECHA_IMPLEMENTACION ELSE NULL END AS FECHA_INICIO_RESERVA, ");
    	sbquery.append("CASE WHEN cls.FECHA_FIN_CUARENTENA IS NOT NULL THEN cls.FECHA_FIN_CUARENTENA ELSE NULL END AS FECHA_FIN_RESERVA ");
    	sbquery.append("FROM CPSI_LIBERACION_SOLICITADA cls ");
    	sbquery.append("INNER JOIN CPSI_SOLICITUD_LIBERACION csl ON cls.ID_SOL_SOLICITUD = csl.ID_SOL_SOLICITUD ");
    	sbquery.append("INNER JOIN SOL_SOLICITUD ss2 ON cls.ID_SOL_SOLICITUD = ss2.ID_SOL_SOLICITUD ");
    	sbquery.append("INNER JOIN CAT_PST cp ON cp.ID_PST = ss2.ID_PST_SOLICITANTE ");
    	sbquery.append("INNER JOIN CAT_ESTATUS_LIBERACION cel ON cel.ID_ESTATUS_LIBERACION = cls.ID_ESTATUS_LIBERACION ");
    	sbquery.append("WHERE 1 = 1 ");
    	sbquery.append("AND cls.ID_ESTATUS_LIBERACION = 'L' ");
    	sbquery.append("AND ss2.ID_ESTADO_SOLICITUD IN ('T','E') ");

    	if (fechaInicioLiberacion != null && fechaFinLiberacion != null) {
    		sbquery.append("AND ss2.FECHA_ASIGNACION BETWEEN TO_DATE('10/08/2023','dd/MM/yyyy') AND TO_DATE('31/12/2023','dd/MM/yyyy') ");
    	}

    	if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY reportes CPSI CSV No.4: " + sbquery.toString());
        }

		StringBuilder resultado = new StringBuilder(); 
		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();
 
    	try {
    		//BOM (Byte Order Mark) al inicio del archivo CSV. Este BOM es reconocido por Excel y
    		//ayuda a interpretar correctamente los caracteres especiales
    		resultado.append("\uFEFF");
    		
    		resultado.append("PST").append(",").append("IDO").append(",").append("Decimal segmentado").append(",")
    		.append("Decimal total").append(",").append("Binario total").append(",").append("Estatus").append(",")
    		.append("Oficio Liberacion").append(",").append("Fecha de reserva").append(",").append("Fecha Liberacion").append("\n");
    		
    		for (Object[] fila : lista) {

    			//PST
	        	resultado.append(fila[0].toString()).append(",");

	        	//IDO
	        	resultado.append(fila[1].toString()).append(",");

	        	//Decimal segmentado
	        	resultado.append(this.getFormatoDecimal(fila[2].toString())).append(",");

	        	//Decimal total
	        	resultado.append(fila[2].toString()).append(",");

	        	//Binario total
	        	resultado.append("'" + this.getBinario(fila[2].toString())).append(",");

	        	//Estatus
	        	resultado.append(fila[3].toString()).append(",");

	        	//Oficio liberacion
	        	resultado.append(fila[4] != null ? fila[4].toString() : "").append(",");

	        	//Fecha reserva
	        	resultado.append(fila[6] != null ? fila[6].toString() : "").append(",");

	        	//Fecha fin reserva
	        	resultado.append(fila[7] != null ? fila[7].toString() : "").append(",");

	        	//Fecha liberacion
	        	resultado.append(fila[5] != null ? fila[5].toString() : "").append(",");

	        	resultado.append("\n");
    		}
    	
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a StringBuilder en el metodo obtenerReporteCPSIAsignadosParaPST",e);
        }

		return resultado;
    }


    @Override
    public StringBuilder obtenerReporteCPSIDevueltosPST() {
    	return null;
    }

    @Override
    public StringBuilder obtenerReporteCPSIPendienteDevolucion() {

    	return null;
    }

    @SuppressWarnings("unchecked")
	@Override
    public StringBuilder obtenerReporteCPSIPendienteCesion() {

    	StringBuffer sbquery = new StringBuffer(" ");
    	sbquery.append("");
    	sbquery.append("");
    	sbquery.append("");
    	sbquery.append("");
    	sbquery.append("");
    	sbquery.append("");
    	sbquery.append("");

    	if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY reportes CPSI CSV No.7: " + sbquery.toString());
        }

    	StringBuilder resultado = new StringBuilder(); 
		Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
    	List<Object[]> lista = new ArrayList<Object[]>();
    	lista = tquery.getResultList();

    	try {

    		//BOM (Byte Order Mark) al inicio del archivo CSV. Este BOM es reconocido por Excel y
    		//ayuda a interpretar correctamente los caracteres especiales
    		resultado.append("\uFEFF");
    		
    		resultado.append("PST cesionario").append(",").append("IDO del PST cesionario").append(",").append("PST cedente").append(",")
    		.append("IDO del PST cedente").append(",").append("Decimal segmentado").append(",").append("Decimal total").append(",")
    		.append("Binario total").append(",").append("Estatus").append(",").append("Oficio cesión").append(",").append("Fecha cesión")
    		.append(",").append("Fecha implementación de la cesión").append(",").append("Cedida?").append("\n");

    		for (Object[] fila : lista) {

    			//PST cesionario
	        	resultado.append(fila[0].toString()).append(",");

	        	//IDO cesionario
	        	resultado.append(fila[1] != null ? fila[1].toString() : "").append(",");

	        	//PST cedente
	        	resultado.append(fila[2].toString()).append(",");

	        	//IDO cedente
	        	resultado.append(fila[3] != null ? fila[3].toString() : "").append(",");

	        	//DECIMAL Segmentado
	        	resultado.append(fila[4].toString()).append(",");

	        	//Binario Total
	        	resultado.append(fila[5].toString()).append(",");

	        	//Estatus
	        	resultado.append(fila[5].toString()).append(",");

	        	//Oficio cesión
	        	resultado.append(fila[6] != null ? fila[6].toString() : "").append(",");

	        	//Fecha cesión
	        	resultado.append(fila[7] != null ? fila[7].toString() : "").append(",");

	        	//Fecha implementación
	        	resultado.append(fila[8] != null ? fila[8].toString() : "").append(",");

	        	//Cedida
	        	resultado.append(fila[9].toString());

	        	resultado.append("\n");
    		}
    		
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a StringBuilder en el metodo obtenerReporteCPSIPendienteCesion",e);
        }

		return resultado;
    }

    /**
     * Representación del código CPSI en binario (con 14 bits).
     * @return String codigo binario
     */
    private String getBinario(String idCPSI) {
        // Rellenamos con ceros a la izquierda hasta completar los 14 bits
        return StringUtils.leftPad(Integer.toBinaryString(Integer.valueOf(idCPSI)), CPSI_MAX_BITS, '0');
    }

    /**
     * Representación decimal de las 3 partes que forman un código CPSI, separadas con un guion.
     * @return String
     */
    private String getFormatoDecimal(String idCPSI) {

        String binario = this.getBinario(idCPSI);

        // Id de Región los 3 primers bits (0-3)
        String idRegion = binario.substring(0, ID_REGION_BITS);

        // Id de Red los 8 siguientes bits (3-11)
        String idRed = binario.substring(ID_REGION_BITS, (ID_REGION_BITS + ID_RED_BITS));

        // Ide de codigo CPSI los 3 siguientes bis (11-14)
        String idPunto = binario.substring((ID_REGION_BITS + ID_RED_BITS),
                (ID_REGION_BITS + ID_RED_BITS + ID_CPSI_BITS));

        // Formato decimal
        StringBuilder sbDecimal = new StringBuilder();
        sbDecimal.append(Integer.parseInt(idRegion, 2)).append("-");
        sbDecimal.append(Integer.parseInt(idRed, 2)).append("-");
        sbDecimal.append(Integer.parseInt(idPunto, 2));

        return sbDecimal.toString();
    }

    /**
     * Representación decimal de las 3 partes que forman un código CPSI, separadas con un guion.
     * @return String
     */
    private String getFormatoBoletinUIT(String idCPSI) {

        String binario = this.getBinario(idCPSI);

        // Id de Región los 3 primers bits (0-3)
        String idRegion = binario.substring(0, ID_REGION_BITS);

        // Id de Red los 8 siguientes bits (3-11)
        String idRed = binario.substring(ID_REGION_BITS, (ID_REGION_BITS + ID_RED_BITS));

        // Formato decimal
        StringBuilder sbDecimal = new StringBuilder();
        sbDecimal.append(Integer.parseInt(idRegion, 2)).append("-");
        sbDecimal.append(Integer.parseInt(idRed, 2));

        return sbDecimal.toString();
    }
}
