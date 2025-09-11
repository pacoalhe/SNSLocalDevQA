package mx.ift.sns.modelo.solicitud;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.eclipse.persistence.annotations.ReadOnly;

/**
 * Tipo de solicitud.
 */
@Entity
@Table(name = "CAT_TIPO_SOLICITUD")
@ReadOnly
@NamedQuery(name = "TipoSolicitud.findAll", query = "SELECT t FROM TipoSolicitud t")
public class TipoSolicitud implements Serializable {

    /** Serializacion. */
    private static final long serialVersionUID = 1L;

    /** Solicitud de asignación de numeración geografica. */
    public static final Integer ASIGNACION = new Integer(1);

    /** Solicitud de cersión de derechos numeracion geografica. */
    public static final Integer CESION_DERECHOS = new Integer(2);

    /** Solicitud de liberación de numeración geografica. */
    public static final Integer LIBERACION = new Integer(3);

    /** Solicitud de redistribución de numeración geografica. */
    public static final Integer REDISTRIBUCION = new Integer(4);

    /** Solicitud de consolidacion de numeración geografica. */
    public static final Integer CONSOLIDACION = new Integer(5);

    /** Solicitud de lineas activas. */
    public static final Integer LINEAS_ACTIVAS = new Integer(6);

    /** Solicitud de asignación de numeración no geografica. */
    public static final Integer ASIGNACION_NNG = new Integer(7);

    /** Solicitud de cesión de derechos de numeración no geografica. */
    public static final Integer CESION_DERECHOS_NNG = new Integer(8);

    /** Solicitud de liberación de numeración no geografica. */
    public static final Integer LIBERACION_DEVOLUCION_NNG = new Integer(9);

    /** Solicitud de redistribución de numeración no geografica. */
    public static final Integer REDISTRIBUCION_NNG = new Integer(10);

    /** Solicitud de asignación de códigos de puntos de señalización nacionales. */
    public static final Integer ASIGNACION_CPSN = new Integer(11);

    /** Solicitud de cesión de códigos de puntos de señalización nacionales. */
    public static final Integer CESION_CPSN = new Integer(12);

    /** Solicitud de liberación de códigos de puntos de señalización nacionales. */
    public static final Integer LIBERACION_CPSN = new Integer(13);

    /** Solicitud de lineas activas. */
    public static final Integer LINEAS_ACTIVAS_NNG = new Integer(17);

    /** Solicitud de asignación de códigos de puntos de señalización internacionales. */
    public static final Integer ASIGNACION_CPSI = new Integer(14);

    /** Solicitud de cesión de códigos de puntos de señalización internacionales. */
    public static final Integer CESION_CPSI = new Integer(15);

    /** Solicitud de liberación de códigos de puntos de señalización internacionales. */
    public static final Integer LIBERACION_CPSI = new Integer(16);

    /** Solicitud de códigos a la UIT. */
    public static final Integer SOLICITUD_CPSI_UIT = new Integer(18);

    /** Solicitud de Creacion Clave de Servicio No Geografico. */
    public static final Integer CLAVE_SERVICIO_NO_GEOGRAFICO = new Integer(19);

    /** Solicitud de Asignación de Numeración NNG Bloque. */
    public static final Integer ASIGNACION_NUMERACION_BLOQUE = new Integer(20);

    /** Solicitud de cancelacion liberación de numeración no geografica. */
    public static final Integer LIBERACION_CANCELACION_NNG = new Integer(21);

    /** Solicitud de cesión de derechos de numeración no geografica especificos. */
    public static final Integer CESION_DERECHOS_ESPECIFICOS_NNG = new Integer(22);

    /** Solicitud de creación o Uso de un Código para la Prestación de Servicios Especiales */
    public static final Integer CREACION_CODIGO_PARA_PRESTACION_SERVICIOS_ESPECIALES = 23;

    /** Solicitud de cesión de derechos de numeración no geografica especificos. */
    public static final Integer ASIGNACION_CODIGOS_PST = new Integer(24);

    /** Solicitud de Cambio de Código IDO Asociado a la Numeración Asignada */
    public static final Integer CAMBIO_CODIGO_IDO_ASOCIADO_NUMERACION_ASIGNADA = 25;

    /** Solicitud de Integración de Códigos de Identificación de Red (IDO/IDD) */
    public static final Integer INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD = 26;

