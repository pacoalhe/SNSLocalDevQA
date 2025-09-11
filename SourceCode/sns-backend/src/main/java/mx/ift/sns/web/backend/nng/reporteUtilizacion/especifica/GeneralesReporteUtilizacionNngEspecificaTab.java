package mx.ift.sns.web.backend.nng.reporteUtilizacion.especifica;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xslf.usermodel.VerticalAlignment;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.primefaces.json.JSONArray;
import org.primefaces.json.JSONObject;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CargaAutoIFTEntity;
import mx.ift.sns.modelo.nng.ArchivoTramiteH5;
import mx.ift.sns.modelo.nng.ReporteUtilH3105NNGE;
import mx.ift.sns.negocio.cauto.ICargaAutoService;
import mx.ift.sns.negocio.nng.IReporteUtilizacionNoGeograficaNnService;
import mx.ift.sns.web.backend.common.Errores;
import mx.ift.sns.web.backend.common.MensajesBean;
import mx.ift.sns.web.backend.components.TabWizard;
import mx.ift.sns.web.backend.components.Wizard;

public class GeneralesReporteUtilizacionNngEspecificaTab extends TabWizard {

	/** Logger de la clase. */
	private static final long serialVersionUID = 1L;

	/** Logger de la clase. */
	private static final Logger LOGGER = LoggerFactory.getLogger(GeneralesReporteUtilizacionNngEspecificaTab.class);
	
	/** Id del campo de errores. */
	private static final String MSG_ID = "MSG_GeneralesCPSI";

	private ICargaAutoService cargaAutomaticaService;

	/** Información de la petición de Solicitud. */
	private ArchivoTramiteH5 archivo;

	/** Servicio de Códigos Nacionales. */
    private IReporteUtilizacionNoGeograficaNnService nngFacade;
    
    /** Total de registros analizados. */
    private String totalRegistrosAnalizados = "";
    
    /** Total de registros analizados. */
    private String totalRegistrosConError = "";
    
    /** Presentado en tiempo o no. */
    private String entregadoATiempo = "";
    
    /** Año */
	private String fecha;
	
	/** mes */
	private String mes;
	
	/** PST */
	private String pst;
	
	/** Clave */
	private String clave;
	
	/** IDO */
	private String ido;
	
    /** Total de Numeración Provista a otros PST  */
    private String TotalNumeracionProvistaPST;
    
    /** Total de Numeración Activa Pospago/Prepago  */
    private String TotalNumeracionActiva;    
    
    /** Total de Numeración Activa Pospago/Prepago  */
    private String totalNumeracionPortada;    
    
    /** Total de Numeración en Periodo de Recuperación  */
    private String TotalNumeracionRecuperacion;
    
    /** Total de Numeración Utilizada  */
    private String TotalNumeracionUtilizada;
    
    /** Total de Numeración no  Utilizada  */
    private String TotalNumeracionNoUtilizada;
    
	private String rutaXlsx;

	private String rutaCsv;
	
	private boolean btnExportarErrores;
	
	
	/**
	 * Constructor de la clase de respaldo para el tab/pestaña de 'Generales'.
	 * 
	 * @param pWizard           Wizard
	 * @param pCodigoCpsiFacade Facade de Servicios de CPSI.
	 */
	public GeneralesReporteUtilizacionNngEspecificaTab(Wizard pWizard, IReporteUtilizacionNoGeograficaNnService pNngFacade,
			ICargaAutoService pcargaAutomaticaService) {
		// Asociamos el Wizard padre a la pestaña que reprsenta este Tab
		setWizard(pWizard);
		setIdMensajes(MSG_ID);

		// Asociamos la solicitud que usaremos en todo el Wizard
		archivo = (ArchivoTramiteH5) getWizard().getSolicitud();

		// Asociamos el Facade de servicios
		nngFacade = pNngFacade;

		cargaAutomaticaService = pcargaAutomaticaService;
		
		
	}
	
