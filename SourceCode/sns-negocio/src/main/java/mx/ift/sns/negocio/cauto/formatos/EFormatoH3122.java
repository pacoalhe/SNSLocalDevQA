package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.inject.Named;

import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.utils.ValidaGeneralHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.EstadoCargaArchivo;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cidn.devolucion.DevolucionSolicitud;
import mx.ift.sns.modelo.cidn.devolucion.SolicitudDevolucionCodId;
import mx.ift.sns.modelo.mnc.MNC;
import mx.ift.sns.modelo.mnc.MNCPK;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.cidn.devolucion.ISolicitudDevolucionService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.MaquinaDeEstados;

/**
 * Clase de procesos del formato H3122 del Tramite Devolucion/Liberacion de Codigos de Id.
 */
@Named
public class EFormatoH3122 implements Serializable {

    /** Serial version */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase */
    private static final Logger log = LoggerFactory.getLogger(EFormatoH3119.class);

    /** Código del formato de devolucion de codigos id. */
    private static final String CODIGO_FORMATO = "H3122";

    @EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;

    @EJB(name = "SolicitudesService")
    private ISolicitudesService solSolicitudes;

    @EJB(name = "SolicitudDevolucionService")
    private ISolicitudDevolucionService devolucionService;
    
    @EJB(name = "AsignacionCodigosPstService")
 	private IAsignacionCodIdnService asigacionesService;
 	
    @EJB(name = "SolicitudesArchivosService")
    private ISolicitudService solArchService;


    /** Constantes de columnas en hoja 1 eformato */
    private static final int HOJA_1 = 0;
    private static final int CELDA_A = 0;
    private static final int CELDA_B = 1;
    private static final int CELDA_C = 2;
    private static final int CELDA_D = 3;
    private static final int CELDA_E = 4;
    private static final int ROW_2 = 2;
    /** Datos de la fila en hoja 1 eformato */
    private static final int FILA_DATOS = 6;

    /** Constantes de columnas en hoja 2 eformato */
    private static final int HOJA_2 = 1;
    private static final int H2_CELDA_A = 0;
    private static final int H2_CELDA_B = 1;
    /** Datos de la fila en hoja 1 eformato */
    private static final int H2_FILA_DATOS = 2;

    private static final String CODIGO_NUMERACION="Código del PST con numeración";
    private static final String DESC_NUMERACION="El código que desea devolver tiene %s, favor de verificar";


    /**
     * Método para procesar el formato
     * @param file: el archivo como tal
     * @param solicitudReq: instancia de la solicitud
     * @param statusCauto: estado de la carga archivo
     * @return objeto FormatoDTO
     * @throws Exception: Excepcion en caso de haber algun error inesperado
     */
    public FormatoDTO procesarFormato(FileInputStream file, Solicitud solicitudReq, String statusCauto)
            throws Exception {

        log.debug("Inicio del procesamiento del eFormato " + CODIGO_FORMATO);

        List<DevolucionSolicitud> devolucionesSolicitadas = new ArrayList<DevolucionSolicitud>();
        Workbook archivo = new XSSFWorkbook(file);
        ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        FormatoDTO formato122 = new FormatoDTO();
        List<ErroresFormato> listErrores = new ArrayList<ErroresFormato>();
        Proveedor proveedor = null;
        // Se valida la infomación que se encuentra en el archivo (unicamente tipos de datos, formatos, etc.)

        // ******** PRIMER HOJA *********//
        /** El nombre de la primera hoja debe de ser eFormato */
        Sheet hojaUno = archivo.getSheetAt(HOJA_1);

        // Codigo de trámite.
        Cell celdaE3 = hojaUno.getRow(ROW_2).getCell(CELDA_E);
        formato122.setFormato(celdaE3.getStringCellValue().trim());

        // Nombre del trámite.
        @SuppressWarnings("unused")
        Cell celdaA3 = hojaUno.getRow(ROW_2).getCell(CELDA_A);
        if (validaciones.validarValorNombreHoja1(hojaUno) || !(hojaUno.getSheetName().equals("eFormato"))) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Nombre del formato erróneo");
            eForm.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
            listErrores.add(eForm);
        }

