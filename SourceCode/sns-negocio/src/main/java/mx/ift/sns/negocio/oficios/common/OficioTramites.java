package mx.ift.sns.negocio.oficios.common;

import java.util.Date;

import javax.swing.GroupLayout.Alignment;

import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.cidn.CatalogoTipoCodigo;
import mx.ift.sns.modelo.cidn.CodAsignacionAsignada;
import mx.ift.sns.modelo.cidn.SolicitudAsignacionCodIdn;
import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.OficioSeleccionado;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIService;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.oficios.GeneradorOficio;
import mx.ift.sns.negocio.oficios.ParametrosOficio;
import mx.ift.sns.negocio.utils.FuncionesGenerales;

/** Proporciona los métodos para la generación de oficios de los Trámites del SNS. */
public class OficioTramites extends GeneradorOficiosCommon {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioTramites.class);

    private static final String NEGATIVA = "NEGATIVA";

	private static final String DESECHAMIENTO = "DESECHAMIENTO";

	private static final String PREVENCION = "PREVENCION";
	
    /** Información de la solicitud. */
    private Solicitud solicitud;

    /** Información del destinatario. */
    private TipoDestinatario destinatario;

    /** Clasificacion archivistica. */
    private String clasificacionArchivo;

    /** Número de oficio asignado. */
    private String numeroOficio;

    /** Fecha de Oficio seleccionada. */
    private Date fechaOficio;
    
    /** Información de la solicitud. */
    private SolicitudAsignacionCodIdn solicitudAsignacionCodIdn;

    /** Identificar el tipo de codigo para el oficio a generar */
    private String tipoCodigo;

	/** Variables de sustitución en el documento. */
	public static final String CONCESIONARIO_RED = "varConcesionarioRed";

	private OficioSeleccionado oficioSeleccionadotemporal;
    /**
     * Constructor específico con la información de los parametros requeridos.
     * @param params Información del oficio.
     */
    public OficioTramites(ParametrosOficio params) {
    	solicitudAsignacionCodIdn = (SolicitudAsignacionCodIdn) params.getSolicitud();
        solicitud = params.getSolicitud();
        destinatario = params.getTipoDestinatario();
        clasificacionArchivo = params.getClasificacionArchivo();
        numeroOficio = params.getNumOficio();
        fechaOficio = params.getFechaOficio();
        oficioSeleccionadotemporal=params.getOficioSeleccionado();
        
    }

    @Override
    public byte[] getDocumentoOficio(byte[] plantilla) throws Exception {

        // Carga de Variables comunes.
        cargaVariablesComunes(solicitud, clasificacionArchivo, numeroOficio, fechaOficio);

        // Carga de Variables específicas de cada tipo de documento.
        switch (destinatario.getCdg()) {
        case TipoDestinatario.PREVENCION:
            super.cargaVariablesPrevencion(solicitud);
            break;
        case TipoDestinatario.RESOLUCION_SOLICITANTE:
            super.cargaVariablesResolucion(solicitud);
            break;
        case TipoDestinatario.RESPUESTA_SOL_PRORROGA:
            super.cargaVariablesProrroga(solicitud);
            break;
        case TipoDestinatario.REQUERIMIENTO:
            super.cargaVariablesRequerimiento(solicitud);
            break;
        case TipoDestinatario.DESECHAMIENTO:
            super.cargaVariablesDesechamiento(solicitud);
            break;
        case TipoDestinatario.NEGATIVA:
            super.cargaVariablesNegativa(solicitud);
            break;
        case TipoDestinatario.PST_SOLICITANTE:
            if (solicitudAsignacionCodIdn.getAsignacionesAsignadas() != null && solicitudAsignacionCodIdn.getAsignacionesAsignadas().size() > 0) {
                tipoCodigo = solicitudAsignacionCodIdn.getAsignacionesAsignadas().get(0).getTipoCodigo().getTipoCodigo();
                LOGGER.debug("tipoCodigo=> " + solicitudAsignacionCodIdn);
            }
            tablas.put(GeneradorOficio.EXCEL_REDIST_DESPUES, this.getCodigosTabla(tipoCodigo));
            this.cargarParrafosOficioAsignacionCodigosSolicitante(tipoCodigo);

            break;
        case TipoDestinatario.AVISO_PST:
            if (solicitudAsignacionCodIdn.getAsignacionesAsignadas() != null && solicitudAsignacionCodIdn.getAsignacionesAsignadas().size() > 0) {
                tipoCodigo = solicitudAsignacionCodIdn.getAsignacionesAsignadas().get(0).getTipoCodigo().getTipoCodigo();
                LOGGER.debug("tipoCodigo=> " + solicitudAsignacionCodIdn);
            }
            tablas.put(GeneradorOficio.EXCEL_REDIST_DESPUES, this.getCodigosTabla(tipoCodigo));
            this.cargarParrafosOficioAsignacionCodigosRestoPst(tipoCodigo);

            break;    
        
        default:
            break;
        }

        LOGGER.error("oficioSeleccionadotemporal.getOficioSeleccionadoTemporal()"+oficioSeleccionadotemporal.getOficioSeleccionadoTemporal());
        LOGGER.error("oficioSeleccionadotemporal.getTramite()"+oficioSeleccionadotemporal.getTramite());
        LOGGER.error("oficioSeleccionadotemporal.getNumeral()"+oficioSeleccionadotemporal.getNumeral());
        LOGGER.error("oficioSeleccionadotemporal.getPlan()"+oficioSeleccionadotemporal.getPlan());

		try {
		if(oficioSeleccionadotemporal.getOficioSeleccionadoTemporal().equals(PREVENCION) || oficioSeleccionadotemporal.getOficioSeleccionadoTemporal().equals(DESECHAMIENTO) || oficioSeleccionadotemporal.getOficioSeleccionadoTemporal().equals(NEGATIVA))
		variables.put(TRAMITE, oficioSeleccionadotemporal.getTramite());
		variables.put(NUMERAL, oficioSeleccionadotemporal.getNumeral());
		variables.put(PLAN, oficioSeleccionadotemporal.getPlan());
		}catch (Exception ex) {
			LOGGER.info("no existe informacion en ComplementoPlantilla"+ex);
		}
        // Documento de Oficio
        byte[] documentoOficio = actualizarVariablesOficio(plantilla, variables, tablas, header);

        return documentoOficio;
    }

    @Override
    public void setSeriesNngService(ISeriesNngService seriesNngService) {
        // TODO Auto-generated method stub
    }

    @Override
    public void setCodigosCpsiService(ICodigoCPSIService codigosCpsiService) {
        // TODO Auto-generated method stub
    }

    /**
     * Crea la tabla de Información de Redistribuciones en formato Word (.docx). usando la librería Apache POI:
     * @return XWPFTable Tabla Word.
     */
    private XWPFTable getCodigosTabla(String tipoCodigo) {
        LOGGER.debug("ENTRO en getCodigosTabla()..." + tipoCodigo);
        // Cabecera
    	String[] headerText = null;
    	if (destinatario.getCdg().equals(TipoDestinatario.PST_SOLICITANTE) || destinatario.getCdg().equals(TipoDestinatario.AVISO_PST)) {
            LOGGER.debug("CatalogoTipoCodigo.IDO_STR ....." + CatalogoTipoCodigo.IDO_STR);
            String IDO = new String("IDO");
    		if(tipoCodigo.equals(IDO)) {	
        	headerText = new String[]  {"Concesionario",
                      "Código identificador de red local (" + tipoCodigo + ")"};
        }else {
            // Cabecera
        	headerText = new String[] {"Proveedor de Servicios de Telecomunicaciones",
                    "Código de Identificación Administrativo (" + tipoCodigo + ")"};
        }
    	}
        // Tamaño de tabla
        int tableSize = solicitudAsignacionCodIdn.getAsignacionesAsignadas().size() + 1;

        LOGGER.debug("tableSize=> " + tableSize);
        // Tablas
        XWPFDocument doc = new XWPFDocument();
        XWPFTable table = doc.createTable(tableSize, headerText.length);

        try {
            // Cabecera
            for (int i = 0; i < headerText.length; i++) {
                generaCelda(table.getRow(0).getCell(i), headerText[i], 10, true);
            }

            // Contenido de la tabla
            int fila = 1; // Empezamos despúes de la cabecera
            for (CodAsignacionAsignada asigSol : solicitudAsignacionCodIdn.getAsignacionesAsignadas()) {
                LOGGER.debug("asigSol()=> " + asigSol.toString());
                // Pst o proveedor de telecomunicaciones
                XWPFParagraph cellParagraphPST = table.getRow(fila).getCell(0).getParagraphs().get(0);
                cellParagraphPST.setAlignment(ParagraphAlignment.CENTER);
                generaCelda(table.getRow(fila).getCell(0), asigSol.getProveedorSolicitante().getNombre(), 10,
                        false);

                // Codigo Libre
                XWPFParagraph cellParagraphCode = table.getRow(fila).getCell(1).getParagraphs().get(0);
                cellParagraphCode.setAlignment(ParagraphAlignment.CENTER);
                generaCelda(table.getRow(fila).getCell(1), String.valueOf(FuncionesGenerales.formatIdoIdaToSring(asigSol.getCodigoLibre())), 10, false);

                fila++;
            }

            // Aplicamos Merge a las filas de cabecera
            // fusionarCeldas(table, 0, 0, headerText.length);

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("Error inesperado: ", e);
        }

        return table;
    }
	/**
	 * Genera una celda con el texto y estilo indicado.
	 * 
	 * @param pCell     Celda a formatear.
	 * @param pTexto    Texto de la celda.
	 * @param pFontSize Tamaño de fuente.
	 * @param pBold     Negrita.
	 */
	protected static void generaCelda(XWPFTableCell pCell, String pTexto, int pFontSize, boolean pBold) {

		XWPFParagraph cellParagraph = pCell.getParagraphs().get(0);
		cellParagraph.setAlignment(ParagraphAlignment.CENTER);
		XWPFRun cellRun = cellParagraph.createRun();
		cellRun.setFontFamily("Arial");
		cellRun.setFontSize(pFontSize);
		cellRun.setBold(pBold);
		cellRun.setText(pTexto);
	}
	  /**
     * Metodo para cargar los parrafos del ofocio 1, 2 y 3 mediante el tipo de codigo Solicitante
     * @param tipoCodigo
     */
    private void cargarParrafosOficioAsignacionCodigosSolicitante(String tipoCodigo) {
        if (tipoCodigo.equals(CatalogoTipoCodigo.IDO_STR)) {
            // cargar parrafos para IDOs
            variables.put(GeneradorOficio.PARRAFO_1,
                    "En referencia a su solicitud de asignación de Códigos de Identificación de Proveedores de Servicios de Telecomunicaciones "
                            + "presentada a través de la Ventanilla Electrónica del Instituto Federal de Telecomunicaciones con folio "
                            + variables.get(FOLIO_VE) + ", de fecha " + variables.get(FECHA_SOLICITUD)
                            + ", mediante el cual la empresa " + variables.get(CONCESIONARIO)
                            + " solicita la asignación de un código identificador de red local de origen (IDO) y destino (IDD).");
            variables.put(GeneradorOficio.PARRAFO_21,
                    "Al respecto, le informo que esta unidad administrativa ha determinado");
            variables.put(GeneradorOficio.PARRAFO_22, "asignar a la empresa " + variables.get(CONCESIONARIO)
                    + ", el siguiente código identificador de red local");
            variables.put(GeneradorOficio.PARRAFO_23,
                    "que servirá para identificar la red de origen o de destino para el correcto enrutamiento y facturación de las llamadas:");
            variables.put(GeneradorOficio.PARRAFO_3,
                    "Se emite el presente con fundamento en los artículos 28 de la Constitución Política de los Estados Unidos Mexicanos; 123 y 124 de la Ley Federal de Telecomunicaciones y Radiodifusión; 32, 35 fracción XII del Estatuto Orgánico del Instituto Federal de Telecomunicaciones, publicado en el Diario Oficial de la Federación el 4 de septiembre de 2014, numeral 4., primer y segundo párrafo del numeral 11., numerales 11.1., 11.2. y 11.5. del Plan Técnico Fundamental de Numeración publicado en el Diario Oficial de la Federación el 11 de mayo de 2018.");
        } else {
            // cargar parrafos para IDAs
        	 variables.put(GeneradorOficio.PARRAFO_22, "");
        	 variables.put(GeneradorOficio.PARRAFO_23, "");
            variables.put(GeneradorOficio.PARRAFO_1,
                    "En referencia a su solicitud de asignación de Códigos de Identificación de Proveedores de "
                            + "Servicios de Telecomunicaciones presentada a través de la Ventanilla Electrónica del Instituto Federal de Telecomunicaciones "
                            + "con folio " + variables.get(FOLIO_VE) + ", de fecha "
                            + variables.get(FECHA_SOLICITUD) + ", mediante el cual, la empresa "
                            + variables.get(CONCESIONARIO) + " autorizada para establecer y operar o "
                            + "explotar una comercializadora de servicios de telecomunicaciones solicita la asignación de un código de identificación "
                            + "administrativo (IDA). ");
            variables.put(GeneradorOficio.PARRAFO_21,
                    "Al respecto, le informo que esta Unidad de Concesiones y Servicios "
                            + "ha determinado asignar a la empresa " + variables.get(CONCESIONARIO) + ", "
                            + "el siguiente código de identificación administrativo el cual deberá utilizarse para efectos de asignación de numeración "
                            + "y en la tramitación de solicitudes de portabilidad:");
            variables.put(GeneradorOficio.PARRAFO_3,
                    "El presente se emite con fundamento en los artículos 28 de la Constitución Política de los Estados Unidos Mexicanos; 173 fracción III, 174 fracción I, de la Ley Federal de Telecomunicaciones y Radiodifusión; 32, 35 fracción XII del Estatuto Orgánico del Instituto Federal de Telecomunicaciones, publicado en el Diario Oficial de la Federación el 4 de septiembre de 2014, así como los numerales 4.,11.3.1. Y 11.5.  del Plan Técnico Fundamental de Numeración, publicado en el Diario Oficial de la Federación el 11 de mayo de 2018");
        }
    }
    
    /**
     * Metodo para cargar los parrafos del oficio 1 y 2 mediante el tipo de codigo Resto Pst
     * @param tipoCodigo
     */
    private void cargarParrafosOficioAsignacionCodigosRestoPst(String tipoCodigo) {
        if (tipoCodigo.equals(CatalogoTipoCodigo.IDO_STR)) {
            // resto pst variables IDO
            variables.put(GeneradorOficio.PARRAFO_1,
                    "Para su información y con el fin de que realicen oportunamente los ajustes necesarios en su infraestructura, me permito informarles el código identificador de red local de origen (IDO) y destino (IDD) que ha sido asignado para la correcta facturación y enrutamiento de las llamadas a la empresa "+ variables.get(CONCESIONARIO) 
                    + " en su carácter de titular de una concesión única para uso comercial autorizada para prestar, entre otros, el servicio local.");
            variables.put(GeneradorOficio.PARRAFO_AVISOPST," ");
            
            variables.put(GeneradorOficio.PARRAFO_2,
                    "Se emite el presente con fundamento en los artículos 28 de la Constitución Política de los Estados Unidos Mexicanos; 123 y 124 de la Ley Federal de Telecomunicaciones y Radiodifusión; 35, fracción XII del Estatuto Orgánico del Instituto Federal de Telecomunicaciones, publicado en el Diario Oficial de la Federación el 4 de septiembre de 2014, numeral 4., primer y segundo párrafo del numeral 11., numerales 11.1., 11.2. y 11.5. del Plan Técnico Fundamental de Numeración publicado en el Diario Oficial de la Federación el 11 de mayo de 2018.");
        } else {
            // resto pst variables IDA
            variables.put(GeneradorOficio.CONCESIONARIO_RED, solicitud.getProveedorSolicitante().getIdaAsString());
            if (solicitudAsignacionCodIdn.getAsignacionesAsignadas() != null && solicitudAsignacionCodIdn.getAsignacionesAsignadas().size() > 0) {
                variables.put(GeneradorOficio.CONCESIONARIO_RED_CONVENIO, solicitudAsignacionCodIdn.getAsignacionesAsignadas().get(0).getConvenio().getProveedorConcesionario().getNombre());
            }
            variables.put(GeneradorOficio.PARRAFO_1,
                    "Para su información y con el fin de que realicen oportunamente los ajustes necesarios en su infraestructura, me permito informarles el código de identificación administrativo (“IDA”) que le ha sido asignado a la empresa " + variables.get(CONCESIONARIO) +
                    " autorizada para establecer y operar o explotar una comercializadora de servicios de telecomunicaciones, mismo que será utilizado para efectos de asignación de numeración y en la tramitación de solicitudes de portabilidad: ");      
            variables.put(GeneradorOficio.PARRAFO_AVISOPST, "Finalmente, hago de su conocimiento que "
                    + variables.get(CONCESIONARIO)
                    + ", ha celebrado un convenio de comercialización de servicios de telecomunicaciones con el concesionario "
                    + variables.get(GeneradorOficio.CONCESIONARIO_RED_CONVENIO)
                    + ", por lo que podrá utilizar su respectivo código de identificación de operador en asignaciones de numeración y en la tramitación de solicitudes de portabilidad.\r\n"); 
                 
                    variables.put(GeneradorOficio.PARRAFO_2, "Se emite el presente con fundamento en los artículos 28 de la Constitución Política de los Estados Unidos Mexicanos; 123, 173 fracción III, 174 fracción I, de la Ley Federal de Telecomunicaciones y Radiodifusión; 35, fracción XII del Estatuto Orgánico del Instituto Federal de Telecomunicaciones, publicado en el Diario Oficial de la Federación el 4 de septiembre de 2014; así como en los numerales 4.,11.3.1. y 11.5. del Plan Técnico Fundamental de Numeración, publicado en el Diario Oficial de la Federación el 11 de mayo de 2018.");
        }
    }

    

}
