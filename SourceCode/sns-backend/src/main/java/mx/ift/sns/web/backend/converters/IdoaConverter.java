package mx.ift.sns.web.backend.converters;

import java.math.BigDecimal;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;

@ManagedBean(name = "idoaConverter")
@RequestScoped
public class IdoaConverter implements Converter {

	@Override
	public Object getAsObject(FacesContext context, UIComponent component, String value) {
		if (value != null) {
			value = value.replace("0", "");
		}
		return new BigDecimal(value);
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Object value) {
		if(value==null) {
			return "";
		}
		value= value.toString().trim();
		String formato = String.format("%3s", value).replace(' ', '0');
		return formato;
	}
	
	public boolean filterF(Object value, Object filter, java.util.Locale date) {
	
		if (value == null) {
			return filter == null || filter.toString().isEmpty();
		}
		// Si el filtro es nulo, lo consideramos como que no hay filtro y devolvemos
		// verdadero (permitiendo todos los valores)
		if (filter == null) {
			return true;
		}
		if (value != null && filter != null) {
			String numeroFormateado = String.format("%3s", value).replace(' ', '0');
			return numeroFormateado.contains((CharSequence) filter) || filter.toString().isEmpty();
		}
		return false;
	}
	
	

}
