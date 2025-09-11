package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.inject.Named;

import mx.ift.sns.modelo.cauto.CatClaveServicio;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.negocio.cauto.CatClaveService;
import mx.ift.sns.negocio.cauto.ICatClaveService;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.ng.INumeracionGeograficaService;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.central.Estatus;
import mx.ift.sns.modelo.nng.ClaveServicio;
import mx.ift.sns.modelo.nng.SolicitudClaveServicioNng;
import mx.ift.sns.modelo.pst.Contacto;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.modelo.usu.Usuario;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.nng.ISolicitudesNngService;
import mx.ift.sns.negocio.ot.IOrganizacionTerritorialService;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3111 que pertenece a alta de claves de servicio
 * @author Roberto Shirásago Domínguez
 */
@Named
public class EFormatoH3111 implements Serializable {

    /**
	 * Numero serializable
	 */
	private static final long serialVersionUID = -8586277009228470863L;

	/** Constante del log de la clase */
    private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3111.class);

    /** Código del formato de liberación de numeraciones */
    private static final String CODIGO_FORMATO = "H3111";
  
    // Constantes de posición de fila
 	private static final int FILA_DATOS = 6;

 	// Constantes de posiciones de columnas
 	private static final int CELDA_A = 0;
 	private static final int CELDA_B = 1;
 	private static final int CELDA_C = 2;
 	private static final int CELDA_D = 3;
 	private static final int CELDA_G = 5;

    @EJB(name = "ProveedoresService")
    private IProveedoresService proveedoresService;

    @EJB(mappedName = "OrganizacionTerritorialService")
    private IOrganizacionTerritorialService otService;

    @EJB(name = "SeriesNngService")
    private ISeriesNngService seriesService;

    @EJB(name = "SolicitudesNngService")
    private ISolicitudesNngService solSolicitudes;

    @EJB(name = "SolicitudesArchivosService")
    private ISolicitudService solArchService;

    @EJB(name = "CatClaveService")
    private ICatClaveService catClaveService;

    @EJB(name = "NumeracionGeograficaService")
    private INumeracionGeograficaService numeracionNacionalService;

    /**
     * Método para procesar el formato
     * @param file: el archivo como tal
     * @param cargaAutoEntity
     * @return List<CatalogoErroresEntity>: Lista con errores generados
     * @throws Exception: Excepcion en caso de haber algun error inesperado
     */
    public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity cargaAutoEntity) throws Exception {

    	LOGGER.info("Inicio del procesamiento del eFormato "+CODIGO_FORMATO);

        List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
        Workbook archivo = new XSSFWorkbook(file);
        ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
        FormatoDTO H3111 = new FormatoDTO();
        H3111.setFormato(CODIGO_FORMATO);
        Proveedor proveedor =  null;

        // 1.- Se valida la infomación que se encuentra en el archivo

        // ************************************************* PRIMERA HOJA
        // *************************************************/
        /** El nombre de la primera hoja debe de ser eFormato */
        Sheet primerHoja = archivo.getSheetAt(0);
        if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
            ErroresFormato errorNombreHoja = new ErroresFormato();
            errorNombreHoja.setError("Nombre del formato erroneo");
            errorNombreHoja.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
            catalogoErrores.add(errorNombreHoja);
        }

        /** la celda A7 debe de tener un valor numerico **/
        Cell celdaA7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_A);
        if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
            ErroresFormato errorA7 = new ErroresFormato();
            errorA7.setError("Folio ventanilla sin valor numérico");
            errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
            catalogoErrores.add(errorA7);
        }
        else {
            BigDecimal folioVeAux = new BigDecimal(celdaA7.toString());
            if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, cargaAutoEntity.getSolicitud().getId())) {
                ErroresFormato error = new ErroresFormato();
                error.setError("El Folio ventanilla ya existe");
                error.setDescripcion(String.format("El folio de ventanilla %s de la hoja %s ya existe en trámite", folioVeAux.intValue(), "eFormato"));
                catalogoErrores.add(error);
            }
        }

        /** la celda B7 debe de tener un valor de tipo fecha **/
        Cell celdaB7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_B);
        if (validaciones.validarCeldaTipoFecha(celdaB7)) {
            ErroresFormato errorB7 = new ErroresFormato();
            errorB7.setError("Fecha solicitud sin valor tipo fecha");
            errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/yyyy");
            catalogoErrores.add(errorB7);
        }

        /** la celda C7 debe de tener un valor de tipo FORMATO **/
        Cell celdaC7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_C);
        if (validaciones.validarCeldaFET(celdaC7)) {
            ErroresFormato errorC7 = new ErroresFormato();
            errorC7.setError("Folio expediente sin valor tipo XXX######XX-######");
            errorC7.setDescripcion(
                    "La celda C7 de la primera hoja no cumple con el tipo de dato especifico [A-Z]{3}[0-9]{6}[A-Z]{2}-[0-9]{6}");
            catalogoErrores.add(errorC7);
        }else {
        	proveedor = proveedoresService.getProveedorByFET(celdaC7.toString());
        	
        	if (proveedor == null) {
	        	ErroresFormato errorProveedor = new ErroresFormato();
	        	errorProveedor.setError("Proovedor inexistente");
	        	errorProveedor.setDescripcion("No se encontro el proveedor (celda C7) con el FET proporcionado, verifique la información");
	            catalogoErrores.add(errorProveedor);
	        }
            else{
                boolean atLeastOneCorrect=false;
                for(int i=0;i<proveedor.getCodigosPst().size();i++){
                    if(proveedor.getCodigosPst().get(i).getConcesionVigente()==null || !proveedor.getCodigosPst().get(i).getConcesionVigente()){
                        continue;
                    }
                    if(validaciones.tipoProveedorCorrecto( celdaC7.getStringCellValue(), proveedor.getCodigosPst().get(i)))
                    {
                       atLeastOneCorrect=true;
                       cargaAutoEntity.getSolicitud().setProveedorSolicitante(proveedor.getCodigosPst().get(0).getPst());
                       break;
                    }
                }
                if(!atLeastOneCorrect){
                    ErroresFormato errorD7 = new ErroresFormato();
                    errorD7.setError("Tipo de Proveedor no corresponde");
                    errorD7.setDescripcion("La celda C7 de la primera hoja no corresponde al Tipo de Proveedor registrado en el sistema, favor de verificar");
                    catalogoErrores.add(errorD7);
                }
            }
        }


        /** la celda D7 debe estan en la base de datos **/
        Cell celdaD7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_D);
        //Proveedor proveedor = proveedoresService.getProveedorByNombre(celdaD7.toString());
        if (!validaciones.validaCeldaNombreProveedor(celdaD7)) {
        	ErroresFormato errorD7 = new ErroresFormato();
        	errorD7.setError("Nombre del proveedor inexistente");
        	errorD7.setDescripcion("No se encontro el nombre del proveedor (celda D7)");
            catalogoErrores.add(errorD7);
        }

        /** la celda G7 debe de ser numerico **/
        Cell celdaG7 = primerHoja.getRow(FILA_DATOS).getCell(CELDA_G);
        
        if (!validaciones.validaCelNumOTextConNumero(celdaG7)) {
            ErroresFormato errorProveedor = new ErroresFormato();
            errorProveedor.setError("Valor de celda no numerica");
            errorProveedor.setDescripcion("El valor de la celda G7 debe de ser numerico");
            catalogoErrores.add(errorProveedor);
        }
        //valida la estructura del código

        else  {
            celdaG7.setCellType(Cell.CELL_TYPE_STRING);
            String value= celdaG7.getStringCellValue();
            if(!value.matches("^[1-9]0[0-9]$") && !value.equals("888")){
                ErroresFormato errorProveedor = new ErroresFormato();
                errorProveedor.setError("Valor de celda con formato incorrecto ");
                errorProveedor.setDescripcion("El valor de la celda G7 no tiene el formato solicitado");
                catalogoErrores.add(errorProveedor);
            }
            else{
                CatClaveServicio catClaveServicio = catClaveService.findById(Integer.parseInt(celdaG7.getStringCellValue()));
                if(catClaveServicio!=null){
                    ErroresFormato errorProveedor = new ErroresFormato();
                    errorProveedor.setError("Clave de servicio no geográfico ya existe");
                    errorProveedor.setDescripcion("La clave de servicio no geográfico solicitada para creación ya ha sido generada previamente, favor de verificar la información");
                    catalogoErrores.add(errorProveedor);
                }
            }
        }

        LOGGER.info("Total de errores encontrados al procesar la información del formato "+CODIGO_FORMATO+": " +  catalogoErrores.size());

        // Si hubo errores terminamos el proceso
        if (!catalogoErrores.isEmpty()) {

            archivo.close();
            H3111.setErrores(catalogoErrores);

            return H3111;
        }

        SolicitudClaveServicioNng solicitud = (SolicitudClaveServicioNng) cargaAutoEntity.getSolicitud();

        try {
            ClasificacionArchivistica clasArch = numeracionNacionalService.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
            solicitud.setClasificacionArchivistica(clasArch);
            // ID_SOL_SOLICITUD - proviene de un método anterior
            
            EstadoSolicitud estadoSolicitud = new EstadoSolicitud();
            estadoSolicitud.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
            estadoSolicitud.setDescripcion(EstadoSolicitud.SOLICITUD_EN_TRAMITE_STR);
            solicitud.setEstadoSolicitud(estadoSolicitud);
            // ID_PST_SOLICITANTE la celda D7 se busca el ID y se almacena en tabla sol_solcitud campo
            // ID_PST_SOLICITANTE
            solicitud.setProveedorSolicitante(proveedor);
            // REPRESENTANTE LEGAL
            List<Contacto> representanteLegal = proveedoresService.getRepresentantesLegales("RL",
                    proveedor.getId());
            Contacto representante = representanteLegal.get(0);
            solicitud.setRepresentanteLegal(representante);

            // FET
            solicitud.setFET(primerHoja.getRow(FILA_DATOS).getCell(CELDA_C).toString());
            // ID_TIPO_SOLICITUD
            TipoSolicitud objTipoSolicitud = new TipoSolicitud();
            objTipoSolicitud.setCdg(TipoSolicitud.CLAVE_SERVICIO_NO_GEOGRAFICO);
            solicitud.setTipoSolicitud(objTipoSolicitud);
            ClaveServicio objCS = new ClaveServicio();
            BigDecimal codigoS;
            celdaG7.setCellType(Cell.CELL_TYPE_STRING);
            codigoS= new BigDecimal(celdaG7.getStringCellValue());
            objCS.setCodigo(codigoS);
            objCS.setDescripcion("Nuevo registro");
            Usuario usuarioCreacion = new Usuario();
            usuarioCreacion.setId(new BigDecimal(1));
            objCS.setUsuarioCreacion(usuarioCreacion);
            Estatus estatus = new Estatus();
            estatus.setCdg(Estatus.EN_TRAMITE);
            objCS.setEstatus(estatus);
            objCS.setVisibleWeb(false);
            objCS.setFechaCreacion(new Date());
            objCS.setSolicitudClaveServicio(solicitud);
            solicitud.setClaveSolicitada(objCS);
            solicitud=solSolicitudes.saveSolicitudClaveServicio(solicitud);
            cargaAutoEntity.setSolicitud(solicitud);

        } catch (Exception e) {
            LOGGER.error(
                    "ERROR al procesar el formato "+CODIGO_FORMATO+" (CLAVE DE SERVICIO DE NUMERACIONES) en la INSERCION de la información en la BD");
            LOGGER.error("", e);
        }

        archivo.close();
        LOGGER.info("Final del procesamiento del eFormato "+CODIGO_FORMATO);

        return H3111;
    }

}
