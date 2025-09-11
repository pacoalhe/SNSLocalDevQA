package mx.ift.sns.dao.pst.implementation;

import java.math.BigDecimal;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import mx.ift.sns.dao.BaseDAO;
import mx.ift.sns.dao.pst.IDomicilioProveedorDao;
import mx.ift.sns.modelo.ot.Estado;
import mx.ift.sns.modelo.pst.DomicilioProveedor;
import mx.ift.sns.modelo.pst.Proveedor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementación de los métodos para base de datos de Proveedores.
 */
@Named
public class DomicilioProveedorDaoImpl extends BaseDAO<DomicilioProveedor> implements IDomicilioProveedorDao {

    /** Logger de la clase . */
    private static final Logger LOGGER = LoggerFactory.getLogger(DomicilioProveedorDaoImpl.class);

    @Override
    public DomicilioProveedor findDomicilioProveedor(Long idProveedor) {
    	DomicilioProveedor domicilio = new DomicilioProveedor();
        
        StringBuffer sbquery = new StringBuffer("SELECT ID_DOMICILIO, ID_PST, CALLE, NUM_INT, NUM_EXT, COLONIA, CP, CIUDAD, ID_ESTADO_OT FROM CAT_DOMICILIO_PST WHERE ID_PST = ?");

        Query tquery = getEntityManager().createNativeQuery(sbquery.toString());
        tquery.setParameter(1, idProveedor);

		List<Object[]> lista = tquery.getResultList();
		
		if (lista !=null && !lista.isEmpty()) {
			Object[] domObj = lista.get(0);
			
			Proveedor proveedor = new Proveedor();
			Estado estado = new Estado();
			
			domicilio.setId(BigDecimal.valueOf(domObj[0] != null ? Long.valueOf(domObj[0].toString()):0L));
			proveedor.setId(BigDecimal.valueOf(domObj[1] != null ? Long.valueOf(domObj[1].toString()):0L));
			domicilio.setProveedor(proveedor);
			domicilio.setCalle(domObj[2] != null ? domObj[2].toString():"");
			domicilio.setNumInt(domObj[3] != null ? domObj[3].toString():"");
			domicilio.setNumExt(domObj[4] != null ? domObj[4].toString():"");
			domicilio.setColonia(domObj[5] != null ? domObj[5].toString():"");
			domicilio.setCp(domObj[6] != null ? domObj[6].toString():"");
			domicilio.setCiudad(domObj[7] != null ? domObj[7].toString():"");
			estado.setCodEstado(domObj[8] != null ? domObj[8].toString():"");
			domicilio.setEstado(estado);
		}
                
		if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Domicilio encontrado: {}", domicilio.toString());
        }
        return domicilio;
    }
    
    @Override
    public DomicilioProveedor saveOrUpdateDomicilioProveedor(DomicilioProveedor entity) {
        return this.saveOrUpdate(entity);
    }
		
}
