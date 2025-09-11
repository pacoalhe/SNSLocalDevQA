package mx.ift.sns.negocio.cauto;

import java.io.InputStream;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.Properties;

import org.apache.poi.ss.usermodel.Cell;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.negocio.formatos.ErroresFormato;


/**
 * Clase que permite manejar los mensajes de error que se mostrarán al usuario
 * dependiendo de la lógica del negocio y del comportamiento del sistema
 * 
 * @author Mayra Victoria
 * @since 13 de julio de 2023
 * @version 2.0
 */
public class UserErrorManager implements Serializable, UserErrorConstants {
	
	/** Serialización. */
	private static final long serialVersionUID = -8921061296938570375L;
    
    /** Constante del log de la clase */
    private static final Logger LOGGER = LoggerFactory.getLogger(UserErrorManager.class);
    
    /** Posiciones de las COLUMNAS */
 	private static final int COLUMNA_A = 0;
 	private static final int COLUMNA_B = 1;
 	private static final int COLUMNA_C = 2;
 	private static final int COLUMNA_D = 3;
 	private static final int COLUMNA_E = 4;
 	private static final int COLUMNA_F = 5;
 	private static final int COLUMNA_G = 6;
 	private static final int COLUMNA_H = 7;
 	private static final int COLUMNA_I = 8;
 	private static final int COLUMNA_J = 9;
 	
 	private static final List<String> columnas = new LinkedList<String>();
 	
