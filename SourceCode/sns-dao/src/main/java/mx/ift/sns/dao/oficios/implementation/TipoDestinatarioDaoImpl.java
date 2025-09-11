package mx.ift.sns.dao.oficios.implementation;

import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.oficios.ITipoDestinatarioDao;
import mx.ift.sns.modelo.oficios.TipoDestinatario;

/**
 * Implementación de los métodos para base de datos de tipos de destinatario.
 */
@Named
public class TipoDestinatarioDaoImpl extends BaseDAO<TipoDestinatario> implements ITipoDestinatarioDao {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(TipoDestinatarioDaoImpl.class);

    @Override
    public List<TipoDestinatario> findAllTiposDestinatario() {
        String query = "SELECT td FROM TipoDestinatario td ORDER BY CAST(td.cdg AS NUMERIC(10,2))";
        TypedQuery<TipoDestinatario> tQuery = getEntityManager().createQuery(query, TipoDestinatario.class);

        List<TipoDestinatario> listaDestinatarios = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Destinatarios de Oficio encontrados: " + listaDestinatarios.size());
        }

        return listaDestinatarios;
    }

    @Override
    public List<TipoDestinatario> findAllTiposDestinatarioParaFiltros() {
    	String query = "SELECT td FROM TipoDestinatario td WHERE td.esFiltroBusqueda = 1 ORDER BY td.descripcion";
    	TypedQuery<TipoDestinatario> tQuery = getEntityManager().createQuery(query, TipoDestinatario.class);
  
    	List<TipoDestinatario> listaDestinatarios = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Tipos de oficio encontrados: " + listaDestinatarios.size());
        }

        return listaDestinatarios;
    }

    @Override
    public TipoDestinatario getTipoDestinatarioByCdg(String pCdgDestinatario) {
    	LOGGER.debug("Entró a traer el tipo destinatario: "+pCdgDestinatario);
        String query = "SELECT td FROM TipoDestinatario td WHERE td.cdg = :cdgDestinatario";
        TypedQuery<TipoDestinatario> tQuery = getEntityManager().createQuery(query, TipoDestinatario.class);
        tQuery.setParameter("cdgDestinatario", pCdgDestinatario);

        TipoDestinatario destinatario = new TipoDestinatario();
        try {
            destinatario = tQuery.getSingleResult();
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Destinatario encontrado: {}", destinatario.getDescripcion());
            }

            return destinatario;

        } catch (NoResultException nre) {
            LOGGER.error("No se pudo encontrar el destinatario.");
            return null;
        }
    }

    @Override
    public List<TipoDestinatario> getTiposDestinatario() {
        String query = "SELECT td FROM TipoDestinatario td WHERE td.descripcion "
                + "IN ('PST Solicitante', 'Entidad Gubernamental', 'Unidad de Cumplimiento')";
        TypedQuery<TipoDestinatario> tQuery = getEntityManager().createQuery(query, TipoDestinatario.class);

        List<TipoDestinatario> listaDestinatarios = tQuery.getResultList();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Destinatarios de Oficio encontrados: " + listaDestinatarios.size());
        }

        return listaDestinatarios;
    }

}
