package mx.ift.sns.negocio.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.ReportesUtilSolicitudNng;
import mx.ift.sns.modelo.nng.SolicitudReportesUtilNng;
import mx.ift.sns.negocio.cauto.ISolicitudReportesUtilNgService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

public class EFormatoH3103  implements Serializable {
	
	/** Número serializable de la clase */
	private static final long serialVersionUID = 6014175857427122078L;
	
	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3103.class);
	
	/** Código del formato de Reportes util */
	private static final String CODIGO_FORMATO = "H3103";

	@EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
    @EJB(mappedName = "SolicitudReportesUtilNgService")
    private ISolicitudReportesUtilNgService reportesUtilService;
	
	@EJB(mappedName = "OrganizacionTerritorialService")
    private IOrganizacionTerritorialService otService;

	@EJB(name = "SolicitudesService")
    private ISolicitudesService solSolicitudes;
	
	@EJB(name = "SolicitudesNngService")
    private ISolicitudesNngService solSolicitudesNng;
	
    /** Facade de Servicios para Códigos de Puntos de Señalización Nacional. */
    @EJB(mappedName = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade nngFacade;
    
    /** Facade de Servicios para Códigos de Puntos de Señalización Nacional. */
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService ngFacade;
	
	/**
	 * Método para procesar el formato
	 * 
	 * @param file: el archivo como tal
	 * @param idSolicitud: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */


public FormatoDTO procesarFormatoCsv(ArrayList<String[]> datos, BigDecimal idSolicitud) throws Exception {
	LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);
	List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
	FormatoDTO H3103 = new FormatoDTO();
	H3103.setFormato(CODIGO_FORMATO);
   
    int contador = 7;
    for(String[] reporteUtilizacion : datos) {
    	int fecha = 0;
    	try {
    		fecha = Integer.parseInt(reporteUtilizacion[0]);
    	}catch(Exception e ) {
    		ErroresFormato errorA = new ErroresFormato();
    		errorA.setError("Año sin valor numerico");
    		errorA.setDescripcion("La celda A"+ contador +" del archivo csv debe tener 4 dígitos del año que se reporta.");
            catalogoErrores.add(errorA);
    	}
    	
    	try {
    		Integer.parseInt(reporteUtilizacion[1]);
    	}catch(Exception e ) {
    		ErroresFormato errorB = new ErroresFormato();
    		errorB.setError("Bimestre sin valor numerico");
    		errorB.setDescripcion("La celda B"+ contador +" del archivo csv debe tener dígito del bimestre que se reporta (1 a 6)");
            catalogoErrores.add(errorB);
    	}
    	
    	try {
    		Integer.parseInt(reporteUtilizacion[2]);
    	}catch(Exception e ) {
    		ErroresFormato errorC = new ErroresFormato();
    		errorC.setError("Codigo IDO sin valor numerico");
    		errorC.setDescripcion("La celda C"+ contador +" del archivo csv debe contener los tres dígitos correspondientes al código de identificación de proveedor de servicios");
            catalogoErrores.add(errorC);
    	}
    	
    	int idoConcesionario = 0;
    	try {
    		idoConcesionario = Integer.parseInt(reporteUtilizacion[3]);
    	}catch(Exception e ) {
    		ErroresFormato errorD = new ErroresFormato();
    		errorD.setError("IDO concesionario sin valor numerico");
    		errorD.setDescripcion("La celda D"+ contador +" del archivo csv debe contener los tres dígitos del código IDO/IDD que identifican a la red del Concesionario");
            catalogoErrores.add(errorD);
    	}
    	
    	int region = 0;
    	try {
    		region = Integer.parseInt(reporteUtilizacion[4]);
    	}catch(Exception e ) {
    		ErroresFormato errorE = new ErroresFormato();
    		errorE.setError("Clave de servicio no geográfico sin valor numerico");
    		errorE.setDescripcion("La celda E"+ contador +" del archivo csv debe contener el dígito de la zona a la que corresponde el bloque de numeración nacional asignado que se reporta (2 a 9)");
            catalogoErrores.add(errorE);
    	}
    	
    	double numInicial = 0;
    	try {
    		
    		numInicial =Double.parseDouble(reporteUtilizacion[5]);
    	}catch(Exception e ) {
    		ErroresFormato errorF = new ErroresFormato();
    		errorF.setError("Numero inicial sin valor numerico");
    		errorF.setDescripcion("La celda F"+ contador +" del archivo csv debe contener los 10 dígitos del Número Nacional con el que inicia el Bloque de numeración nacional");
            catalogoErrores.add(errorF);
    	}
    	
    	double numFinal = 0;
    	try {
    		
    		numFinal = Double.parseDouble(reporteUtilizacion[6]);
    	}catch(Exception e ) {
    		ErroresFormato errorG = new ErroresFormato();
    		errorG.setError("Numero final sin valor numerico");
    		errorG.setDescripcion("La celda G"+ contador +" del archivo csv debe contener los 10 dígitos del Número Nacional con el que termina el Bloque de numeración nacional");
            catalogoErrores.add(errorG);
    	}
    	
    	int totalNumeracionAsignada = 0;
    	try {
    		totalNumeracionAsignada = Integer.parseInt(reporteUtilizacion[7]);	    			    			    		
    	}catch(Exception e ) {
    		ErroresFormato errorH = new ErroresFormato();
    		errorH.setError("Numero final sin valor numerico");
    		errorH.setDescripcion("La celda H"+ contador +" del archivo csv debe contener los 10 dígitos del Número Nacional con el que termina el Bloque de numeración nacional");
            catalogoErrores.add(errorH);
    	}
    	
    	
    	int totalNumeracionActiva = 0;
    	try {
    		totalNumeracionActiva = Integer.parseInt(reporteUtilizacion[8]);    			    			    		
    	}catch(Exception e ) {
    		ErroresFormato errorI = new ErroresFormato();
    		errorI.setError("Numeracion total activa sin valor numerico");
    		errorI.setDescripcion("La celda I"+ contador +" del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
            catalogoErrores.add(errorI);
    	}
    	
    	int totalNumPortadaOtrosPst = 0;
    	try {
    		totalNumPortadaOtrosPst = Integer.parseInt(reporteUtilizacion[9]);    			    			    		
    	}catch(Exception e ) {
    		ErroresFormato errorJ = new ErroresFormato();
    		errorJ.setError("Numeracion portada a otros PST  sin valor numerico");
    		errorJ.setDescripcion("La celda J"+ contador +" del archivo csv debe contener la cantidad total de Números No Geográficos comprendidos en el Bloque de numeración que se reporta y que se encuentran asociados a un Usuario que cambió de Proveedor mediante un proceso de Portabilidad.");
            catalogoErrores.add(errorJ);
    	}
    	   	
    	int totalNumeracionProvistaOtros = 0;
    	try {
    		totalNumeracionProvistaOtros = Integer.parseInt(reporteUtilizacion[10]);	    			    			    		
    	}catch(Exception e ) {
    		ErroresFormato errorM = new ErroresFormato();
    		errorM.setError("Numeracion total provista a otros sin valor numerico");
    		errorM.setDescripcion("La celda K"+ contador +" del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
            catalogoErrores.add(errorM);
    	}
    	 	
    	
    	int totalNumeracionPeriodoRecuperacion = 0;
    	try {
    		totalNumeracionPeriodoRecuperacion = Integer.parseInt(reporteUtilizacion[11]);	    			    			    		
    	}catch(Exception e ) {
    		ErroresFormato errorO = new ErroresFormato();
    		errorO.setError("Numeracion total en periodo de recuperacion sin valor numerico");
    		errorO.setDescripcion("La celda L"+ contador +" del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
            catalogoErrores.add(errorO);
    	} 
    	    	
    	
    	int totalNumeracionUtilizada = 0;
    	try {
    		totalNumeracionUtilizada = Integer.parseInt(reporteUtilizacion[12]);	    			    			    		
    	}catch(Exception e ) {
    		ErroresFormato errorQ = new ErroresFormato();
    		errorQ.setError("Numeracion total utilizada sin valor numerico");
    		errorQ.setDescripcion("La celda M"+ contador +" del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
            catalogoErrores.add(errorQ);
    	}
    	
    	int totalNumeracionNoUtilizada = 0;
    	try {
    		totalNumeracionNoUtilizada = Integer.parseInt(reporteUtilizacion[13]);	    			    			    		
    	}catch(Exception e ) {
    		ErroresFormato errorR = new ErroresFormato();
    		errorR.setError("Numeracion total utilizada sin valor numerico");
    		errorR.setDescripcion("La celda N"+ contador +" del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
            catalogoErrores.add(errorR);
    	}
    	
    	contador ++;
    }
    
    LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+".csv: " +  catalogoErrores.size());
    
    //Si hubo errores terminamos el proceso
    	if (!catalogoErrores.isEmpty()) {
    	
    		
    		H3103.setErrores(catalogoErrores);
    	
    		return H3103;
    	}
    	
    	SolicitudReportesUtilNng solicitudReportes = solSolicitudesNng.getSolicitudReportesUtilNngById(idSolicitud); //Se encuentra la solicitud de referencia
    	List<ReportesUtilSolicitudNng> reportes = new ArrayList<ReportesUtilSolicitudNng>();
    	for(String[] reporte: datos) {
    		ReportesUtilSolicitudNng reporteUtilSolicitud = new ReportesUtilSolicitudNng();        		
    		reporteUtilSolicitud.setSolicitudReportesUtil(solicitudReportes);
    		reporteUtilSolicitud.setFecha(new BigDecimal(Integer.parseInt(reporte[0])));
    		reporteUtilSolicitud.setBimestre(new BigDecimal(Integer.parseInt(reporte[1])));
    		reporteUtilSolicitud.setCodigoProveedorAsignatario(new BigDecimal(Integer.parseInt(reporte[2])));
    		reporteUtilSolicitud.setCodigoConcesionarioRed(new BigDecimal(Integer.parseInt(reporte[3])));
    		reporteUtilSolicitud.setClaveNumeroGeografico(new BigDecimal(Integer.parseInt(reporte[4])));
    		reporteUtilSolicitud.setNumInicial(reporte[5]);
    		reporteUtilSolicitud.setNumFinal(reporte[6]);
    		reporteUtilSolicitud.setTotalNumeracionAsignada(new BigDecimal(Integer.parseInt(reporte[7])));
    		reporteUtilSolicitud.setTotalNumeracionActiva(new BigDecimal(Integer.parseInt(reporte[8])));
    		reporteUtilSolicitud.setTotalNumeracionPortadaPST(new BigDecimal(Integer.parseInt(reporte[9])));
    		reporteUtilSolicitud.setTotalNumeracionProvistaPST(new BigDecimal(Integer.parseInt(reporte[10])));
    		reporteUtilSolicitud.setTotalNumeracionRecuperacion(new BigDecimal(Integer.parseInt(reporte[11])));
    		reporteUtilSolicitud.setTotalNumeracionUtilizada(new BigDecimal(Integer.parseInt(reporte[12])));
    		reporteUtilSolicitud.setTotalNumeracionNoUtilizada(new BigDecimal(Integer.parseInt(reporte[13])));
    		 LOGGER.error("REPORTE SOLICITUD NNG A AGREGAR: " + reporteUtilSolicitud);
    		 
    		 
    		 reportes.add(reporteUtilSolicitud);
    	}
    	
    	try {
    		solicitudReportes.setReportesUtilSolicitados(reportes);
    		nngFacade.saveSolicitudRuBloque(solicitudReportes);
    	}catch(Exception e) {
    		 LOGGER.error("ERROR: " + e.getMessage());
             LOGGER.error("ERROR: " + e);
    	}
    	
    	return H3103;

}
}
