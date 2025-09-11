package mx.ift.sns.negocio.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.ng.DetalleRangoAsignadoNg;
import mx.ift.sns.modelo.ng.ReportesUtilSolicitud;
import mx.ift.sns.modelo.ng.SolicitudReportesUtilNg;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3101 que pertenece a la asignación de numeraciones nacionales
 * 
 * @author Luis
 * @update Silvia Miranda 
 */
@Named
public class EFormatoH3101 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = -7112090444887913551L;
	
	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3101.class);
	
	/** Código del formato de Reportes util */
	private static final String CODIGO_FORMATO = "H3101";

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;

	@EJB(name = "SolicitudesService")
    private ISolicitudesService solSolicitudes;


    private static final int COLUMNA_1 = 0;
    private static final int COLUMNA_2 = 1;
    private static final int COLUMNA_3 = 2;
    private static final int COLUMNA_4 = 3;
    private static final int COLUMNA_5 = 4;
    private static final int COLUMNA_6 = 5;
    private static final int COLUMNA_7 = 6;
    private static final int COLUMNA_8 = 7;
    private static final int COLUMNA_9 = 8;
    private static final int COLUMNA_10 = 9;
    private static final int COLUMNA_11 = 10;
    private static final int COLUMNA_12 = 11;
    private static final int COLUMNA_13 = 12;
    private static final int COLUMNA_14 = 13;
    private static final int COLUMNA_15 = 14;
    private static final int COLUMNA_16 = 15;
    private static final int COLUMNA_17 = 16;
    private static final int COLUMNA_18 = 17;
    private static final int PRIMER_BIMESTRE = 1;
    private static final int SEGUNDO_BIMESTRE = 2;
    private static final int TERCER_BIMESTRE = 3;
    private static final int CUARTO_BIMESTRE = 4;
    private static final int QUINTO_BIMESTRE = 5;
    private static final int SEXTO_BIMESTRE = 6;
    
	
	/**
	 * Método para procesar el formato
	 * 
	 * @param file: el archivo como tal
	 * @param idSolicitud: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormatoCsv(ArrayList<String[]> datos, Solicitud solicitud) throws Exception {

		LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);
		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		FormatoDTO H3101 = new FormatoDTO();
		H3101.setFormato(CODIGO_FORMATO);
	    int contador = 7;
	    List<BigDecimal> listaIdosIdas = new ArrayList<BigDecimal>();

	    try {
	    
		    for(String[] reporteUtilizacion : datos) {
		    	
		    	Integer bimestre = null;
		    	Integer anio = null;
		    	CatalogoCodigosPst codigoEncontrado = null;
		    	boolean errorAnio = false;
		    	boolean errorBimestre = false;
		    	boolean errorIDOIDA = false;
		    	boolean errorIDOConcesionario = false;
		    	boolean errorZona = false;
		    	boolean errorModalidad = false;
		    	boolean errorNumeroInicial = false;
		    	boolean errorNumeroFinal = false;
		    	boolean errorTotalNumeracionAsignada = false;
		    	boolean errorTotalNumeracionPrepagoPospago = false;
		    	boolean errorTotalNumeracionInactiva = false;
		    	boolean errorTotalNumeracionUsoInterno = false;
		    	boolean errorTotalNumeracionPortada = false;
		    	boolean errorTotalNumeracionProvista = false;
		    	boolean errorTotalNumeracionPeriodoRecuperacion = false;
		    	boolean errorTotalNumeracionTelefonica = false;
		    	boolean errorTotalNumeracionUtilizada = false;
		    	boolean errorTotalNumeracionNoUtilizada = false;
	
		    	try {
		    		anio = Integer.parseInt(reporteUtilizacion[COLUMNA_1]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorA = new ErroresFormato();
		    		errorA.setError("Año sin valor numérico");
		    		errorA.setDescripcion("La celda A"+ contador +" del archivo csv debe tener 4 dígitos del año que se reporta.");
		            catalogoErrores.add(errorA);
		            errorAnio = true;
		    	}
		    	
		    	try {
		    		bimestre = Integer.parseInt(reporteUtilizacion[COLUMNA_2]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorB = new ErroresFormato();
		    		errorB.setError("Bimestre sin valor numérico");
		    		errorB.setDescripcion("La celda B"+ contador +" del archivo csv debe tener dígito del bimestre que se reporta (1 a 6)");
		            catalogoErrores.add(errorB);
		            errorBimestre = true;
		    	}
	
		    	
		    	if (!errorAnio && !errorBimestre) {
	
		    		//PRIMERA validación de acuerdo al ECU (para el bimestre 1, el año debe ser el anterior al actual)
			    	if (bimestre.equals(PRIMER_BIMESTRE)) {
			    		
			    		//Año anterior al año en curso
			    		Calendar calendar = Calendar.getInstance();
			            Integer anioAnterior = calendar.get(Calendar.YEAR)-1;
		
			            if (!anioAnterior.equals(anio) ) {
			            	ErroresFormato errorA = new ErroresFormato();
				    		errorA.setError("Año erroneo");
				    		errorA.setDescripcion("La celda A"+ contador +" debe tener el valor del año anterior al actual, ya que se está reportando el primer bimestre.");
				            catalogoErrores.add(errorA);
			            }
			    	} else if (!bimestre.equals(PRIMER_BIMESTRE)) {
			    		
			    		//Año en curso
			    		Calendar calendar = Calendar.getInstance();
			            Integer anioActual = calendar.get(Calendar.YEAR);
		
			            if (!anioActual.equals(anio) ) {
			            	ErroresFormato errorA = new ErroresFormato();
				    		errorA.setError("Año erroneo");
				    		errorA.setDescripcion("La celda A"+ contador +" debe tener el valor del año actual, ya que se está reportando el bimestre "+bimestre);
				            catalogoErrores.add(errorA);
			            }
			    	}
		    	
			    	//SEGUNDA validación de acuerdo al ECU (bimestre, deberá reportar el bimestre anterior a la fecha de entrega)
			    	LocalDate fechaSolicitudLocalDate = solicitud.getFechaSolicitud().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
			    	int mes = fechaSolicitudLocalDate.getMonthValue();
			    	
			    	if ((mes == 1 || mes == 2) && bimestre != SEXTO_BIMESTRE) {
		    			ErroresFormato error = new ErroresFormato();
			    		error.setError("Bimestre erroneo");
			    		error.setDescripcion("El campo bimestre, deberá reportar el bimestre anterior a la fecha de entrega (" + solicitud.getFechaSolicitud() + ")");
			            catalogoErrores.add(error);
			    	} else if ((mes == 3 || mes == 4) && bimestre != PRIMER_BIMESTRE) {
			    		ErroresFormato error = new ErroresFormato();
			    		error.setError("Bimestre erroneo");
			    		error.setDescripcion("El campo bimestre, deberá reportar el bimestre anterior a la fecha de entrega (" + solicitud.getFechaSolicitud() + ")");
			            catalogoErrores.add(error);
			    	} else if ((mes == 5 || mes == 6) && bimestre != SEGUNDO_BIMESTRE) {
			    		ErroresFormato error = new ErroresFormato();
			    		error.setError("Bimestre erroneo");
			    		error.setDescripcion("El campo bimestre, deberá reportar el bimestre anterior a la fecha de entrega (" + solicitud.getFechaSolicitud() + ")");
			            catalogoErrores.add(error);
			    	} else if ((mes == 7 || mes == 8) && bimestre != TERCER_BIMESTRE) {
			    		ErroresFormato error = new ErroresFormato();
			    		error.setError("Bimestre erroneo");
			    		error.setDescripcion("El campo bimestre, deberá reportar el bimestre anterior a la fecha de entrega (" + solicitud.getFechaSolicitud() + ")");
			            catalogoErrores.add(error);
			    	} else if ((mes == 9 || mes == 10) && bimestre != CUARTO_BIMESTRE) {
			    		ErroresFormato error = new ErroresFormato();
			    		error.setError("Bimestre erroneo");
			    		error.setDescripcion("El campo bimestre, deberá reportar el bimestre anterior a la fecha de entrega (" + solicitud.getFechaSolicitud() + ")");
			            catalogoErrores.add(error);
			    	} else if ((mes == 11 || mes == 12) && bimestre != QUINTO_BIMESTRE) {
			    		ErroresFormato error = new ErroresFormato();
			    		error.setError("Bimestre erroneo");
			    		error.setDescripcion("El campo bimestre, deberá reportar el bimestre anterior a la fecha de entrega (" + solicitud.getFechaSolicitud() + ")");
			            catalogoErrores.add(error);
			    	}
		    	}
		    	
		    	try {
		    		Integer.parseInt(reporteUtilizacion[COLUMNA_3]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorC = new ErroresFormato();
		    		errorC.setError("Codigo IDO o IDA sin valor numérico");
		    		errorC.setDescripcion("La celda C"+ contador +" del archivo csv debe contener los tres dígitos correspondientes al código de identificación de proveedor de servicios");
		            catalogoErrores.add(errorC);
		            errorIDOIDA = true;
		    	}
		    	
		    	//TERCERA validación (Código IDO/IDA del proveedor asignatario, el código deberá ser de acuerdo al asignado por el Instituto)
		    	if (!errorIDOIDA) {
		    		
		    		codigoEncontrado = proveedoresService.findCodigoPstByCodigo(new BigDecimal(reporteUtilizacion[COLUMNA_3]));
		    		
		    		if (codigoEncontrado == null) {
		    			ErroresFormato error = new ErroresFormato();
			    		error.setError("IDO/IDA del proveedor no identificado");
			    		error.setDescripcion("La celda C"+ contador +" del archivo csv el valor no se encontro registrado en el sistema ni como IDO ni como IDA, favor de revisar.");
			            catalogoErrores.add(error);
		    		} else {
		    			listaIdosIdas.add(codigoEncontrado.getTipoCodigo().getId());
		    		}
		    	}
		    	
		    	try {
		    		Integer.parseInt(reporteUtilizacion[COLUMNA_4]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorD = new ErroresFormato();
		    		errorD.setError("IDO concesionario sin valor numérico");
		    		errorD.setDescripcion("La celda D"+ contador +" del archivo csv debe contener los tres dígitos del código IDO/IDD que identifican a la red del Concesionario");
		            catalogoErrores.add(errorD);
		            errorIDOConcesionario = true;
		    	}
		    	
		    	//CUARTA validación (Código del concesionario de red, el código deberá ser de acuerdo a los registrados en el SNS)
		    	if (!errorIDOConcesionario) {
		    		
		    		CatalogoCodigosPst codigoEncontradoCon = proveedoresService.findCodigoPstByCodigo(new BigDecimal(reporteUtilizacion[COLUMNA_4]));
		    		
		    		if (codigoEncontradoCon == null) {
		    			ErroresFormato error = new ErroresFormato();
			    		error.setError("IDO/IDD del concesionario de red no identificado");
			    		error.setDescripcion("La celda D"+ contador +" del archivo csv el valor no se encontro registrado en el sistema, favor de revisar.");
			            catalogoErrores.add(error);
		    		}
		    	}
		    	
		    	try {
		    		Integer.parseInt(reporteUtilizacion[COLUMNA_5]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorE = new ErroresFormato();
		    		errorE.setError("Zona sin valor numérico");
		    		errorE.setDescripcion("La celda E"+ contador +" del archivo csv debe contener el dígito de la zona a la que corresponde el bloque de numeración nacional asignado que se reporta (2 a 9)");
		            catalogoErrores.add(errorE);
		            errorZona = true;
		    	}
		    	
		    	try {
		    		Double.parseDouble(reporteUtilizacion[COLUMNA_6]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorF = new ErroresFormato();
		    		errorF.setError("Numero inicial sin valor numérico");
		    		errorF.setDescripcion("La celda F"+ contador +" del archivo csv debe contener los 10 dígitos del Número Nacional con el que inicia el Bloque de numeración nacional");
		            catalogoErrores.add(errorF);
		            errorNumeroInicial = true;
		    	}
		    	
		    	try {
		    		Double.parseDouble(reporteUtilizacion[COLUMNA_7]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorG = new ErroresFormato();
		    		errorG.setError("Numero final sin valor numérico");
		    		errorG.setDescripcion("La celda G"+ contador +" del archivo csv debe contener los 10 dígitos del Número Nacional con el que termina el Bloque de numeración nacional");
		            catalogoErrores.add(errorG);
		            errorNumeroFinal = true;
		    	}
		    	
		    	try {
		    		Integer.parseInt(reporteUtilizacion[COLUMNA_8]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorH = new ErroresFormato();
		    		errorH.setError("Modalidad sin valor numérico");
		    		errorH.setDescripcion("La celda H"+ contador +" del archivo csv debe contener el tipo de modalidad (1 - Fijo, 2 - Móvil CPP, 3 - Móvil MPP)");
		            catalogoErrores.add(errorH);
		            errorModalidad = true;
		    	}
		    	
		    	//QUINTA validación (Los campos Zona, Número Inicial, Número final y modalidad de uso, deberán de estar de acuerdo al rango de números asignados en el Plan Nacional de Numeración.)
		    	if (!errorIDOIDA && !errorModalidad && !errorZona && !errorNumeroInicial && !errorNumeroFinal) {
		    		
		    		//IDO/IDA
		    		BigDecimal ido = null;
		    		BigDecimal ida = null;

		    		if (codigoEncontrado.getTipoCodigo().getId().compareTo(new BigDecimal(CatalogoTipoCodigo.IDO_ID)) == 0) {
		    			ido =  new BigDecimal(reporteUtilizacion[COLUMNA_4]);
		    		} else {
		    			ida =  new BigDecimal(reporteUtilizacion[COLUMNA_4]);
		    		}

		    		//NUMERACION
		    		Map<String,String> numeracionDescompuestaInicio = this.descomponerNumeracion(reporteUtilizacion[COLUMNA_6]);
		    		Map<String,String> numeracionDescompuestaFinal = this.descomponerNumeracion(reporteUtilizacion[COLUMNA_7]);
		    		
		    		//MODALIDAD
		    		Integer modalidad = Integer.parseInt(reporteUtilizacion[COLUMNA_8]);
		    		String codTipoRed = null;
		    		String idTipoModalidad = null;
		    		if (modalidad == 1) {
		    			codTipoRed = "F";
		    		} else if (modalidad == 2) {
		    			codTipoRed = "M";
		    			idTipoModalidad = "CPP";
		    		} else if (modalidad == 3) {
		    			codTipoRed = "M";
		    			idTipoModalidad = "MPP";
		    		}
		    
		    		DetalleRangoAsignadoNg registroEncontrado = solSolicitudes.getRangoAsignadoNg(
		    				numeracionDescompuestaInicio.get("NUMERACION"), numeracionDescompuestaFinal.get("NUMERACION"), 
		    				codTipoRed, idTipoModalidad, 
		    				Integer.valueOf(numeracionDescompuestaInicio.get("NIR")), 
		    				new BigDecimal(numeracionDescompuestaInicio.get("SNA")), ido, ida);

		    		if (registroEncontrado == null) {
		    			ErroresFormato error = new ErroresFormato();
			    		error.setError("Rango no encontrado en Plan Nacional");
			    		error.setDescripcion("No se ha encontrado el registro con los valores proporcinados en la fila " + contador 
			    				+ ", favor de validar el registro contra el Plan Nacional");
			            catalogoErrores.add(error);
			            errorModalidad = true;
		    		}
		    	}
		    	
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_9]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorI = new ErroresFormato();
		    		errorI.setError("Total de numeración asignada sin valor numérico");
		    		errorI.setDescripcion("La celda I"+ contador +
		    				" del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
		            catalogoErrores.add(errorI);
		            errorTotalNumeracionAsignada = true;
		    	}

		    	//SEXTA validación (Total de numeración asignada, deberá de estar de acuerdo al número inicial y número final que se reporta y de acuerdo al Plan Nacional de numeración.)
		    	if (!errorTotalNumeracionAsignada && !errorNumeroInicial && !errorNumeroFinal) {
		    		
		    		Double cantidad = (Double.parseDouble(reporteUtilizacion[COLUMNA_7]) - Double.parseDouble(reporteUtilizacion[COLUMNA_6])) + 1;
		    		
		    		if (cantidad != Double.parseDouble(reporteUtilizacion[COLUMNA_9])) {
		    			ErroresFormato error = new ErroresFormato();
			    		error.setError("Total numeración asignada diferente de la númeración inicial y final reportada");
			    		error.setDescripcion("Para la fila " + contador + 
			    				" el total de numeración asignada, no está de acuerdo al número inicial y número final que se reporta");
			            catalogoErrores.add(error);
		    		}
		    	}
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_10]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorJ = new ErroresFormato();
		    		errorJ.setError("Total numeración activa pospago/prepago sin valor numerico");
		    		errorJ.setDescripcion("La celda J"+ contador +" del archivo csv debe contener la cantidad total numeración activa pospago/prepago");
		            catalogoErrores.add(errorJ);
		            errorTotalNumeracionPrepagoPospago = true;
		    	}
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_11]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorK = new ErroresFormato();
		    		errorK.setError("Total numeración inactiva sin valor numérico");
		    		errorK.setDescripcion("La celda K"+ contador +" del archivo csv debe contener la cantidad total numeración inactiva");
		            catalogoErrores.add(errorK);
		            errorTotalNumeracionInactiva = true;
		    	}
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_12]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorL = new ErroresFormato();
		    		errorL.setError("Total numeración para uso interno sin valor numérico");
		    		errorL.setDescripcion("La celda L"+ contador +" del archivo csv debe contener la cantidad total numeración para uso interno");
		            catalogoErrores.add(errorL);
		            errorTotalNumeracionUsoInterno = true;
		    	}
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_13]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorM = new ErroresFormato();
		    		errorM.setError("Total numeración portada a otros PST sin valor numérico");
		    		errorM.setDescripcion("La celda M"+ contador +" del archivo csv debe contener la cantidad total numeración portada a otros PST");
		            catalogoErrores.add(errorM);
		            errorTotalNumeracionPortada = true;
		    	}
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_14]);
		    	}catch(Exception e ) {
		    		ErroresFormato errorN = new ErroresFormato();
		    		errorN.setError("Total numeración provista a otros PST sin valor numérico");
		    		errorN.setDescripcion("La celda N"+ contador +" del archivo csv debe contener la cantidad total numeración provista a otros PST");
		            catalogoErrores.add(errorN);
		            errorTotalNumeracionProvista = true;
		    	}

		    	//NOVENA VALIDACIÓN (o	El sistema consultará el catálogo de FET en el SNS el tipo de proveedor que presenta el reporte y validará que solamente 
		    	//los concesionarios de uso comercial o de RPT reporten numeración provista, en caso de que otro tipo de proveedor reporte numeración provista deberá 
		    	//listarlo como error e informar al usuario
		    	if (!errorTotalNumeracionProvista && !errorIDOIDA) {
		    		
		    		Long numeracionProvista = Long.parseLong(reporteUtilizacion[COLUMNA_14]);
		    		if (numeracionProvista > 0) {
		    		
			    		if (codigoEncontrado.getTipoConcesion().isEmpty()) {
			    			ErroresFormato error = new ErroresFormato();
				    		error.setError("Tipo de concesión no encontrada");
				    		error.setDescripcion("El proveedor de la fila " + contador + 
				    		" no tiene registrado un tipo de concesión en el sistema, por lo que no es posible validar si puede o no reportar una numeración provista");
				            catalogoErrores.add(error);
			    		} else if (
			    		!codigoEncontrado.getTipoConcesion().equalsIgnoreCase(CatalogoCodigosPst.TIPO_CONCESION_COMERCIALIZADORA) &&
			    		!codigoEncontrado.getTipoConcesion().equalsIgnoreCase(CatalogoCodigosPst.TIPO_CONCESION_RPT)) {
			    			ErroresFormato error = new ErroresFormato();
				    		error.setError("Total numeración provista mal reportada");
				    		error.setDescripcion("La celda N"+ contador +" del archivo csv, solo concesionarios de uso comercial o de RPT pueden reportar numeración provista.");
				            catalogoErrores.add(error);
			    		}
		    		}
		    	}
		    	
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_15]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorO = new ErroresFormato();
		    		errorO.setError("Total numeración en periodo de recuperación sin valor numérico");
		    		errorO.setDescripcion("La celda O"+ contador +" del archivo csv debe contener la cantidad total numeración en periodo de recuperación");
		            catalogoErrores.add(errorO);
		            errorTotalNumeracionPeriodoRecuperacion = true;
		    	} 
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_16]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorP = new ErroresFormato();
		    		errorP.setError("Total numeración para telefonía pública sin valor numérico");
		    		errorP.setDescripcion("La celda P"+ contador +" del archivo csv debe contener la cantidad total numeración para telefonía pública sin valor numérico");
		            catalogoErrores.add(errorP);
		            errorTotalNumeracionTelefonica = true;
		    	}
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_17]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorQ = new ErroresFormato();
		    		errorQ.setError("Total numeración utilizada sin valor numérico");
		    		errorQ.setDescripcion("La celda Q"+ contador +" del archivo csv debe contener la cantidad total numeración utilizada");
		            catalogoErrores.add(errorQ);
		            errorTotalNumeracionUtilizada = true;
		    	}

		    	//SEPTIMA VALIDACIÓN (Total de numeración utilizada, es el resultado de la suma de o	Activa Pospago/Prepago, Inactiva, Para Uso Interno, 
		    	// Portada a otros PST, Provista a otros PST, En Periodo de Recuperación y Telefonía Pública)
		    	if (!errorTotalNumeracionPrepagoPospago && !errorTotalNumeracionInactiva && !errorTotalNumeracionUsoInterno
		    	&& !errorTotalNumeracionPortada && !errorTotalNumeracionProvista && !errorTotalNumeracionPeriodoRecuperacion 
		    	&& !errorTotalNumeracionTelefonica && !errorTotalNumeracionUtilizada) {
		    		
		    		Long sumaTotales = Long.parseLong(reporteUtilizacion[COLUMNA_10]) + Long.parseLong(reporteUtilizacion[COLUMNA_11]) +
		    						   Long.parseLong(reporteUtilizacion[COLUMNA_12]) + Long.parseLong(reporteUtilizacion[COLUMNA_13]) +
		    						   Long.parseLong(reporteUtilizacion[COLUMNA_14]) + Long.parseLong(reporteUtilizacion[COLUMNA_15]) +
		    						   Long.parseLong(reporteUtilizacion[COLUMNA_16]);
		    		
		    		if (sumaTotales != Long.parseLong(reporteUtilizacion[COLUMNA_17])) {
		    			ErroresFormato errorP = new ErroresFormato();
			    		errorP.setError("Total de numeración utilizada erronea");
			    		errorP.setDescripcion("La celda Q"+ contador + " debe ser la suma de las celdas J,K,L,M,N,O y P (Valor celda Q:"+
			    						Long.parseLong(reporteUtilizacion[COLUMNA_17])+", Valor de la suma de las otras celdas mencionadas: "+sumaTotales+") " );
			            catalogoErrores.add(errorP);
		    		}
		    	}
		    	
		    	try {
		    		Long.parseLong(reporteUtilizacion[COLUMNA_18]);	    			    			    		
		    	}catch(Exception e ) {
		    		ErroresFormato errorR = new ErroresFormato();
		    		errorR.setError("Total numeración no utilizada sin valor numérico");
		    		errorR.setDescripcion("La celda R"+ contador +" del archivo csv debe contener la cantidad total numeración no utilizada");
		            catalogoErrores.add(errorR);
		            errorTotalNumeracionNoUtilizada = true;
		    	}
		    	
		    	//OCTAVA VALIDACIÓN (Total de numeración no utilizada es la resta de total de numeración asignada menos total de numeración utilizada.)
		    	if (!errorTotalNumeracionNoUtilizada && !errorTotalNumeracionAsignada && !errorTotalNumeracionUtilizada) {
		    		
		    		Long restaTotales = Long.parseLong(reporteUtilizacion[COLUMNA_9]) - Long.parseLong(reporteUtilizacion[COLUMNA_17]);
		    		
		    		if (restaTotales != Long.parseLong(reporteUtilizacion[COLUMNA_18])) {
		    			ErroresFormato errorR = new ErroresFormato();
			    		errorR.setError("Total numeración no utilizada erronea");
			    		errorR.setDescripcion("La celda R"+ contador +
			    				" del archivo csv debe coincidir con la resta del total de numeración asignada menos total de numeración utilizada");
			            catalogoErrores.add(errorR);
		    		}
		    	}
		    	
		    	contador ++;
		    }
	    
	    }catch(Exception e) {
	    	LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (REPORTES DE UTILIZACION) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3101.setErrores(catalogoErrores);

        	return H3101;
	    }
	    
	    LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+".csv: " +  catalogoErrores.size());
        
        //Si hubo errores terminamos el proceso
    	if (!catalogoErrores.isEmpty()) {
    	
    		H3101.setErrores(catalogoErrores);
    	
    		return H3101;
    	}
    	
        
    	try {
    		
	    	SolicitudReportesUtilNg solicitudReportes = (SolicitudReportesUtilNg)solicitud; //Se encuentra la solicitud de referencia
	    	List<ReportesUtilSolicitud> reportes = new ArrayList<ReportesUtilSolicitud>();
	    	contador = 0;
	    	LocalDate fechaSolicitudLocalDate = solicitud.getFechaSolicitud().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	    	int mes = fechaSolicitudLocalDate.getMonthValue();
	  
	    	for(String[] reporte: datos) {
	  
	    		ReportesUtilSolicitud reporteUtilSolicitud = new ReportesUtilSolicitud();        		
	    		reporteUtilSolicitud.setSolicitudReportesUtil(solicitudReportes);
	    		reporteUtilSolicitud.setFecha(new BigDecimal(Integer.parseInt(reporte[COLUMNA_1])));
	    		reporteUtilSolicitud.setBimestre(new BigDecimal(Integer.parseInt(reporte[COLUMNA_2])));
	    		reporteUtilSolicitud.setMes(mes);
	    		
	    		if (listaIdosIdas.get(contador).compareTo(new BigDecimal(1)) == 0) {
	    			reporteUtilSolicitud.setIdo(new BigDecimal(Integer.parseInt(reporte[2])));
	    		} else if (listaIdosIdas.get(contador).compareTo(new BigDecimal(2)) == 0) {
	    			reporteUtilSolicitud.setIda(new BigDecimal(Integer.parseInt(reporte[2])));
	    		} else {
	    			LOGGER.error("========= ERRROR!!!! en el EFormatoH3101, registro: "+ contador +" el tipo de codigo fue: "+ listaIdosIdas.get(contador));
	    		}
	    		
	    		reporteUtilSolicitud.setIdoConcesionario(new BigDecimal(Integer.parseInt(reporte[COLUMNA_4])));
	    		reporteUtilSolicitud.setRegion(new BigDecimal(Integer.parseInt(reporte[COLUMNA_5])));
	    		reporteUtilSolicitud.setNumInicial(reporte[COLUMNA_6]);
	    		reporteUtilSolicitud.setNumFinal(reporte[COLUMNA_7]);
	    		
	    		if (Integer.parseInt(reporte[COLUMNA_8])  == 1) {
	    			reporteUtilSolicitud.setTipoModalidad(null);
	            } else if (Integer.parseInt(reporte[COLUMNA_8]) == 2) {
	            	TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
	                reporteUtilSolicitud.setTipoModalidad(tipoModalidad);
	            } else if (Integer.parseInt(reporte[COLUMNA_8])== 3) {
	                TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
	                reporteUtilSolicitud.setTipoModalidad(tipoModalidad);
	            }
	    		 
	    		reporteUtilSolicitud.setTotalNumeracionAsignada(new BigDecimal(Integer.parseInt(reporte[COLUMNA_9])));
	    		reporteUtilSolicitud.setTotalNumeracionActiva(new BigDecimal(Double.parseDouble(reporte[COLUMNA_10])));
	    		reporteUtilSolicitud.setTotalNumeracionInactiva(new BigDecimal(Double.parseDouble(reporte[COLUMNA_11])));
	    		reporteUtilSolicitud.setTotalNumeracionInterno(new BigDecimal(Integer.parseInt(reporte[COLUMNA_12])));
	    		reporteUtilSolicitud.setTotalNumeracionPortadaPST(new BigDecimal(Integer.parseInt(reporte[COLUMNA_13])));
	    		reporteUtilSolicitud.setTotalNumeracionProvistaPST(new BigDecimal(Integer.parseInt(reporte[COLUMNA_14])));
	    		reporteUtilSolicitud.setTotalNumeracionRecuperacion(new BigDecimal(Integer.parseInt(reporte[COLUMNA_15])));
	    		reporteUtilSolicitud.setTotalNumeracionTelefonia(new BigDecimal(Integer.parseInt(reporte[COLUMNA_16])));
	    		reporteUtilSolicitud.setTotalNumeracionUtilizada(new BigDecimal(Integer.parseInt(reporte[COLUMNA_17])));
	    		reporteUtilSolicitud.setTotalNumeracionNoUtilizada(new BigDecimal(Integer.parseInt(reporte[COLUMNA_18])));
	    		 
	    		reportes.add(reporteUtilSolicitud);
	    	}
    	
    		solicitudReportes.setReportesUtilSolicitados(reportes);
        	solSolicitudes.saveSolicitudReportesUtil(solicitudReportes);

    	}catch(Exception e) {
    		LOGGER.error("ERROR al procesar el formato "+CODIGO_FORMATO+" (REPORTES DE UTILIZACION) en la VALIDACION de la información");
        	LOGGER.error("",e);

        	ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion("Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
            catalogoErrores.add(errorE);
            H3101.setErrores(catalogoErrores);

        	return H3101;
    	}
    	
    	return H3101;

	}

	/**
	 * Método para descomponer una numeracion que contiene nir/sna/numeracin
	 * 
	 * @param numeracionCompleta: cadena con la numeracion completa
	 * @return mapa con los valores descompuestos
	 */
	private Map<String,String> descomponerNumeracion(String numeracionCompleta) {
		
		Map<String,String> numeracionPartes = new HashMap<String, String>();
		String codigoNir = "";
		String idSerie = "";
		String numeracion = "";
		
		String primerosDosDigitos = numeracionCompleta.substring(0, 2);
		
		if (primerosDosDigitos.equals("55") || primerosDosDigitos.equals("56")
		|| primerosDosDigitos.equals("33") || primerosDosDigitos.equals("81")) {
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

}
