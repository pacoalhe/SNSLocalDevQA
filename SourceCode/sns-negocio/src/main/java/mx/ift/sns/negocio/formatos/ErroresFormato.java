package mx.ift.sns.negocio.formatos;

public class ErroresFormato {

    private String error;
    private String descripcion;

    public ErroresFormato() {
    }
    
    public ErroresFormato(String error, String descripcion) {
    	this.error = error;
    	this.descripcion = descripcion;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

}
