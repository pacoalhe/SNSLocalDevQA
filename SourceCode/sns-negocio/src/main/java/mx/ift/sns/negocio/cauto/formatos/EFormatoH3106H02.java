package mx.ift.sns.negocio.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cpsi.RuSolicitadaCpsi;
import mx.ift.sns.modelo.cpsi.SolicitudRuCpsi;
import mx.ift.sns.negocio.cauto.ICPSISolicitudRuService;
import mx.ift.sns.negocio.cauto.ISolicitudReportesUtilNgService;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIFacade;
import mx.ift.sns.negocio.cpsi.ISolicitudesCpsiService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

public class EFormatoH3106H02 implements Serializable {
	/** Número serializable de la clase */
	private static final long serialVersionUID = 6014175857427122078L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3106H02.class);
	
	/** Código del formato de Reportes util */
	private static final String CODIGO_FORMATO = "H3106H02";

	@EJB(name = "ProveedoresService")
	private IProveedoresService proveedoresService;

	@EJB(mappedName = "SolicitudReportesUtilNgService")
	private ISolicitudReportesUtilNgService reportesUtilService;

	@EJB(mappedName = "OrganizacionTerritorialService")
	private IOrganizacionTerritorialService otService;
	
	 @EJB(mappedName = "CPSISolicitudRuService")
	 private ICPSISolicitudRuService reportesUtilCpsiService;

	@EJB(name = "SolicitudesService")
	private ISolicitudesService solSolicitudes;

	@EJB(name = "SolicitudesCpsiService")
	private ISolicitudesCpsiService solSolicitudesCpsi;
	
    /** Facade de Servicios para Códigos de Puntos de Señalización Nacional. */
    @EJB(mappedName = "CodigoCPSIFacade")
    private ICodigoCPSIFacade cpsiFacade;
	
	
	public FormatoDTO procesarFormatoCsv(ArrayList<String[]> datos, BigDecimal idSolicitud) throws Exception {
		
		LOGGER.info("Inicio del procesamiento del eFormato CSV " + CODIGO_FORMATO);
		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		FormatoDTO H3106H02 = new FormatoDTO();
		H3106H02.setFormato(CODIGO_FORMATO);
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

			int Ido = 0;
			try {
				Ido = Integer.parseInt(reporteUtilizacion[1]);
			} catch (Exception e) {
				ErroresFormato errorB = new ErroresFormato();
				errorB.setError("IDO sin valor numerico");
				errorB.setDescripcion("La celda B" + contador
						+ " del archivo csv debe tener  los tres dígitos del código de identificación de red local de origen que identifican al Concesionario asignatario de los CPSN que se reportan");
				catalogoErrores.add(errorB);
			}

			
			try {
				double Cpsn = Double.parseDouble(reporteUtilizacion[2]);
			} catch (Exception e) {
				ErroresFormato errorC = new ErroresFormato();
				errorC.setError("CPSN sin valor numerico");
				errorC.setDescripcion("La celda C" + contador
						+ " del archivo csv debe contener  el valor binario, con una longitud fija de 14 bits, de cada CPSN asignado al Concesionario.");
				catalogoErrores.add(errorC);
			}
			
			 
			try {
				String Equipo = reporteUtilizacion[3];
			} catch (Exception e) {
				ErroresFormato errorD = new ErroresFormato();
				errorD.setError("Equipo sin valor alfanúmerico");
				errorD.setDescripcion("La celda D" + contador
						+ " del archivo csv debe contener el nombre dado por el Concesionario al equipo de señalización que tiene asociado el CPSN asignado y que permite identificarlo unívocamente.");
				catalogoErrores.add(errorD);
			}

			
			try {
			int	Tipo = Integer.parseInt(reporteUtilizacion[4]);
			} catch (Exception e) {
				ErroresFormato errorE = new ErroresFormato();
				errorE.setError("Tipo sin valor numerico");
				errorE.setDescripcion("La celda E" + contador
						+ " del archivo csv debe contener Ingresar el dígito correspondiente al tipo de equipo de señalización que corresponda: SP=1, STP=2 o SCP=3.");
				catalogoErrores.add(errorE);
			}

					

			contador++;
		}

		LOGGER.info("Total de errores encontrados al procesar la información del formato " + CODIGO_FORMATO + ".csv: "
				+ catalogoErrores.size());

		// Si hubo errores terminamos el proceso
		if (!catalogoErrores.isEmpty()) {

			H3106H02.setErrores(catalogoErrores);

			return H3106H02;
		}

		SolicitudRuCpsi solicitudReportes = solSolicitudesCpsi.getSolicitudRuById(idSolicitud); // Se
																												// encuentra
																												// la
																												// solicitud
																												// de
																												// referencia
		List<RuSolicitadaCpsi> reportes = new ArrayList<RuSolicitadaCpsi>();
		for (String[] reporte : datos) {
			RuSolicitadaCpsi reporteSolicitud = new RuSolicitadaCpsi();
			reporteSolicitud.setSolicitudRuCpsi(solicitudReportes);
			reporteSolicitud.setFecha(new BigDecimal(reporte[0]));		
			reporteSolicitud.setIdo(new BigDecimal(reporte[1]));
			reporteSolicitud.setCpsi(reporte[2]);
			reporteSolicitud.setEquipo(reporte[3]);
			reporteSolicitud.setTipo(new BigDecimal(reporte[4]));
			reportes.add(reporteSolicitud);
		}

		try {
			solicitudReportes.setReportesUtilizacionCpsi(reportes);
			cpsiFacade.saveSolicitudRu(solicitudReportes);
		} catch (Exception e) {
			LOGGER.error("ERROR: " + e.getMessage());
			LOGGER.error("ERROR: " + e);
		}

		return H3106H02;

	
	}
}
