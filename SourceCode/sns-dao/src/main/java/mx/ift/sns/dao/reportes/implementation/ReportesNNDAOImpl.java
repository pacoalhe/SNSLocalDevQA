package mx.ift.sns.dao.reportes.implementation;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.reportes.IReportesNNDAO;
import mx.ift.sns.modelo.ng.RangoSerie;

/**
 * Implementación de los métodos para base de datos de los reportes de NN
 * @author Roberto Shirásago Domínguez
 */
@Named
public class ReportesNNDAOImpl extends BaseDAO<RangoSerie> implements IReportesNNDAO {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ReportesNNDAOImpl.class);

    @SuppressWarnings("unchecked")
	@Override
    public StringBuilder obtenerPlanNacionalNumeracionPST() {

    	StringBuffer sbquery = new StringBuffer(" ");
    	sbquery.append("SELECT DESC_REGION AS ZONA, CDG_NIR, ID_SERIE, N_INICIO, N_FINAL, TO_NUMBER(N_FINAL) - TO_NUMBER(N_INICIO) AS Ocupacion, ");
    	sbquery.append("CASE WHEN COD_TIPO_RED = 'M' THEN (COD_TIPO_RED || ' - ' || ID_TIPO_MODALIDAD) ELSE COD_TIPO_RED END AS tipoModalidad, ");
    	sbquery.append("COD_ESTATUS_RANGO, NOM_PST, NOMC_PST, ID_OPERADOR, OFICIO_SOL_ASIG, FECHA_SOL_ASIG, IDO_PNN, IDA_PNN ");
    	sbquery.append("FROM DETALLE_RANGO_ASIGNADO_NG_VM det ORDER BY det.ID_DET_RANG_ASIG_NG ASC ");


    	if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("QUERY reportes NN CSV No.1: " + sbquery.toString());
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
    		resultado.append("ZONA").append(",").append("Número inicial").append(",")
    		.append("Número final").append(",").append("Ocupación").append(",").append("Modalidad").append(",")
    		.append("Estatus").append(",").append("Razón social").append(",").append("Nombre corto").append(",")
    		.append("Id_Operador").append(",").append("Oficio_asignación").append(",").append("Fecha_asignación").append(",")
    		.append("IDO").append(",").append("IDA").append("\n");

    		for (Object[] fila : lista) {

    			//ZONA
    			resultado.append(fila[0].toString()).append(",");

    			//NUMERO INICIAL
    			resultado.append(fila[1].toString() + this.getSnaAsString(fila[1].toString(), fila[2].toString()) + StringUtils.leftPad(fila[3].toString(), 4, '0')).append(",");
 
    			//NUMERO FIN
    			resultado.append(fila[1].toString() + this.getSnaAsString(fila[1].toString(), fila[2].toString()) + StringUtils.leftPad(fila[4].toString(), 4, '0')).append(",");

    			//OCUPACION
    			resultado.append(fila[5].toString()).append(",");

    			//MODALIDAD
    			resultado.append(fila[6].toString()).append(",");

    			//ESTATUS
    			resultado.append(fila[7] != null ? fila[7].toString() : "").append(",");

    			//RAZON SOCIAL
    			resultado.append(fila[8].toString()).append(",");

    			//NOMBRE CORTO
    			resultado.append(fila[9].toString()).append(",");

    			//ID_OPERADOR
    			resultado.append(fila[10] != null ? fila[10].toString() : "").append(",");

    			//OFICIO ASIGNACION
    			resultado.append(fila[11] != null ? fila[11].toString() : "").append(",");

    			//FECHA ASIGNACION
    			resultado.append(fila[12] != null ? fila[12].toString() : "").append(",");

    			//IDO
    			resultado.append(fila[13].toString()).append(",");

    			//IDA
    			resultado.append(fila[14].toString());
    			
    			resultado.append("\n");
    		}
    		
    	} catch (Exception e) {
        	LOGGER.error("Ocurrio un error al transformar la lista resultado del query a StringBuilder en el metodo obtenerPlanNacionalNumeracionPST",e);
        }

    	return resultado;
    }

    /**
     * Método que añade al SNA tantos 0 a la izquierda dependiendo del tamaño del NIR.
     * @return String
     * @throws Exception Exception
     */
    public String getSnaAsString(String nir, String idSerie) throws Exception {
        if (nir.length() == 3) {
            return StringUtils.leftPad(idSerie, 3, '0');
        } else if (nir.length() == 2) {
            return StringUtils.leftPad(idSerie, 4, '0');
        } else {
            return StringUtils.leftPad(idSerie, 5, '0');
        }
    }
}
