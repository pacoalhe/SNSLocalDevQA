package mx.ift.sns.dao.cauto;

import java.math.BigDecimal;
import java.util.List;

import mx.ift.sns.dao.IBaseDAO;
import mx.ift.sns.modelo.cauto.CargaAutoIFTEntity;

/** Interfaz del dao de equipos de señalización. */
public interface ICargaAutoIFTDao extends IBaseDAO<CargaAutoIFTEntity> {
	
	List<CargaAutoIFTEntity> findProcesados();

    CargaAutoIFTEntity saveOrUpdateArchivoIFT(CargaAutoIFTEntity entity);

    List<CargaAutoIFTEntity> findNoProcesadosIFT();
    
    CargaAutoIFTEntity findByIdIFT(BigDecimal idSolicitud);

}
