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

import mx.ift.sns.modelo.cidn.CatalogoCodigosLibres;
import mx.ift.sns.negocio.cidn.ICodigosLibresService;

@ManagedBean(name = "codigosLibresConverter")
@RequestScoped
public class CodigosLibresConverter implements Converter {

    /**
     * Injection de CodigosLibresService.
     */
    @EJB(mappedName = "CodigosLibresService")
    private ICodigosLibresService codigosLibreService;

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
        CatalogoCodigosLibres codigo = new CatalogoCodigosLibres();
        if (StringUtils.isNotEmpty(value)) {
            try {
                String idCodigo = value;
//                LOGGER.debug("idCodigo=> " + idCodigo);
                codigo = codigosLibreService.findCodigoLibreById(new BigDecimal(idCodigo));
//                LOGGER.debug("codigo=> " + codigo.toString());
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
                // LOGGER.debug("value=> " + value.toString());
                resultado = String.valueOf(((CatalogoCodigosLibres) value).getId());
                // LOGGER.debug("resultado=> " + resultado);
            } catch (Exception e) {
                resultado = "";
            }
        }
        return resultado;
    }
}
