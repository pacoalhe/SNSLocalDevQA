package mx.ift.sns.negocio.utils;

import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cauto.formatos.EFormatoH3107;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class FuncionesGenerales {

    private static final Logger LOGGER = LoggerFactory.getLogger(FuncionesGenerales.class);

    /** Constante del log de la clase */
    // private static final Logger LOGGER = LoggerFactory.getLogger(FuncionesGenerales.class);

    public FuncionesGenerales() {
        // TODO Auto-generated constructor stub
    }

    /**
     * Método para descomponer una numeracion que contiene nir/sna/numeracin
     * @param numeracionCompleta: cadena con la numeracion completa
     * @return mapa con los valores descompuestos
     */
    public Map<String, String> descomponerNumeracion(String numeracionCompleta) {

        Map<String, String> numeracionPartes = new HashMap<String, String>();
        String codigoNir = "";
        String idSerie = "";
        String numeracion = "";

        String primerosDosDigitos = numeracionCompleta.substring(0, 2);

        if (primerosDosDigitos.equals("55") || primerosDosDigitos.equals("56") || primerosDosDigitos.equals("33")
                || primerosDosDigitos.equals("81")) {
            codigoNir = numeracionCompleta.substring(0, 2);
            idSerie = numeracionCompleta.substring(2, 6);
            numeracion = numeracionCompleta.substring(6, 10);
        } else {
            codigoNir = numeracionCompleta.substring(0, 3);
            idSerie = numeracionCompleta.substring(3, 6);
            numeracion = numeracionCompleta.substring(6, 10);
        }

        numeracionPartes.put("NIR", codigoNir);
        numeracionPartes.put("SNA", idSerie);
        numeracionPartes.put("NUMERACION", numeracion);

        return numeracionPartes;
    }

    /**
     * get workbook, if xls -> HSSFWorkbook, else ->XSSFWorkbook
     * @param file
     * @param fileName
     * @return Workbook
     * @throws IOException
     */
    public static Workbook getWorkBook(FileInputStream file, String fileName) throws IOException {
        Workbook archivo = null;
        if (fileName.split("\\.")[1].equals("xls")){
            archivo = new HSSFWorkbook(file);
        }else{
            archivo = new XSSFWorkbook(file);
        }
        return archivo;
    }

    /**
     * Convierte el valor de String a Double
     * @param value
     * @return 0 -> Excepcion
     */
    @Deprecated
    public static BigDecimal convertStringToDouble(String value){
        BigDecimal bd = BigDecimal.ZERO;
        try {
            bd = new BigDecimal(value);
            bd.doubleValue();
        }catch (Exception e){
            LOGGER.error(e.getMessage());
        }
        return bd;
    }
    public static String formatIdoIdaToSring(BigDecimal idoIda) {
    	if(idoIda==null) {
    		return null;
    	}
    	return String.format("%3s", idoIda.toString()).replace(' ', '0');
    }


    public static String formatRango(BigDecimal claveServicio, BigDecimal sna, String numeracion){
        StringBuilder rangoDiezDigitos = new StringBuilder(String.format("%03d", claveServicio.intValue()));
        rangoDiezDigitos.append(String.format("%03d", sna.intValue()));
        rangoDiezDigitos.append(numeracion);
        return rangoDiezDigitos.toString();
    }
}
