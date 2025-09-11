package mx.ift.sns.negocio.utils;

import java.io.Serializable;
import java.util.Date;

import mx.ift.sns.modelo.solicitud.EstadoSolicitud;
import mx.ift.sns.modelo.solicitud.Solicitud;

public class MaquinaDeEstados implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Constante del log de la clase */
    // private static final Logger LOGGER = LoggerFactory.getLogger(MaquinaDeEstados.class);

    /** Solicitud en general */
    private Solicitud solicitud;

    /** Fecha del eFormato correspondiente */
    private Date fechaFormato;

    /** Estado de la carga de archivos */
    private boolean conErrores;

    public MaquinaDeEstados() {

    }

    public MaquinaDeEstados(Solicitud pSolicitud, Date pFechaFormato, boolean pStatusCauto) {
        this.solicitud = pSolicitud;
        this.fechaFormato = pFechaFormato;
        this.conErrores = pStatusCauto;
    }

    /**
     * Método para colocar el estatus correspodiente a la solicitud mediante la maquina de estados
     * @param solicitud
     * @param fechaFormato viene del eformato o archivo excel
     * @param conErrores viene de parte de la carga automatica
     * @return objeto Solicitud
     */
    public Solicitud procesarMaquinaDeEstados() {
        if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA) && !conErrores) {
            // sin errores

            // TODO agregar bandera de identificación de trámite subsanado
            EstadoSolicitud edo = colocarEstadoSubsanado();
            solicitud.setEstadoSolicitud(edo);
            solicitud.setFechaPrevencion(fechaFormato);
        } else if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PRORROGA)
                && !conErrores) {
            // sin errores

            // TODO agregar bandera de identificación de trámite subsanado
            EstadoSolicitud edo = colocarEstadoSubsanado();
            solicitud.setEstadoSolicitud(edo);
            solicitud.setFechaRespuestaProrroga(fechaFormato);
        } else if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_PREVENIDA)
                && conErrores) {
            // con errores
            EstadoSolicitud edo = colocarEstadoDesechado();
            solicitud.setEstadoSolicitud(edo);
            solicitud.setFechaNegativa(fechaFormato);
        } else if (solicitud.getEstadoSolicitud().getCodigo().equals(EstadoSolicitud.SOLICITUD_DESECHADO)) {
            EstadoSolicitud edo = colocarEstadoDesechado();
            solicitud.setEstadoSolicitud(edo);
            solicitud.setFechaNegativa(fechaFormato);
        } else {
            solicitud.setFechaSolicitud(fechaFormato);
        }

        return solicitud;
    }

    /**
     * Método para colocar el estado de subsanada
     * @return
     */
    private EstadoSolicitud colocarEstadoSubsanado() {
        EstadoSolicitud edoSol = new EstadoSolicitud();
        edoSol.setCodigo(EstadoSolicitud.SOLICITUD_EN_TRAMITE);
        edoSol.setDescripcion(EstadoSolicitud.SOLICITUD_EN_TRAMITE_STR);
        return edoSol;
    }

    /**
     * Método para colocar el estado de desechado
     * @return
     */
    private EstadoSolicitud colocarEstadoDesechado() {
        EstadoSolicitud edoSol = new EstadoSolicitud();
        edoSol.setCodigo(EstadoSolicitud.SOLICITUD_DESECHADO);
        edoSol.setDescripcion(EstadoSolicitud.SOLICITUD_DESECHADO_STR);
        return edoSol;
    }

    // GETTERS Y SETTERS

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(Solicitud solicitud) {
        this.solicitud = solicitud;
    }

    public Date getFechaFormato() {
        return fechaFormato;
    }

    public void setFechaFormato(Date fechaFormato) {
        this.fechaFormato = fechaFormato;
    }

    public boolean isConErrores() {
        return conErrores;
    }

    public void setConErrores(boolean conErrores) {
        this.conErrores = conErrores;
    }

}
