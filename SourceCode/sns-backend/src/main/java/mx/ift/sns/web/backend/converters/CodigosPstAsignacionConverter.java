
package mx.ift.sns.web.backend.converters;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.negocio.psts.IProveedoresService;
import org.apache.commons.lang3.StringUtils;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import java.math.BigDecimal;

/**
 * Objeto que representa con código de PST en un componente de JSF
 * @author MAVO
 *
 */
@ManagedBean(name = "codigosPstAsignacionConverter")
@RequestScoped
public class CodigosPstAsignacionConverter implements Converter {

	/**
     * Injection del servicio de datos del proveedor.
     */
	@EJB(mappedName = "ProveedoresService")
    private IProveedoresService proveedoresService;
	
    /**
     * Devuelve la representación estado de JAVA a partir del valor de un componente JSF.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return estado
     * @throws ConverterException converter
     */
    public Object getAsObject(FacesContext context, UIComponent component, String value)
            throws ConverterException {
        if (StringUtils.isBlank(value)) {
            return null; 
        }
    	CatalogoCodigosPst codigo = new CatalogoCodigosPst();
        if (StringUtils.isNotEmpty(value)) {
            try {
                codigo = proveedoresService.findCatalogoCodigosPstById(Long.valueOf(value));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return codigo;
    }
    /**
     * Devuelve la representacion cadena de un estado.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return estado
     * @throws ConverterException converter
     */
    public String getAsString(FacesContext context, UIComponent component, Object value)
            throws ConverterException {
        String resultado = "";
        if (value != null) {
            try {
                resultado = String.valueOf(((CatalogoCodigosPst) value).getId());
            } catch (Exception e) {
                resultado = "";
            }
        }
        return resultado;
    }
}
