package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.inject.Inject;

import mx.ift.sns.dao.nng.IRangoSerieNngDao;
import mx.ift.sns.modelo.nng.RangoSerieNng;
import mx.ift.sns.negocio.ng.INngRangoSerieService;



@Stateless(name = "NngRangoSerieService", mappedName = "NngRangoSerieService")
@Remote(INngRangoSerieService.class)
public class NngRangoSerieService implements INngRangoSerieService{
	
	 /** DAO para obtener el rango de serie de NNG*/
    @Inject
    private IRangoSerieNngDao rangoSerieNngDao;
	
    /**
     * Método de implemen tación para obtener  el rango serie de una numeración 
     * que tenga estatus "Asignado" para un número específico.
     * @param pClaveServicio BigDecimal
     * @param pSna BigDecimal
     * @param pNumeracion String
     * @return RangoSerieNng
     */
	@Override
    public RangoSerieNng findNumeracionAsignada(BigDecimal pClaveServicio, BigDecimal pSna, String pNumeracion) throws Exception{
    	return rangoSerieNngDao.getRangoSeriePertenece( pClaveServicio,  pSna,  pNumeracion);
    }

}
