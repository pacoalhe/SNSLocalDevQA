package mx.ift.sns.negocio.oficios.common;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.xmlbeans.XmlCursor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.modelo.solicitud.TipoSolicitud;
import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.oficios.ITFGeneradorOficio;
import mx.ift.sns.negocio.oficios.ParametrosOficio;
import mx.ift.sns.utils.date.FechasUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * Proporciona la lógica base para la generación de oficios de Carga Masiva Auto.
 */
public abstract class GeneradorOficiosCommon implements ITFGeneradorOficio {

    private static final String NEGATIVA = "NEGATIVA";

	private static final String DESECHAMIENTO = "DESECHAMIENTO";

	private static final String PREVENCION = "PREVENCION";

	private static final Logger log = LoggerFactory.getLogger(GeneradorOficiosCommon.class);

	/** Servicio de Parámetros. */
	private IParametrosService paramService;

    /** Variables de sustitución en el documento. */
    public static final String VACIO = "";

    /** Variables de sustitución en el documento. */
    public static final Integer FOLIO_VE_DEFAULT = new Integer(0000);

    /** Variables de sustitución en el documento. */
    public static final String NUM_OFICIO = "varNumOficio";

    /** Variable con el numero de la clasificacion archivistica seleccionada */
    public static final String CLASIFICACION_ARCHIVISTICA = "varClasificacionArchivistica";

    /** Variables de sustitución en el documento. */
    public static final String FOLIO_VE = "varFolioVE";

    /** Variables de sustitución en el documento. */
    public static final String FECHA_OFICIO = "varFechaOficio";
    
    /** Variables de sustitución en el documento. */
    public static final String FECHA_SOLICITUD = "varFecha";

    /** Variables de sustitución en el documento. */
    public static final String CONCESIONARIO = "varConcesionario";

    /** Variables de sustitución en el documento. */
    public static final String CALLE = "varCalle";

    /** Variables de sustitución en el documento. */
    public static final String COLONIA = "varColonia";

    /** Variables de sustitución en el documento. */
    public static final String CP = "varCP";

    /** Variables de sustitución en el documento. */
    public static final String SOLICITUD = "varSolicitud";

    /** Variables de sustitución en el documento. */
    public static final String REFERENCIA_SOLICITUD = "varReferencia";

    /** Variables de sustitución en el documento. */
    public static final String ENTIDAD = "varEntidad";

    /** Variables de sustitución en el documento. */
    public static final String FECHA_ACTUAL = "varFechaHoy";

    /** Variables de sustitución en el documento. */
    public static final String REPRESENTANTE_LEGAL = "varRepLegal";

	/** Variables de sustitución en el documento. */
	public static final String REPRESENTANTE_LEGAL_SUPLENTE = "varRepLegalSupl";
	
    /** Variables de sustitución en el documento. */
    public static final String MES_ANIO = "varMesYAño";

    /** Variables de sustitución en el documento. */
    public static final String MES = "varMes";

    /** Variables de sustitución en el documento. */
    public static final String ESTADO = "varEstado";

    /** Variables de sustitución en el documento. */
    public static final String NUM_EXT = "varNExt";

    /** Variables de sustitución en el documento. */
    public static final String NUM_INT = "varNInt";
    
    /** Variables de sustitución en el documento. */
    public static final String UCS = "varUCS";
    
	/** Variables de sustitución en el documento. */
	public static final String FECHA_INICIO_UTILIZACION = "varFechaInicioUtilizacion";
    
    /** Variables de sustitución en el documento. */
    public static final String TRAMITE = "varTramite";
    
    /** Variables de sustitución en el documento. */
    public static final String NUMERAL = "varNumeral";
    
    /** Variables de sustitución en el documento. */
    public static final String PLAN = "varPlan";
    
    
    /** Variables de sustitución en el documento. */
    public static final String DGAUSE = "varDGAUSE";
    
    /** Variables de sustitución en el documento. */
    public static final String TITULO_FIRMANTE = "varTituloFirmante";
    public static final String TITULO_FIRMANTE_OTRO = "varOtroTituloFirmante";

    
    /** Variables de sustitución en el documento. */
    public static final String FIRMANTE_OFICIO = "varFirmanteOficio";
    public static final String FIRMANTE_OFICIO_OTRO = "varOtroFirmanteOficio";
    public static final String REQUE = "varREQ";

    public static final String FECHAREQ = "varFechaReq";

