package mx.ift.sns.negocio.cauto;

import junit.framework.TestCase;
import mx.ift.sns.negocio.utils.TipoFET;
import mx.ift.sns.negocio.utils.UsoFET;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;


@ExtendWith(MockitoExtension.class)
public class ValidacionesAutomaticasTest extends TestCase {

        private static XSSFWorkbook workbook = null;
        private static XSSFSheet spreadsheet = null;
        private static XSSFRow row = null;


        @Override
        protected void setUp() throws Exception {
                super.setUp();
                //create new workbook
                workbook = new XSSFWorkbook();
                //create spreadsheet with a name
                spreadsheet = workbook.createSheet("new sheet");
                //create first row on a created spreadsheet
                row = spreadsheet.createRow(0);
        }

        public void testValidaCeldaNombreProveedorOk() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "OPERADORA SORCEL, S.A. DE C.V.";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                Assertions.assertTrue(validacionesAutomaticas.validaCeldaNombreProveedor(cell));
            }

        public void testValidaCeldaNombreProveedorErr() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "OPERADORA SORCEL del áño , S.A. DE C.V.";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                Assertions.assertFalse(validacionesAutomaticas.validaCeldaNombreProveedor(cell));
        }

        public void testValidarCeldaTipoFechaOK() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "12/10/2024";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertFalse(validacionesAutomaticas.validarCeldaTipoFecha(cell));
        }

    public void testValidarCeldaTipoFechaOKNumeric() {
        ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
        //create first cell on created row
        CellStyle cellStyle = workbook.createCellStyle();
        CreationHelper createHelper = workbook.getCreationHelper();
        cellStyle.setDataFormat(
                createHelper.createDataFormat().getFormat("dd/MM/yyyy"));

        XSSFCell cell = row.createCell(0);
        cell.setCellValue(new Date());
        cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
        cell.setCellStyle(cellStyle);

        Assertions.assertFalse(validacionesAutomaticas.validarCeldaTipoFecha(cell));
    }

        public void testValidarCeldaTipoFechaError() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "12-10-2024";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertTrue(validacionesAutomaticas.validarCeldaTipoFecha(cell));
        }

        public void testValidarCeldaTipoFechaErrorMalformat() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "2024/10/12";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertTrue(validacionesAutomaticas.validarCeldaTipoFecha(cell));
        }

        public void testValidarCeldaTipoFechaErrorMesDiaYear() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "12/30/2024";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertTrue(validacionesAutomaticas.validarCeldaTipoFecha(cell));
        }

    public void testValidarIDOorIDAOK() {
            ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
            String name = "IDA";
            //create first cell on created row
            XSSFCell cell = row.createCell(0);
            cell.setCellValue(name);
            cell.setCellType(XSSFCell.CELL_TYPE_STRING);
            Assertions.assertNotNull(validacionesAutomaticas.validarIDOorIDA(cell, "IDA"));
    }

        public void testValidarIDOorIDAError() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertNull(validacionesAutomaticas.validarIDOorIDA(cell, "IDO"));
        }

        public void testValidarCeldaFETValidoFET() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue("FET096755AU-517059");
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertFalse(validacionesAutomaticas.validarCeldaFET(cell));
        }

        public void testValidarCeldaFETValidoFER() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue("FER096755AU-517059");
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertFalse(validacionesAutomaticas.validarCeldaFET(cell));
        }

        public void testValidarCeldaFETValidoErrorFET() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "PRU096755AU-517059";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertTrue(validacionesAutomaticas.validarCeldaFET(cell));
        }

        public void testValidarCeldaFETValidoErrorGuion() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "PRU096755AUW517059";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertTrue(validacionesAutomaticas.validarCeldaFET(cell));
        }

        public void testValidarCeldaFETValidoErrorUltimosNumeros() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "PRU096755AU-LETRAS";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertTrue(validacionesAutomaticas.validarCeldaFET(cell));
        }

        public void testValidarCeldaFETValidoErrorTipoFET() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String name = "PRU096755NA-LETRAS";
                //create first cell on created row
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(name);
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                Assertions.assertTrue(validacionesAutomaticas.validarCeldaFET(cell));
        }

    public void testValidaSINullOk() {
            ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
            //create first cell on created row
            XSSFCell cell = null;
            Assertions.assertTrue(validacionesAutomaticas.validaSINull(cell));

            String name = null;
            //create first cell on created row
            XSSFCell cell2 = row.createCell(0);
            cell2.setCellValue(name);
            cell2.setCellType(XSSFCell.CELL_TYPE_STRING);
            Assertions.assertTrue(validacionesAutomaticas.validaSINull(cell2));

            String nameEmpty = "";
            //create first cell on created row
            XSSFCell cell3 = row.createCell(0);
            cell3.setCellValue(nameEmpty);
            cell3.setCellType(XSSFCell.CELL_TYPE_STRING);
            Assertions.assertTrue(validacionesAutomaticas.validaSINull(cell3));

            //create first cell on created row
            XSSFCell cell4 = row.createCell(0);
            cell4.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
            Assertions.assertTrue(validacionesAutomaticas.validaSINull(cell4));
    }

        public void testClearStringOk() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
            String namePSt = "ÁÉÍÓÚ";
            String nameOK = "AEIOU";
            Assertions.assertTrue(validacionesAutomaticas.clearString(namePSt).equals(nameOK));
        }

        public void testValidaFormatoNumericoConCerosOk(){
                int numeroCeros = 3;
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                XSSFCell cell = row.createCell(0);
                cell.setCellValue("001");
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);

                Assertions.assertTrue(validacionesAutomaticas.validaFormatoNumericoConCeros(cell, numeroCeros));

        }

        public void testValidaFormatoNumericoConCerosErr(){
                int numeroCeros = 3;
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                XSSFCell cell = row.createCell(0);
                cell.setCellValue("SRT");
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);

                XSSFCell cell2 = row.createCell(0);
                cell.setCellValue("0R4");
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);

                XSSFCell cell3 = row.createCell(0);
                cell.setCellValue("0012");
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);

                Assertions.assertFalse(validacionesAutomaticas.validaFormatoNumericoConCeros(cell, numeroCeros));
                Assertions.assertFalse(validacionesAutomaticas.validaFormatoNumericoConCeros(cell2, numeroCeros));
                Assertions.assertFalse(validacionesAutomaticas.validaFormatoNumericoConCeros(cell3, numeroCeros));
        }

        public void testTieneAcentosOk() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String cadena = "No probemos con acentos Así";
                Assertions.assertTrue(validacionesAutomaticas.tieneAcentos(cadena));
        }

        public void testTieneAcentosErr() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String cadena = "Esta cadena no tiene acentos";
                Assertions.assertFalse(validacionesAutomaticas.tieneAcentos(cadena));
        }

        public void testTieneMinusculasOk() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String cadena = "No probemos con acentos Así";
                Assertions.assertTrue(validacionesAutomaticas.tieneMinusculas(cadena));
        }

        public void testTieneMinusculasErr() {
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                String cadena = "VALIDEMOS SI TIENE MINUSCULA";
                Assertions.assertFalse(validacionesAutomaticas.tieneMinusculas(cadena));
        }

        public void testTieneComas(){
                XSSFCell cell = row.createCell(0);
                cell.setCellValue("1,000");
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                Assertions.assertTrue(validacionesAutomaticas.tieneComas(cell));
        }

        public void testTieneComasNoComas(){
                XSSFCell cell = row.createCell(0);
                cell.setCellValue("1000");
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                Assertions.assertFalse(validacionesAutomaticas.tieneComas(cell));
        }

        public void testEsNumericoEntero(){
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(1);
                cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                Assertions.assertTrue(validacionesAutomaticas.esNumericoEntero(cell));
        }

        public void testEsNumericoEnteroErr(){
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(1.12);
                cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                Assertions.assertFalse(validacionesAutomaticas.esNumericoEntero(cell));
        }

        public void testValidarValorMultiploMil(){
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(3000);
                cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                Assertions.assertFalse(validacionesAutomaticas.validarValorMultiploMil(cell));
        }
        public void testValidarValorMultiploMilErr(){
                XSSFCell cell = row.createCell(0);
                cell.setCellValue(30101);
                cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
                ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
                Assertions.assertTrue(validacionesAutomaticas.validarValorMultiploMil(cell));

                XSSFCell cell2 = row.createCell(0);
                cell2.setCellValue(30101.10);
                cell2.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
                Assertions.assertTrue(validacionesAutomaticas.validarValorMultiploMil(cell2));
        }

    public void testEsAlfanumerico() {
        ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
        String cadena= "768565";
        Assertions.assertTrue(validacionesAutomaticas.esAlfanumerico(cadena));
    }

    public void testEsAlfanumericoError() {
        ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
        String cadena= "768565.Adw";
        Assertions.assertFalse(validacionesAutomaticas.esAlfanumerico(cadena));
    }

    public void testValidaCelNumOTextConNumeroFalseNumeric() {
        ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
        //create first cell on created row
        XSSFCell cell = row.createCell(0);
        cell.setCellValue(23.45);
        cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
        Assertions.assertFalse(validacionesAutomaticas.validaCelNumOTextConNumero(cell));
    }

    public void testValidaCelNumOTextConNumeroFalseString() {
        ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
        //create first cell on created row
        XSSFCell cell = row.createCell(0);
        cell.setCellValue("23.45");
        cell.setCellType(XSSFCell.CELL_TYPE_STRING);
        Assertions.assertFalse(validacionesAutomaticas.validaCelNumOTextConNumero(cell));
    }

    public void testValidaCelNumOTextConNumeroOKString() {
        ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
        //create first cell on created row
        XSSFCell cell = row.createCell(0);
        cell.setCellValue("23");
        cell.setCellType(XSSFCell.CELL_TYPE_STRING);
        Assertions.assertTrue(validacionesAutomaticas.validaCelNumOTextConNumero(cell));
    }

    public void testValidaCelNumOTextConNumeroOKNumeric() {
        ValidacionesAutomaticas validacionesAutomaticas= new ValidacionesAutomaticas();
        //create first cell on created row
        XSSFCell cell = row.createCell(0);
        cell.setCellValue(23);
        cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
        Assertions.assertTrue(validacionesAutomaticas.validaCelNumOTextConNumero(cell));
    }
}