package mx.ift.sns.negocio.cauto;

public interface IJobEformatosCronService {

    void procesarEFormatosGenerales() throws Exception;
    
    void cambiarEstatusEFormatosGenerales() throws Exception;
}