	@Override
	public void resetTab() {

	}

	@Override
	public boolean isAvanzar() {
		return false;
	}
	
	@Override
	public void actualizaCampos() {
		// Actualizamos la Solicitud
		archivo =  (ArchivoTramiteH5) getWizard().getSolicitud();

		LOGGER.error("Solicitud", archivo);

		Date date = archivo.getFechaSolicitud();
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		fecha = String.valueOf(calendar.get(Calendar.YEAR));
		//ido = solicitud.getProveedorSolicitante().getNombre();
		totalRegistrosAnalizados = String.valueOf(archivo.getTotalRegAnalisado());
		totalRegistrosConError = String.valueOf(archivo.getErrorReporte().size());
		entregadoATiempo = archivo.getEstatusEntrega().compareTo(BigDecimal.ZERO) == 0 ? "Entregado a tiempo" : "Entregado fuera de tiempo";
		
		//CargaAutoIFTEntity carga;
		try {
//			carga = cargaAutomaticaService.findByIdIFT(solicitud.getId());
			
//			rutaCsv = carga.getRutaArchivo() + carga.getNombreArchivo();

			if( !totalRegistrosConError.equals("0") ) {
				btnExportarErrores = false;
			}else {
				btnExportarErrores = true;
			}
		} catch (Exception e) {			
			e.printStackTrace();
		}

	}
	
	public StreamedContent getExportarDatos() {
		return exportarExcel(archivo.getReporteUtilH3105NNGE());
	}
	
	public StreamedContent getExportarDatosHistoricos() {
		Date date = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        //List<RuSolicitadaCpsi> registros = codigoCpsiFacade.findAllRegistrosReporteUtilizacion(solicitud.getId(), new BigDecimal(calendar.get(Calendar.YEAR)-10));
        return exportarExcel(archivo.getReporteUtilH3105NNGE());
	}
	
	public StreamedContent getDownloadValueXlsx() throws Exception {
		StreamedContent download = new DefaultStreamedContent();
		File file = new File(rutaXlsx);
		InputStream input = new FileInputStream(file);
		ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();

		download = new DefaultStreamedContent(input, externalContext.getMimeType(file.getName()), file.getName());

		return download;

	}
	
	public StreamedContent getDownloadValueCsv() throws Exception {
        String ruta = "/u01/sns/procesados/";
		
		StreamedContent download = new DefaultStreamedContent();
		File file = new File(ruta+archivo.getNombreArchivo());
		InputStream input = new FileInputStream(file);
		ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();

		download = new DefaultStreamedContent(input, externalContext.getMimeType(file.getName()), file.getName());

		return download;
	}
	
	
	
