package mx.ift.sns.web.backend.ng.reporteUtilizacion;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.ng.ReporteUtilH3101NN;
import mx.ift.sns.modelo.ng.ReporteUtilH3102NNP;


public class ReporteAnalisis {
	 /** Logger de la clase. */
    private static final long serialVersionUID = 1L;

    /** Logger de la clase. */
    private static final Logger LOGGER = LoggerFactory.getLogger(ReporteAnalisis.class);
    
    private static final Object[] reporteAnalisis = new Object[] { 
    		"Año",
    		"Mes",
    		"PST", 
    		"IDO/IDA",
    		"IDO",
    		"Zona",
    		"Numeración Inicial",
    		"Numeración Final",
    		"Modalidad",
    		"Total de Numeración Provista",
    		"Total de Numeración Activa",
    		"Total de Numeración Inactiva",
    		"Total de Numeración Interno",
    		"Total de Numeración Portada",
    		"Total de Numeración Recuperacion",
    		"Total de Numeración Telefonia",
    		"Total de Numeración utilizada",
    		"Total de Numeración no utilizada"
    };
    
    private Object[] valoresReporteAnalisis;

	public static Object[] getReporteanalisis() {
		return reporteAnalisis;
	}

	public Object[] getValoresReporteAnalisis() {
		return valoresReporteAnalisis;
	}

	public Object[] setValoresReporteAnalisis(ReporteUtilH3102NNP registro) {
		return new Object[] { 
				registro.getId().getAnio(), 
				String.valueOf(registro.getId().getMes()), 
				registro.getProveedorSolicitante().getNombre(), 
				String.valueOf(registro.getIda()),
				String.valueOf(registro.getIdo()),
				String.valueOf(registro.getId().getZona()),
				String.valueOf(registro.getId().getNumInicial()),
				String.valueOf(registro.getNumFinal()),
				String.valueOf(registro.getModalidad()),
				String.valueOf(registro.getTotalNumeroProvista()),
				String.valueOf(registro.getTotalNumeroActivo()),
				String.valueOf(registro.getTotalNumeroInactivo()),
				String.valueOf(registro.getTotalNumeroInterno()),
				String.valueOf(registro.getTotalNumeroPortada()),
				String.valueOf(registro.getTotalNumeroRecuperacion()),
				String.valueOf(registro.getTotalNumeroTelefonia()),
				String.valueOf(registro.getTotalNumeroUtilizado()),
				String.valueOf(registro.getTotalNumeroNoUtilizado())
		};
		
		
		
	}
	
	
    
    
}
