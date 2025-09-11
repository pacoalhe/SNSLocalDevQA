package mx.ift.sns.web.backend.converters;


import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;

import mx.ift.sns.modelo.bitacora.CatalogoSubmodulo;
import mx.ift.sns.negocio.IBitacoraService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clase converter para proveedor.
 * @author 67059279
 */
@ManagedBean(name = "submoduloConverter")
@RequestScoped
public class SubmoduloConverter implements Converter {

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(SubmoduloConverter.class);

    /** Injection de IProveedoresService. */

    /** Injection de IProveedoresService. */
    @EJB(mappedName = "BitacoraService")
    private IBitacoraService bitacoraService;

    /**
     * Devuelve la representación CatalogoSubmodulo de JAVA a partir del valor de un componente JSF.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return provvedor
     * @throws ConverterException converter
     */
    public Object getAsObject(FacesContext context, UIComponent component, String value)
            throws ConverterException {

        CatalogoSubmodulo modulo = new CatalogoSubmodulo();
        if (!"".equals(value) && !"-1".equals(value)) {
            try {
            	modulo = bitacoraService.findSubmoduloById(new Integer(value));
            } catch (Exception e) {
                if (LOGGER.isErrorEnabled()) {
                    LOGGER.error("error", e);
                }
            }
        }else if ("-1".equals(value)) {
        	modulo.setIdSubmodulo(new Integer(-1));
        }
        return modulo;
    }

    /**
     * Devuelve la representacion cadena de un submodulo.
     * @param context contexto
     * @param component componente
     * @param value valor
     * @return modulo
     * @throws ConverterException converter
     */
    public String getAsString(FacesContext context, UIComponent component, Object value)
            throws ConverterException {
        String resultado = "";
        if (value != null) {
            resultado = String.valueOf(((CatalogoSubmodulo) value).getIdSubmodulo());
        }
        return resultado;
    }
}