	public StreamedContent getExportarErrores() throws Exception {
		StreamedContent download = new DefaultStreamedContent();
		SXSSFWorkbook workbook = new SXSSFWorkbook();
		int rownum = 0;
		Sheet sheet = workbook.createSheet("Errores");
		sheet.setDefaultColumnWidth(28);
		
		CargaAutoIFTEntity carga;

		try {
			carga = cargaAutomaticaService.findByIdIFT(archivo.getId());
			
			
			Object[] formatoTitulos = new Object[] { "Formato", "Consecutivo", "Fecha de revision" };
			Object[] formatoInfo = new Object[] { "H3103", String.valueOf(archivo.getId()), String.valueOf(carga.getFechaEdicion()) };
			
			Row rowTitulos = sheet.createRow(rownum++);
			int cellnumTitulos = 0;
			
			for (Object obj : formatoTitulos) {

				Cell cell = rowTitulos.createCell(cellnumTitulos++);

				if (obj instanceof String)
					cell.setCellValue((String) obj);
				cell.setCellStyle(this.getEstilo(workbook));
			}
			
			Row rowInfo = sheet.createRow(rownum++);
			int cellnumInfo = 0;
			
			for (Object obj : formatoInfo) {

				Cell cell = rowInfo.createCell(cellnumInfo++);

				if (obj instanceof String)
					cell.setCellValue((String) obj);
			}
			
			rownum++;
			
			Object[] titulosError = new Object[] { "Error", "Descripción" };
			
			Row rowTituloErrores = sheet.createRow(rownum++);
			int cellnumErrores = 0;
			
			for (Object obj : titulosError) {

				Cell cell = rowTituloErrores.createCell(cellnumErrores++);

				if (obj instanceof String)
					cell.setCellValue((String) obj);
				cell.setCellStyle(this.getEstilo(workbook));
			}
			
			
			
			Map<String, Object[]> dataErrores = new TreeMap<String, Object[]>();

			int erroresIndex = 0;

			
			if(carga.getErrorJson()!=null) {
				JSONObject obj = new JSONObject(carga.getErrorJson());
				
				JSONArray errores =	obj.getJSONArray("errores");
				for (int i = 0; i < errores.length(); i++) {
					JSONObject error = errores.getJSONObject(i);
					dataErrores.put(String.valueOf(erroresIndex),
							new Object[] {error.get("error"), error.get("descripcion")});
					erroresIndex++;
				}
			}
			
			Set<String> keyset = dataErrores.keySet();
			CellStyle ajusteTexto = workbook.createCellStyle();
			ajusteTexto.setWrapText(true);
			ajusteTexto.setAlignment(CellStyle.ALIGN_CENTER);
			ajusteTexto.setVerticalAlignment((short) VerticalAlignment.MIDDLE.ordinal());
			for (String key : keyset) {

				Row row = sheet.createRow(rownum++);

				Object[] objArr = dataErrores.get(key);

				int cellnum = 0;

				for (Object obj : objArr) {
					Cell cell = row.createCell(cellnum++);

					if (obj instanceof String)
						cell.setCellValue((String) obj);

					else if (obj == null)
						cell.setCellValue("");
					
					
					cell.setCellStyle(ajusteTexto);

				}
			
			}
			
			try {

				System.out.println("gfgcontribute.xlsx written successfully on disk.");

				ByteArrayOutputStream baos = new ByteArrayOutputStream();

				workbook.write(baos);
				workbook.close();

				workbook.dispose();

				InputStream stream = new ByteArrayInputStream(baos.toByteArray());
				String docName = "Reporte Errores";

				docName = docName.concat(".xlsx");

				stream.close();

				return new DefaultStreamedContent(stream, "application/vnd.ms-excel", docName);
			} catch (Exception e) {
				e.printStackTrace();
			}

		} catch (Exception e) {
			
			e.printStackTrace();
		}

		return download;

	}
	
