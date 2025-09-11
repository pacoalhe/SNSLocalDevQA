package mx.ift.sns.negocio.reportes;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Calendar;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.apache.commons.compress.archivers.ArchiveException;
import org.apache.commons.compress.archivers.ArchiveOutputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.codehaus.plexus.util.StringUtils;

import mx.ift.sns.dao.reportes.IReporteCodigosLibresPSTDAO;

@Stateless(name = "ReporteCodigosLibresService", mappedName = "ReporteCodigosLibresService")
@Remote(IReporteCodigosLibresService.class)
public class ReporteCodigosLibresService implements IReporteCodigosLibresService {
	private static final String PRE_NAME_FILE = "LISTADO CODIGOS ID ";

	private static final String ZIP_NAME = "Identificadores_PST_";

	// Crear un arreglo con los nombres de los meses
	private static final String[] MESES = new String[] { "ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP",
			"OCT", "NOV", "DIC" };

	@Inject
	IReporteCodigosLibresPSTDAO reporteCodigosLibresPSTDAO;

	@Override
	public boolean obtenerReporteCodigosLibresPST() throws IOException {
		Calendar fechaActual = Calendar.getInstance();
		String nombreDocumento = "";
		String formatDay = StringUtils.leftPad(fechaActual.get(Calendar.DAY_OF_MONTH) + "", 2, "0");
		String formatMonth = StringUtils.leftPad(fechaActual.get(Calendar.MONTH) + 1 + "", 2, "0");
		String dateFormatZip = formatDay.concat("_").concat(formatMonth).concat("_")
				.concat(Integer.toString(fechaActual.get(Calendar.YEAR)));
		String dateFormatXLS = formatDay.concat(" ").concat(MESES[fechaActual.get(Calendar.MONTH)]).concat(" ")
				.concat(Integer.toString(fechaActual.get(Calendar.YEAR)));
		nombreDocumento = nombreDocumento.concat(" ").concat(dateFormatXLS);
		nombreDocumento = nombreDocumento.concat(".xlsx");
		File tmpFile = File.createTempFile(PRE_NAME_FILE, nombreDocumento);
		File tmp2 = File.createTempFile("cod ", ".zip");

		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Códigos");
		List<Object[]> codigos = reporteCodigosLibresPSTDAO.obtenerReporteCodigosLibresPST();
		for (int i = 0; i < 1000; i++) {
			String currentCode = StringUtils.leftPad(i + "", 3, "0").trim();
			int codeInList = findCode(codigos, i + "");
			Row currentRow = sheet.createRow(i);
			Cell cod = currentRow.createCell(0);
			cod.setCellValue(currentCode);
			Cell nombre = currentRow.createCell(1);
			Cell idoIda = currentRow.createCell(2);
			if (codeInList >= 0) {
				nombre.setCellValue(codigos.get(codeInList)[1].toString());
				idoIda.setCellValue(codigos.get(codeInList)[2].toString());
			}
		}
		FileOutputStream outputStream = new FileOutputStream(tmpFile.getCanonicalPath());
		workbook.write(outputStream);
		workbook.close();
		/* Create Output Stream that will have final zip files */
		OutputStream zipOut = new FileOutputStream(tmp2);

		/*
		 * Create Archive Output Stream that attaches File Output Stream / and specifies
		 * type of compression
		 */
		ArchiveOutputStream logicalZip;
		try {
			logicalZip = new ArchiveStreamFactory().createArchiveOutputStream(ArchiveStreamFactory.ZIP, zipOut);
			/* Create Archieve entry - write header information */
			logicalZip.putArchiveEntry(new ZipArchiveEntry(PRE_NAME_FILE.concat(nombreDocumento)));
			/* Copy input file */
			IOUtils.copy(new FileInputStream(tmpFile), logicalZip);
			/* Close Archieve entry, write trailer information */
			logicalZip.closeArchiveEntry();
			/* Finish addition of entries to the file */
			logicalZip.finish();
			byte[] archivo = FileUtils.readFileToByteArray(tmp2);
			String zipName = ZIP_NAME.concat(dateFormatZip).concat(".zip");
			reporteCodigosLibresPSTDAO.saveReportCodigosLibresPST(zipName, archivo);
			return true;
		} catch (ArchiveException e) {
			return false;
		}

	}

	private int findCode(List<Object[]> codigos, String code) {
		for (int i = 0; i < codigos.size(); i++) {
			String cCode = new String(codigos.get(i)[0].toString());
			if (cCode.equals(code)) {
				return i;
			}
		}
		return -1;
	}

}
