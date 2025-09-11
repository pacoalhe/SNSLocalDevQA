package mx.ift.sns.dao.ng.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.TypedQuery;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.ng.IRedistribuicionSolicitadasDAO;
import mx.ift.sns.modelo.ng.RedistribucionSolicitadaNg;

@Named
public class RedistribuicionSolicitadasDaoImpl extends BaseDAO<RedistribucionSolicitadaNg> implements
        IRedistribuicionSolicitadasDAO {

    @Override
    public List<RedistribucionSolicitadaNg> getRedistribuicionSolicitadasById(BigDecimal pIdRedistSol) {

        String jpql = "SELECT rs FROM RedistribucionSolicitadaNg rs WHERE rs.solicitudRedistribucion.id = :idRedistSol";
        TypedQuery<RedistribucionSolicitadaNg> tQuery = this.getEntityManager().createQuery(jpql,
                RedistribucionSolicitadaNg.class);
        tQuery.setParameter("idRedistSol", pIdRedistSol);
        return tQuery.getResultList();
    }

}
