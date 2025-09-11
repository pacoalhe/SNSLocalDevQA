package mx.ift.sns.negocio.cauto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;

import mx.ift.sns.negocio.formatos.ErroresFormato;

/**
 *  Clase que implementa todas las operaciones con IDO o IDA 
 *  para poder validarlos, consultarlos o manejo de dichos datos 
 * @author Mayra Victoria
 * @version 1.0
 * @since 27/07/2023
 *
 */

public class ValidacionesIdoIda implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = 5014175857427122088L;

	//variable para manejo de errores al usuario
	UserErrorManager msjsError = new UserErrorManager();
	
	// Constantes para cálculo de negocio de IDO o IDA
	private static final int VAL_IDO = 1;
	private static final int VAL_IDA = 2;
	private static final int VAL_IOA = 3;
	private static final int SIN_VAL = 0;
	
		
	// Constantes de posiciones de columnas para IDO o IDA
	private static final int CELDA_E = 4;
	private static final int CELDA_F = 5;
	private static final int CELDA_G = 6;
	private static final int CELDA_H = 7;
	
	ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();

		
	/**
	 * Método que permite agregar un error en la lista de errores cuando IDO o IDA estén mal llenados
	 * en el formato
	 * 
	 * @param contiene el número de columna donde está validando
	 * @return regresa verdadero cuando está corrrectamente lleno el formato, de lo contrario regresa falso
	 */
	public boolean agregaErrorIdoIdaArchivo(int j, int idoIda,  Sheet primerHoja, int fila, List<ErroresFormato> catalogoErrores) {	
		
		//Revisa si tiene los 4 campos llenos  o si no tienen ninguno y si está por validar dichas celdas 
		if ((idoIda == VAL_IOA || idoIda == SIN_VAL) && (j == CELDA_E || j == CELDA_G)) {			
			//tiene los 4 campos llenos o vacíos y está posicionado en dichas celdas 
			
			if (idoIda == VAL_IOA) {
			
				//Se identificó que están llenas las 4 celdas y agrega el error
				msjsError.agregaError(catalogoErrores,201,1,"solo debe tener IDO o IDA, no ambos, revise los datos ubicados en", 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_E)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_F)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_G)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_H))
					  	); 
			} else {
				
				//Se identificó que están vacías las 4 celdas y agrega el error
				msjsError.agregaError(catalogoErrores,202,1,"Falta valor en las celdas IDO o IDA revise las siguientes celdas: ",
						 msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_E)) + 
						 msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_F)) + 
						 msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_G)) + 
						 msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_H))
					  );
			}
			return false;
		} else if (idoIda == VAL_IDO || idoIda == VAL_IDA) {
			//tiene  solo 2 campos llenos IDO o IDA o está posicionado en otras celdas a validar
			
			if (idoIda == VAL_IDO && (j == 6 || j == 7)) {						
				return false;
			} else if (idoIda == VAL_IDA && (j == 4 || j == 5)) {
				return false;
			}
			
			return true;
		}else {
			// El ido o Ida tienen datos incoherentes
			msjsError.agregaError(catalogoErrores,203,1,"Problemas en las celdas IDO, IDA y concesionario de red, revise las siguientes celdas", 
					 msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_E)) + 
					 msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_F)) + 
					 msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_G)) + 
					 msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_H))
				  ); 
			return false;
		}
	}
	
	// Llena IDO e IDA que se encuentran en el formato 
	public ArrayList<Integer> validaIDOoIDA(int idoIda,  Sheet primerHoja, int fila, List<ErroresFormato> catalogoErrores) {
		
		ArrayList<Integer> valores= new ArrayList<>();
		
		if (idoIda == VAL_IDO) {
			Cell celdaE = primerHoja.getRow(fila).getCell(CELDA_E);
			Cell celdaF = primerHoja.getRow(fila).getCell(CELDA_F);
			celdaE.setCellType(Cell.CELL_TYPE_STRING);
			celdaF.setCellType(Cell.CELL_TYPE_STRING);
			valores.add(0, Integer.valueOf(celdaE.getStringCellValue()));
			valores.add(1, 0);
			valores.add(2, Integer.valueOf(celdaF.getStringCellValue()));
		}else if(idoIda == VAL_IDA){
			Cell celdaG = primerHoja.getRow(fila).getCell(CELDA_G);
			Cell celdaH = primerHoja.getRow(fila).getCell(CELDA_H);
			celdaG.setCellType(Cell.CELL_TYPE_STRING);
			celdaH.setCellType(Cell.CELL_TYPE_STRING);
			valores.add(0, 0);
			valores.add(1, Integer.valueOf(celdaG.getStringCellValue()));
			valores.add(2, Integer.valueOf(celdaH.getStringCellValue()));
		}else{ 
			if(idoIda == VAL_IOA) {				
				msjsError.agregaError(catalogoErrores,201,1,"solo debe tener IDO o IDA, no ambos, revise los datos ubicados en", 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_E)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_F)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_G)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_H))); 
  
			}else if(idoIda == SIN_VAL){
				msjsError.agregaError(catalogoErrores,202,1,"Falta valor en las celdas IDO o IDA revise las siguientes celdas: ",
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_E)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_F)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_G)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_H)));
			}else {				
				msjsError.agregaError(catalogoErrores,203,1,"Problemas en las celdas IDO, IDA y concesionario de red, revise las siguientes celdas", 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_E)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_F)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_G)) + 
						msjsError.posicionCelda(primerHoja.getRow(fila).getCell(CELDA_H))); 
			}
		} 
		return valores;
	}
	
	/**
	 * Método que permite validar si tenemos IDO o IDA
	 * @param ido.- contiene el valor de la celda IDO en el formato
	 * @param ida.- contiene el valor de la celda IDA en el formato
	 * @param cdrIdo.- contiene el valor de la celda del concesionario de red de IDO en el formato
	 * @param cdrIda.- contiene el valor de la celda del concesionario de red IDA en el formato
	 * @return regresa un número dependiendo de si tiene ido, ida, ambos o ninguno
	 * 0- no tiene ninguno de los dos datos
	 * 1- tiene ido y cdrIdo
	 * 2- tiene ida y cdrIda
	 * 3- tiene ambos
	 */
	public int tieneIDOoIDA(Cell ido, Cell ida, Cell cdrIdo, Cell cdrIda) {
		int idoIda =0;
		
		if((validaciones.validaCeldaConDatos(ido) && validaciones.validaCeldaConDatos(cdrIdo)) && (validaciones.validaCeldaConDatos(ida) && validaciones.validaCeldaConDatos(cdrIda))) {
			//error por tener ambos datos
			idoIda = 3;
		}else if((!validaciones.validaCeldaConDatos(ido) && !validaciones.validaCeldaConDatos(cdrIdo)) && (!validaciones.validaCeldaConDatos(ida) && !validaciones.validaCeldaConDatos(cdrIda))) {
			//error por no tener ningun dato
			idoIda = 0;
		}else if(validaciones.validaCeldaConDatos(ido) && validaciones.validaCeldaConDatos(cdrIdo)){
			//se tiene ido
			idoIda = 1;
		}else if (validaciones.validaCeldaConDatos(ida) && validaciones.validaCeldaConDatos(cdrIda)) {
			//se tiene ida
			idoIda = 2;
		}else {
			//error por no tener datos coherentes
			idoIda=4;
		}
        return idoIda;
	}
	

	/**
	 * Método que permite saber si tienes ido o ida*
	 */
	public int validaCeldasCodigoPST(Cell ido,  Cell cdrIdo, Cell ida, Cell cdrIda) {
		if (validaciones.validaCeldaConDatos(ido) && validaciones.validaCeldaConDatos(cdrIdo)) {
			return 1;
		}else if(validaciones.validaCeldaConDatos(ida) && validaciones.validaCeldaConDatos(cdrIda)) {
			return 2;
		}
		return 0;
	}
		
}