 	static {
 		columnas.add("A");
 		columnas.add("B");
 		columnas.add("C");
 		columnas.add("D");
 		columnas.add("E");
 		columnas.add("F");
 		columnas.add("G");
 		columnas.add("H");
 		columnas.add("I");
 		columnas.add("J");
 	}
    
	
    /***
     * Método que permite identificar el error  y genera mensaje para el usuario
     * @param identificador único del error
     * @param permite conocer el tipo de error a lanzar
     * @param contiene el dato relacionado con el error
     * @param contiene la ubicación relacionada con el error
     * 
     * @return regresa el objeto de tipo error para agregarlo a la lista de errores
     */
	private ErroresFormato buscaError(int codigoError,int tipoError, String datoDeError, String posCelda) {
		
		ErroresFormato userError = new ErroresFormato();
		Properties prop = new Properties();
		try {
			ClassLoader loader = Thread.currentThread().getContextClassLoader();           
			InputStream stream = loader.getResourceAsStream("/negocio_messages.properties");
			prop.load(stream);	
		}catch(Exception e) {
			LOGGER.error("Error al iniciar la el manejador de errores");
		}		
		if(tipoError == TIPO_ERROR_NEGOCIO) {
			//Errores de negocio
			switch (codigoError) {
				case 201:
					userError.setError(prop.getProperty("errormanager.nng.nombre.con.ido.ida"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.con.ido.ida")+datoDeError+posCelda);
					break;
				case 202:
					userError.setError(prop.getProperty("errormanager.nng.nombre.sin.ido.ida"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.sin.ido.ida")+datoDeError+posCelda);
					break;
				case 203:
					userError.setError(prop.getProperty("errormanager.nng.nombre.incoherente"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.incoherente")+datoDeError+posCelda);
					break;
				case ERROR_CELDA_SIN_DATOS:
					userError.setError(prop.getProperty("errormanager.nng.nombre.celda.vacia"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.celda.vacia")+datoDeError+posCelda);
					break;
				case 205:
					userError.setError(prop.getProperty("errormanager.nng.nombre.mas.celdas"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.mas.celdas")+datoDeError+posCelda);
					break;
				case 206:
					userError.setError(prop.getProperty("errormanager.nng.nombre.formato.celdas"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.formato.celdas")+datoDeError+posCelda);
					break;
				case ERROR_NUMERACION_INEXISTENTE:
					userError.setError(prop.getProperty("errormanager.cir.nombre.tipo.numeracion"));
					userError.setDescripcion(prop.getProperty("errormanager.cir.descripcion.tipo.numeracion")+datoDeError+posCelda);
					break;
				case 208:
					userError.setError(prop.getProperty("errormanager.cir.nombre.tipo.nng.especifica"));
					userError.setDescripcion(prop.getProperty("errormanager.cir.descripcion.tipo.nng.especifica")+datoDeError+posCelda);
					break;
				case 209:
					userError.setError(prop.getProperty("errormanager.cir.nombre.tipo.nng.bloque"));
					userError.setDescripcion(prop.getProperty("errormanager.cir.descripcion.tipo.nng.bloque")+datoDeError+posCelda);
					break;
				case 210:
					userError.setError(prop.getProperty("errormanager.nng.nombre.rango.asignado"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.rango.asignado")+datoDeError+posCelda);
					break;
				case 211:
					userError.setError(prop.getProperty("errormanager.nng.nombre.manifestacion"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.manifestacion")+datoDeError+posCelda);
					break;
				default:
					userError.setError(prop.getProperty("errormanager.nng.nombre.inesperado"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.inesperado")+datoDeError+posCelda);
					break;
			}
			
		}else if(tipoError == TIPO_ERROR_FORMATO){
			//Errores de formato
			switch (codigoError) {
				case ERROR_NOMBRE_HOJA_UNO:
					userError.setError(prop.getProperty("errormanager.nng.nombre.nombre.pestania"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.nombre.pestania")+datoDeError+posCelda);
					break;
				case ERROR_CELDA_NO_NUMERICA:
					userError.setError(prop.getProperty("errormanager.nng.nombre.celda.numerica"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.celda.numerica"));
					break;
				case 102:
					userError.setError(prop.getProperty("errormanager.nng.nombre.longitud.celda"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.longitud.celda")+datoDeError+posCelda);
					break;
				case ERROR_FORMATO_FECHA:
					userError.setError(prop.getProperty("errormanager.nng.nombre.fecha.solicitud"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.fecha.solicitud"));
					break;
				case ERROR_FORMATO_FET:
					userError.setError(prop.getProperty("errormanager.nng.nombre.fet"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.fet")+datoDeError+posCelda);
					break;
				case ERROR_FORMATO_INVALIDO:
					userError.setError(prop.getProperty("errormanager.nng.nombre.formato.invalido"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.formato.invalido")+datoDeError+posCelda);
					break;
				case 105:
					userError.setError(prop.getProperty("errormanager.pst.nombre.en.blanco"));
					userError.setDescripcion(prop.getProperty("errormanager.pst.descripcion.no.blanco")+datoDeError+posCelda);
					break;
				case 106:
					userError.setError(prop.getProperty("errormanager.nng.nombre.clave.no.igual"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.clave.no.igual")+datoDeError+posCelda);
					break;
				case 107:
					userError.setError(prop.getProperty("errormanager.nng.nombre.sna.no.igual"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.sna.no.igual")+datoDeError+posCelda);
					break;
				case 108:
					userError.setError(prop.getProperty("errormanager.nng.nombre.longitudIdo.invalida"));
					userError.setDescripcion("La celda " + posCelda + "  de la primera hoja debe de tener un valor num\u00e9rico a 3 d\u00edgitos");
					break;
				case 109:
					userError.setError(prop.getProperty("errormanager.nng.nombre.existen.datos"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.existen.datos")+datoDeError+posCelda);
					break;
				case 110:
					userError.setError(prop.getProperty("errormanager.nng.nombre.cpsi.vacio"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.cpsi.vacio")+datoDeError+posCelda);
					break;
				case 111:
					userError.setError(prop.getProperty("errormanager.nng.nombre.numero.binario"));
					userError.setDescripcion(posCelda + " debe tener un formato de 1 y 0, y una longitud de 14 d\u00edgitos");
					break;
				case 112:
					userError.setError(prop.getProperty("errormanager.nng.nombre.manifestacion"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.manifestacion")+datoDeError+posCelda);
					break;
				case 113:
					userError.setError(prop.getProperty("errormanager.nng.nombre.numerogeografico.invalido"));
					userError.setDescripcion(posCelda + " debe tener una longitud de 10 d\u00edgitos");
					break;
				case 114:
					userError.setError(prop.getProperty("errormanager.nng.nombre.hoja.vacia"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.hoja.vacia")+datoDeError+posCelda);
					break;
				case 115:
					userError.setError(prop.getProperty("errormanager.nng.nombre.fet.valido"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.fet.valido"));
					break;
				case 116:
					userError.setError(prop.getProperty("errormanager.nng.descripcion.codigo.inexistente"));
					userError.setDescripcion("El c\u00f3digo " + posCelda + " solicitado para liberaci\u00f3n no se encuentra registrada en el sistema, favor de validar la informaci\u00f3n");
					break;
				case 117:
					userError.setError("C\u00f3digo no pertenece al proveedor");
					userError.setDescripcion("El c\u00f3digo " + posCelda + "  solicitado para liberaci\u00f3n no se encuentra asignado al proveedor capturado en el formato, favor de validar");
					break;	
				case 118:
					userError.setError(prop.getProperty("errormanager.nng.nombre.numeracion.noencontrada"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.numeracion.noencontrada")+datoDeError+posCelda);
					break;
				case 119:
					userError.setError(prop.getProperty("errormanager.nng.nombre.foliove.invalido"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.foliove.invalido"));
					break;	
				case 120:
					userError.setError(prop.getProperty("errormanager.nng.nombre.nombreformato.erroneo"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.nombreformato.erroneo")+datoDeError+posCelda);
					break;
				case 121:
					userError.setError(prop.getProperty("errormanager.nng.nombre.celdaA.vacia"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.celdaA.vacia")+datoDeError+posCelda);
					break;
				case 122:
					userError.setError(prop.getProperty("errormanager.nng.nombre.fechaCancelacion.vacia"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.fechaCancelacion.vacia")+datoDeError+posCelda);
					break;
				case 123:
					userError.setError(prop.getProperty("errormanager.nng.nombre.dato.nonumerico"));
					userError.setDescripcion(prop.getProperty("La celda " + posCelda + " de la hoja 2  debe ser num\u00e9rico"));
					break;
				case 124:
					userError.setError(prop.getProperty("errormanager.nng.nombre.fetCo.valido"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.fet.valido"));
					break;
				case 125:
					userError.setError(prop.getProperty("errormanager.nng.nombre.proveedor.inexistente"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.proveedor.inexistente"));
					break;
				case 126:
					userError.setError("C\u00f3digo de Red M\u00f3vil sin valor num\u00e9rico");
					userError.setDescripcion(posCelda + " debe ser num\u00e9rico");
					break;
				case 127:
					userError.setError("C\u00f3digo de Red M\u00f3vil sin longitud de 3 d\u00edgitos");
					userError.setDescripcion(posCelda + " debe tener una longitud de 3 d\u00edgitos");
					break;
				case 128:
					userError.setError(prop.getProperty("errormanager.nng.nombre.numeroconsecutivo.incorrecto"));
					userError.setDescripcion(posCelda + " no es correcto");
					break;
				case 129:
					userError.setError(prop.getProperty("errormanager.nng.nombre.proveedorFet.inexistente"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.proveedorFet.inexistente")+ "");
					break;
				case 130:
					userError.setError(prop.getProperty("errormanager.nng.nombre.HojaNumGeo.vacia"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.HojaNumGeo.vacia")+ "");
					break;
				case 131:
					userError.setError(prop.getProperty("errormanager.nng.nombre.indice.vacio"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.indice.vacio")+ "");
					break;
				case 132:
					userError.setError(prop.getProperty("errormanager.nng.nombre.consecutivo.invalido"));
					userError.setDescripcion(posCelda +  " debe ser num\u00e9rico");
					break;
				case 133:
					userError.setError("Sin fecha de cancelaci\u00f3n");
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.celdaB.vacia"));
					break;
				case 134:
					userError.setError(prop.getProperty("errormanager.nng.nombre.fechaCancelacion.invalida"));
				    userError.setDescripcion("La celda B debe tener un valor tipo fecha dd/mm/yyyy");
					break;
				case 135:
					userError.setError(prop.getProperty("errormanager.nng.nombre.dato.nonumerico"));
					userError.setDescripcion("La celda " + posCelda + " debe ser num\u00e9rico");
					break;	
				case 136:
					userError.setError("Estatus de numeraci\u00f3n");
					userError.setDescripcion(posCelda + ", favor de validar la informaci\u00f3n");
					break;	
				case 137:
					userError.setError(prop.getProperty("errormanager.nng.nombre.proveedor.nocorresponde"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.proveedor.nocorresponde"));
					break;	
				case 138:
					userError.setError(prop.getProperty("errormanager.nng.nombre.numeracion.noencontrada"));
					userError.setDescripcion("La numeraci\u00f3n de la fila " + posCelda + " solicitada para cancelaci\u00f3n/liberaci\u00f3n no se encuentra registrada en el sistema o no est\u00e1 asignada \n para el proveedor, favor de validar la informaci\u00f3n");
					break;	
				case 140:
					userError.setError(prop.getProperty("errormanager.nng.nombre.manifestacion"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.manifestacion3125"));
					break;
				case 141:
					userError.setError(prop.getProperty("errormanager.nng.nombre.proveedor.incorrecto"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.proveedor.incorrecto"));
					break;	
				default:
					userError.setError(prop.getProperty("errormanager.nng.nombre.formato.inesperado"));
					userError.setDescripcion(prop.getProperty(prop.getProperty("errormanager.cir.descripcion.tipo.numeracion")+datoDeError+posCelda));
					break;
			}
			
		}else if (tipoError == TIPO_ERROR_BASE) {
			//Errores de base de datos
			switch (codigoError) {
				case ERROR_NO_EXISTE_PROVEEDOR:
					userError.setError(prop.getProperty("errormanager.nng.nombre.proveedor"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.proveedor")+datoDeError+posCelda);
					break;
				case 52:
					userError.setError(prop.getProperty("errormanager.nng.nombre.serie"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.serie")+datoDeError+posCelda);
					break;
				case 53:
					userError.setError(prop.getProperty("errormanager.nng.nombre.clave.servicio"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.clave.servicio")+datoDeError+posCelda);
					break;
				case 54:
					userError.setError(prop.getProperty("errormanager.nng.nombre.guardado"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.guardado")+datoDeError+posCelda);
					break;
				case 55:
					userError.setError(prop.getProperty("errormanager.nng.nombre.no.existe"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.no.existe")+datoDeError+posCelda);
					break;
				case 56:
					userError.setError(prop.getProperty("errormanager.nng.nombre.representante"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.representante")+datoDeError+posCelda);
					break;
				case 57:
					userError.setError(prop.getProperty("errormanager.nng.nombre.numero.no.disponible"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.numero.no.disponible")+datoDeError+posCelda);
					break;
				case ERROR_IDO_EFORMATO_INCORRECTO:
					userError.setError(prop.getProperty("errormanager.proveedor.ido.nombre.no.existe"));
					userError.setDescripcion(prop.getProperty("errormanager.proveedor.ido.descripcion.no.existe")+datoDeError+posCelda);
					break;
				case 59:
					userError.setError(prop.getProperty("errormanager.mnc.nombre.no.existe"));
					userError.setDescripcion("El C\u00f3digo de Red M\u00f3vil " + posCelda +  " solicitada para devoluci\u00f3n/liberaci\u00f3n no se encuentra registrado en el sistema o no est\u00e1 asignado para el proveedor, favor de validar la informaci\u00f3n");
					break;
				case 60: //TODO este es igualito al 58
					userError.setError(prop.getProperty("errormanager.nng.nombre.proveedor.ido.noexiste"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.proveedor.ido.noexiste"));
					break;
				case 62:
					userError.setError(prop.getProperty("errormanager.nng.nombre.rango.no.existe"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.rango.no.existe")+datoDeError+posCelda);
					break;
				default:
					userError.setError(prop.getProperty("errormanager.nng.nombre.otro.base"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.otro.base")+datoDeError+posCelda);
					break;
			}
			
		}else if (tipoError == TIPO_ERROR_JAVA) {
			//Errores de java
			switch (codigoError) {
				case 1:
					userError.setError(prop.getProperty("errormanager.nng.nombre.formato"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.formato")+datoDeError+posCelda);
					break;
				case 2:
					userError.setError(prop.getProperty("errormanager.nng.nombre.procesamiento"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.procesamiento")+datoDeError+posCelda);
					break;
				case ERROR_INESPERADO:
					userError.setError(prop.getProperty("errormanager.nng.nombre.inesperado"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.inesperado")+datoDeError+posCelda);
					break;
				default:
					userError.setError(prop.getProperty("errormanager.nng.nombre.inesperado"));
					userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.inesperado")+datoDeError+posCelda);
					break;
			}
		}else {
			//otro error
			userError.setError(prop.getProperty("errormanager.nng.nombre.inesperado"));
			userError.setDescripcion(prop.getProperty("errormanager.nng.descripcion.inesperado")+datoDeError+posCelda);
		}
		return userError;
	}
	
	
	/**
	 * Método que permite el cálculo de la celda para mostrar mensaje de error al usuario
	 * 
	 * @param contiene la celda a eevaluar
	 * @return regresa la fila y columna de la celda evaluada en una cadena
	 */
	public String posicionCelda(Cell celda) {
		
		int fila = celda.getRowIndex();
		int columna  = celda.getColumnIndex();
		switch(columna) 
		{			
		case (COLUMNA_A): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_A);
		case (COLUMNA_B): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_B);
		case (COLUMNA_C): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_C);
		case (COLUMNA_D): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_D);
		case (COLUMNA_E): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_E);
		case (COLUMNA_F): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_F);
		case (COLUMNA_G): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_G);
		case (COLUMNA_H): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_H);
		case (COLUMNA_I): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_I);
		case (COLUMNA_J): return " Fila "+(fila+1)+" Columna "+columnas.get(COLUMNA_J);
		default: return " Fila "+fila+" Columna "+columna+1;
		}
		
	}
	
	
	
	/**
	 * Método que permite el cálculo de la celda para mostrar mensaje de error al usuario
	 * 
	 * @param contiene la celda a eevaluar
	 * @return regresa la fila y columna de la celda evaluada en una cadena
	 */
	public String posicionCeldaMensajes(Cell celda, int index) {
		
		int hoja = index + 1;
		int fila = celda.getRowIndex();
		int columna  = celda.getColumnIndex();
		switch(columna) 
		
		{	
		case (COLUMNA_A): return "La celda " +columnas.get(COLUMNA_A)  + (fila+1)  + " de la hoja "  +  hoja;
		case (COLUMNA_B): return "La celda " +columnas.get(COLUMNA_B) + (fila+1) +  " de la hoja "  +  hoja;
		case (COLUMNA_C): return "La celda " +columnas.get(COLUMNA_C) + (fila+1) +  " de la hoja "  +  hoja;
		default: return "La celda  " +columnas.get(COLUMNA_A) + (fila+1) +" de la hoja "  +  hoja;
		}
	}

	
	
	/**
	 * Método que permite el cálculo de la celda para mostrar mensaje de error al usuario
	 * 
	 * @param contiene la celda a eevaluar
	 * @return regresa la fila y columna de la celda evaluada en una cadena
	 */
	public String posicionFilaMensajes(Cell celda, int index) {
		
		int hoja = index + 1;
		int fila = celda.getRowIndex();
		int columna  = celda.getColumnIndex();
		switch(columna) 
		
		{	
		case (COLUMNA_B): return " de la fila " + (fila+1) + " de la hoja "+ hoja ;
		default:  return " de la fila " + (fila+1) + " de la hoja "+ hoja;
		}
	}
	
	
	public String posicionFilaRangoCodigo(Cell celda, int index, String estatus) {
		
		int hoja = index + 1;
		int fila = celda.getRowIndex();
		int columna  = celda.getColumnIndex();
		switch(columna) 
		
		{	
		case (COLUMNA_C): return "La numeraci\u00f3n de la fila " + (fila + 1) + " de la hoja " + hoja  + " se encuentra en un estatus " + estatus;
		default:  return "La numeraci\u00f3n de la fila " + (fila + 1) + " de la hoja " + hoja  + " se encuentra en un estatus " + estatus;
		}
	}
	
	/**
	 * Método que apoya a la clasificación de errores y los sagrega a la lista del
	 * catálogo
	 * 
	 * @param catalogoErrores - Lista con los objetos con la información del error
	 * @param numError - Contiene el identificador del error para poder indicar la el mensaje al usuario
	 * @param tipoError - Contiene el tipo de error para poder indicar si va a consola no.
	 * @param textoAdicional - Permite agregar texto que pueda ayudar a la solvencia del error
	 * @param posCelda - Indica fila y columna para ubicación del error
	 */
	public void agregaError(List<ErroresFormato> catalogoErrores,int numError, int tipoError, String textoAdicional, String posCelda) {
		
		ErroresFormato errorE = this.buscaError(numError, tipoError, textoAdicional, posCelda);
		catalogoErrores.add(errorE);
		LOGGER.error("Se agregó el error num:" + numError + " tipo de error:" + tipoError + " posCelda:"+posCelda+" dato: " + textoAdicional + " error: "+ errorE.getError() + ":");
	}
}
