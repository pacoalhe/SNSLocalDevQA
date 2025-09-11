package mx.ift.sns.dao.ng;

import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.ng.ArchivoDesconocido;

public interface IReporteUtilizacionDesconocidoDao extends IBaseDAO<ArchivoDesconocido>{
	
	List<ArchivoDesconocido> findAllAD();

}
