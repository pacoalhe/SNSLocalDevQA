package mx.ift.sns.negocio.cpsi;

import java.math.BigDecimal;
import java.util.List;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import mx.ift.sns.dao.cpsi.IEquipoSenalCPSIVETmpDao;
import mx.ift.sns.modelo.cpsi.EquipoSenalCPSIVETmp;

/**
 * Servicio de Equipos de Señalización, la información temporal que proviene de una solicitud de VE.
 */
@Stateless(name = "EquipoSenalizacionCPSIVETmpService", mappedName = "EquipoSenalizacionCPSIVETmpService")
@Remote(IEquipoSenalizacionCPSIVETmpService.class)
public class EquipoSenalizacionCPSIVETmpService implements  IEquipoSenalizacionCPSIVETmpService {

	/** Dao de equipos de señalización. */
    @Inject
    private IEquipoSenalCPSIVETmpDao cpsiveTmpDao;

	@Override
	@TransactionAttribute(TransactionAttributeType.REQUIRED)
	public EquipoSenalCPSIVETmp saveOrUpdateEquipoSenalizacionCPSIVETmp(EquipoSenalCPSIVETmp equipoVETmp) {
		return cpsiveTmpDao.saveOrUpdate(equipoVETmp);
	}

	@Override
	public List<EquipoSenalCPSIVETmp> findEquiposTmpPorIdSolicitud(BigDecimal idSolicitud) {
		return cpsiveTmpDao.findEquiposTmpPorIdSolicitud(idSolicitud);
	}
}
