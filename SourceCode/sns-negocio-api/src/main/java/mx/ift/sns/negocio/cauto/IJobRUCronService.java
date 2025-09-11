package mx.ift.sns.negocio.cauto;

public interface IJobRUCronService {

	void procesaCsvRU() throws Exception;
	void validarDiasConfiguradosReportesUtilizacion() throws Exception;
}
