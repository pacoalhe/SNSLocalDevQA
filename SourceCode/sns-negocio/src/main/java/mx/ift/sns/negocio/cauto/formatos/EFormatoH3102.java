package mx.ift.sns.negocio.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.RuProvistaSolicitadaNng;
import mx.ift.sns.modelo.nng.SolicitudRuProvistaNng;
import mx.ift.sns.modelo.pst.TipoModalidad;
import mx.ift.sns.negocio.cauto.ISolicitudReportesUtilNgService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

public class EFormatoH3102 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 6014175857427122078L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3103.class);

	/** Código del formato de Reportes util */
	private static final String CODIGO_FORMATO = "H3102";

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
		FormatoDTO H3102 = new FormatoDTO();
		H3102.setFormato(CODIGO_FORMATO);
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
				errorB.setError("Bimestre sin valor numerico");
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

			int region = 0;
			try {
				region = Integer.parseInt(reporteUtilizacion[3]);
			} catch (Exception e) {
				ErroresFormato errorD = new ErroresFormato();
				errorD.setError("Zona sin valor numerico");
				errorD.setDescripcion("La celda D" + contador
						+ " del archivo csv debe contener el dígito de la zona a la que corresponde el bloque de numeración nacional asignado que se reporta (2 a 9)");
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

			int tipoModalidad = 0;
			try {
				tipoModalidad = Integer.parseInt(reporteUtilizacion[6]);
			} catch (Exception e) {
				ErroresFormato errorG = new ErroresFormato();
				errorG.setError("Numero final sin valor numerico");
				errorG.setDescripcion("La celda G" + contador
						+ " del archivo csv debe contener los 10 dígitos del Número Nacional con el que termina el Bloque de numeración nacional");
				catalogoErrores.add(errorG);
			}

			int totalNumeracionProvista = 0;
			try {
				totalNumeracionProvista = Integer.parseInt(reporteUtilizacion[7]);
			} catch (Exception e) {
				ErroresFormato errorH = new ErroresFormato();
				errorH.setError("Numeracion total asignada sin valor numerico");
				errorH.setDescripcion("La celda H" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorH);
			}

			int totalNumeracionActiva = 0;
			try {
				totalNumeracionActiva = Integer.parseInt(reporteUtilizacion[8]);
			} catch (Exception e) {
				ErroresFormato errorI = new ErroresFormato();
				errorI.setError("Numeracion total activa sin valor numerico");
				errorI.setDescripcion("La celda I" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorI);
			}

			int totalNumeracionInactiva = 0;
			try {
				totalNumeracionInactiva = Integer.parseInt(reporteUtilizacion[9]);
			} catch (Exception e) {
				ErroresFormato errorJ = new ErroresFormato();
				errorJ.setError("Numeracion total inactiva sin valor numerico");
				errorJ.setDescripcion("La celda J" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorJ);
			}

			int totalNumeracionUsoInterno = 0;
			try {
				totalNumeracionUsoInterno = Integer.parseInt(reporteUtilizacion[10]);
			} catch (Exception e) {
				ErroresFormato errorK = new ErroresFormato();
				errorK.setError("Numeracion total para uso interno sin valor numerico");
				errorK.setDescripcion("La celda K" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorK);
			}

			int totalNumeracionPortadaOtros = 0;
			try {
				totalNumeracionPortadaOtros = Integer.parseInt(reporteUtilizacion[11]);
			} catch (Exception e) {
				ErroresFormato errorL = new ErroresFormato();
				errorL.setError("Numeracion total portada a otros sin valor numerico");
				errorL.setDescripcion("La celda L" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorL);
			}


			int totalNumeracionPeriodoRecuperacion = 0;
			try {
				totalNumeracionPeriodoRecuperacion = Integer.parseInt(reporteUtilizacion[12]);
			} catch (Exception e) {
				ErroresFormato errorM = new ErroresFormato();
				errorM.setError("Numeracion total en periodo de recuperacion sin valor numerico");
				errorM.setDescripcion("La celda M" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorM);
			}

			int totalNumeracionTelefoniaPublica = 0;
			try {
				totalNumeracionTelefoniaPublica = Integer.parseInt(reporteUtilizacion[13]);
			} catch (Exception e) {
				ErroresFormato errorN = new ErroresFormato();
				errorN.setError("Numeracion total para telefonía publica sin valor numerico");
				errorN.setDescripcion("La celda N" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorN);
			}

			int totalNumeracionUtilizada = 0;
			try {
				totalNumeracionUtilizada = Integer.parseInt(reporteUtilizacion[14]);
			} catch (Exception e) {
				ErroresFormato errorO = new ErroresFormato();
				errorO.setError("Numeracion total utilizada sin valor numerico");
				errorO.setDescripcion("La celda O" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorO);
			}

			int totalNumeracionNoUtilizada = 0;
			try {
				totalNumeracionNoUtilizada = Integer.parseInt(reporteUtilizacion[15]);
			} catch (Exception e) {
				ErroresFormato errorP = new ErroresFormato();
				errorP.setError("Numeracion total utilizada sin valor numerico");
				errorP.setDescripcion("La celda P" + contador
						+ " del archivo csv debe contener la cantidad total de Números Nacionales comprendidos en el Bloque de numeración que se reporta");
				catalogoErrores.add(errorP);
			}
			
			try {
				totalNumeracionNoUtilizada = Integer.parseInt(reporteUtilizacion[16]);
			} catch (Exception e) {
				ErroresFormato errorQ = new ErroresFormato();
				errorQ.setError("Numeracion total utilizada sin valor numerico");
				errorQ.setDescripcion("La celda Q" + contador
						+ " del archivo csv debe contener  los tres dígitos correspondientes al código IDO del Concesionario de uso comercial o de red pública de telecomunicaciones que provee Numeración Nacional para la prestación de servicios de telecomunicaciones a los usuarios.");
				catalogoErrores.add(errorQ);
			}

			contador++;
		}

		LOGGER.info("Total de errores encontrados al procesar la información del formato " + CODIGO_FORMATO + ".csv: "
				+ catalogoErrores.size());

		// Si hubo errores terminamos el proceso
		if (!catalogoErrores.isEmpty()) {

			H3102.setErrores(catalogoErrores);

			return H3102;
		}

		SolicitudRuProvistaNng solicitudReportes = solSolicitudesNng.getSolicitudRuProvistaNngById(idSolicitud); // Se
																												// encuentra
																												// la
																												// solicitud
																												// de
																												// referencia
		List<RuProvistaSolicitadaNng> reportes = new ArrayList<RuProvistaSolicitadaNng>();
		for (String[] reporte : datos) {
			RuProvistaSolicitadaNng reporteUtilSolicitud = new RuProvistaSolicitadaNng();
			reporteUtilSolicitud.setSolicitudReportesRuProvista(solicitudReportes);
			reporteUtilSolicitud.setFecha(new BigDecimal(Integer.parseInt(reporte[0])));
			reporteUtilSolicitud.setMes(new BigDecimal(Integer.parseInt(reporte[1])));
			reporteUtilSolicitud.setCodigoProveedor(new BigDecimal(Integer.parseInt(reporte[2])));
			reporteUtilSolicitud.setRegion(new BigDecimal(Integer.parseInt(reporte[3])));
			reporteUtilSolicitud.setNumInicial(reporte[4]);
			reporteUtilSolicitud.setNumFinal(reporte[5]);
			if (Integer.parseInt(reporte[6]) == 1) {
				reporteUtilSolicitud.setTipoModalidad(null);

			} else if (Integer.parseInt(reporte[6]) == 2) {
				TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("CPP");
				reporteUtilSolicitud.setTipoModalidad(tipoModalidad);

			} else if (Integer.parseInt(reporte[6]) == 3) {
				TipoModalidad tipoModalidad = proveedoresService.getTipoModalidadById("MPP");
				reporteUtilSolicitud.setTipoModalidad(tipoModalidad);

			}

			reporteUtilSolicitud.setTotalNumeracionProvistaPST(new BigDecimal(Integer.parseInt(reporte[7])));
			reporteUtilSolicitud.setTotalNumeracionActiva(new BigDecimal(Double.parseDouble(reporte[8])));
			reporteUtilSolicitud.setTotalNumeracionInactiva(new BigDecimal(Double.parseDouble(reporte[9])));
			reporteUtilSolicitud.setTotalNumeracionUsoInterno(new BigDecimal(Integer.parseInt(reporte[10])));
			reporteUtilSolicitud.setTotalNumeracionPortadaPst(new BigDecimal(Integer.parseInt(reporte[11])));
			
			reporteUtilSolicitud.setTotalNumeracionRecuperacion(new BigDecimal(Integer.parseInt(reporte[12])));
			reporteUtilSolicitud.setTotalNumeracionTelefonia(new BigDecimal(Integer.parseInt(reporte[13])));
			reporteUtilSolicitud.setTotalNumeracionUtilizada(new BigDecimal(Integer.parseInt(reporte[14])));
			reporteUtilSolicitud.setTotalNumeracionNoUtilizada(new BigDecimal(Integer.parseInt(reporte[15])));
			reporteUtilSolicitud.setCodigoIDOConcesionario(new BigDecimal(Integer.parseInt(reporte[16])));
			reporteUtilSolicitud.setNombreConcesionario(reporte[17] + reporte[18]);
			LOGGER.error("REPORTE SOLICITUD A AGREGAR: " + reporteUtilSolicitud);

			reportes.add(reporteUtilSolicitud);
		}

		try {
			solicitudReportes.setReportesUtilizacionNngProvista(reportes);
			nngFacade.saveSolicitudRuProvista(solicitudReportes);
		} catch (Exception e) {
			LOGGER.error("ERROR: " + e.getMessage());
			LOGGER.error("ERROR: " + e);
		}

		return H3102;

	}

}
