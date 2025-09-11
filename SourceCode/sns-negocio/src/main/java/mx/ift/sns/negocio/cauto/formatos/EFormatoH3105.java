package mx.ift.sns.negocio.cauto.formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.nng.RuEspecificoSolicitadaNng;
import mx.ift.sns.modelo.nng.SolicitudRuEspecificosNng;
import mx.ift.sns.negocio.cauto.ISolicitudReportesUtilNgService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.nng.INumeracionNoGeograficaFacade;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

public class EFormatoH3105 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 6014175857427122078L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3105.class);

	/** Código del formato de Reportes util */
	private static final String CODIGO_FORMATO = "H3105";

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
		FormatoDTO H3105 = new FormatoDTO();
		H3105.setFormato(CODIGO_FORMATO);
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

			int bimestre = 0;
			try {
				bimestre = Integer.parseInt(reporteUtilizacion[1]);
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
						+ " del archivo csv debe contener los tres dígitos correspondientes al código de identificación de Proveedor de Servicios de Telecomunicaciones que identifica al asignatario de la Numeración No Geográfica Específica que se reporta");
				catalogoErrores.add(errorC);
			}
			
			 
			try {
				int CodigoIdoConcesionario = Integer.parseInt(reporteUtilizacion[3]);
			} catch (Exception e) {
				ErroresFormato errorD = new ErroresFormato();
				errorD.setError("Código IDO del Concesionario de red sin valor numerico");
				errorD.setDescripcion("La celda D" + contador
						+ " del archivo csv debe contener  los tres dígitos del código IDO/IDD que identifican a la red del Concesionario de uso comercial o de red pública de telecomunicaciones encargado del enrutamiento del Tráfico.");
				catalogoErrores.add(errorD);
			}

			int claveServicioNNG = 0;
			try {
				claveServicioNNG = Integer.parseInt(reporteUtilizacion[4]);
			} catch (Exception e) {
				ErroresFormato errorE = new ErroresFormato();
				errorE.setError("Clave de servicio no geográfico sin valor numerico");
				errorE.setDescripcion("La celda D" + contador
						+ " del archivo csv debe correspondientes a la clave de servicios no geográficos a la que pertenece la Numeración No Geográfica provista que se reporta.");
				catalogoErrores.add(errorE);
			}

			
			try {
				double	nngEspecifico = Double.parseDouble(reporteUtilizacion[5]);
			} catch (Exception e) {
				ErroresFormato errorE = new ErroresFormato();
				errorE.setError("Número No Geográfico Específico sin valor numerico");
				errorE.setDescripcion("La celda E" + contador
						+ " del archivo csv debe contener los 10 dígitos del Número No Geográfico Específico asignado que se reporta de conformidad con el Plan Nacional de Numeración No Geográfica.");
				catalogoErrores.add(errorE);
			}
			
			 
			try {
				String	nombreUsuario = reporteUtilizacion[6] + reporteUtilizacion[7];
			} catch (Exception e) {
				ErroresFormato errorF = new ErroresFormato();
				errorF.setError("Nombre, denominación o razón social del Usuario incorrecto");
				errorF.setDescripcion("La celda F" + contador
						+ " del archivo csv debe contener el nombre, denominación o razón social del Usuario que tiene contratado el Número No Geográfico Específico, el cual deberá corresponder con el que se encuentre registrado en el Sistema de Numeración y Señalización.");
				catalogoErrores.add(errorF);
			}

			contador++;
		}

		LOGGER.info("Total de errores encontrados al procesar la información del formato " + CODIGO_FORMATO + ".csv: "
				+ catalogoErrores.size());

		// Si hubo errores terminamos el proceso
		if (!catalogoErrores.isEmpty()) {

			H3105.setErrores(catalogoErrores);

			return H3105;
		}

		SolicitudRuEspecificosNng solicitudReportes = solSolicitudesNng.getSolicitudEspecificosNngById(idSolicitud); // Se
																												// encuentra
																												// la
																												// solicitud
																												// de
																												// referencia
		List<RuEspecificoSolicitadaNng> reportes = new ArrayList<RuEspecificoSolicitadaNng>();
		for (String[] reporte : datos) {
			RuEspecificoSolicitadaNng reporteSolicitud = new RuEspecificoSolicitadaNng();
			reporteSolicitud.setSolicitudRuEspecifico(solicitudReportes);
			reporteSolicitud.setFecha(new BigDecimal(reporte[0]));
			reporteSolicitud.setBimestre(new BigDecimal(reporte[1]));		
			reporteSolicitud.setCodigoProveedorAsignatario(new BigDecimal(reporte[2]));
			reporteSolicitud.setCodigoIdoConcesionario(new BigDecimal(reporte[3]));
			reporteSolicitud.setClaveServicioNng(new BigDecimal(reporte[4]));
			reporteSolicitud.setNngEspecifico(new BigDecimal(Double.parseDouble(reporte[5])));
			reporteSolicitud.setNombreUsuario(reporte[6] + reporte[7]);
			
			LOGGER.error("REPORTE SOLICITUD A AGREGAR: " + reporteSolicitud);

			reportes.add(reporteSolicitud);
		}

		try {
			solicitudReportes.setReportesUtilizacionNngEspecificos(reportes);
			nngFacade.saveSolicitudEspecificosNng(solicitudReportes);
		} catch (Exception e) {
			LOGGER.error("ERROR: " + e.getMessage());
			LOGGER.error("ERROR: " + e);
		}

		return H3105;

	}

}
