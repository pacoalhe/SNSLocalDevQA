package mx.ift.sns.negocio.cauto;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.negocio.utils.TipoFET;
import mx.ift.sns.negocio.utils.UsoFET;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Sheet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ValidacionesAutomaticas {
    /** Constante del log de la clase */
    private static final Logger LOGGER = LoggerFactory.getLogger(ValidacionesAutomaticas.class);

    public boolean validarCeldaTipoNumerico(Cell celda) {
        try {
            if ((celda.getCellType() == 3)) {
                return true;
            } else {
                celda.getNumericCellValue();
            }
        } catch (IllegalStateException e) {
            return true;
        } catch (NullPointerException e) {
            return true;
        }
        return false;
    }

    /**
     * Usar validaCelNumOTextConNumero
     * @param celda
     * @return
     */
    @Deprecated
    public boolean validarCeldaTipoNumericoOTipoStringNumerico(Cell celda) {
        try {
            if ((celda.getCellType() == Cell.CELL_TYPE_BLANK)) {
                return true;
            } else if (celda.getCellType() == Cell.CELL_TYPE_NUMERIC)  {
                return false;
            } else if (celda.getCellType() == Cell.CELL_TYPE_STRING) {

            	//Lo transformamos para ver si es numero, si tira excepción no pasa
            	Integer valorNumero = Integer.valueOf(celda.getStringCellValue());

            	//Convertimos la celda a numero para que la siga manejando normal
            	celda.setCellValue(valorNumero);
            	celda.setCellType(Cell.CELL_TYPE_NUMERIC);

            	LOGGER.debug("" + celda.getNumericCellValue());
            }
        } catch (Exception e) {
            return true;
        }
        return false;
    }

    /**
     *
     * @param celdaB7
     * @return false - valid, true - invalid
     */
    public boolean validarCeldaTipoFecha(Cell celdaB7) {

    	SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    	dateFormat.setLenient(false); // Esto hace que el formato sea estricto
    	
        try {


        	if (celdaB7.getCellType() == Cell.CELL_TYPE_STRING || celdaB7.getCellType() == Cell.CELL_TYPE_NUMERIC) {
                DataFormatter formatter = new DataFormatter();
                String dateString = null;
                if (celdaB7.getCellType() == Cell.CELL_TYPE_NUMERIC){
                    dateString = formatter.formatCellValue(celdaB7);
                }else{
                    dateString = celdaB7.getStringCellValue();
                }
                Pattern pattern = Pattern.compile("^(0[1-9]|[12]\\d|3[01])[\\/](0[1-9]|1[0-2])[\\/](19|20)\\d{2}$");

                if (!pattern.matcher(dateString).matches())
                    return true;

                dateFormat.parse(dateString);
        		//Actualizamos la fecha
                Date fecha = dateFormat.parse(dateString);
                double valorNumerico = DateUtil.getExcelDate(fecha);
                celdaB7.setCellValue(valorNumerico);
        		celdaB7.setCellType(Cell.CELL_TYPE_NUMERIC);
        		return false;
        	}

            if (celdaB7.getCellType() == Cell.CELL_TYPE_FORMULA
            || celdaB7.getCellType() == Cell.CELL_TYPE_BLANK
            || celdaB7.getCellType() == Cell.CELL_TYPE_BOOLEAN) {
                return true;
            }
            
            celdaB7.getDateCellValue();

        } catch (IllegalStateException | NullPointerException | ParseException e) {
            LOGGER.error(e.getMessage());
            return true;
        }

        return false;
    }

    /**
     * Valida el formato del FET
     * @param celdaC7
     * @return true - invalido, false - valido
     */
    public boolean validarCeldaFET(Cell celdaC7) {

        try {
            Pattern patternCodigoFET = Pattern.compile("^(FET|FER)\\d{6}(AU|PE|CO)-\\d{6}$");
            if (!patternCodigoFET.matcher(celdaC7.getStringCellValue()).matches()){
                return true;
            }
        } catch (IllegalStateException | NullPointerException e) {
            LOGGER.error(e.getMessage());
            return true;
        }
        return false;
    }

    
    public boolean validarValorEntre2y9(Cell celdaBx) {
        try {
            if(celdaBx.getNumericCellValue()%1!=0){
                return true;
            }
            if (celdaBx.getNumericCellValue() <= 9 && celdaBx.getNumericCellValue() >= 2) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return true;
        }

    }

    public boolean validarValorEntre1y3(Cell celdaCx) {
        try{
            if(celdaCx.getNumericCellValue()%1!=0){
                return true;
            }
            if (celdaCx.getNumericCellValue() <= 3 && celdaCx.getNumericCellValue() >= 1) {
                return false;
            }
            return true;
        }catch (Exception e){
            return true;
        }
    }

    public boolean validarValorTipoCPSN(Cell celda) {
        if (celda.getNumericCellValue() == 1) {
            return false;
        } else if (celda.getNumericCellValue() == 8) {
            return false;
        } else if (celda.getNumericCellValue() == 128) {
            return false;
        }
        return true;
    }
//Inicio -Metodo para validar si termina en 000 o en 999
    public boolean validarValorTerminaEn000o999(Cell celdaDx) {
        try {
            if (celdaDx == null) return true;
     
            String valorStr ="";
     
            if (celdaDx.getCellType() == Cell.CELL_TYPE_NUMERIC) {
                // Forzamos a formatear sin notación científica
                BigDecimal bd = new BigDecimal(celdaDx.getNumericCellValue());
                valorStr = bd.toPlainString();
            } else if (celdaDx.getCellType() == Cell.CELL_TYPE_STRING) {
                valorStr = celdaDx.getStringCellValue().trim();
            } else {
                return true;
            }
     
            if (valorStr.length() != 10 || !valorStr.matches("\\d+")) {
                return true; // No tiene 10 dígitos numéricos
            }
     
            long valor = Long.parseLong(valorStr);
            long ultimosTres = valor % 1000;
     
            return !(ultimosTres == 0 || ultimosTres == 999);
        } catch (Exception e) {
            return true;
        }
    }
//Fin -Metodo para validar si termina en 000 o en 999
    
    public boolean validarValorMultiploMil(Cell celdaDx) {
        try {

            if (!esNumericoEntero(celdaDx)) {
                return true;
            }

            if (((int) celdaDx.getNumericCellValue()) % 1000 == 0) {
                return false;
            }
            return true;
        } catch (IllegalStateException | NullPointerException | ArithmeticException e) {
            return true;
        }

    }
    public boolean validarValorMultiploMil10Digitos(Integer nInicialFinal) {
        try {
            if (!esNumericoEnteroNumero(nInicialFinal)) {
                return true;
            }
            // Excluir negativos
            if (nInicialFinal < 0) {
                return true;
            }
            
            // Convertir a String de 4 dígitos (rellena con 0s a la izquierda)
            String numStr = String.format("%04d", nInicialFinal);
            
            // Verificar condiciones
            return numStr.endsWith("000") ||   // Termina en 000
                   numStr.endsWith("999") ||   // Termina en 999
                   numStr.equals("0999");     // Es exactamente 0999
        } catch (IllegalStateException | NullPointerException | ArithmeticException e) {
            return true;
        }
    }
    
    public boolean esNumericoEnteroNumero(Integer nInicialFinal){
        return nInicialFinal == (int) nInicialFinal;
    }

    public boolean validarValorMismoDato(Cell celdaEx, Cell celdaFx) {
        try {
            if ((int) celdaEx.getNumericCellValue() == (int) celdaFx.getNumericCellValue())
                return true;
            else
                return false;

        } catch (NullPointerException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean validarValorMismaZona(int zonaO, int zonaI) {
        try {
            if (zonaO == zonaI)
                return true;
            else
                return false;

        } catch (NullPointerException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean validarLongitud14Digitos(Cell celda) {
        try {
            String numero = String.valueOf((int) celda.getNumericCellValue());
            if (numero.length() == 14) {
                return false;
            } else {
                return true;
            }
        } catch (IllegalStateException e) {
            return true;
        } catch (NullPointerException e) {
            return true;
        }
    }

    public boolean validarLongitud10Digitos(Cell celda) {
        try {
            String numero = String.valueOf((long) celda.getNumericCellValue());
            if (numero.length() == 10) {
                return false;
            } else {
                return true;
            }
        } catch (IllegalStateException e) {
            return true;
        } catch (NullPointerException e) {
            return true;
        }
    }
    
    public boolean validarLongitudMaximo9Digitos(Cell celda) {
        try {
            String numero = String.valueOf((int) celda.getNumericCellValue());
            if (numero.length() <= 9) {
                return false;
            } else {
                return true;
            }
        } catch (IllegalStateException e) {
            return true;
        } catch (NullPointerException e) {
            return true;
        }
    }

    public boolean validarLongitud3Digitos(Cell celda) {
        try {
            String numero = String.valueOf((int) celda.getNumericCellValue());
            if (numero.length() == 3) {
                return false;
            } else {
                return true;
            }
        } catch (IllegalStateException e) {
            return true;
        } catch (NullPointerException e) {
            return true;
        }
    }

    public String validarIDOorIDA(Cell celda, String valor) {
        try{
            String aux = celda.getStringCellValue();
            if (Objects.isNull(aux))
                return  null;

            if (!aux.equals(valor))
                return null;

            return aux;
        }catch (Exception e){
            LOGGER.error(e.getMessage());
            return null;
        }
    }

    public boolean validarValorSioNo(Cell celda) {

        try {
            String siOno = celda.getStringCellValue();
            if (siOno.equalsIgnoreCase("si") || siOno.equalsIgnoreCase("no")) {
                return false;
            }
             return true;
        } catch (IllegalStateException | NullPointerException e) {
            return true;
        }

    }

    public boolean validarValorAcepto(Cell celda) {
        try {
            String acepto = celda.getStringCellValue();
            if (acepto.trim().equalsIgnoreCase("ACEPTO")) {
                return false;
            } else {
                return true;
            }
        } catch (IllegalStateException e) {
            return true;
        } catch (NullPointerException e) {
            return true;
        }
    }

    public boolean validarValorNombreHoja1(Sheet hoja1) {
        try {
            String nombreCompleto = hoja1.getSheetName();
            String nombreEformato = nombreCompleto.substring(0, 8);
            if (nombreEformato.equals("eFormato")) {
                return false;
            } else {
                return true;
            }
        } catch (IllegalStateException e) {
            return true;
        } catch (NullPointerException e) {
            return true;
        } catch (StringIndexOutOfBoundsException e) {
            return true;
        }
    }

    public boolean validarValorNombreHoja2(Sheet hoja2) {
        try {
            String nombreCompleto = hoja2.getSheetName();
            if (nombreCompleto.equals("Tabla_Numeración")) {
                return false;
            } else {
                return true;
            }
        } catch (IllegalStateException e) {
            return true;
        } catch (NullPointerException e) {
            return true;
        }
    }

    /**
     * Método que permite validar si una celda es tipo texto pero contiene datos solo numéricos
     * @return regresa verdadero si es texto y solo tiene números, del lo contrario regresa falso
     */
    public boolean validaCeldaTipoTextoConSoloNumericos(Cell celda) {
    	try{
    		String datos = celda.getStringCellValue();
    		if (datos.matches("[0-9]*")) {
    			return true;
    		}else {
    			return false;
    		}
    	}catch(Exception e) {
    		return false;	
    	}
    }
    
	public boolean validaCelNumOTextConNumero(Cell celda) {
		if(celda.toString().isEmpty()) {
			return false;
		}
		if(this.validarSiCeldaEsTipoNumerico(celda) || this.validaCeldaTipoTextoConSoloNumericos(celda)){
				return true;
		}else {
			return false;
		}
	}
    
	public boolean validaCelDateOTextConFecha(Cell celda) {
		if(this.validarSiCeldaEsTipoFecha(celda) || this.validaCeldaTipoTextoConFecha(celda)){
				return true;
		}else {
			return false;
		}
	}
    
	
    /**
    * Método que permite validar si una celda es tipo texto pero contiene el formato de fecha
    * @return regresa verdadero si es texto y tiene el formato, del lo contrario regresa falso
    */
   public boolean validaCeldaTipoTextoConFecha(Cell celda) {
	   SimpleDateFormat formatter = new SimpleDateFormat("ddMMyyyyHHmmss");
       try {
    	   String datos = celda.getStringCellValue();
           formatter.parse(datos);
           return true;
       } catch (ParseException e) {
    	   return false;
       }
   }
    
    public boolean verificarCeldasVacias(Cell celda1, Cell celda2, Cell celda3) {
        try {
            if (celda1.getCellType() != Cell.CELL_TYPE_BLANK) {
                try {
                    if (celda2.getCellType() == Cell.CELL_TYPE_BLANK && celda3.getCellType() == Cell.CELL_TYPE_BLANK) {
                        return false;
                    } else {
                        return true;
                    }
                } catch (NullPointerException e) {
                    return false;
                }
            } else {
                return false;
            }
        } catch (NullPointerException e) {
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Método que permite validar si una celda contiene datos o está vacía
     * @return regresa true cuando tiene datos regresa false cuando está vacía
     */
    public boolean validaCeldaConDatos(Cell celda) {
        try {
            if (celda.getCellType() != Cell.CELL_TYPE_BLANK) {
            	if (celda.getCellType() == Cell.CELL_TYPE_STRING){
            		String dataCell= celda.getStringCellValue();
            		if (dataCell.isEmpty()) {
            			return false;
            		}else {
            			return true;
            		}
            	}else {
            		return true;
            	}
            } else {
                return false;
            }
        } catch (NullPointerException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }
    /**
     * Método que permite saber si la celda tiene una estructura FET096544CO-510328
     * @param celdaC7 
     * @return regresa true si tiene estructura de FET y false si no lo es
     */
    public boolean validarSiEsFET(Cell celdaC7) {
        try {
            if ((celdaC7.getCellType() != Cell.CELL_TYPE_STRING)) {
                return false;
            } else {
            	//revisa la longitud
                String valorFET = celdaC7.getStringCellValue();
                int i = 0;
               
                if (valorFET.length() == 18) {
                    i++;
                }
                //revisa las tres primeras letras
                if (valorFET.startsWith("FET")) {
                	i++;
                }
                //revisa si tiene el guión
                if (valorFET.contains("-")) {
                	i++;
                }
                if (i<3) {
                	return false;
                }else {
                	return true;
                }
            }
        } catch (IllegalStateException e) {
            return false;

        } catch (NullPointerException e) {
            return false;
        }
    }

    /**
     * Método que permite validar si se tiene una celda numérica
     * @param celda contiene la celda tomada del formato
     * @return regresa un booleano true.- cuando es numérica false.- cuando no lo es
     */
    public boolean validarSiCeldaEsTipoNumerico(Cell celda) {

        if ((celda.getCellType() == Cell.CELL_TYPE_NUMERIC)) {
            double valor = celda.getNumericCellValue();
            return  (valor == Math.floor(valor));
        } else {
            try {
                double valor = celda.getNumericCellValue();
                return (valor == Math.floor(valor));
            } catch (Exception e) {
                return false;
            }
        }

    }

    /**
     * Método que permite validar si se tiene una celda con fecha
     * @param celda contiene la celda tomada del formato
     * @return regresa un boleano true.- cuando es tipo fecha false.- cuando no lo es
     */
    public boolean validarSiCeldaEsTipoFecha(Cell celda) {
        boolean fechaValida = false;
        try {
        	
        	if (celda.getCellType() == 1) {
        		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            	dateFormat.setLenient(false); // Esto hace que el formato sea estricto
        		dateFormat.parse(celda.getStringCellValue().toString());
        		
        		
        		//Actualizamos la fecha
        		String fechaStr = celda.getStringCellValue();
                Date fecha = dateFormat.parse(fechaStr);
                double valorNumerico = DateUtil.getExcelDate(fecha);
                celda.setCellValue(valorNumerico);
                celda.setCellType(Cell.CELL_TYPE_NUMERIC);
        		return true;
        	}

            DataFormatter dataFormatter = new DataFormatter();
            dataFormatter.formatCellValue(celda);
            celda.getDateCellValue();
            fechaValida = true;

        } catch (IllegalStateException e) {
            fechaValida = false;
        } catch (NullPointerException e) {
            fechaValida = false;
        } catch (ParseException e) {
        	fechaValida = false;
		}
        return fechaValida;
    }

    /**
     * Método que permite validar si se tiene una celda de tamaño 3
     * @param celda contiene la celda tomada del formato
     * @return regresa un boleano true.- cuando es tipo fecha false.- cuando no lo es
     */
    public boolean validarSiLongitud3Digitos(Cell celda) {
        try {
            LOGGER.debug("validamos la siguiente celda:" + celda.getStringCellValue());
            String numero = String.valueOf(celda.getStringCellValue());

            if (numero.length() == 3) {
                return true;
            } else {
                return false;
            }
        } catch (IllegalStateException e) {
            return false;
        } catch (NullPointerException e) {
            return false;
        }
    }

    /**
     * Método que permite validar tres celdas, para indicar si la fila continúa o ya no tiene datos
     * @param celda a validar
     * @param celda a validar
     * @param celda a validar
     * @return regresa true cuando las celdas están vacías
     */
    public boolean verificarSiTresCeldasEstanVacias(Cell celda1, Cell celda2, Cell celda3) {
            if (celda1 == null && celda2 == null && celda3 == null) {
                return true;
            } else if (celda1 == null && celda2 == null) {
            	return true;
            }else if (celda3 == null && celda2 == null) {
            	return true; 
            }else if(celda1 == null && celda3 == null){
            	return true;
            }else {
            	if (celda1.getCellType() == Cell.CELL_TYPE_BLANK && 
            			celda2.getCellType() == Cell.CELL_TYPE_BLANK && 
            			celda3.getCellType() == Cell.CELL_TYPE_BLANK) {
            		return true;
            	}else {
            		return false;    
            	}
            }
       
    }

    /**
     * Método que permite validar el nombre de la pestaña 1
     * @param hoja de excel
     * @return true cuando si cumple con el formato, false cuando tiene otro nombre
     */
    public boolean validarNombreHoja1(Sheet hoja1) {
        try {
            String nombrePestania = hoja1.getSheetName();
            if (nombrePestania != null) {
                if (nombrePestania.equalsIgnoreCase("eFormato")) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }
    

    /**
     * Método que permite validar el nombre de la pestaña 1
     * @param hoja de excel
     * @return true cuando si cumple con el formato, false cuando tiene otro nombre
     */
    public boolean validarNombreHoja3(Sheet hoja3) {
        try {
            String nombrePestania = hoja3.getSheetName();
            if (nombrePestania != null) {
                if (nombrePestania.equalsIgnoreCase("Tabla_NNG_Integrar")) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    public boolean validaCeldaFecha(Cell celda) {
        boolean fechaValida = false;
        Locale localeES = new Locale("es", "ES");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", localeES);

        if (celda.toString() != null) {
            try {
                Calendar cal = Calendar.getInstance();
                cal.setTime(sdf.parse(celda.toString()));
                int anio = cal.get(Calendar.YEAR);
                int mes = cal.get(Calendar.MONTH) + 1;
                int dia = cal.get(Calendar.DAY_OF_MONTH);

                sdf.setLenient(false);
                sdf.parse(dia + "/" + mes + "/" + anio);
                LOGGER.debug("Fecha: " + sdf.parse(dia + "/" + mes + "/" + anio));
                fechaValida = true;
            } catch (ParseException e) {
                e.printStackTrace();
                fechaValida = false;
            }
        }

        return fechaValida;
    }

    public boolean validaAceptoNoAcepto(Cell celda) {
        boolean aceptoValue = false;
        try {
            String acepto = celda.getStringCellValue();
            if (acepto.trim().equalsIgnoreCase("ACEPTO")) {
                aceptoValue = true;
            } else if (acepto.trim().equalsIgnoreCase("NO ACEPTO")) {
                aceptoValue = true;
            }
        } catch (IllegalStateException e) {
            aceptoValue = false;
        }

        return aceptoValue;
    }
    
    public boolean validaCeldaNombreProveedor(Cell celda) {
        boolean nombreValido = false;
        try {
            Pattern pattern = Pattern.compile("^[A-Z0-9]+[A-Z0-9\\s\\,\\.\\&]+[A-Z0-9\\s\\.]$");
            String nombreProveedor = celda.getStringCellValue();
            if (nombreProveedor != null && !nombreProveedor.trim().isEmpty() && pattern.matcher(celda.getStringCellValue()).matches()) {
            	nombreValido = true;
            } else {
            	nombreValido = false;
            }
        } catch (Exception e) {
        	nombreValido = false;
        }

        return nombreValido;
    }

    public boolean validaCeldaNumeroOficio(Cell celda) {
        boolean nombreValido = false;
        try {
          Pattern pattern = Pattern.compile("^[A-Z0-9/-]+$");
            String nombreProveedor = celda.getStringCellValue();
            if (nombreProveedor != null && !nombreProveedor.trim().isEmpty() && pattern.matcher(celda.getStringCellValue()).matches()) {
                nombreValido = true;
            } else {
                nombreValido = false;
            }
        } catch (Exception e) {
            nombreValido = false;
        }

        return nombreValido;
    }

    public int validaTipoNumeracion(Cell celda) {
		  try {
			  String cadenaTipoNum = celda.getStringCellValue();
	          if (cadenaTipoNum.trim().equalsIgnoreCase("NUMERACION NO GEOGRAFICA")) {
	        	  return 2;
	          }else if (cadenaTipoNum.trim().equalsIgnoreCase("NUMERACION NACIONAL")) {
	        	  return 1;
	          }else {
	        	  return 0;
	          }
	      	}catch (Exception e) {
	            return 0;
	        }
	  }

      public boolean  validaSINull(Cell celda){
          try {
              if (Objects.isNull(celda))
                return true;

              if (celda.getCellType() == Cell.CELL_TYPE_STRING){
                  if (Objects.isNull(celda.getStringCellValue()))
                      return true;

                  if (celda.getStringCellValue().trim().isEmpty())
                      return true;
              }

              if (celda.getCellType() == Cell.CELL_TYPE_BLANK)
                  return true;

              if (celda.getCellType() == Cell.CELL_TYPE_NUMERIC && celda.getNumericCellValue() == 0)
                      return true;


          }catch (Exception e) {
              return true;
          }
          return false;
      }

      public boolean  validaSINullCero(Cell celda){
          try {
              if (Objects.isNull(celda))
                return true;

              if (celda.getCellType() == Cell.CELL_TYPE_STRING){
                  if (Objects.isNull(celda.getStringCellValue()))
                      return true;

                  if (celda.getStringCellValue().trim().isEmpty())
                      return true;
              }

              if (celda.getCellType() == Cell.CELL_TYPE_BLANK)
                  return true;



          }catch (Exception e) {
              return true;
          }
          return false;
      }

    /**
     * Metodo para limpiar los acentos
     * @param texto
     * @return
     */
      public String clearString(String texto){
          return StringUtils.stripAccents(texto);
      }

    /**
     * Valida si una lista de string tiene datos duplicados
     * @param values
     * @return
     */
    public boolean tieneDuplicados(List<String> values) {
          Set<String> uniqueList = new HashSet<>(values);
          return uniqueList.size() < values.size();
    }

    /**
     * Valida si el valor existe en la lista
     * @param values, value
     * @return
     */
    public boolean existValorInList(List<String> values, String value) {
        for(String valueList: values){
            if (valueList.equals(value))
                return true;
        }
        return false;
    }

    /**
     * Valida si un IDO, IDA o IDD, tiene formato de 3 digitros con ceros a la izquierda
     * @param celda
     * @param numeroCeros
     * @return
     */
    public boolean validaFormatoNumericoConCeros(Cell celda, int numeroCeros) {
        boolean valorValido = true;
		try {
			String idoIdaIdd;
			
			DataFormatter formatter = new DataFormatter();

			if (celda.getCellType() == Cell.CELL_TYPE_NUMERIC) {

				idoIdaIdd=formatter.formatCellValue(celda);
               
				
			} else {
				idoIdaIdd = celda.getStringCellValue();
			}
			Pattern pattern = Pattern.compile(String.format("^\\d{%d}$", numeroCeros));
			if(idoIdaIdd == null || idoIdaIdd.trim().isEmpty()) {
				return false;
			}
			if (!pattern.matcher(idoIdaIdd).matches()) {
				valorValido = false;
			}
		} catch (IllegalStateException e) {
			valorValido = false;
		}

        return valorValido;
    }


    /**
     * Valida si un string tiene acentos
     * @param cadena
     * @return
     */
    public boolean tieneAcentos(String cadena) {
        String regex = "[áéíóúÁÉÍÓÚ]";

        // Comprobamos si la cadena contiene algún carácter con acento
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(cadena);

        return matcher.find();
    }

    /**
     * Valida si la cadena tiene algun caracter en minusculas
     * @param cadena
     * @return
     */
    public boolean tieneMinusculas(String cadena) {
        // Expresión regular que busca caracteres en minúsculas (a-z)
        String regex = "[a-z]";

        // Comprobamos si la cadena contiene alguna letra minúscula
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(cadena);

        return matcher.find(); // Devuelve true si se encuentra alguna minúscula
    }


    /**
     * Valida si tiene comas un string
     * @param celda
     * @return
     */
    public boolean tieneComas( Cell celda) {
        boolean tieneComas = false;
        try {
            Pattern pattern = Pattern.compile("[\\,]");
            Matcher matcher = pattern.matcher(celda.getStringCellValue());
            tieneComas = matcher.find();
        } catch (IllegalStateException e) {
            tieneComas = false;
        }

        return tieneComas;
    }

    /**
     * valida si es un numero entero
     * @param cell
     * @return
     */
    public boolean esNumericoEntero(Cell cell){
        return cell.getNumericCellValue() == (int) cell.getNumericCellValue();
    }

    /**
     * Valida si una cadena es alfanumerica
     * @param cadena
     * @return
     */
    public boolean esAlfanumerico(String cadena) {
        return cadena != null && cadena.matches("^[a-zA-Z0-9]+$");
    }
    
    public boolean esAlfanumericoNumerosYletras(String cadena) {
        return cadena != null && cadena.matches("[a-zA-Z0-9\\s]*");
    }
    
    public boolean esAlfanumericoNumerosslash(String cadena) {
        return cadena != null && cadena.matches("^[a-zA-Z0-9/]+$");
    }
    
    public boolean validarLetras(String texto) { 
    	if (texto.matches("[a-zA-Z]+")) 
    	{ 
    		return true; 
    	} else { 
    		return false; 
    	} 
    }

    /**
     * Valida que el nombre del proveedor tenga una nomenclarura de solo letras mayusculas y sin acentos.
     */
    public boolean validarLetrasNombre(Cell texto) {
    	texto.setCellType(Cell.CELL_TYPE_STRING);		 
   	    String regex = "^[A-Z0-9\\p{Punct} ]+$";
        return texto.getStringCellValue().trim().matches(regex); 
    }
    
    
    /**
     * En el formato 3131, el FET debe tener la nomenlcatura de 18 digitos pero siempre debe tener la palabra CO.
     */
    public boolean validarFET3131(Cell numero) {     	    	
    	// Expresión regular que valida la nomenclatura FET y que contenga la palabra CO.
          String regex =  "^^FET\\d{6}CO-\\d{6}$";
          return  numero.getStringCellValue().matches(regex);      
    }
    
    public String quitarEspacios(Cell celda) {
    	  DataFormatter formatter = new DataFormatter();
  	      String dato = formatter.formatCellValue(celda);
  	      dato = dato.replaceAll("^[\\p{Z}\\s]+|[\\p{Z}\\s]+$", "");
  	      return dato;
    }
    
    /**
     * Valida que el CPSI del formato sea un numero binario de 14 letras
     */
    public boolean validarNumeroBinario(Cell numero) {     	    	
    	// Expresión regular que valida solo 0s y 1s con longitud exacta de 14 caracteres.
    	  DataFormatter formatter = new DataFormatter();
    	    String dato = formatter.formatCellValue(numero);
    	    dato = dato.replaceAll("^[\\p{Z}\\s]+|[\\p{Z}\\s]+$", "");
    	    
    	    String regex = "^[01]{14}$";
    	    boolean match = dato.matches(regex);
    	    System.out.println("Match con regex: " + match);
    	    
    	    return match;  
    }
    
    /**Metodo que valida que el dato sea solo de 3 digitos */
    public boolean validarLongitudDigitos(Cell cell) {
    	DataFormatter formatter = new DataFormatter();
		String dato = formatter.formatCellValue(cell).trim();
		return dato.length() == 3;
    }
  
	public boolean validaValorBinario(String texto) {
		return texto.matches("^[0,1]+$");
	}

    public boolean tipoProveedorCorrecto(String fet, CatalogoCodigosPst codigosPst){
        boolean tipoProveedorCorrecto=false;
        String tProveedor=fet.substring(9,11);
        if (tProveedor.equals("CO") && codigosPst.getTipo() != null && codigosPst.getUso() != null && codigosPst.getTipoConcesion() != null &&
                ((codigosPst.getTipo().equals("CONCESION") && codigosPst.getUso().equals("COMERCIAL") && (codigosPst.getTipoConcesion().equals("CONCESION ÚNICA")
                        || codigosPst.getTipoConcesion().equals("RED PÚBLICA DE TELECOMUNICACIONES") || codigosPst.getTipoConcesion().equals("USO COMERCIAL") || codigosPst.getTipoConcesion().equals("RED MAYORISTA")))
                        || (codigosPst.getTipo().equals("CONCESION") && (codigosPst.getUso().equals("PUBLICO") || codigosPst.getUso().equals("SOCIAL")) && (codigosPst.getTipoConcesion().equals("CONCESION ÚNICA"))))) {
            tipoProveedorCorrecto = true;
        } else if ( codigosPst.getTipo() != null && (codigosPst.getUso() == null || codigosPst.getUso().isEmpty()) && codigosPst.getTipoConcesion() != null) {
            if (tProveedor.equals("PE")  && codigosPst.getTipo().equals("PERMISO") && codigosPst.getTipoConcesion().equals("COMERCIALIZADORA")) {
                tipoProveedorCorrecto = true;
            }
            if (tProveedor.equals("AU")  && codigosPst.getTipo().equals("AUTORIZACIÓN") && codigosPst.getTipoConcesion().equals("COMERCIALIZADORA")) {
                tipoProveedorCorrecto = true;
            }
        }
        return tipoProveedorCorrecto;
    }
    
    public  String quitarAcentos(String cadena) {
        if (cadena == null) {
            return null;
        }
        return Normalizer.normalize(cadena, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    /**
     * Compara dos cadenas ignorando acentos
     * @param str1 Primera cadena
     * @param str2 Segunda cadena
     * @return true si las cadenas son iguales ignorando acentos
     */
    public  boolean equalsIgnorandoAcentos(String str1, String str2) {
        // Comparación rápida de referencias
        if (str1 == str2) {
            return true;
        }
        
        // Manejo de nulos
        if (str1 == null || str2 == null) {
            return false;
        }
        
        // Comparación exacta primero (optimización)
        if (str1.equals(str2)) {
            return true;
        }
        
        // Comparación ignorando acentos
        return quitarAcentos(str1).equals(quitarAcentos(str2));
    }


 
}
