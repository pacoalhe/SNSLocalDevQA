package mx.ift.sns.negocio;

import java.util.ArrayList;
import java.util.List;

import mx.ift.sns.modelo.bitacora.Bitacora;
import mx.ift.sns.negocio.utils.excel.ExcelCabeceraInfo;
import mx.ift.sns.negocio.utils.excel.ExcelCeldaInfo;
import mx.ift.sns.negocio.utils.excel.ExportarExcel;
import mx.ift.sns.negocio.utils.excel.IExportarExcel;
import mx.ift.sns.utils.date.FechasUtils;

import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Genera un fichero Excel con la información de la consulta de bitácora. */
public class ExportBitacora implements IExportarExcel {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ExportBitacora.class);

    /** Lista de historico. */
    private List<Bitacora> listaBitacora;

    /** Cabecera del Excel de Consulta del historico de series NNG. */
    private String[] textosCabecera = {"Fecha y Hora", "Usuario", "PST", "Módulo", "Submódulo", "Descripción"};

    /** Libro Excel para el reporte. */
    private SXSSFWorkbook workBook = null;

    /**
     * Constructor.
     * @param pListaHistorico reporte
     */
    public ExportBitacora(List<Bitacora> pListaBitacora) {

        this.listaBitacora = pListaBitacora;
        workBook = new SXSSFWorkbook(5000);
        workBook.setCompressTempFiles(true);
    }

    @Override
    public SXSSFWorkbook getLibroExcel() {
        return workBook;
    }

    @Override
    public ExcelCabeceraInfo getCabecera() {
        ExcelCabeceraInfo ehi = new ExcelCabeceraInfo();
        ehi.setTitulos(textosCabecera);
        ehi.setCellFont(ExportarExcel.ARIAL_12_BOLD);
        ehi.setCellStyle(ExportarExcel.ESTILO_GENERAL_CENTRADO);
        ehi.setInmovilizarCabecera(true);

        return ehi;
    }

    @Override
    public ArrayList<ExcelCeldaInfo[]> getContenido() {

        ArrayList<ExcelCeldaInfo[]> contenido = new ArrayList<ExcelCeldaInfo[]>();
        ExcelCeldaInfo[] contenidoFila = null;
        ExcelCeldaInfo celda = null;

        try {
            for (Bitacora bitacora : listaBitacora) {
                // Nueva Fila
                int contSerie = 0;
                contenidoFila = this.nuevaFila(contenido);

                celda = new ExcelCeldaInfo(FechasUtils.fechaHoursToString(bitacora.getFecha()), null, null, true);
                contenidoFila[contSerie++] = celda;

                celda = new ExcelCeldaInfo(bitacora.getUsuario().getNombre(), null, null, true);
                contenidoFila[contSerie++] = celda;

                celda = new ExcelCeldaInfo(bitacora.getProveedor() != null ? bitacora.getProveedor().getNombre() : "", null, null, true);
                contenidoFila[contSerie++] = celda;

                celda = new ExcelCeldaInfo(bitacora.getModulo() != null ? bitacora.getModulo().getNombreModulo() : "", null, null, true);
                contenidoFila[contSerie++] = celda;

                celda = new ExcelCeldaInfo(bitacora.getSubmodulo() != null ? bitacora.getSubmodulo().getNombreSubmodulo() : "", null, null, true);
                contenidoFila[contSerie++] = celda;

                celda = new ExcelCeldaInfo(bitacora.getDescripcion(), null, null, true);
                contenidoFila[contSerie++] = celda;

            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage());
        }
        return contenido;
    }

    /**
     * Agrega una nueva fila al contenedor de filas.
     * @param pConteneder Contenedor de filas
     * @return nueva fila para ser editada
     */
    private ExcelCeldaInfo[] nuevaFila(ArrayList<ExcelCeldaInfo[]> pConteneder) {
        ExcelCeldaInfo[] contenidoFila = new ExcelCeldaInfo[textosCabecera.length];
        pConteneder.add(contenidoFila);
        return contenidoFila;
    }

}
