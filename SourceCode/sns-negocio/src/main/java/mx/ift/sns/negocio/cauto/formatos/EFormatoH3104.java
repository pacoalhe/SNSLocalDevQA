package mx.ift.sns.negocio.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.ProvistaSolicitadaNng;
import mx.ift.sns.modelo.nng.SolicitudProvistaNng;
import mx.ift.sns.negocio.cauto.ISolicitudReportesUtilNgService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

public class EFormatoH3104 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 6014175857427122078L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3104.class);

	/** Código del formato de Reportes util */
	private static final String CODIGO_FORMATO = "H3104";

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
    @EJB(mappedName = "NumeracionGeograficaService")
    private INumeracionGeograficaService ngFacade;
    
    /** Facade de Servicios para Códigos de Puntos de Señalización Nacional. */
    @EJB(mappedName = "NumeracionNoGeograficaFacade")
    private INumeracionNoGeograficaFacade nngFacade;

	
	public FormatoDTO procesarFormatoCsv(ArrayList<String[]> datos, BigDecimal idSolicitud) throws Exception {
		LOGGER.info("Inicio del procesamiento del eFormato " + CODIGO_FORMATO);
		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		FormatoDTO H3104 = new FormatoDTO();
		H3104.setFormato(CODIGO_FORMATO);
		int contador = 7;
		for (String[] reporteUtilizacion : datos) {
			int fecha = 0;
			try {
				fecha = Integer.parseInt(reporteUtilizacion[0]);
			} catch (Exception e) {
				ErroresFormato errorA = new ErroresFormato();
				errorA.setError("Año sin valor numerico");
				errorA.setDescripcion(
						"La celda A" + contador + " del archivo csv debe tener 4 dígitos del año que se reporta.");
				catalogoErrores.add(errorA);
			}

			int mes = 0;
			try {
				mes = Integer.parseInt(reporteUtilizacion[1]);
			} catch (Exception e) {
				ErroresFormato errorB = new ErroresFormato();
				errorB.setError("Mes sin valor numerico");
				errorB.setDescripcion("La celda B" + contador
						+ " del archivo csv debe tener dígito del bimestre que se reporta (1 a 6)");
				catalogoErrores.add(errorB);
			}

			int ido = 0;
			try {
				ido = Integer.parseInt(reporteUtilizacion[2]);
			} catch (Exception e) {
				ErroresFormato errorC = new ErroresFormato();
				errorC.setError("Codigo IDO sin valor numerico");
				errorC.setDescripcion("La celda C" + contador
						+ " del archivo csv debe contener los tres dígitos correspondientes al código de identificación de proveedor de servicios");
				catalogoErrores.add(errorC);
			}

			int claveServicioNNG = 0;
			try {
				claveServicioNNG = Integer.parseInt(reporteUtilizacion[3]);
			} catch (Exception e) {
				ErroresFormato errorD = new ErroresFormato();
				errorD.setError("Clave de servicio no geográfico sin valor numerico");
				errorD.setDescripcion("La celda D" + contador
						+ " del archivo csv debe correspondientes a la clave de servicios no geográficos a la que pertenece la Numeración No Geográfica provista que se reporta.");
				catalogoErrores.add(errorD);
			}

			double numInicial = 0;
			try {
				numInicial = Double.parseDouble(reporteUtilizacion[4]);
			} catch (Exception e) {
				ErroresFormato errorE = new ErroresFormato();
				errorE.setError("Numero inicial sin valor numerico");
				errorE.setDescripcion("La celda E" + contador
						+ " del archivo csv debe contener los 10 dígitos del Número Nacional con el que inicia el Bloque de numeración nacional");
				catalogoErrores.add(errorE);
			}

			double numFinal = 0;
			try {
				numFinal = Double.parseDouble(reporteUtilizacion[5]);
			} catch (Exception e) {
				ErroresFormato errorF = new ErroresFormato();
				errorF.setError("Numero final sin valor numerico");
				errorF.setDescripcion("La celda F" + contador
						+ " del archivo csv debe contener los 10 dígitos del Número Nacional con el que termina el Bloque de numeración nacional");
				catalogoErrores.add(errorF);
			}


			int totalNumeracionProvista = 0;
			try {
				totalNumeracionProvista = Integer.parseInt(reporteUtilizacion[6]);
			} catch (Exception e) {
				ErroresFormato errorH = new ErroresFormato();
				errorH.setError("Total de Numeración provista sin valor numerico");
				errorH.setDescripcion("La celda G" + contador
						+ " del archivo csv debe contener la cantidad total de Números No Geográficos provistos, por un Concesionario de uso comercial o de red pública de telecomunicaciones, comprendidos en el Bloque de Numeración No Geográfica que se reporta.");
				catalogoErrores.add(errorH);
			}

			int totalNumeracionActiva = 0;
			try {
				totalNumeracionActiva = Integer.parseInt(reporteUtilizacion[7]);
			} catch (Exception e) {
				ErroresFormato errorI = new ErroresFormato();
				errorI.setError("Total de Numeración Activa  sin valor numerico");
				errorI.setDescripcion("La celda H" + contador
						+ " del archivo csv debe contener  la cantidad total de Números No Geográficos provistos, por un Concesionario de uso comercial o de red pública de telecomunicaciones, comprendidos en el Bloque de numeración que se reporta y que se encuentran asociados a un Usuario al cual se le provee un Servicio de Telecomunicaciones en cualquier modalidad de contratación y que cuentan con capacidad para originar y/o recibir Tráfico.");
				catalogoErrores.add(errorI);
			}


			int totalNumeracionPortadaOtros = 0;
			try {
				totalNumeracionPortadaOtros = Integer.parseInt(reporteUtilizacion[8]);
			} catch (Exception e) {
				ErroresFormato errorL = new ErroresFormato();
				errorL.setError("Numeracion total portada a otros sin valor numerico");
				errorL.setDescripcion("La celda I" + contador
						+ " del archivo csv debe contener la cantidad total de Números No Geográficos provistos, por un Concesionario de uso comercial o de red pública de telecomunicaciones, comprendidos en el Bloque de numeración que se reporta y que se encuentran asociados a un Usuario que cambió de Proveedor mediante un proceso de Portabilidad.");
				catalogoErrores.add(errorL);
			}


			int totalNumeracionPeriodoRecuperacion = 0;
			try {
				totalNumeracionPeriodoRecuperacion = Integer.parseInt(reporteUtilizacion[9]);
			} catch (Exception e) {
				ErroresFormato errorM = new ErroresFormato();
				errorM.setError("Numeracion total en periodo de recuperacion sin valor numerico");
				errorM.setDescripcion("La celda J" + contador
						+ " del archivo csv debe contener  la cantidad total de Números No Geográficos provistos, por un Concesionario de uso comercial o de red pública de telecomunicaciones, comprendidos en el Bloque de numeración que se reporta, los cuales se encuentran asociados a un Usuario que ha cancelado el Servicio de Telecomunicaciones, o que ha sido dado de baja por el Proveedor, por lo que se encuentran dentro del plazo máximo de 40 días naturales establecido en las Reglas de Portabilidad para que el usuario pueda solicitar su recuperación.");
				catalogoErrores.add(errorM);
			}


			int totalNumeracionUtilizada = 0;
			try {
				totalNumeracionUtilizada = Integer.parseInt(reporteUtilizacion[10]);
			} catch (Exception e) {
				ErroresFormato errorO = new ErroresFormato();
				errorO.setError("Numeracion total utilizada sin valor numerico");
				errorO.setDescripcion("La celda K" + contador
						+ " del archivo csv debe contener la cantidad  la cantidad de Números No Geográficos provistos, por un Concesionario de uso comercial o de red pública de telecomunicaciones, comprendidos en el Bloque de numeración que se reporta y que resulta de la suma de los siguientes campos: activa, portada a otros PST y en periodo de recuperación.");
				catalogoErrores.add(errorO);
			}

			int totalNumeracionNoUtilizada = 0;
			try {
				totalNumeracionNoUtilizada = Integer.parseInt(reporteUtilizacion[11]);
			} catch (Exception e) {
				ErroresFormato errorP = new ErroresFormato();
				errorP.setError("Numeracion total no utilizada sin valor numerico");
				errorP.setDescripcion("La celda L" + contador
						+ " del archivo csv debe contener  la cantidad de Números No Geográficos provistos, por un Concesionario de uso comercial o de red pública de telecomunicaciones, comprendidos en el Bloque de numeración que se reporta y que: i) no se encuentra asociada a un Usuario para la prestación de Servicios de Telecomunicaciones, aunque se encuentre en proceso de distribución o venta, ii) fue cancelada y transcurrió el periodo de recuperación, iii) le fue devuelta vía el proceso de retorno de numeración establecido en las Reglas de Portabilidad.");
				catalogoErrores.add(errorP);
			}
			
			int codigoIDOconcesionario = 0;
			try {
				codigoIDOconcesionario = Integer.parseInt(reporteUtilizacion[12]);
			} catch (Exception e) {
				ErroresFormato errorQ = new ErroresFormato();
				errorQ.setError("Numeracion total utilizada sin valor numerico");
				errorQ.setDescripcion("La celda M" + contador
						+ " del archivo csv debe contener  los tres dígitos correspondientes al código IDO del Concesionario de uso comercial o de red pública de telecomunicaciones que provee Numeración Nacional para la prestación de servicios de telecomunicaciones a los usuarios.");
				catalogoErrores.add(errorQ);
			}
			
			String nombreConcesionario = "";
			try {
				nombreConcesionario = reporteUtilizacion[13] + reporteUtilizacion[14];
			} catch (Exception e) {
				ErroresFormato errorR = new ErroresFormato();
				errorR.setError("Nombre del concesionario incorrecto");
				errorR.setDescripcion("La celda N" + contador
						+ " del archivo csv debe contener el nombre, denominación o razón social del Concesionario de uso comercial o de red pública de telecomunicaciones que provee Numeración Nacional para la prestación de servicios de telecomunicaciones a los usuarios.");
				catalogoErrores.add(errorR);
			}

			contador++;
		}

		LOGGER.info("Total de errores encontrados al procesar la información del formato " + CODIGO_FORMATO + ".csv: "
				+ catalogoErrores.size());

		// Si hubo errores terminamos el proceso
		if (!catalogoErrores.isEmpty()) {

			H3104.setErrores(catalogoErrores);

			return H3104;
		}

		SolicitudProvistaNng solicitudReportes = solSolicitudesNng.getSolicitudProvistaNngById(idSolicitud); // Se
																												// encuentra
																												// la
																												// solicitud
																												// de
																												// referencia
		List<ProvistaSolicitadaNng> reportes = new ArrayList<ProvistaSolicitadaNng>();
		for (String[] reporte : datos) {
			ProvistaSolicitadaNng reporteUtilSolicitud = new ProvistaSolicitadaNng();
			reporteUtilSolicitud.setSolicitudProvista(solicitudReportes);
			reporteUtilSolicitud.setFecha(new BigDecimal(Integer.parseInt(reporte[0])));
			reporteUtilSolicitud.setMes(new BigDecimal(Integer.parseInt(reporte[1])));
			reporteUtilSolicitud.setCodigoProveedor(new BigDecimal(Integer.parseInt(reporte[2])));
			reporteUtilSolicitud.setClaveServicioNng(new BigDecimal(reporte[3]));
			reporteUtilSolicitud.setNumInicial(reporte[4]);
			reporteUtilSolicitud.setNumFinal(reporte[5]);
			reporteUtilSolicitud.setTotalNumeracionProvistaPST(new BigDecimal(Integer.parseInt(reporte[6])));
			reporteUtilSolicitud.setTotalNumeracionActiva(new BigDecimal(Double.parseDouble(reporte[7])));
			reporteUtilSolicitud.setTotalNumeracionPortada(new BigDecimal(Double.parseDouble(reporte[8])));
			reporteUtilSolicitud.setTotalNumeracionRecuperacion(new BigDecimal(Integer.parseInt(reporte[9])));
			reporteUtilSolicitud.setTotalNumeracionUtilizada(new BigDecimal(Integer.parseInt(reporte[10])));
			reporteUtilSolicitud.setTotalNumeracionNoUtilizada(new BigDecimal(Integer.parseInt(reporte[11])));
			reporteUtilSolicitud.setCodigoIDOConcesionario(new BigDecimal(Integer.parseInt(reporte[12])));
			reporteUtilSolicitud.setNombreConcesionario(reporte[13] + reporte[14]);
			
					
			
			LOGGER.error("REPORTE SOLICITUD A AGREGAR: " + reporteUtilSolicitud);

			reportes.add(reporteUtilSolicitud);
		}

		try {
			solicitudReportes.setReportesUtilSolicitados(reportes);
			nngFacade.saveSolicitudRu(solicitudReportes);
		} catch (Exception e) {
			LOGGER.error("ERROR: " + e.getMessage());
			LOGGER.error("ERROR: " + e);
		}

		return H3104;

	}

}