        // Folio de ventanilla.
        Cell celdaA7 = hojaUno.getRow(FILA_DATOS).getCell(CELDA_A);
        if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Folio ventanilla sin valor numérico");
            eForm.setDescripcion("La celda A7 debe tener un valor numérico");
            listErrores.add(eForm);
        }
        else {
            BigDecimal folioVeAux = new BigDecimal(celdaA7.toString());
            if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, solicitudReq.getId())) {
                ErroresFormato error = new ErroresFormato();
                error.setError("El Folio ventanilla ya existe");
                error.setDescripcion(String.format("El folio de ventanilla %s de la hoja %s ya existe en trámite", folioVeAux, "eFormato"));
                listErrores.add(error);
            }
        }

        // Fecha de solicitud.
        Cell celdaB7 = hojaUno.getRow(FILA_DATOS).getCell(CELDA_B);
        if ((validaciones.validarCeldaTipoFecha(celdaB7))) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Fecha solicitud sin valor tipo fecha");
            eForm.setDescripcion("La celda B7 debe tener un valor tipo fecha dd/mm/aaaa");
            listErrores.add(eForm);
        }

        // FET.
        Cell celdaC7 = hojaUno.getRow(FILA_DATOS).getCell(CELDA_C);
        if (validaciones.validarCeldaFET(celdaC7)) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Folio expediente sin valor tipo XXX######XX-######");
            eForm.setDescripcion(
                    "La celda C7 de la primera hoja no cumple con el formato de dato específico");
            listErrores.add(eForm);
        }else {
        	proveedor = proveedoresService.getProveedorByFET(celdaC7.toString());
        	
        	if (proveedor == null) {
	        	ErroresFormato eForm = new ErroresFormato();
	        	eForm.setError("Proveedor inexistente");
	        	eForm.setDescripcion("No se encontró el proveedor (celda C7) con el FET proporcionado, verifique la información");
	        	listErrores.add(eForm);
	        }
        }

        // Nombre Proveedor.
        Cell celdaD7 = hojaUno.getRow(FILA_DATOS).getCell(CELDA_D);
        //Proveedor proveedor = proveedoresService.getProveedorByNombre(celdaD7.toString().trim());
        if (!validaciones.validaCeldaNombreProveedor(celdaD7)) {
        	ErroresFormato eForm = new ErroresFormato();
        	eForm.setError("Nombre del proveedor inexistente");
        	eForm.setDescripcion("No se encontró el nombre del proveedor (celda D7)");
        	listErrores.add(eForm);
        }

        // Manifestacion.
        Cell celdaE7F7 = hojaUno.getRow(FILA_DATOS).getCell(CELDA_E);
        /** la celda E7F7 debe de tener un valor de tipo String ACEPTO||NO ACEPTO **/
        log.debug("celdaE7F7 ==> " + celdaE7F7.toString());
        if (!(validaciones.validaAceptoNoAcepto(celdaE7F7))) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Celda sin valor 'ACEPTO'");
            eForm.setDescripcion("La celda E7 de la primera hoja debe tener el valor ACEPTO");
            listErrores.add(eForm);
        }

        // *********** SEGUNDA HOJA ******//
        Sheet hojaDos = archivo.getSheetAt(HOJA_2);
        List<CatalogoCodigosPst> codigos= validarSegundaHoja(hojaDos,validaciones, listErrores,  celdaC7.getStringCellValue());

        if(!codigos.isEmpty()){
            proveedor=codigos.get(0).getPst();
        }
        if (!listErrores.isEmpty() && listErrores.size() > 0) {
            formato122.setErrores(listErrores);
            archivo.close();
            return formato122;
        }

        //valida si el PST tiene alguna numeración
        if(proveedor!=null){
            if(devolucionService.checkIfPstHasNumeraciones(proveedor.getId())){
                ErroresFormato eForm = new ErroresFormato();
                eForm.setError(CODIGO_NUMERACION);
                eForm.setDescripcion(String.format(DESC_NUMERACION," NUMERACIÓN"));
                listErrores.add(eForm);
            }
            if(devolucionService.checkIfPstHasCPSI(proveedor.getId())){
                ErroresFormato eForm = new ErroresFormato();
                eForm.setError(CODIGO_NUMERACION);
                eForm.setDescripcion(String.format(DESC_NUMERACION," CPSI"));
                listErrores.add(eForm);
            }
            if(devolucionService.checkIfPstHasCPSN(proveedor.getId())){
                ErroresFormato eForm = new ErroresFormato();
                eForm.setError(CODIGO_NUMERACION);
                eForm.setDescripcion(String.format(DESC_NUMERACION," CPSN"));
                listErrores.add(eForm);
            }
            if(devolucionService.checkIfPstHasMNC(proveedor.getId())){
                ErroresFormato eForm = new ErroresFormato();
                eForm.setError(CODIGO_NUMERACION);
                eForm.setDescripcion(String.format(DESC_NUMERACION," MNC"));
                listErrores.add(eForm);
            }
        }

        log.info(
                "Total de errores encontrados al procesar la información del formato " + CODIGO_FORMATO + ": "
                        + listErrores.size());

        /* si hay errores cargar la lista final */
        if (!listErrores.isEmpty() && listErrores.size() > 0) {
            formato122.setErrores(listErrores);

            archivo.close();
            return formato122;
        }

        // Se persisten los datos del eformato.
        SolicitudDevolucionCodId solicitud = (SolicitudDevolucionCodId) solicitudReq;

        try {
            // FOLIO VE.
            solicitud.setIdTramiteControl(
                    new BigDecimal((int) hojaUno.getRow(FILA_DATOS).getCell(CELDA_A).getNumericCellValue()));

            Calendar calendar = Calendar.getInstance();

            // ID_PST_SOLICITANTE.
            solicitud.setProveedorSolicitante(proveedor);

            // REPRESENTANTE LEGAL
            List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL", proveedor.getId());
            Contacto representante = representanteLegal.get(0);
            solicitud.setRepresentanteLegal(representante);

            // FET la celda C7 se almacena en tabla sol_solcitud campo FET
            // TODO guardar el FET e ir a preguntar a RPC
            solicitud.setFET(hojaUno.getRow(FILA_DATOS).getCell(CELDA_C).toString());

            // ID_TIPO_SOLICITUD - DEVOLUCION_LIBERACION_CODIGOS_PST
            TipoSolicitud objTipoSolicitud = new TipoSolicitud();
            objTipoSolicitud.setCdg(TipoSolicitud.DEVOLUCION_LIBERACION_CODIGOS_IDENTIFICACION_PSTS);
            solicitud.setTipoSolicitud(objTipoSolicitud);

            // TODO INSERTAR DATOS TABLA CDG_DEVOLUCION_SOLICITUD
			for (int codCurrent = 0; codCurrent < codigos.size(); codCurrent++) {
				DevolucionSolicitud devolSol = new DevolucionSolicitud();

				String manifestacion = celdaE7F7.getStringCellValue();
				if (manifestacion != null) {
					devolSol.setManifestacion(manifestacion);
				}

				EstadoLiberacionSolicitada edolib = new EstadoLiberacionSolicitada();
				edolib.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);
				devolSol.setEstatus(edolib);
				devolSol.setFechaDevolucion(new Date());
				devolSol.setLiberacionHabilitada(DevolucionSolicitud.LIBERACION_HABILITADA);

				// Liberacion H2.
				devolSol.setProveedorSolicitante(proveedor);
				devolSol.setCodigosPst(codigos.get(codCurrent));
				devolSol.setSolicitudDevolucion(solicitud);

				devolucionesSolicitadas.add(devolSol);

				// ASIGNAMOS LA CODIFICACION SOLICITUDA
				solicitud.setDevolucionesSolicitadas(devolucionesSolicitadas);
			}

            // TODO ANALISIS PARA MAQUINA DE ESTADOS
            Date fechaFormato = calendar.getTime();
            boolean conErrores = (statusCauto.equals(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR));
            MaquinaDeEstados maquinaEdos = new MaquinaDeEstados(solicitud, fechaFormato, conErrores);
            solicitud = (SolicitudDevolucionCodId) maquinaEdos.procesarMaquinaDeEstados();

            // GUARDA LA INFORMACION
            EstadoSolicitud es = new EstadoSolicitud();
            es.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
            es.setDescripcion(EstadoSolicitud.SOLICITUD_EN_TRAMITE_STR);
            solicitud.setEstadoSolicitud(es);

            SolicitudDevolucionCodId solUpdated = devolucionService.saveOrUpdateSolicitudDevolucionCodigo(solicitud);
            log.debug("DEVOL. GUARDADA ==> " + solUpdated.toString());

        } catch (Exception e) {
            e.printStackTrace();
            log.error("ERROR al procesar el formato " + CODIGO_FORMATO
                    + " en la INSERCION de la información en la BD: " + e.getMessage());
        }

        archivo.close();
        log.info("Final del procesamiento del eFormato " + CODIGO_FORMATO);

        return formato122;
    }
    
    private List<CatalogoCodigosPst> validarSegundaHoja(Sheet hojaDos, ValidacionesAutomaticas validaciones, List<ErroresFormato> listErrores, String FET){
		log.info("ENTRA A VALIDAR LA PESTAÑA 2");
		Cell celda = null;
		List<CatalogoCodigosPst> codigos = new ArrayList<>();

		// comienza el recorrido de cada fila validando cada celda
		for (int currentRow = 2; currentRow < hojaDos.getLastRowNum(); currentRow++) {
			Row fila = hojaDos.getRow(currentRow);
			Cell celdaH2B3 = hojaDos.getRow(currentRow).getCell(H2_CELDA_B);
			if (!validaciones.validaCeldaConDatos(celdaH2B3)) {
				if (currentRow == 2) {
					ErroresFormato eForm = new ErroresFormato();
					eForm.setError("Hoja 2 sin datos");
					eForm.setDescripcion("Debe haber almenos un código en la hoja 2");
					listErrores.add(eForm);
				}
				break;
			}

			Cell celdaH2A3 = hojaDos.getRow(currentRow).getCell(H2_CELDA_A);

            ValidaGeneralHelper.validaConsecutivo(validaciones,listErrores,celdaH2A3,currentRow,2, currentRow-1);

			CatalogoCodigosPst codigosPst = null;
			log.debug("celdaH2B3 ==> " + celdaH2B3.toString());
            boolean validCode=true;
			if (!validaciones.validaCelNumOTextConNumero(celdaH2B3)) {
				ErroresFormato eForm = new ErroresFormato();
				eForm.setError("Código incorrecto");
				eForm.setDescripcion("El valor de la celda B" + (currentRow + 1) + " en la hoja 2 debe ser númerico");
				listErrores.add(eForm);
                validCode=false;
			} else if (!validaciones.validaFormatoNumericoConCeros(celdaH2B3, 3)) {
				ErroresFormato eForm = new ErroresFormato();
				eForm.setError("Código incorrecto");
				eForm.setDescripcion(
						"El valor de la celda B" + (currentRow + 1) + " en la hoja 2 tiene que estar a 3 dígitos");
				listErrores.add(eForm);
                validCode=false;
			} else {
				BigDecimal codigoAsignado = new BigDecimal(celdaH2B3.toString()).setScale(0, RoundingMode.FLOOR);
				codigosPst = asigacionesService.getCodigoByFETAndCodigo(FET, codigoAsignado);
				if (codigosPst == null || !codigosPst.getConcesionVigente()) {
					ErroresFormato eForm = new ErroresFormato();
					eForm.setError("Código del PST incorrecto");
					eForm.setDescripcion("No se encontró el código del Pst (celda B" + (currentRow + 1)
							+ " ), no existe, no está asignado o pertenece a otro PST");
					listErrores.add(eForm);
                    validCode=false;
				}
                else{
                    if(!validaciones.tipoProveedorCorrecto(FET,codigosPst)){
                        ErroresFormato errorTP = new ErroresFormato();
                        errorTP.setError("Tipo de Proveedor no corresponde");
                        errorTP.setDescripcion("La celda C7 de la primera hoja no corresponde al Tipo de Proveedor registrado en el sistema, favor de verificar");
                        listErrores.add(errorTP);
                        validCode=false;
                    }
                }
               if(validCode){
                    codigos.add(codigosPst);
                }
			}

		}
		return codigos;
    }
				
	

}
