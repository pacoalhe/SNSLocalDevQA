package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.solicitud.IClasificacionArchivisticaDao;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;


@Stateless(name = "ClasificacionArchivisticaService", mappedName = "ClasificacionArchivisticaService")
@Remote(IClasificacionArchivisticaService.class)
public class ClasificacionArchivisticaService implements IClasificacionArchivisticaService {
	
	 /** Usamos inyecci�n para traer los datos de DAO*/
    @Inject
    private IClasificacionArchivisticaDao clasificaArchivDao;
    
    /**
	 * Obtiene todos los registros del catálogo
	 * @return la lista de Clasificaciones
	 */
	public List<ClasificacionArchivistica> findAll() throws Exception{
		return clasificaArchivDao.findAllClasificacionesArchivisticas();
	}
	
	/**
	 * Método para obtener un registro por su identificador/llave primaria
	 * 
	 * @param pIdClasificacionArchivistica: identificador
	 * @return ClasificacionArchivistica: Objeto resultante
	 */
	public ClasificacionArchivistica getClasificacionArchivisticaById(BigDecimal pIdClasificacionArchivistica) throws Exception{
		return clasificaArchivDao.getClasificacionArchivisticaById(pIdClasificacionArchivistica);
	}

    
}
