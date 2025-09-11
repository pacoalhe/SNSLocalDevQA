package mx.ift.sns.web.backend.ng.reporteUtilizacion.numerosNacionales;

import java.math.BigDecimal;
import java.math.RoundingMode;

import mx.ift.sns.modelo.ng.ReporteErrorUtilH3101NN;
import mx.ift.sns.modelo.ng.ReporteUtilH3101NN;
import mx.ift.sns.modelo.ng.ReportesUtilSolicitud;

public class ReporteAnalisisNn {

    private static final Object[] reporteAnalisis = new Object[] { 
    		"Año",
    		"Bimestre",
    		"PST", 
    		"IDO/IDA",
    		"IDO",
    		"Zona",
    		"Numeración Inicial",
    		"Numeración Final",
    		"Modalidad",
    		"Total de Numeración Asignada",
    		"Total de Numeración Activa",
    		"Total de Numeración portada",
    		"Total de Numeración provista",
    		"Total de Numeración en periodo de recuperación",
    		"Total de Numeración utilizada",
    		"Total de Numeración no utilizada",
    		"Porcentaje de Numeración utilizada"

    };
    
    private static final Object[] reporteAnalisisError = new Object[] { 
    		"Año",
    		"Descripción Error",
    		"Bimestre",
    		//"PST", 
    		"IDO/IDA", 
    		"Clave",
    		"Total de Numeración Asignada",
    		"Total de Numeración Activa",
    		"Total de Numeración portada a otros PST",
    		"Total de Numeración provista a otros PST",
    		"Total de Numeración en periodo de recuperación",
    		"Total de Numeración utilizada",
    		"Total de Numeración no utilizada",
    		"Porcentaje de Numeración utilizada"

    };
    
    private Object[] valoresReporteAnalisis;
    
   	public static Object[] getReporteanalisis() {
   		return reporteAnalisis;
   	}

   	public Object[] getValoresReporteAnalisis() {
   		return valoresReporteAnalisis;
   	}
   	
   	//public Object[] setValoresReporteAnalisis(ReportesUtilSolicitud registro) {
   	public Object[] setValoresReporteAnalisis(ReporteUtilH3101NN registro) {
		return new Object[] { 
				registro.getId().getAnio(), 
				String.valueOf(registro.getId().getBimestre()), 
				registro.getProveedorSolicitante().getNombre(), 
				String.valueOf(registro.getIda()),
				String.valueOf(registro.getIdo()),
				String.valueOf(registro.getId().getZona()),
				String.valueOf(registro.getId().getNumInicial()),
				String.valueOf(registro.getNumFinal()),
				String.valueOf(registro.getModalidad()),
				String.valueOf(registro.getTotalNumeroAsignado()),
				String.valueOf(registro.getTotalNumeroActivo()),
				String.valueOf(registro.getTotalNumeroPortada()),
				String.valueOf(registro.getTotalNumeroProvista()),
				String.valueOf(registro.getTotalNumeroRecuperacion()),
				//String.valueOf(registro.getTotalNumeracionTelefonia()),
				String.valueOf(registro.getTotalNumeroUtilizado()),
				String.valueOf(registro.getTotalNumeroNoUtilizado()),
				String.valueOf((registro.getTotalNumeroUtilizado().divide(registro.getTotalNumeroAsignado(),2, RoundingMode.HALF_UP)
						                                         .multiply(BigDecimal.valueOf(100))))

		};
   	}
   	
    private Object[] valoresReporteAnalisisError;
    
   	public static Object[] getReporteanalisisError() {
   		return reporteAnalisisError;
   	}

   	public Object[] getValoresReporteAnalisisError() {
   		return valoresReporteAnalisisError;
   	}
   	
   	//public Object[] setValoresReporteAnalisis(ReportesUtilSolicitud registro) {
   	public Object[] setValoresReporteAnalisisError(ReporteErrorUtilH3101NN registro) {
		return new Object[] { 
				registro.getAnio(),
				"",//String.valueOf(registro.getErrorReporteUtil().getDescripcion()),
				String.valueOf(registro.getBimestre()), 
				//registro.getProveedorSolicitante().getNombre(), 
				String.valueOf(registro.getIda()),
				String.valueOf(registro.getZona()),
				String.valueOf(registro.getTotalNumeroAsignado()),
				String.valueOf(registro.getTotalNumeroActivo()),
				String.valueOf(registro.getTotalNumeroPortada()),
				String.valueOf(registro.getTotalNumeroProvista()),
				String.valueOf(registro.getTotalNumeroRecuperacion()),
				//String.valueOf(registro.getTotalNumeracionTelefonia()),
				String.valueOf(registro.getTotalNumeroUtilizado()),
				String.valueOf(registro.getTotalNumeroNoUtilizado()),
		};
   	}
    
   	
}
