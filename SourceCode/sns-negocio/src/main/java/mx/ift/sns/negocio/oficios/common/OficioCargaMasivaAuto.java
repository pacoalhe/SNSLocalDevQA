package mx.ift.sns.negocio.oficios.common;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.oficios.TipoDestinatario;
import mx.ift.sns.modelo.solicitud.OficioSeleccionado;
import mx.ift.sns.modelo.solicitud.Solicitud;
import mx.ift.sns.negocio.cpsi.ICodigoCPSIService;
import mx.ift.sns.negocio.nng.ISeriesNngService;
import mx.ift.sns.negocio.oficios.ParametrosOficio;
import mx.ift.sns.utils.date.FechasUtils;

/** Proporciona los métodos para la generación del oficio de Solicitud de Carga Auto. */
public class OficioCargaMasivaAuto extends GeneradorOficiosCommon {
	
    private static final Logger LOGGER = LoggerFactory.getLogger(OficioCargaMasivaAuto.class);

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

	private OficioSeleccionado oficioSeleccionadotemporal;
    /**
     * Constructor específico con la información requerida.
     * @param params Información del oficio.
     */
    public OficioCargaMasivaAuto(ParametrosOficio params) {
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
		variables.put(REQUE, oficioSeleccionadotemporal.getReq()); 
		variables.put(FECHAREQ, FechasUtils.fechaToString(oficioSeleccionadotemporal.getFechaOficioGenerado(), "dd 'de' MMMM 'de' yyyy")); 
		variables.put(FECHANOTIFICACIONREQ, FechasUtils.fechaToString(oficioSeleccionadotemporal.getFechaOficioGenerado(), "dd 'de' MMMM 'de' yyyy") ); 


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

}
