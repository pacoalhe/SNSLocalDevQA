package mx.ift.sns.negocio.pnn;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "SNSDataCancelarObjectCSV")
public class SNSDataCancelarObjectCSV {

    @XmlElement(name = "Ido")
    private Integer ido;

    @XmlElement(name = "NoInicial")
    private Long noInicial;

    @XmlElement(name = "NoFinal")
    private Long noFinal;

    @XmlElement(name = "TipoServicio")
    private String tipoServicio;

    @XmlElement(name = "Mpp")
    private String mPP;

    @XmlElement(name = "Ida")
    private Integer ida;

    @XmlElement(name = "AreaServicio")
    private Integer areaServicio;

    public Integer getIdo() {
        return ido;
    }

    public void setIdo(Integer ido) {
        this.ido = ido;
    }

    public String getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(String tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public String getmPP() {
        return mPP;
    }

    public void setmPP(String mPP) {
        this.mPP = mPP;
    }

    public Integer getAreaServicio() {
        return areaServicio;
    }

    public void setAreaServicio(Integer areaServicio) {
        this.areaServicio = areaServicio;
    }

    public Long getNoInicial() {
        return noInicial;
    }

    public void setNoInicial(Long noInicial) {
        this.noInicial = noInicial;
    }

    public Long getNoFinal() {
        return noFinal;
    }

    public void setNoFinal(Long noFinal) {
        this.noFinal = noFinal;
    }

    public Integer getIda() {
        return ida;
    }

    public void setIda(Integer ida) {
        this.ida = ida;
    }

    @Override
    public String toString() {
        String message = "Ido: " + getIdo() + ", NoInicial:" + getNoInicial() + ", NoFinal: " + getNoFinal()
                + ", Ida: " + getIda()
                + ", AreaServicio: ";
        return message;
    }

}