    public static final String FECHANOTIFICACIONREQ = "varFechaNotifReq";
    /** Contenedor de variables a sustituir en el cuerpo de la plantilla. */
    protected HashMap<String, String> variables = new HashMap<>(1);

    /** Contenedor de variables a sustituir en el header de la plantilla. */
    protected HashMap<String, String> header = new HashMap<>(1);

    /** Contenedor de tablas a sustituir en el cuerpo de la plantilla. */
    protected HashMap<String, XWPFTable> tablas = new HashMap<>(1);
    
    private static ITFGeneradorOficio generadorOficio;

    /** Oficio Generardo para Prevencion en tramite Archivos de Carga Masiva con Errores y Tramites comunes. **/
    public static ITFGeneradorOficio getGeneradorOficio(ParametrosOficio params) {
        Integer tipoSolicitud = params.getSolicitud().getTipoSolicitud().getCdg();
        
        if (tipoSolicitud.equals(TipoSolicitud.REPORTE_UTILIZACION_CPSN) ||
        		tipoSolicitud.equals(TipoSolicitud.REPORTE_UTILIZACION_CPSI) ||
        		tipoSolicitud.equals(TipoSolicitud.REPORTE_UTILIZACION_NUMERACION_NACIONAL_PROVISTA) ||
        		tipoSolicitud.equals(TipoSolicitud.REPORTE_UTILIZACION_NUMERACION_NO_GEOGRAFICA_PROVISTA) ||
        		tipoSolicitud.equals(TipoSolicitud.REPORTE_UTILIZACION_NUMEROS_NACIONALES) || 
        		tipoSolicitud.equals(TipoSolicitud.REPORTE_UTILIZACION_NUMEROS_NO_GEOGRAFICOS)) {
            generadorOficio = new OficioCargaMasivaAuto(params);
        } else {
        	if (params.isOficioCargaMasiva()) {
                generadorOficio = new OficioCargaMasivaAuto(params);
            } else {
                generadorOficio = new OficioTramites(params);
            }
        }

        return generadorOficio;
    }

    /**
     * Carga las variables a sustituir los oficios de Carga Masiva Auto.
     * @param solicitud Información de la Solicitud Carga Masiva Auto.
     * @param numOficio Número de oficio indicado por el usuario.
     * @param fechaOficio Fecha de oficio indicada por el usuario.
     */
    protected void cargaVariablesComunes(Solicitud solicitud, String clasificacionArchivo,
            String numOficio, Date fechaOficio) {

        if (log.isDebugEnabled()) {
            StringBuffer sbTrace = new StringBuffer("Variables del oficio.");
            sbTrace.append(" Solicitud: ").append(solicitud.getId());
            log.debug(sbTrace.toString());
        }
        if (solicitud.getRepresentanteLegal() != null) {
            variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL, VACIO);
        }

