package mx.ift.sns.web.backend.cidn;

import java.io.Serializable;

public class DatosTotalesAsign implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    /** Indica valor pivote de codigos totales disponibles cargados */
    private Integer totalCodigos = 1000;

    /** Indica el valor default de la cantidad de codigos disponibles */
    private Integer totalCodigosDisponibles;

    /** Indica el valor default de la cantidad de codigos asignados */
    private Integer totalCodigosAsignados;

    /** Indica el valor default del porcentaje de uso de los disponibles vs los asignados */
    private Float porcentajeDeUso;

    public DatosTotalesAsign() {
        // TODO Auto-generated constructor stub
    }

    public Integer getTotalCodigos() {
        return totalCodigos;
    }

    public void setTotalCodigos(Integer totalCodigos) {
        this.totalCodigos = totalCodigos;
    }

    public Integer getTotalCodigosDisponibles() {
        return totalCodigosDisponibles;
    }

    public void setTotalCodigosDisponibles(Integer totalCodigosDisponibles) {
        this.totalCodigosDisponibles = totalCodigosDisponibles;
    }

    public Integer getTotalCodigosAsignados() {
        return totalCodigosAsignados;
    }

    public void setTotalCodigosAsignados(Integer totalCodigosAsignados) {
        this.totalCodigosAsignados = totalCodigosAsignados;
    }

    public Float getPorcentajeDeUso() {
        return porcentajeDeUso;
    }

    public void setPorcentajeDeUso(Float porcentajeDeUso) {
        this.porcentajeDeUso = porcentajeDeUso;
    }

}