    /** Solicitud de Devolución - Liberación de Códigos de Identificación de PSTs */
    public static final Integer DEVOLUCION_LIBERACION_CODIGOS_IDENTIFICACION_PSTS = 27;

    /** Solicitud de Asignación de un Código de Red Móvil */
    public static final Integer ASIGNACION_CODIGO_RED_MOVIL = 28;

    /** Solicitud de Cesión de Códigos de Red Móvil */
    public static final Integer CESION_CODIGOS_RED_MOVIL = 29;

    /** Solicitud de Devolución - Liberación de Códigos de Red Móvil */
    public static final Integer DEVOLUCION_LIBERACION_CODIGOS_RED_MOVIL = 30;

    /** Solicitud de Reporte de Utilización de Números Nacionales */
    public static final Integer REPORTE_UTILIZACION_NUMEROS_NACIONALES = 31;

    /** Solicitud de Reporte de Utilización de Numeración Nacional Provista */
    public static final Integer REPORTE_UTILIZACION_NUMERACION_NACIONAL_PROVISTA = 32;

    /** Solicitud de Reporte de Utilización de Números No Geográficos */
    public static final Integer REPORTE_UTILIZACION_NUMEROS_NO_GEOGRAFICOS = 33;

    /** Solicitud de Reporte de Utilización de Números No Geográficos Específicos */
    public static final Integer REPORTE_UTILIZACION_NUMEROS_NO_GEOGRAFICOS_ESPECIFICOS = 34;

    /** Solicitud de Reporte de Utilización de Numeración No Geográfica Provista */
    public static final Integer REPORTE_UTILIZACION_NUMERACION_NO_GEOGRAFICA_PROVISTA = 35;

    /** Solicitud de Reporte de Utilización de CPSN */
    public static final Integer REPORTE_UTILIZACION_CPSN = 36;

    /** Solicitud de Reporte de Utilización de CPSI */
    public static final Integer REPORTE_UTILIZACION_CPSI = 37;
    
    /** Solicitud de Integración de Códigos de Identificación de Red (IDO/IDD) para numeraciones nacionales */
    public static final Integer INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDO_IDD_NN = 38;
    
    /** Solicitud de Cambio de concesionario de Red (ESPECIFICAS) para numeraciones no geograficas */
    public static final Integer CAMBIO_CONCESIONARIO_RED_ESPECIFICAS_NNG = 39;

    /** Solicitud de Integración de Códigos de Identificación de Red (IDA) para numeraciones nacionales */
    public static final Integer INTEGRACION_CODIGOS_IDENTIFICACION_RED_IDA_NN = 40;

    /** Solicitud de Cambio de concesionario de Red (BLOQUE) para numeraciones no geograficas */
    public static final Integer CAMBIO_CONCESIONARIO_RED_BLOQUE_NNG = 41;

    /** Identificador interno. */
    @Id
    @Column(name = "ID_TIPO_SOLICITUD", insertable = false)
    private Integer cdg;

    /** Descripción del tipo. */
    @Column(name = "DESCRIPCION", length = 100)
    private String descripcion;

    /** Código del trámite. */
    @Column(name = "CODIGO_TRAMITE", length = 6)
    private String codigoTramite;

    @Override
    public boolean equals(Object other) {
        return (other instanceof TipoSolicitud) && (cdg != null)
                ? cdg.equals(((TipoSolicitud) other).cdg)
                : (other == this);
    }

    @Override
    public int hashCode() {
        return (cdg != null)
                ? (this.getClass().hashCode() + cdg.hashCode())
                : super.hashCode();
    }

    /**
     * Código de tipo.
     * @return Integer
     */
    public Integer getCdg() {
        return this.cdg;
    }

    /**
     * Código de tipo.
     * @param cdg String
     */
    public void setCdg(Integer cdg) {
        this.cdg = cdg;
    }

    /**
     * Descripción de tipo.
     * @return String
     */
    public String getDescripcion() {
        return this.descripcion;
    }

    /**
     * Descripción de tipo.
     * @param descripcion String
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Código del tramite.
     * @rturn String
     */
    public String getCodigoTramite() {
        return codigoTramite;
    }

    /**
     * Código del tramite.
     * @param codigoTramite String
     */
    public void setCodigoTramite(String codigoTramite) {
        this.codigoTramite = codigoTramite;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(cdg);
        builder.append(" - ");
        builder.append(descripcion);
        builder.append(" - ");
        builder.append(codigoTramite);
        return builder.toString();
    }

}
