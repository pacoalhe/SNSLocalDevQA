package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import mx.ift.sns.dao.cidn.ICatalogoCodigoPst;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.utils.FuncionesGenerales;
import mx.ift.sns.negocio.utils.TipoFET;
import mx.ift.sns.negocio.utils.UsoFET;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.EstadoCargaArchivo;
import mx.ift.sns.modelo.cidn.CodAsignacionSolicitada;
import mx.ift.sns.modelo.cidn.EstatusAsignacionCidn;
import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.ng.ISeriesService;
import mx.ift.sns.negocio.ng.ISolicitudesService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;
import mx.ift.sns.negocio.utils.MaquinaDeEstados;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3119 que pertenece a la asignación de numeraciones
 */
@Named
public class EFormatoH3119 implements Serializable {

    /** Número serializable de la clase */
    private static final long serialVersionUID = 6014175857427122078L;

    /** Constante del log de la clase */
    private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3119.class);

    /** Código del formato de asignación codigos idn */
    private static final String CODIGO_FORMATO = "H3119";

    @EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;

    @Inject
    private ICatalogoCodigoPst  catalogoCodigoPst;

    @EJB(mappedName = "OrganizacionTerritorialService")
    private IOrganizacionTerritorialService otService;

    @EJB(name = "SolicitudesService")
    private ISolicitudesService solSolicitudes;

    @EJB(name = "SeriesService")
    private ISeriesService seriesService;

    @EJB(name = "AsignacionCodigosPstService")
    private IAsignacionCodIdnService asigacionesService;

    @EJB(name = "SolicitudesArchivosService")
    private ISolicitudService solicitudesService;

    /** Constantes de columnas en hoja 1 eformato */
    private static final int HOJA_1 = 0;
    private static final int CELDA_A = 0;
    private static final int CELDA_B = 1;
    private static final int CELDA_C = 2;
    private static final int CELDA_D = 3;
    private static final int CELDA_E = 4;
    private static final int CELDA_F = 5;
    private static final int CELDA_G = 6;

    /** Datos de la fila en hoja 1 eformato */
    private static final int FILA_DATOS = 6;

    /**
     * Método para procesar el formato
     * @param file: el archivo como tal
     * @param idSolicitud: identificador del registro de la solicitud
     * @return objeto FormatoDTO
     * @throws Exception: Excepcion en caso de haber algun error inesperado
     */
    public FormatoDTO procesarFormato(FileInputStream file, Solicitud pSolicitud, String pStatusCauto, String fileName)
            throws Exception {

        LOGGER.info("Inicio del procesamiento del eFormato " + CODIGO_FORMATO);

        // List<RedistribucionSolicitadaNg> redistribucionesSolicitadas = new ArrayList<RedistribucionSolicitadaNg>();
        List<CodAsignacionSolicitada> asignacionesSolicitada = new ArrayList<CodAsignacionSolicitada>();
        Workbook archivo = FuncionesGenerales.getWorkBook(file, fileName);
        ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        FormatoDTO formato119 = new FormatoDTO();
        List<ErroresFormato> listErrores = new ArrayList<ErroresFormato>();
        Proveedor proveedor = null;
        // 1.- Se valida la infomación que se encuentra en el archivo (unicamente tipos de datos, formatos, etc.)

        // ************************************************* PRIMERA HOJA
        // *************************************************/
        /** El nombre de la primera hoja debe de ser eFormato */
        Sheet primerHoja = archivo.getSheetAt(HOJA_1);
        if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Nombre del formato erroneo");
            eForm.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
            listErrores.add(eForm);
        }

        // codigo de trámite
        Cell celdaE3 = primerHoja.getRow(2).getCell(4);
        formato119.setFormato(celdaE3.getStringCellValue().trim());

        // folio de ventanilla
        Cell celdaA7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_A);
        if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Folio ventanilla sin valor numérico");
            eForm.setDescripcion("La celda A7 debe tener un valor numérico");
            listErrores.add(eForm);
        } else {
            // 4.- Se busca la solicitud para saber si se genera un nuevo registro o actualice el que ya existe
            BigDecimal bdFolio = new BigDecimal(celdaA7.getNumericCellValue());
            boolean existSolicitud =  solicitudesService.existSolByFolioVEAndDiferentSolicitud(bdFolio, pSolicitud.getId());
            LOGGER.debug("existSolicitud FolioVE: " + existSolicitud);
            if (existSolicitud) {
                ErroresFormato errorA7 = new ErroresFormato();
                errorA7.setError("El Folio ventanilla ya existe");
                errorA7.setDescripcion(String.format("El folio de ventanilla %s de la hoja %s ya existe en trámite", bdFolio, "eFormato"));
                listErrores.add(errorA7);
            }
        }

        // fecha de solicitud
        Cell celdaB7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_B);
        if (validaciones.validarCeldaTipoFecha(celdaB7)) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Fecha solicitud sin valor tipo fecha");
            eForm.setDescripcion("La celda B7 debe tener un valor tipo fecha dd/mm/yyyy");
            listErrores.add(eForm);
        }

        Cell celdaC7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_C);
        String codigofet = null;
        if (validaciones.validarCeldaFET(celdaC7)) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Folio expediente sin valor tipo XXX######XX-######");
            eForm.setDescripcion(
                    "La celda C7 no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
            listErrores.add(eForm);
        }else {
            codigofet = celdaC7.toString();
        	proveedor = proveedoresService.getProveedorByFET(codigofet);

        	if (proveedor == null) {
	        	ErroresFormato errorProveedor = new ErroresFormato();
	        	errorProveedor.setError("Proveedor inexistente");
	        	errorProveedor.setDescripcion("No se encontró el proveedor (celda C7) con el FET proporcionado, verifique la información");
	        	listErrores.add(errorProveedor);
	        }
        }


        Cell celdaD7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_D);
        //Proveedor proveedor = proveedoresService.getProveedorByNombre(celdaD7.toString().trim());
        if (!validaciones.validaCeldaNombreProveedor(celdaD7)) {
        	ErroresFormato errorD7 = new ErroresFormato();
        	errorD7.setError("Nombre del proveedor inexistente");
        	errorD7.setDescripcion("No se encontró el nombre del proveedor (celda D7)");
        	listErrores.add(errorD7);
        }

        Cell celdaE7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_E);
        Cell celdaF7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_F);
        /** la celda E7F7 debe de tener un valor de tipo String IDO / IDA**/
        LOGGER.debug("celdaE7=> " + celdaE7.toString());
        LOGGER.debug("celdaF7=> " + celdaF7.toString());
        String ido = validaciones.validarIDOorIDA(celdaE7, "IDO");
        String ida = validaciones.validarIDOorIDA(celdaF7, "IDA");
        boolean errorIdaIdo = false;
        boolean omitir=false;
        if(Objects.nonNull(ido) && Objects.nonNull(ida)){
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Se encontraron dos valores ");
            eForm.setDescripcion("Asigne un solo valor para la celda E7(IDO) o la celda F7(IDA)");
            listErrores.add(eForm);
            errorIdaIdo = true;
            omitir=true;
        }

        if ((Objects.isNull(ido) && Objects.isNull(ida))) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Valor no encontrado ");
            eForm.setDescripcion("Asigne un valor para la celda E7(IDO) o la celda F7(IDA)");
            listErrores.add(eForm);
            errorIdaIdo = true;
            omitir=true;
        }
        boolean ce7ido=false;
        boolean cf7null=false;

        boolean cef7ida=false;
        boolean ce7null=false;


        ce7ido=Objects.nonNull(ido) ? ido.equals("IDO") : false;
        cf7null=validaciones.validaSINull(celdaF7);

        cef7ida=Objects.nonNull(ida) ?  ida.equals("IDA") : false;
        ce7null=validaciones.validaSINull(celdaE7);

        
        String pasa="";
        if(ce7ido && cf7null) {
        	pasa="ok";
        } else if (cef7ida && ce7null) {
        	pasa="ok";
        }else {
        	if(!omitir) {
            ErroresFormato eForm = new ErroresFormato();
            eForm.setError("Se encontraron dos valores");
            eForm.setDescripcion("Asigne un solo valor para la celda E7(IDO) o la celda F7(IDA)");
            listErrores.add(eForm);
            errorIdaIdo = true;
        	}
        }

        //validamos la correspondencia entre el proveedor y el codigoIDA
        if (!errorIdaIdo && Objects.nonNull(proveedor)){
            //obtener el tipo de pst
            CatalogoCodigosPst codigosPst = this.catalogoCodigoPst.findCodigoByFET(codigofet);
            ErroresFormato eForm= isValidaCorrespondenciaFetUso(ido, ida, codigosPst.getTipo(), codigosPst.getUso());
            if (Objects.nonNull(eForm))
                listErrores.add(eForm);
        }

        LOGGER.info(
                "Total de errores encontrados al procesar la información del formato " + CODIGO_FORMATO + ": "
                        + listErrores.size());

        /* si hay errores cargar la lista final */
        if (!listErrores.isEmpty() && listErrores.size() > 0) {
            formato119.setErrores(listErrores);

            archivo.close();
            return formato119;
        }

        // 3.- Se hace la insercion de datos
        SolicitudAsignacionCodIdn solicitud = (SolicitudAsignacionCodIdn) pSolicitud;

        try {
            // ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo ID_TRAMITE_CONTROL
            solicitud.setIdTramiteControl(
                    new BigDecimal((int) primerHoja.getRow(FILA_DATOS).getCell(CELDA_A).getNumericCellValue()));

            // ID_PST_SOLICITANTE la celda D7 se busca el ID y se almacena en tabla sol_solcitud campo
            solicitud.setProveedorSolicitante(proveedor);

            // REPRESENTANTE LEGAL
            List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL", proveedor.getId());
            Contacto representante = (representanteLegal.isEmpty() ? null : representanteLegal.get(0));
            solicitud.setRepresentanteLegal(representante);

            // FET la celda C7 se almacena en tabla sol_solcitud campo FET
            // TODO guardar el FET e ir a preguntar a RPC
            solicitud.setFET(primerHoja.getRow(FILA_DATOS).getCell(CELDA_C).toString());

            // ID_TIPO_SOLICITUD -> ASIGNACION_CODIGOS_PST
            TipoSolicitud objTipoSolicitud = new TipoSolicitud();
            objTipoSolicitud.setCdg(TipoSolicitud.ASIGNACION_CODIGOS_PST);
            solicitud.setTipoSolicitud(objTipoSolicitud);

            // TODO INSERTAR DATOS TABLA CDG_ASIGNACION_SOLICITUD
            CodAsignacionSolicitada codAsigSol = new CodAsignacionSolicitada();

            //String siOno_rpt = celdaE7F7.getStringCellValue();
            boolean bConceRpt = (!Objects.isNull(ido));
            codAsigSol.setConcesionario_rpt(bConceRpt);

            //String siOno_pub = celdaF7F7.getStringCellValue();
            boolean bConcPublico = (!Objects.isNull(ida));
            codAsigSol.setConcesionario_publico(bConcPublico);

            EstatusAsignacionCidn edoCodAsig = new EstatusAsignacionCidn();
            edoCodAsig.setCodigo(EstatusAsignacionCidn.PENDIENTE);
            edoCodAsig.setDescripcion(EstatusAsignacionCidn.TXT_PENDIENTE);
            codAsigSol.setEstatus(edoCodAsig);

            codAsigSol.setProveedorSolicitante(proveedor);
            codAsigSol.setSolicitudAsignacion(solicitud);

            asignacionesSolicitada.add(codAsigSol);

            // ASIGNAMOS LA CODIFICACION SOLICITUDA
            solicitud.setAsignacionesSolicitadas(asignacionesSolicitada);

            // TODO ANALISIS PARA MAQUINA DE ESTADOS
            Date fechaFormato = primerHoja.getRow(FILA_DATOS).getCell(CELDA_B).getDateCellValue();
            boolean conErrores = (pStatusCauto.equals(EstadoCargaArchivo.SOLICITUD_CON_ERRORES_STR));
            MaquinaDeEstados maquinaEdos = new MaquinaDeEstados(solicitud, fechaFormato, conErrores);
            solicitud = (SolicitudAsignacionCodIdn) maquinaEdos.procesarMaquinaDeEstados();

            // SALVAMOS LA INFORMACION
            SolicitudAsignacionCodIdn solUpdated = asigacionesService
                    .saveOrUpdateSolicitudAsignacionCodigo(solicitud);
            LOGGER.debug("GUARDADA=> " + solUpdated.toString());

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("ERROR al procesar el formato " + CODIGO_FORMATO
                    + " en la INSERCION de la información en la BD: " + e.getMessage());
        }

        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato " + CODIGO_FORMATO);

        return formato119;
    }

    public ErroresFormato isValidaCorrespondenciaFetUso(String ido, String ida, String tipoFet, String usoFet){
        ErroresFormato eForm = null;

        boolean isIda = (Objects.isNull(ido) && Objects.nonNull(ida));
        if (Objects.isNull(tipoFet)) {
            eForm = new ErroresFormato();
            eForm.setError("Uso incorrecto ");
            eForm.setDescripcion("El código solicitado no corresponde a un AU (Autorizado)");
            return eForm;
        }
        //si autorizacion solo ida
        if ((tipoFet.equals(TipoFET.AUTORIZACION.getValue()) && Objects.isNull(usoFet)) && !isIda) {
            eForm = new ErroresFormato();
            eForm.setError("Uso incorrecto ");
            eForm.setDescripcion("El código solicitado no corresponde a un AU (Autorizado)");
            return eForm;
        }

        //si permiso solo ido
        if (tipoFet.equals(TipoFET.PERMISO.getValue()) && Objects.isNull(usoFet) && !isIda){
            eForm = new ErroresFormato();
            eForm.setError("Uso incorrecto ");
            eForm.setDescripcion("El código solicitado no corresponde a un PE (Permisionario)");
            return eForm;
        }

        //si concesion y conmercial solo IDO
        if (tipoFet.equals(TipoFET.CONCESION.getValue()) &&
                (Objects.nonNull(usoFet) && usoFet.equals(UsoFET.COMERCIAL.getValue()))&& isIda){
            eForm = new ErroresFormato();
            eForm.setError("Uso incorrecto ");
            eForm.setDescripcion("El código solicitado no corresponde a un CO (Concesionario de uso comercial / RPT)");
            return eForm;
        }
        //si concesion y social solo IDA
        if (tipoFet.equals(TipoFET.CONCESION.getValue()) && Objects.nonNull(usoFet) &&
                (usoFet.equals(UsoFET.SOCIAL_INDIGENA.getValue())
                        || usoFet.equals(UsoFET.SOCIAL.getValue()) ||
                        usoFet.equals(UsoFET.PUBLICO.getValue())) && !isIda){
            eForm = new ErroresFormato();
            eForm.setError("Uso incorrecto ");
            eForm.setDescripcion("El código solicitado no corresponde a un CO (Concesionario de uso público / de uso social)");
            return eForm;
        }
        return eForm;
    }

}
