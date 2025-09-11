package mx.ift.sns.negocio.cpsn;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.cpsn.IEquipoSenalCPSNVETmpDao;
import mx.ift.sns.modelo.cpsn.EquipoSenalCPSNVETmp;

/**
 * Servicio de Equipos de Señalización, la información temporal que proviene de una solicitud de VE.
 */
@Stateless(name = "EquipoSenalizacionCPSNVETmpService", mappedName = "EquipoSenalizacionCPSNVETmpService")
@Remote(IEquipoSenalizacionCPSNVETmpService.class)
public class EquipoSenalizacionCPSNVETmpService implements  IEquipoSenalizacionCPSNVETmpService {

	/** Dao de equipos de señalización. */
    @Inject
    private IEquipoSenalCPSNVETmpDao cpsnveTmpDao;

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public EquipoSenalCPSNVETmp saveOrUpdateEquipoSenalizacionCPSNVETmp(EquipoSenalCPSNVETmp equipoVETmp) {
		return cpsnveTmpDao.saveOrUpdate(equipoVETmp);
	}

	@Override
	public List<EquipoSenalCPSNVETmp> findEquiposTmpPorIdSolicitud(BigDecimal idSolicitud) {
		return cpsnveTmpDao.findEquiposTmpPorIdSolicitud(idSolicitud);
	}
}
