package mx.ift.sns.negocio.mnc;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.mnc.IReporteAnalisisAsignacionMNCDao;
import mx.ift.sns.modelo.pst.Proveedor;

/**
 * Clase para la generación del reporte de análisis de asignación de MNC para el solicitante
 * @author Roberto Shirásago Domínguez
 */
@Stateless(mappedName = "ReporteAnalisisAsignacionMNCService")
@Remote(IReporteAnalisisAsignacionMNCService.class)
public class ReporteAnalisisAsignacionMNCService implements IReporteAnalisisAsignacionMNCService {

	/** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ReporteAnalisisAsignacionMNCService.class);

    /** Indica la posición de la fila dos */
    private static final int FILA_DOS = 1;
    
    /** Indica la posición de la fila tres */
    private static final int FILA_TRES = 2;
    
    /** Indica la posición de la fila cuatro */
    private static final int FILA_CUATRO = 3;

    /** Estilo cabecera titulo Reporte. */
    private XSSFCellStyle estiloCabeceraTituloReporte;
    
    /** Estilo cabecera PST. */
    private XSSFCellStyle estiloCabeceraPST;
    
    /** Estilo columna. */
    private XSSFCellStyle estiloTitulosColumnas;
    
    /** Estilo celda general. */
    private XSSFCellStyle estiloCeldaGeneral;

    
    /** DAO especifico para consultas de este reporte. */
    @Inject
    private IReporteAnalisisAsignacionMNCDao iReporteAnalisisAsignacionMNCDao;


	@Override
	public byte[] generarReporteDeAnalisisDeAsignacion(Proveedor pstSolicitante) throws Exception {
		
		LOGGER.debug("INICIO - generación repote de asignación de MNC");
		
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		
		try {

			XSSFWorkbook wb = new XSSFWorkbook();
			
			// Creamos las hojas del archivo.
            XSSFSheet hojaMNCAsignados = wb.createSheet("INFORMACION_MNC");
            
            //Cargamos los estilos que se van a usar en todo el excel en cada celda
            this.cargarEstilos(wb);

            //Cargamos las hojas con información
            this.cargarHojaExcelConInformacion(hojaMNCAsignados, pstSolicitante);

            // Le relacionamos el Byte Array al WorkBook
            wb.write(baos);
            
            // Cerramos el Byte Array y el WorkBook
            wb.close();
            baos.close();

		} catch (Exception e) {
			LOGGER.error("ERROR - Inesperado en la generación del reporte de análisis de asignación de MNC");
            LOGGER.error(e.getMessage());
        }

		LOGGER.debug("FIN - generación repote de asignación de MNC");
		return baos.toByteArray();
	}

	/**
     * Carga los estilos para todas las celdas del excel.
     * @param wb Workbook
     */
    private void cargarEstilos(XSSFWorkbook wb) {

    	this.estiloCabeceraTituloReporte = this.cargarPropiedadesCabeceraEstilos(Color.ORANGE, wb, true);
    	this.estiloCabeceraPST = this.cargarPropiedadesCabeceraEstilos(Color.YELLOW, wb, false);
    	this.estiloTitulosColumnas = this.cargarPropiedadesTitulos(wb);
    	this.estiloCeldaGeneral = this.cargarPropiedadesGeneral(wb);
    }

    /**
     * Carga el estilo de una region.
     * @param region region
     * @param styleCell estilo
     * @param color color
     * @param hoja hoja
     */
    private XSSFCellStyle cargarPropiedadesCabeceraEstilos(Color color, XSSFWorkbook wb, boolean negritas) {

    	XSSFCellStyle styleCell = wb.createCellStyle();
    	
        styleCell.setBorderBottom(CellStyle.BORDER_MEDIUM);
        styleCell.setBorderLeft(CellStyle.BORDER_MEDIUM);
        styleCell.setBorderRight(CellStyle.BORDER_MEDIUM);
        styleCell.setBorderTop(CellStyle.BORDER_MEDIUM);
        styleCell.setAlignment(CellStyle.ALIGN_CENTER);

        styleCell.setFillForegroundColor(new XSSFColor(color));
        styleCell.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND);

        if (negritas) {
	        XSSFFont negrita = wb.createFont();
	        negrita.setBold(true);
	        styleCell.setFont(negrita);
        }
        