	public StreamedContent exportarExcel(List<ReporteUtilH3105NNGE> list) {
		StreamedContent fichero = null;

		try {
			
			if(archivo.getTotalRegAnalisado() > 100) {
				list = new ArrayList<ReporteUtilH3105NNGE>();
				
				list = nngFacade.getListIdArchivoNnge(archivo.getIdArchivo());
			}
			
			SXSSFWorkbook workbook = new SXSSFWorkbook();


			Sheet sheet = workbook.createSheet("Reporte de utilización");

			sheet.setDefaultColumnWidth(28);

			int rownum = 0;

			Row rowTitulos = sheet.createRow(rownum++);

			Object[] titulosReporteUtilizacion = new Object[] { "Total de registros analizados", "Entregado a tiempo" };

			int cellnumTitulos = 0;

			for (Object obj : titulosReporteUtilizacion) {

				Cell cell = rowTitulos.createCell(cellnumTitulos++);

				if (obj instanceof String)
					cell.setCellValue((String) obj);
				cell.setCellStyle(this.getEstilo(workbook));
			}

			Row rowInfoRu = sheet.createRow(rownum++);

			Object[] infoReporteUtilizacion = new Object[] { totalRegistrosAnalizados, entregadoATiempo };

			int cellnumInfo = 0;

			for (Object obj : infoReporteUtilizacion) {

				Cell cell = rowInfoRu.createCell(cellnumInfo++);

				if (obj instanceof String)
					cell.setCellValue((String) obj);
			}

			rownum++;

			Row rowTitulosRegistros = sheet.createRow(rownum++);

			Object[] titulosRegistros = new Object[] { "Año", "Bimestre", "PST",  "IDO/IDA", "IDO", "Clave", "Total de Numeración Específica", "Porcentaje de Numeración utilizada" };

			int cellnumTitulosRegistros = 0;

			for (Object obj : titulosRegistros) {

				Cell cell = rowTitulosRegistros.createCell(cellnumTitulosRegistros++);

				if (obj instanceof String)
					cell.setCellValue((String) obj);
				cell.setCellStyle(this.getEstilo(workbook));
			}

			Map<String, Object[]> dataRegistros = new TreeMap<String, Object[]>();

			long numReg = list.stream()
		            .filter(u -> !u.getUsuario().equals("0"))
		            .count();
			long total = list.size();
			
			for (int i = 0; i < list.size(); i++) {
				ReporteUtilH3105NNGE registro = list.get(i);
				dataRegistros.put(String.valueOf(i),
			new Object[] { registro.getId().getAnio(), registro.getId().getBimestre(), archivo.getProveedorSolicitante().getNombre(), registro.getIda(), registro.getIdo(),
						   registro.getId().getClaveNNG(), registro.getId().getNumNGE(),
						   (BigDecimal.valueOf(numReg).divide(BigDecimal.valueOf(total),2, RoundingMode.HALF_UP)
                                   .multiply(BigDecimal.valueOf(100)))});
			}

			Set<String> keyset = dataRegistros.keySet();

			for (String key : keyset) {

				// Creating a new row in the sheet
				Row row = sheet.createRow(rownum++);

				Object[] objArr = dataRegistros.get(key);

				int cellnum = 0;

				for (Object obj : objArr) {

					// This line creates a cell in the next
					// column of that row
					Cell cell = row.createCell(cellnum++);

					if (obj instanceof String)
						cell.setCellValue((String) obj);

					else if (obj instanceof BigDecimal)
						cell.setCellValue(new Double(obj.toString()));

					else if (obj == null)
						cell.setCellValue("");

				}
			}

			try {

				System.out.println("gfgcontribute.xlsx written successfully on disk.");

				ByteArrayOutputStream baos = new ByteArrayOutputStream();

				workbook.write(baos);
				workbook.close();

				workbook.dispose();

				InputStream stream = new ByteArrayInputStream(baos.toByteArray());
				String docName = "Reporte utilizacion";

				docName = docName.concat(".xlsx");

				stream.close();

				return new DefaultStreamedContent(stream, "application/vnd.ms-excel", docName);
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			LOGGER.debug("Error inesperado: " + e.getMessage());
			MensajesBean.addErrorMsg(MSG_ID, Errores.ERROR_0004);
		}
		return fichero;
	}

	public ICargaAutoService getCargaAutomaticaService() {
		return cargaAutomaticaService;
	}

	public void setCargaAutomaticaService(ICargaAutoService cargaAutomaticaService) {
		this.cargaAutomaticaService = cargaAutomaticaService;
	}

	public ArchivoTramiteH5 getArchivo() {
		return archivo;
	}

	public void setArchivo(ArchivoTramiteH5 archivo) {
		this.archivo = archivo;
	}

	public String getTotalRegistrosConError() {
		return totalRegistrosConError;
	}

	public void setTotalRegistrosConError(String totalRegistrosConError) {
		this.totalRegistrosConError = totalRegistrosConError;
	}

	public IReporteUtilizacionNoGeograficaNnService getNngFacade() {
		return nngFacade;
	}

	public void setNngFacade(IReporteUtilizacionNoGeograficaNnService nngFacade) {
		this.nngFacade = nngFacade;
	}

	public String getTotalRegistrosAnalizados() {
		return totalRegistrosAnalizados;
	}

	public void setTotalRegistrosAnalizados(String totalRegistrosAnalizados) {
		this.totalRegistrosAnalizados = totalRegistrosAnalizados;
	}

	public String getEntregadoATiempo() {
		return entregadoATiempo;
	}

	public void setEntregadoATiempo(String entregadoATiempo) {
		this.entregadoATiempo = entregadoATiempo;
	}

	public String getFecha() {
		return fecha;
	}

	public void setFecha(String fecha) {
		this.fecha = fecha;
	}

	public String getMes() {
		return mes;
	}

	public void setMes(String mes) {
		this.mes = mes;
	}

	public String getPst() {
		return pst;
	}

	public void setPst(String pst) {
		this.pst = pst;
	}

	public String getClave() {
		return clave;
	}

	public void setClave(String clave) {
		this.clave = clave;
	}

	public String getIdo() {
		return ido;
	}

	public void setIdo(String ido) {
		this.ido = ido;
	}

	public String getTotalNumeracionProvistaPST() {
		return TotalNumeracionProvistaPST;
	}

	public void setTotalNumeracionProvistaPST(String totalNumeracionProvistaPST) {
		TotalNumeracionProvistaPST = totalNumeracionProvistaPST;
	}

	public String getTotalNumeracionActiva() {
		return TotalNumeracionActiva;
	}

	public void setTotalNumeracionActiva(String totalNumeracionActiva) {
		TotalNumeracionActiva = totalNumeracionActiva;
	}

	public String getTotalNumeracionPortada() {
		return totalNumeracionPortada;
	}

	public void setTotalNumeracionPortada(String totalNumeracionPortada) {
		this.totalNumeracionPortada = totalNumeracionPortada;
	}

	public String getTotalNumeracionRecuperacion() {
		return TotalNumeracionRecuperacion;
	}

	public void setTotalNumeracionRecuperacion(String totalNumeracionRecuperacion) {
		TotalNumeracionRecuperacion = totalNumeracionRecuperacion;
	}

	public String getTotalNumeracionUtilizada() {
		return TotalNumeracionUtilizada;
	}

	public void setTotalNumeracionUtilizada(String totalNumeracionUtilizada) {
		TotalNumeracionUtilizada = totalNumeracionUtilizada;
	}

	public String getTotalNumeracionNoUtilizada() {
		return TotalNumeracionNoUtilizada;
	}

	public void setTotalNumeracionNoUtilizada(String totalNumeracionNoUtilizada) {
		TotalNumeracionNoUtilizada = totalNumeracionNoUtilizada;
	}

	public String getRutaXlsx() {
		return rutaXlsx;
	}

	public void setRutaXlsx(String rutaXlsx) {
		this.rutaXlsx = rutaXlsx;
	}

	public String getRutaCsv() {
		return rutaCsv;
	}

	public void setRutaCsv(String rutaCsv) {
		this.rutaCsv = rutaCsv;
	}

	public boolean isBtnExportarErrores() {
		return btnExportarErrores;
	}

	public void setBtnExportarErrores(boolean btnExportarErrores) {
		this.btnExportarErrores = btnExportarErrores;
	}
	
	public CellStyle getEstilo(SXSSFWorkbook workbook) {
		CellStyle estilo = workbook.createCellStyle();
		estilo.setAlignment(CellStyle.ALIGN_CENTER);
		estilo.setVerticalAlignment((short) VerticalAlignment.MIDDLE.ordinal());
		estilo.setFillForegroundColor(HSSFColor.GREY_25_PERCENT.index);
		estilo.setFillPattern(CellStyle.SOLID_FOREGROUND);
		estilo.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
		estilo.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
		estilo.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
		estilo.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
		return estilo;
	}


}
