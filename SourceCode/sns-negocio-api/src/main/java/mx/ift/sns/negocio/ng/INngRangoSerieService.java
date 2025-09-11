package mx.ift.sns.negocio.ng;

import java.math.BigDecimal;

import mx.ift.sns.modelo.nng.RangoSerieNng;

/**
 * Interfaz de servicio de RangoSerie Numeración No Geográfica.
 */
public interface INngRangoSerieService {

	/**
     * Obtiene el rango serie de una numeración que tenga estatus "Asignado" para un número específico.
     * @param pClaveServicio BigDecimal
     * @param pSna BigDecimal
     * @param pNumeracion String
     * @return RangoSerieNng
     */
	RangoSerieNng findNumeracionAsignada(BigDecimal pClaveServicio, BigDecimal pSna, String pNumeracion) throws Exception;
}
