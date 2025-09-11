package mx.ift.sns.web.backend.converters;

import java.math.BigDecimal;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;

import org.apache.commons.lang3.StringUtils;

import mx.ift.sns.modelo.cauto.ProveedorEntity;
import mx.ift.sns.negocio.cauto.IProveedorAutoService;

@ManagedBean(name = "proveedorAutoConverter")
@RequestScoped
public class ProveedorAutoConverter implements Converter {

    /** Inject de ProveedorAutoService. */
    @EJB(mappedName = "ProveedorAutoService")
    private IProveedorAutoService provAutoService;

    /**
     * Devuelve la representación Proveedor de JAVA a partir del valor de un componente JSF.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return provvedor
     * @throws ConverterException converter
     */
    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value)
            throws ConverterException {
        ProveedorEntity proveedor = new ProveedorEntity();
        if (StringUtils.isNotEmpty(value)) {
            try {
                proveedor = provAutoService.findProveedorById(new BigDecimal(value));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return proveedor;
    }

    /**
     * Devuelve la representacion cadena de un proveedor.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return proveedor
     * @throws ConverterException converter
     */
    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value)
            throws ConverterException {
        String resultado = "";
        if (value != null) {
            try {
                resultado = String.valueOf(((ProveedorEntity) value).getId());
            } catch (Exception e) {
                resultado = "";
            }
        }
        return resultado;
    }

}