        return styleCell;
    }

    /**
     * Agrega los estilos / propiedades de una celda.
     * @param color Color
     * @param wb Workbook
     * @return cellStyle
     */
    private XSSFCellStyle cargarPropiedadesTitulos(XSSFWorkbook wb) {

        XSSFCellStyle styleCell = wb.createCellStyle();

        styleCell.setBorderBottom(CellStyle.BORDER_THIN);
        styleCell.setBorderLeft(CellStyle.BORDER_THIN);
        styleCell.setBorderRight(CellStyle.BORDER_THIN);
        styleCell.setBorderTop(CellStyle.BORDER_THIN);

        styleCell.setFillForegroundColor(new XSSFColor(new Color(196, 215, 155)));
        styleCell.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND);
        
        styleCell.setAlignment(HorizontalAlignment.CENTER);
        styleCell.setVerticalAlignment(VerticalAlignment.CENTER);
        styleCell.setWrapText(true);

        return styleCell;
    }

    /**
     * Pinta los estilos de una celda normal.
     * @param wb Workbook
     * @return cellStyle
     */
    private XSSFCellStyle cargarPropiedadesGeneral(XSSFWorkbook wb) {

        XSSFCellStyle styleCell = wb.createCellStyle();

        styleCell.setBorderBottom(CellStyle.BORDER_THIN);
        styleCell.setBorderLeft(CellStyle.BORDER_THIN);
        styleCell.setBorderRight(CellStyle.BORDER_THIN);
        styleCell.setBorderTop(CellStyle.BORDER_THIN);

        styleCell.setAlignment(HorizontalAlignment.CENTER);
        styleCell.setVerticalAlignment(VerticalAlignment.CENTER);
        styleCell.setWrapText(true);

        return styleCell;
    }

	/**
	 * Método para generar la hoja que tiene la información de la cantidad de MNC Asignados
	 * @param hojaMNCAsignados: Hoja de la información de MNC asignados
	 * @param proveedor: Objeto con la información del proveedor
	 * @throws Exception 
	 */
	private void cargarHojaExcelConInformacion(XSSFSheet hoja, Proveedor proveedor) throws Exception {

		//Fijamos en ancho de algunas columnas
		hoja.setColumnWidth(0, 360);
		hoja.setColumnWidth(1, 3680);
		hoja.setColumnWidth(2, 2960);
		hoja.setColumnWidth(4, 3680);
		hoja.setColumnWidth(5, 5000);
		hoja.setColumnWidth(6, 360);
		hoja.setColumnWidth(8, 3680);
		hoja.setColumnWidth(9, 3680);
		hoja.setColumnWidth(10, 3680);
		hoja.setColumnWidth(11, 5000);
		hoja.setColumnWidth(12, 3680);
		hoja.setColumnWidth(13, 3680);
		hoja.setColumnWidth(14, 360);
		hoja.setColumnWidth(15, 3680);
		hoja.setColumnWidth(16, 3680);
		hoja.setColumnWidth(17, 3680);
		hoja.setColumnWidth(18, 3680);
		hoja.setColumnWidth(19, 3680);
		hoja.setColumnWidth(20, 360);

		XSSFRow rowCabeceraTituloReporte = hoja.createRow(FILA_DOS);
		XSSFRow rowCabeceraPST = hoja.createRow(FILA_TRES);
		XSSFRow rowTitulos = hoja.createRow(FILA_CUATRO);

		//**************************************** CABECERAS MNC ASIGNADOS ****************************************/
		this.generarCabecerasMNCAsignados(hoja, proveedor, rowCabeceraTituloReporte, rowCabeceraPST, rowTitulos);

		//**************************************** CABECERAS MSIN ASIGNADOS ****************************************/
		this.generarCabecerasMSINAsignados(hoja, proveedor, rowCabeceraTituloReporte, rowCabeceraPST, rowTitulos);

  		//**************************************** CABECERAS MSIN ADICIONALES ****************************************/
  		this.generarCabecerasMSINAdicionales(hoja, proveedor, rowCabeceraTituloReporte, rowCabeceraPST, rowTitulos);

  		//Filas con la información de los MNC Asignados
  		this.generarInformacionMNCAsignados(hoja, proveedor);

  		//Filas con la información de los MSIN Asignados
  		this.generarInformacionMSINAsignados(hoja, proveedor);

  		//Filas con la información de los MSIN Adicionales
  		this.generarInformacionMSINAdicionales(hoja, proveedor);
	}

	/**
	 * Método para generar las cabeceras de la tabla de MNC Asignados
	 */
	private void generarCabecerasMNCAsignados(XSSFSheet hoja, Proveedor proveedor, XSSFRow rowCabeceraTituloReporte,
			XSSFRow rowCabeceraPST, XSSFRow rowTitulos) {
		//Creamos la cabecera donde va el titulo (el nombre de la información)
		XSSFCell celdaTitulo = rowCabeceraTituloReporte.createCell(1);
		CellRangeAddress regionCabeceraTitulo = new CellRangeAddress(FILA_DOS, FILA_DOS, 1, 5);
		XSSFRow rowTitulo = hoja.getRow(regionCabeceraTitulo.getFirstRow());
        for (int i = regionCabeceraTitulo.getFirstColumn(); i <= regionCabeceraTitulo.getLastColumn(); ++i) {
            XSSFCell cell = rowTitulo.createCell(i);
            cell.setCellStyle(this.estiloCabeceraTituloReporte);
        }
        celdaTitulo.setCellValue("CÓDIGOS DE RED MÓVIL ASIGNADOS");
        hoja.addMergedRegion(regionCabeceraTitulo);

		//Creamos la cabecera donde va el titulo (el nombre del PST)
		XSSFCell celdaPST = rowCabeceraPST.createCell(1);
		CellRangeAddress regionCabeceraPst = new CellRangeAddress(FILA_TRES, FILA_TRES, 1, 5);
		XSSFRow row = hoja.getRow(regionCabeceraPst.getFirstRow());
        for (int i = regionCabeceraPst.getFirstColumn(); i <= regionCabeceraPst.getLastColumn(); ++i) {
            XSSFCell cell = row.createCell(i);
            cell.setCellStyle(this.estiloCabeceraPST);
        }
        celdaPST.setCellValue(proveedor.getNombre());
        hoja.addMergedRegion(regionCabeceraPst);

		//Creamos las cabeceras de las columnas, donde van los titulos
		XSSFCell celdaColEstrictura = rowTitulos.createCell(1);
		celdaColEstrictura.setCellStyle(this.estiloTitulosColumnas);
		celdaColEstrictura.setCellValue("TIPO DE ESTRUCTURA");

		XSSFCell celdaColMCC = rowTitulos.createCell(2);
		celdaColMCC.setCellStyle(this.estiloTitulosColumnas);
		celdaColMCC.setCellValue("INDICADOR DEL PAÍS");

		XSSFCell celdaColMNC = rowTitulos.createCell(3);
		celdaColMNC.setCellStyle(this.estiloTitulosColumnas);
		celdaColMNC.setCellValue("MNC");

		XSSFCell celdaColFechaAsignacion = rowTitulos.createCell(4);
		celdaColFechaAsignacion.setCellStyle(this.estiloTitulosColumnas);
		celdaColFechaAsignacion.setCellValue("FECHA DE ASIGNACIÓN");

		XSSFCell celdaColOficioAsignacion = rowTitulos.createCell(5);
		celdaColOficioAsignacion.setCellStyle(this.estiloTitulosColumnas);
		celdaColOficioAsignacion.setCellValue("OFICIO DE ASIGNACIÓN");
	}

	/**
	 * Método para generar las cabeceras de la tabla de MSIN Asignados
	 */
	private void generarCabecerasMSINAsignados(XSSFSheet hoja, Proveedor proveedor, XSSFRow rowCabeceraTituloReporte,
			XSSFRow rowCabeceraPST, XSSFRow rowTitulos) {
		//Creamos la cabecera donde va el titulo (el nombre de la informacion)
		XSSFCell celdaTitulo2 = rowCabeceraTituloReporte.createCell(7);
		CellRangeAddress regionCabeceraTitulo2 = new CellRangeAddress(FILA_DOS, FILA_DOS, 7, 13);
		XSSFRow rowTitulo2 = hoja.getRow(regionCabeceraTitulo2.getFirstRow());
        for (int i = regionCabeceraTitulo2.getFirstColumn(); i <= regionCabeceraTitulo2.getLastColumn(); ++i) {
            XSSFCell cell = rowTitulo2.createCell(i);
            cell.setCellStyle(this.estiloCabeceraTituloReporte);
        }
        celdaTitulo2.setCellValue("MSIN ASIGNADOS");
        hoja.addMergedRegion(regionCabeceraTitulo2);

        //Creamos la cabecera donde va el titulo (el nombre del PST)
  		XSSFCell celdaPST2 = rowCabeceraPST.createCell(7);
  		CellRangeAddress regionCabeceraPst2 = new CellRangeAddress(FILA_TRES, FILA_TRES, 7, 13);
  		XSSFRow row2 = hoja.getRow(regionCabeceraPst2.getFirstRow());
  		for (int i = regionCabeceraPst2.getFirstColumn(); i <= regionCabeceraPst2.getLastColumn(); ++i) {
  			XSSFCell cell = row2.createCell(i);
  			cell.setCellStyle(this.estiloCabeceraPST);
  		}
  		celdaPST2.setCellValue(proveedor.getNombre());
  		hoja.addMergedRegion(regionCabeceraPst2);


  		//Creamos las cabeceras de las columnas, donde van los titulos
  		XSSFCell celdaColMNC2 = rowTitulos.createCell(7);
  		celdaColMNC2.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMNC2.setCellValue("MNC");
  		
  		XSSFCell celdaColMSIN = rowTitulos.createCell(8);
  		celdaColMSIN.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMSIN.setCellValue("CANTIDAD MSIN");

  		XSSFCell celdaColRangoInicio = rowTitulos.createCell(9);
  		celdaColRangoInicio.setCellStyle(this.estiloTitulosColumnas);
  		celdaColRangoInicio.setCellValue("RANGO INICIO");
  		
  		XSSFCell celdaColRangoFin = rowTitulos.createCell(10);
  		celdaColRangoFin.setCellStyle(this.estiloTitulosColumnas);
  		celdaColRangoFin.setCellValue("RANGO FIN");
  		
  		XSSFCell celdaColMSINCompletos = rowTitulos.createCell(11);
  		celdaColMSINCompletos.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMSINCompletos.setCellValue("SE SELECCIONO MSIN COMPLETOS?");
 
  		XSSFCell celdaColMSINFechaAsignacion = rowTitulos.createCell(12);
  		celdaColMSINFechaAsignacion.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMSINFechaAsignacion.setCellValue("FECHA ASIGNACIÓN");

  		XSSFCell celdaColMSINEstatusAsignacion = rowTitulos.createCell(13);
  		celdaColMSINEstatusAsignacion.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMSINEstatusAsignacion.setCellValue("ESTATUS ASIGNACIÓN");
	}

	/**
	 * Método para generar las cabeceras de la tabla de MSIN Adicionales
	 */
	private void generarCabecerasMSINAdicionales(
			XSSFSheet hoja, Proveedor proveedor, XSSFRow rowCabeceraTituloReporte, XSSFRow rowCabeceraPST, XSSFRow rowTitulos) {

  		//Creamos la cabecera donde va el titulo (el nombre de la informacion)
		XSSFCell celdaTitulo3 = rowCabeceraTituloReporte.createCell(15);
		CellRangeAddress regionCabeceraTitulo3 = new CellRangeAddress(FILA_DOS, FILA_DOS, 15, 19);
		XSSFRow rowTitulo3 = hoja.getRow(regionCabeceraTitulo3.getFirstRow());
        for (int i = regionCabeceraTitulo3.getFirstColumn(); i <= regionCabeceraTitulo3.getLastColumn(); ++i) {
            XSSFCell cell = rowTitulo3.createCell(i);
            cell.setCellStyle(this.estiloCabeceraTituloReporte);
        }
        celdaTitulo3.setCellValue("MSIN ADICIONALES");
        hoja.addMergedRegion(regionCabeceraTitulo3);

        //Creamos la cabecera donde va el titulo (el nombre del PST)
  		XSSFCell celdaPST3 = rowCabeceraPST.createCell(15);
  		CellRangeAddress regionCabeceraPst3 = new CellRangeAddress(FILA_TRES, FILA_TRES, 15, 19);
  		XSSFRow row3 = hoja.getRow(regionCabeceraPst3.getFirstRow());
  		for (int i = regionCabeceraPst3.getFirstColumn(); i <= regionCabeceraPst3.getLastColumn(); ++i) {
  			XSSFCell cell = row3.createCell(i);
  			cell.setCellStyle(this.estiloCabeceraPST);
  		}
  		celdaPST3.setCellValue(proveedor.getNombre());
  		hoja.addMergedRegion(regionCabeceraPst3);
  		
  		//Creamos las cabeceras de las columnas, donde van los titulos
  		XSSFCell celdaColConsecutivo = rowTitulos.createCell(15);
  		celdaColConsecutivo.setCellStyle(this.estiloTitulosColumnas);
  		celdaColConsecutivo.setCellValue("CONSECUTIVO SOLICITUD");

  		//Creamos las cabeceras de las columnas, donde van los titulos
  		XSSFCell celdaColMSINUtilizados = rowTitulos.createCell(16);
  		celdaColMSINUtilizados.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMSINUtilizados.setCellValue("MSIN UTILIZADOS");

  		//Creamos las cabeceras de las columnas, donde van los titulos
  		XSSFCell celdaColMSINNoUtilizados = rowTitulos.createCell(17);
  		celdaColMSINNoUtilizados.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMSINNoUtilizados.setCellValue("MSIN NO UTILIZADOS");

  		//Creamos las cabeceras de las columnas, donde van los titulos
  		XSSFCell celdaColMSINPorcentajeUtilizados = rowTitulos.createCell(18);
  		celdaColMSINPorcentajeUtilizados.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMSINPorcentajeUtilizados.setCellValue("PORCENTAJE UTILIZADOS");

  		XSSFCell celdaColMSINEstatusSolicitud = rowTitulos.createCell(19);
  		celdaColMSINEstatusSolicitud.setCellStyle(this.estiloTitulosColumnas);
  		celdaColMSINEstatusSolicitud.setCellValue("ESTATUS SOLICITUD");
	}

	/**
	 * Método que llena la tabla de MNC Asignados del reporte 
	 */
	private void generarInformacionMNCAsignados(XSSFSheet hoja, Proveedor proveedor) throws Exception {

		int filaInicioInformacion = 4;
  		
  		//Obtenemos la información de la primera tabla
  		List<Object[]> lista = this.iReporteAnalisisAsignacionMNCDao.obtenerInformacionMNCAsignadosPST(proveedor.getId());
  		
  		//Generamos las celdas de la primera tabla
  		for (Object[] registro : lista) {

  			XSSFRow rowInformacion = hoja.createRow(filaInicioInformacion);

  			//Tipo Estructura
  			XSSFCell celdaTipoEstructura = rowInformacion.createCell(1);
  			celdaTipoEstructura.setCellStyle(this.estiloCeldaGeneral);
  			celdaTipoEstructura.setCellValue(registro[0].toString());

  			//MCC
  			XSSFCell celdaMCC = rowInformacion.createCell(2);
  			celdaMCC.setCellStyle(this.estiloCeldaGeneral);
  			celdaMCC.setCellValue(registro[1].toString());
 
  			//MCC
  			XSSFCell celdaMNC = rowInformacion.createCell(3);
  			celdaMNC.setCellStyle(this.estiloCeldaGeneral);
  			celdaMNC.setCellValue(registro[2].toString());

  			//FECHA ASIGNACION
  			XSSFCell celdaFechaAsignacion = rowInformacion.createCell(4);
  			celdaFechaAsignacion.setCellStyle(this.estiloCeldaGeneral);
  			celdaFechaAsignacion.setCellValue(registro[3] != null ?  registro[3].toString() : "");

  			//OFICIO ASIGNACION
  			XSSFCell celdaOficioAsignacion = rowInformacion.createCell(5);
  			celdaOficioAsignacion.setCellStyle(this.estiloCeldaGeneral);
  			celdaOficioAsignacion.setCellValue(registro[4] != null ?  registro[4].toString() : "");
  			
  			filaInicioInformacion++;
		}
	}

	/**
	 * Método que llena la tabla de MNC Asignados del reporte 
	 */
	private void generarInformacionMSINAsignados(XSSFSheet hoja, Proveedor proveedor) throws Exception {

		int filaInicioInformacion = 4;
  		
  		//Obtenemos la información de la primera tabla
  		List<Object[]> lista = this.iReporteAnalisisAsignacionMNCDao.obtenerInformacionMSINAsignadosPST(proveedor.getId());
  		
  		//Generamos las celdas de la primera tabla
  		for (Object[] registro : lista) {

  			XSSFRow rowInformacion = hoja.getRow(filaInicioInformacion) == null ? hoja.createRow(filaInicioInformacion) : hoja.getRow(filaInicioInformacion);

  			//Tipo Estructura
  			XSSFCell celdaMNC = rowInformacion.createCell(7);
  			celdaMNC.setCellStyle(this.estiloCeldaGeneral);
  			celdaMNC.setCellValue(registro[0].toString());
  			
  			//Cantida de MSIN
  			XSSFCell celdaCantidadMSIN = rowInformacion.createCell(8);
  			celdaCantidadMSIN.setCellStyle(this.estiloCeldaGeneral);
  			celdaCantidadMSIN.setCellValue(registro[1].toString());

  			//Rango Inicio
  			XSSFCell celdaRangoInicio = rowInformacion.createCell(9);
  			celdaRangoInicio.setCellStyle(this.estiloCeldaGeneral);
  			celdaRangoInicio.setCellValue(registro[2].toString());
  			
  			//Rango Fin
  			XSSFCell celdaRangoFin = rowInformacion.createCell(10);
  			celdaRangoFin.setCellStyle(this.estiloCeldaGeneral);
  			celdaRangoFin.setCellValue(registro[3].toString());
  			
  			//MSIN Completos
  			XSSFCell celdaMSINCompletos = rowInformacion.createCell(11);
  			celdaMSINCompletos.setCellStyle(this.estiloCeldaGeneral);
  			celdaMSINCompletos.setCellValue(registro[4].toString());

  			//Fecha Asignacion
  			XSSFCell celdaFechaAsignacion = rowInformacion.createCell(12);
  			celdaFechaAsignacion.setCellStyle(this.estiloCeldaGeneral);
  			celdaFechaAsignacion.setCellValue(registro[5].toString());
  			
  			//Estatus Asignacion
  			XSSFCell celdaEstatusAsignacion = rowInformacion.createCell(13);
  			celdaEstatusAsignacion.setCellStyle(this.estiloCeldaGeneral);
  			celdaEstatusAsignacion.setCellValue(registro[6].toString());
  			
  			filaInicioInformacion++;
		}
	}

	/**
	 * Método que llena la tabla de MNC Adicionales del reporte 
	 */
	private void generarInformacionMSINAdicionales(XSSFSheet hoja, Proveedor proveedor) throws Exception {

		int filaInicioInformacion = 4;
  		
  		//Obtenemos la información de la primera tabla
  		List<Object[]> lista = this.iReporteAnalisisAsignacionMNCDao.obtenerInformacionMSINAdicionalesPST(proveedor.getId());
  		
  		//Generamos las celdas de la primera tabla
  		for (Object[] registro : lista) {

  			XSSFRow rowInformacion = hoja.getRow(filaInicioInformacion) == null ? hoja.createRow(filaInicioInformacion) : hoja.getRow(filaInicioInformacion);

  			//Consecutivo
  			XSSFCell celdaConsecutivo = rowInformacion.createCell(15);
  			celdaConsecutivo.setCellStyle(this.estiloCeldaGeneral);
  			celdaConsecutivo.setCellValue(registro[0].toString());

  			//MSIN Utilizados
  			XSSFCell celdaMSINUtilizados = rowInformacion.createCell(16);
  			celdaMSINUtilizados.setCellStyle(this.estiloCeldaGeneral);
  			celdaMSINUtilizados.setCellValue(registro[1] != null ?  registro[1].toString() : "");
  			
  			//MSIN No Utilizados
  			XSSFCell celdaMSINNoUtilizados = rowInformacion.createCell(17);
  			celdaMSINNoUtilizados.setCellStyle(this.estiloCeldaGeneral);
  			celdaMSINNoUtilizados.setCellValue(registro[2] != null ?  registro[2].toString() : "");

  			//MSIN Porcentaje Utilizados
  			XSSFCell celdaMSINPorcentajeUtilizados = rowInformacion.createCell(18);
  			celdaMSINPorcentajeUtilizados.setCellStyle(this.estiloCeldaGeneral);
  			celdaMSINPorcentajeUtilizados.setCellValue(registro[3] != null ?  registro[3].toString() : "");
  			
  			//Estatus solicitud
  			XSSFCell celdaEstatusSolicitud = rowInformacion.createCell(19);
  			celdaEstatusSolicitud.setCellStyle(this.estiloCeldaGeneral);
  			celdaEstatusSolicitud.setCellValue(registro[4].toString());

  			filaInicioInformacion++;
		}
	}
}
