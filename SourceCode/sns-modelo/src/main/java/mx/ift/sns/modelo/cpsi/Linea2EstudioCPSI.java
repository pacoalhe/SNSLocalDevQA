package mx.ift.sns.modelo.cpsi;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Contiene la información de la segunda linea del Estudio de Códigos CPSI.
 * @author X50880SA
 */
public class Linea2EstudioCPSI implements Serializable {

    /**
     * Serialización.
     */
    private static final long serialVersionUID = 1L;
    /**
     * campo total del estudio.
     */
    private Long total;
    /**
     * campo libres del estudio.
     */
    private Long libres;
    /**
     * campo reservados del estudio.
     */
    private Long reservados;
    /**
     * campo asignados del estudio.
     */
    private Long asignados;
    /**
     * campo planificados del estudio.
     */
    private Long planificados;
    /**
     * campo cuarentena del estudio.
     */
    private Long cuarentena;
    /**
     * campo porcentaje del estudio.
     */
    private String porcentaje;

    /*********************************************************************/
    /**
     * Constructor parametrizado de la clase Linea2EstudioCPSI.
     * @param total codigos CPSI totales
     * @param libres codigos CPSI en estado libre
     * @param reservados codigos CPSI en estado reservados
     * @param asignados codigos CPSI en estado reservados
     * @param planificados codigos CPSI en estado planificados
     * @param cuarentena codigos CPSI en estado cuarentena
     */
    public Linea2EstudioCPSI(Long total, Long libres, Long reservados, Long asignados, Long planificados,
                             Long cuarentena) {

        super();
        this.total = total;
        this.libres = libres;
        this.reservados =  reservados;
        this.asignados =  asignados;
        this.planificados =  planificados;
        this.cuarentena = cuarentena;

        // Se hace el porcentaje
        double value = this.asignados.floatValue() * 100.0 / total;

        // Se formatea a dos decimales
        value = value * 100;
        value = Math.floor(Math.round(value));
        value = value / 100;

        // Se le pone el símbolo de porcentaje
        this.porcentaje = value + "%";
    }

    /**
     * Accede al dato total del informe.
     * @return Long
     */
    public Long getTotal() {
        return total;
    }

    /**
     * Accede al dato libres del informe.
     * @return BigDecimal
     */
    public Long getLibres() {
        return libres;
    }

    /**
     * Accede al dato reservados del informe.
     * @return BigDecimal
     */
    public Long getReservados() {
        return reservados;
    }

    /**
     * Accede al dato asignados del informe.
     * @return BigDecimal
     */
    public Long getAsignados() {
        return asignados;
    }

    /**
     * Accede al dato cuarentena del informe.
     * @return BigDecimal
     */
    public Long getCuarentena() {
        return cuarentena;
    }

    /**
     * Accede al dato porcentaje del informe.
     * @return String
     */
    public String getPorcentaje() {
        return porcentaje;
    }

    /**
     * campo planificados del estudio.
     * @return BigDecimal
     */
    public Long getPlanificados() {
        return planificados;
    }

}