        if (solicitud.getRepresentanteSuplente() != null) {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE,
                    solicitud.getRepresentanteSuplente().getNombre());
        } else {
            variables.put(REPRESENTANTE_LEGAL_SUPLENTE, VACIO);
        }
        header.put(NUM_OFICIO, numOficio);
        if (solicitud.getIdTramiteControl() == null) { 
            variables.put(FOLIO_VE, String.valueOf(FOLIO_VE_DEFAULT));
        } else {
            variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
        }
        variables.put(NUM_OFICIO, numOficio);
        variables.put(CLASIFICACION_ARCHIVISTICA, clasificacionArchivo);
        variables.put(FECHA_OFICIO, FechasUtils.fechaToString(fechaOficio, "dd 'de' MMMM 'de' yyyy"));
        variables.put(CONCESIONARIO, this.getStringNullProof(solicitud.getProveedorSolicitante().getNombre()));
        variables.put(SOLICITUD, this.getStringNullProof(solicitud.getTipoSolicitud().getDescripcion()));
        variables.put(CALLE, this.getStringNullProof(solicitud.getProveedorSolicitante().getCalle()));
        variables.put(NUM_EXT, this.getStringNullProof(solicitud.getProveedorSolicitante().getNumExt()));
        variables.put(NUM_INT, this.getStringNullProof(solicitud.getProveedorSolicitante().getNumInt()));
        variables.put(COLONIA, this.getStringNullProof(solicitud.getProveedorSolicitante().getColonia()));
        variables.put(ENTIDAD, this.getStringNullProof(solicitud.getProveedorSolicitante().getCiudad()));
        variables.put(ESTADO, this.getStringNullProof(solicitud.getProveedorSolicitante().getEstado().getNombre()));
        variables.put(CP, this.getStringNullProof(solicitud.getProveedorSolicitante().getCp()));
        variables.put(FECHA_SOLICITUD, FechasUtils.fechaToString(solicitud.getFechaSolicitud(), "dd/MM/yyyy"));
        header.put(UCS, "UNIDAD DE CONCESIONES Y SERVICIOS");
        variables.put(FECHA_INICIO_UTILIZACION,
                FechasUtils.fechaToString(solicitud.getFechaIniUtilizacion(), "dd 'de' MMMM 'de' yyyy"));
		
        try {
        	if(numOficio.contains("IFT/223/UCS/DG-AUSE")) {
    			variables.put(TITULO_FIRMANTE, paramService.getParamByName(TITULO_FIRMANTE).toUpperCase());
    			header.put(DGAUSE, "DIRECCIÓN GENERAL DE AUTORIZACIONES Y SERVICIOS");
        	}else if(numOficio.contains("IFT/223/UCS") ){
    			variables.put(TITULO_FIRMANTE, paramService.getParamByName(TITULO_FIRMANTE_OTRO).toUpperCase());
    			header.put(DGAUSE, "");
    			
        	}else {
    			header.put(DGAUSE, "");
    			variables.put(TITULO_FIRMANTE, paramService.getParamByName(TITULO_FIRMANTE).toUpperCase());
        	}
        	} catch (Exception ex) {
			variables.put(TITULO_FIRMANTE, VACIO);
		}

		try {
        	if(numOficio.contains("IFT/223/UCS/DG-AUSE")) {
			variables.put(FIRMANTE_OFICIO, paramService.getParamByName(FIRMANTE_OFICIO).toUpperCase());
			} else if(numOficio.contains("IFT/223/UCS") ){
				variables.put(FIRMANTE_OFICIO, paramService.getParamByName(FIRMANTE_OFICIO_OTRO).toUpperCase());
			}else {
				variables.put(FIRMANTE_OFICIO, paramService.getParamByName(FIRMANTE_OFICIO).toUpperCase());
			}
		} catch (Exception ex) {
			variables.put(FIRMANTE_OFICIO, VACIO);
		}
    }

    protected void cargaVariablesPrevencion(Solicitud solicitud) {
        if (solicitud.getIdTramiteControl() == null) {
            variables.put(FOLIO_VE, String.valueOf(FOLIO_VE_DEFAULT));
        } else {
            variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
        }
        variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
    }

    protected void cargaVariablesResolucion(Solicitud solicitud) {
        variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
    }

    protected void cargaVariablesProrroga(Solicitud solicitud) {
        if (solicitud.getIdTramiteControl() == null) {
            variables.put(FOLIO_VE, String.valueOf(FOLIO_VE_DEFAULT));
        } else {
            variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
        }
        variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
    }

    protected void cargaVariablesDesechamiento(Solicitud solicitud) {
    	if (solicitud.getIdTramiteControl() == null) {
            variables.put(FOLIO_VE, String.valueOf(FOLIO_VE_DEFAULT));
        } else {
            variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
        }
        variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
    }

    public void cargaVariablesRequerimiento(Solicitud solicitud) {
        variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
    }

    public void cargaVariablesNegativa(Solicitud solicitud) {
    	if (solicitud.getIdTramiteControl() == null) {
            variables.put(FOLIO_VE, String.valueOf(FOLIO_VE_DEFAULT));
        } else {
            variables.put(FOLIO_VE, solicitud.getIdTramiteControl().toString());
        }
        variables.put(REPRESENTANTE_LEGAL, solicitud.getRepresentanteLegal().getNombre());
    }

    /**
     * Genera un fichero serializado con la plantilla actualizada usando los valores recibidos del sistema.
     * @param plantillaSerializada Bytes de la Plantilla almacenada en BBDD
     * @param varContent Lista de Variables para actualizar en la plantilla
     * @param tables Lista de Tablas existentes para actualizar en la plantilla
     * @param varHeader Lista de Variables para actualizar en el header
     * @return Bytes del Oficio
     * @throws Exception En caso de Error
     */
    protected byte[] actualizarVariablesOficio(byte[] plantillaSerializada,
                                               HashMap<String, String> varContent,
                                               HashMap<String, XWPFTable> tables,
                                               HashMap<String, String> varHeader) throws Exception {

        ByteArrayInputStream bais = null;
        ByteArrayOutputStream baos = null;
        HashMap<XWPFParagraph, Integer> marcadores = new HashMap<>();
        int tablas = 0;

        try {
            bais = new ByteArrayInputStream(plantillaSerializada);
            XWPFDocument doc = new XWPFDocument(bais);

            // Reemplazo en el header
            for (XWPFHeader headerVar : doc.getHeaderList()) {
                for (XWPFParagraph paragraph : headerVar.getParagraphs()) {
                    reemplazarVariablesEnRuns(paragraph, varHeader, tables, doc, marcadores);
                }
            }

            // Reemplazo en el cuerpo del documento
            for (XWPFParagraph paragraph : doc.getParagraphs()) {
                reemplazarVariablesEnRuns(paragraph, varContent, tables, doc, marcadores);
            }

            // Eliminar marcadores de tablas Excel
            for (XWPFParagraph paragraph : marcadores.keySet()) {
                paragraph.removeRun(marcadores.get(paragraph));
            }

            baos = new ByteArrayOutputStream();
            doc.write(baos);

        } finally {
            if (bais != null) bais.close();
            if (baos != null) baos.close();
        }

        return baos.toByteArray();
    }


    private void reemplazarVariablesEnRuns(XWPFParagraph paragraph,
                                           HashMap<String, String> variables,
                                           HashMap<String, XWPFTable> tables,
                                           XWPFDocument doc,
                                           HashMap<XWPFParagraph, Integer> marcadores) {

        List<XWPFRun> runs = paragraph.getRuns();
        if (runs == null || runs.isEmpty()) return;

        // Concatenar texto completo
        StringBuilder fullText = new StringBuilder();
        for (XWPFRun run : runs) {
            String text = run.getText(0);
            if (text != null) fullText.append(text);
        }

        // Reemplazo de variables
        String text = fullText.toString();
        Matcher matcher = Pattern.compile("var\\w+").matcher(text);
        StringBuffer newText = new StringBuffer();

        while (matcher.find()) {
            String variable = matcher.group();
            String replacement = variables.getOrDefault(variable, variable);

            if (variable.contains("Excel") && tables.containsKey(variable)) {
                XmlCursor cursor = paragraph.getCTP().newCursor();
                paragraph.getBody().insertNewTbl(cursor);
                doc.setTable(doc.getTables().size() - 1, tables.get(variable));
                marcadores.put(paragraph, 0); // marcador para eliminar texto
                replacement = ""; // no mostrar texto de variable
            }

            matcher.appendReplacement(newText, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(newText);

        // Reemplazar solo runs con texto
        int runIndex = 0;
        String replaced = newText.toString();
        for (XWPFRun run : runs) {
            String originalText = run.getText(0);
            if (originalText != null && runIndex < replaced.length()) {
                int length = originalText.length();
                String subText = replaced.substring(runIndex, Math.min(runIndex + length, replaced.length()));
                run.setText(subText, 0);
                runIndex += length;
            } else if (originalText != null) {
                run.setText("", 0); // limpiar texto sobrante
            }
        }

        // Si queda texto sin asignar, crear un nuevo run copiando estilo del último run con texto
        if (runIndex < replaced.length()) {
            XWPFRun lastStyledRun = null;
            for (int i = runs.size() - 1; i >= 0; i--) {
                if (runs.get(i).getText(0) != null) {
                    lastStyledRun = runs.get(i);
                    break;
                }
            }

            XWPFRun extraRun = paragraph.createRun();
            extraRun.setText(replaced.substring(runIndex));

            // Copiar estilo si existe
            if (lastStyledRun != null) {
                extraRun.setFontSize(lastStyledRun.getFontSize());
                extraRun.setFontFamily(lastStyledRun.getFontFamily());
                extraRun.setBold(lastStyledRun.isBold());
                extraRun.setItalic(lastStyledRun.isItalic());
                extraRun.setColor(lastStyledRun.getColor());
                extraRun.setUnderline(lastStyledRun.getUnderline());
            }
        }
    }

    /**
     * Recupera el valor del String o un "" si es nulo.
     * @param pValue String
     * @return String pasado como parámetro o "" si es nulo.
     */
    private String getStringNullProof(String pValue) {
        if (pValue != null) {
            return pValue;
        }
        return VACIO;
    }
    
    @Override
	public void setParamService(IParametrosService paramService) {
		this.paramService = paramService;
	}

	/**
	 * Devuelve la instancia del servicio de parámetros.
	 * 
	 * @return IParametrosService
	 */
	protected IParametrosService getParamService() {
		return paramService;
	}
	
	

}
