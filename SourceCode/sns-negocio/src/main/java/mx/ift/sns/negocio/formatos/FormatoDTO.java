package mx.ift.sns.negocio.formatos;

import java.util.List;

public class FormatoDTO {

    private String formato;
    private List<ErroresFormato> errores;

    public FormatoDTO() {
    }
    
    public FormatoDTO(String formato) {
    	this.formato = formato;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        this.formato = formato;
    }

    public List<ErroresFormato> getErrores() {
        return errores;
    }

    public void setErrores(List<ErroresFormato> errores) {
        this.errores = errores;
    }

}
