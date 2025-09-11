package mx.ift.sns.negocio.cauto.formatos;

import java.io.FileInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.dao.cpsn.ICodigoCPSNDao;
import mx.ift.sns.modelo.cauto.CargaAutoEntity;
import mx.ift.sns.modelo.cidn.CatalogoCodigosPst;
import mx.ift.sns.modelo.cpsn.CodigoCPSN;
import mx.ift.sns.modelo.cpsn.LiberacionSolicitadaCpsn;
import mx.ift.sns.modelo.cpsn.NumeracionAsignadaCpsn;
import mx.ift.sns.modelo.cpsn.SolicitudLiberacionCpsn;
import mx.ift.sns.modelo.cpsn.TipoBloqueCPSN;
import mx.ift.sns.modelo.pst.Proveedor;
import mx.ift.sns.modelo.solicitud.ClasificacionArchivistica;
import mx.ift.sns.modelo.solicitud.EstadoLiberacionSolicitada;
import mx.ift.sns.negocio.cauto.ISolicitudService;
import mx.ift.sns.negocio.cauto.ValidacionesAutomaticas;
import mx.ift.sns.negocio.cidn.IAsignacionCodIdnService;
import mx.ift.sns.negocio.cpsn.ICodigoCPSNFacade;
import mx.ift.sns.negocio.formatos.ErroresFormato;
import mx.ift.sns.negocio.formatos.FormatoDTO;
import mx.ift.sns.negocio.psts.IProveedoresService;

/**
 * Clase que contiene la lógica para el procesamiento del formato H3126 que
 * pertenece a la liberación de códigos de puntos de señalización NACIONALES
 * (CPSN)
 * 
 * @author Roberto Shirásago Domínguez
 *
 */
@Named
public class EFormatoH3128 implements Serializable {

	/** Número serializable de la clase */
	private static final long serialVersionUID = -3265507236303556144L;

	/** Constante del log de la clase */
	private static final Logger LOGGER = LoggerFactory.getLogger(EFormatoH3128.class);

	/** Código del formato de liberación de CPSN */
	private static final String CODIGO_FORMATO = "H3128";

	/** Posiciones de las columnas */
	private static final int COLUMNA_A = 0;
	private static final int COLUMNA_B = 1;
	private static final int COLUMNA_C = 2;
	private static final int COLUMNA_D = 3;
	private static final int COLUMNA_E = 4;
	private static final int COLUMNA_F = 5;

	/** Otras constantes */
	private static final int NUMERO_HOJA_2 = 2;
	private static final int NUMERO_HOJA_3 = 3;

	@EJB(name = "ProveedoresService")
	private IProveedoresService proveedoresService;

	/** Servicio de CPSN. */
	@EJB(mappedName = "CodigoCPSNFacade")
	private ICodigoCPSNFacade cpsnFacade;

	/** Servicio de Códigos Nacionales. */
	@Inject
	private ICodigoCPSNDao codigoCPSNDao;

	@EJB(name = "AsignacionCodigosPstService")
	private IAsignacionCodIdnService asigacionesService;

	@EJB(name = "SolicitudesArchivosService")
	private ISolicitudService solArchService;

	/**
	 * Método para procesar el formato
	 * 
	 * @param file:        el archivo como tal
	 * @param idSolicitud: identificador del registro de la solicitud
	 * @return List<CatalogoErroresEntity>: Lista con errores generados
	 * @throws Exception: Excepcion en caso de haber algun error inesperado
	 */
	public FormatoDTO procesarFormato(FileInputStream file, CargaAutoEntity carga) throws Exception {

		LOGGER.info("Inicio del procesamiento del eFormato " + CODIGO_FORMATO);

		List<ErroresFormato> catalogoErrores = new ArrayList<ErroresFormato>();
		ValidacionesAutomaticas validaciones = new ValidacionesAutomaticas();
		Workbook archivo = new XSSFWorkbook(file);
		Proveedor proveedor = null;
		Sheet primerHoja = null;
		Sheet segundaHoja = null;
		Sheet terceraHoja = null;
		FormatoDTO H3128 = new FormatoDTO();
		H3128.setFormato(CODIGO_FORMATO);
		int ultimaFilaConDatosHoja2 = 0;
		int ultimaFilaConDatosHoja3 = 0;
		List<CatalogoCodigosPst> codigosPSTByFet = new ArrayList<>();

		try {

			// 1.- Se valida la infomación que se encuentra en el archivo

			// ************************************************* PRIMERA HOJA
			// *************************************************/
			/** El nombre de la primera hoja debe de ser eFormato */
			primerHoja = archivo.getSheetAt(0);
			if (validaciones.validarValorNombreHoja1(primerHoja) || !(primerHoja.getSheetName().equals("eFormato"))) {
				ErroresFormato errorNombreHoja = new ErroresFormato();
				errorNombreHoja.setError("Nombre del formato erróneo");
				errorNombreHoja.setDescripcion("La primera hoja del archivo tiene un nombre diferente a 'eFormato'");
				catalogoErrores.add(errorNombreHoja);
			}

			/** la celda A7 debe de tener un valor numerico **/
			Cell celdaA7 = primerHoja.getRow(6).getCell(COLUMNA_A);
			if (tieneDato(celdaA7)) {
				if (validaciones.validarCeldaTipoNumerico(celdaA7)) {
					ErroresFormato errorA7 = new ErroresFormato();
					errorA7.setError("Folio ventanilla sin valor numérico");
					errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
					catalogoErrores.add(errorA7);
				}

				BigDecimal folioVeAux = new BigDecimal(celdaA7.toString());
				if (solArchService.existSolByFolioVEAndDiferentSolicitud(folioVeAux, carga.getSolicitud().getId())) {
					ErroresFormato error = new ErroresFormato();
					error.setError("El Folio ventanilla ya existe");
					error.setDescripcion(String.format("El folio de ventanilla %s de la hoja %s ya existe en trámite",
							folioVeAux.intValue(), "eFormato"));
					catalogoErrores.add(error);
				}

			} else {
				ErroresFormato errorA7 = new ErroresFormato();
				errorA7.setError("Folio ventanilla sin valor numérico");
				errorA7.setDescripcion("La celda A7 de la primera hoja debe tener un valor numérico");
				catalogoErrores.add(errorA7);
			}

			/** la celda B7 debe de tener un valor de tipo fecha **/
			Cell celdaB7 = primerHoja.getRow(6).getCell(COLUMNA_B);
			if (tieneDato(celdaB7)) {
				if (validaciones.validarCeldaTipoFecha(celdaB7)) {
					ErroresFormato errorB7 = new ErroresFormato();
					errorB7.setError("Fecha solicitud sin valor tipo fecha");
					errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/aaaa");
					catalogoErrores.add(errorB7);
				}
			} else {
				ErroresFormato errorB7 = new ErroresFormato();
				errorB7.setError("Fecha solicitud sin valor tipo fecha");
				errorB7.setDescripcion("La celda B7 de la primera hoja debe tener un valor tipo fecha dd/mm/aaaa");
				catalogoErrores.add(errorB7);
			}

			/** la celda C7 debe de tener un valor de tipo FORMATO **/
			Cell celdaC7 = primerHoja.getRow(6).getCell(COLUMNA_C);
			if (tieneDato(celdaC7)) {
				celdaC7.setCellType(Cell.CELL_TYPE_STRING);
				if (validarCeldaFET(celdaC7)) {
					ErroresFormato errorProveedorTipo = new ErroresFormato();
					errorProveedorTipo.setError("Proveedor incorrecto");
					errorProveedorTipo.setDescripcion("El tipo de proveedor debe ser CO (Concesionario)");
					catalogoErrores.add(errorProveedorTipo);
				}
				if (celdaC7.getStringCellValue().length() != 18) {
					ErroresFormato errorC7 = new ErroresFormato();
					errorC7.setError("Folio expediente sin valor tipo XXX######CO-######");
					errorC7.setDescripcion(
							"La celda C7 de la primera hoja no cumple con el formato de dato específico");
					catalogoErrores.add(errorC7);
				} else {
					// validamos que se un consecionsario
					String[] FET = celdaC7.toString().trim().split("-");
					int posLast = FET[0].length();
					String tipoProveedor = FET[0].substring(posLast - 2);
					
					proveedor = proveedoresService.getProveedorByFET(celdaC7.toString());

					codigosPSTByFet = asigacionesService.getCodigoByFet(proveedor == null ? "" : proveedor.getFet());

					if (codigosPSTByFet.isEmpty()) {
						ErroresFormato errorD7 = new ErroresFormato();
						errorD7.setError("Tipo de Proveedor no corresponde");
						errorD7.setDescripcion(
								"La celda C7 de la primera hoja no corresponde al Tipo de Proveedor registrado en el sistema, favor de verificar");
						catalogoErrores.add(errorD7);
					}

					if (tipoProveedor.equals("CO")) {						
						if (proveedor == null) {
							ErroresFormato errorProveedor = new ErroresFormato();
							errorProveedor.setError("Proveedor inexistente");
							errorProveedor.setDescripcion(
									"No se encontro el proveedor (celda C7) con el FET proporcionado, verifique la información");
							catalogoErrores.add(errorProveedor);
						}

					}

				}
			} else {
				ErroresFormato errorC7 = new ErroresFormato();
				errorC7.setError("Folio expediente sin valor tipo XXX######CO-######");
				errorC7.setDescripcion("La celda C7 de la primera hoja no cumple con el formato de dato específico");
				catalogoErrores.add(errorC7);
			}

			/** la celda D7 debe estan en la base de datos **/
			Cell celdaD7 = primerHoja.getRow(6).getCell(COLUMNA_D);
			if (tieneDato(celdaD7)) {
				if (!validaciones.validaCeldaNombreProveedor(celdaD7)) {
					ErroresFormato errorD7 = new ErroresFormato();
					errorD7.setError("Nombre del proveedor incorrecto");
					errorD7.setDescripcion(
							"No se encontró el nombre del proveedor o no cumple con el formato requerido (celda D7)");
					catalogoErrores.add(errorD7);
				}
			} else {
				ErroresFormato errorD7 = new ErroresFormato();
				errorD7.setError("Nombre del proveedor incorrecto");
				errorD7.setDescripcion(
						"No se encontró el nombre del proveedor o no cumple con el formato requerido (celda D7)");
				catalogoErrores.add(errorD7);
			}

			/** la celda E7 debe de tener un valor numerico **/
			Cell celdaE7 = primerHoja.getRow(6).getCell(COLUMNA_E);
			if (tieneDato(celdaE7)) {
				DataFormatter formatter = new DataFormatter();
				String idoIda = formatter.formatCellValue(celdaE7).trim();

				if (idoIda.length() == 3) {

					if (!idoIda.matches("\\d{3}")) {
						ErroresFormato errorD7 = new ErroresFormato();
						errorD7.setError("Código del proveedor sin valor numérico");
						errorD7.setDescripcion(
								"La celda E7 de la primera hoja debe tener un valor numérico a 3 dígitos ");
						catalogoErrores.add(errorD7);
					} else {
						codigosPSTByFet = asigacionesService
								.getCodigoByFet(proveedor == null ? "" : proveedor.getFet());

						boolean codigoValido = Optional.ofNullable(codigosPSTByFet).orElse(Collections.emptyList())
								.stream().map(CatalogoCodigosPst::getCodigo).filter(Objects::nonNull)
								.map(Object::toString).anyMatch(idoIda::equals);

						if (!codigoValido) {

							ErroresFormato errorE7 = new ErroresFormato();
							errorE7.setError("IDO/IDD diferente al del proveedor registrado en el sistema");
							errorE7.setDescripcion(
									"El código de la celda E7 del archivo no corresponde con el que está registrado este proveedor");
							catalogoErrores.add(errorE7);
						}

						
					}

				} else {
					ErroresFormato errorE7 = new ErroresFormato();
					errorE7.setError("Código del proveedor sin valor numérico");
					errorE7.setDescripcion("La celda E7 de la primera hoja debe tener un valor numérico a 3 dígitos");
					catalogoErrores.add(errorE7);
				}
			} else {
				ErroresFormato errorE7 = new ErroresFormato();
				errorE7.setError("Código del proveedor sin valor numérico");
				errorE7.setDescripcion("La celda E7 de la primera hoja debe tener un valor numérico a 3 dígitos");
				catalogoErrores.add(errorE7);
			}

			/** La celda F7 debe tener un valor ACEPTO **/
			Cell celdaF7 = primerHoja.getRow(6).getCell(COLUMNA_F);
			if (tieneDato(celdaF7)) {

				DataFormatter formatter = new DataFormatter();
				String valor = formatter.formatCellValue(celdaF7).trim();

				if (!valor.equals("ACEPTO")) {

					ErroresFormato errorF7 = new ErroresFormato();
					errorF7.setError("Celda sin valor 'ACEPTO'");
					errorF7.setDescripcion("La celda F7 de la primera hoja debe tener el valor ACEPTO");
					catalogoErrores.add(errorF7);
				}
			} else {
				ErroresFormato errorF7 = new ErroresFormato();
				errorF7.setError("Celda sin valor 'ACEPTO'");
				errorF7.setDescripcion("La celda F7 de la primera hoja debe tener el valor ACEPTO");
				catalogoErrores.add(errorF7);
			}

			/**
			 * Validamos que solo tenga informacion una de las hojas
			 */

			if (hojaTieneInformacion(archivo.getSheetAt(1)) && hojaTieneInformacion(archivo.getSheetAt(2))) {

				ErroresFormato error = new ErroresFormato();

				error.setError("Error en formato");
				error.setDescripcion("Error en llenado de eFormato");
				catalogoErrores.add(error);
				archivo.close();
				H3128.setErrores(catalogoErrores);

				return H3128;

			} else if (!hojaTieneInformacion(archivo.getSheetAt(1)) && !hojaTieneInformacion(archivo.getSheetAt(2))) {
				ErroresFormato error = new ErroresFormato();

				error.setError("Error en formato");
				error.setDescripcion("El eFormato se encuentra vacio");
				catalogoErrores.add(error);
				archivo.close();
				H3128.setErrores(catalogoErrores);

				return H3128;
			}

			// ************************************************* SEGUNDA HOJA
			// *************************************************/
			segundaHoja = archivo.getSheetAt(1);

			if (hojaTieneInformacion(segundaHoja)) {
				int indiceFilaInicio = 2;

				for (int indiceFila = 2; indiceFila < segundaHoja.getLastRowNum(); indiceFila++) {

					int numeroEsperado = indiceFila - indiceFilaInicio + 1;

					Row fila = segundaHoja.getRow(indiceFila);
					if (fila == null)
						continue;

					Cell colA = fila.getCell(0);
					Cell colB = fila.getCell(1);
					Cell colC = fila.getCell(2);

					boolean colBTieneDato = tieneDato(colB);
					boolean colCTieneDato = tieneDato(colC);
					boolean isPosibleValidateRanges = true;

					if (!colBTieneDato & !colCTieneDato) {

						ultimaFilaConDatosHoja2 = indiceFila - 1; // para saber cual fue la ultima fila con datos
						indiceFila = segundaHoja.getLastRowNum();

					} else {
						// se valida que el indice sea númerico y consecutivo
						validaNumeroSecuencial(colA, indiceFila, 2, numeroEsperado, catalogoErrores);

						// COLUMNA (B) - Validamos la informacion de la segunda columna (B) donde se
						// encuentra el CPSN
						/** la celda B# debe de tener un valor de tipo NUMERICO **/

						if (colBTieneDato) {
							colB.setCellType(Cell.CELL_TYPE_STRING);
							/** la celda B# debe de tener un valor de longitug 14 */
							if (colB.getStringCellValue().length() != 14) {
								ErroresFormato errorB = new ErroresFormato();
								errorB.setError("Binario Inicial sin longitud de 14 dígitos");
								errorB.setDescripcion("La celda B" + (indiceFila + 1)
										+ " de la hoja 2 debe tener una longitud de 14");
								catalogoErrores.add(errorB);

								isPosibleValidateRanges = false;

							} else {
								if (!validaCodigoBinario(validaciones, colB, catalogoErrores, 2, indiceFila, "B")) {

									isPosibleValidateRanges = false;
								}
							}
						} else {
							ErroresFormato errorB = new ErroresFormato();
							errorB.setError("Binario Inicial sin longitud de 14 dígitos");
							errorB.setDescripcion(
									"La celda B" + (indiceFila + 1) + " de la hoja 2 debe tener una longitud de 14");
							catalogoErrores.add(errorB);
							isPosibleValidateRanges = false;
						}

						// COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se
						// encuentra el CPSN
						/** la celda C# debe de tener un valor de tipo NUMERICO **/
						if (colCTieneDato) {
							colC.setCellType(Cell.CELL_TYPE_STRING);
							/** la celda C# debe de tener un valor de longitug 14 */
							if (colC.getStringCellValue().length() != 14) {
								ErroresFormato errorC = new ErroresFormato();
								errorC.setError("Binario Final sin longitud de 14 dígitos");
								errorC.setDescripcion("La celda C" + (indiceFila + 1)
										+ " de la hoja 2 debe tener una longitud de 14");
								catalogoErrores.add(errorC);
								isPosibleValidateRanges = false;

							} else {
								if (!validaCodigoBinario(validaciones, colC, catalogoErrores, 2, indiceFila, "C")) {
									isPosibleValidateRanges = false;
								}

							}
						} else {
							ErroresFormato errorC = new ErroresFormato();
							errorC.setError("Binario Final sin longitud de 14 dígitos");
							errorC.setDescripcion(
									"La celda C" + (indiceFila + 1) + " de la hoja 2 debe tener una longitud de 14");
							catalogoErrores.add(errorC);
							isPosibleValidateRanges = false;
						}

						if (isPosibleValidateRanges) {
							if (!validaRangoCorrectoHoja2(colB.getStringCellValue().trim(),
									colC.getStringCellValue().trim())) {
								ErroresFormato errorRange = new ErroresFormato();
								errorRange.setError("Rango mayor");
								errorRange.setDescripcion(
										"El rango que se pretende devolver es mayor al que tiene asignado, favor de validar");
								catalogoErrores.add(errorRange);
							}
						}

						// Si ya hubo errores en el formato ya no continuamos con las validaciones de la
						// BD porque todas van a salir mal
						if (catalogoErrores.isEmpty()) {
							
					

						// VALIDACIONES SOBRE LOS PUNTOS DE SENALIZACION SOBRE LA FILA
						this.validarPuntosParaLiberarHoja2(colB.getStringCellValue().trim(),
								colC.getStringCellValue().trim(), codigosPSTByFet, catalogoErrores, NUMERO_HOJA_2,
								indiceFila);
						}
					}
				}
			}

			// ************************************************* TERCERA HOJA
			// *************************************************/
			terceraHoja = archivo.getSheetAt(2);

			if (hojaTieneInformacion(terceraHoja)) {
				int indiceFilaInicio = 2;
				for (int indiceFila = 2; indiceFila < terceraHoja.getLastRowNum(); indiceFila++) {

					int numeroEsperado = indiceFila - indiceFilaInicio + 1;

					Row fila = terceraHoja.getRow(indiceFila);
					if (fila == null)
						continue;

					Cell colA = fila.getCell(0);
					Cell colB = fila.getCell(1);
					Cell colC = fila.getCell(2);
					Cell colD = fila.getCell(3);

					boolean colBTieneDato = tieneDato(colB);
					boolean colCTieneDato = tieneDato(colC);
					boolean colDTieneDato = tieneDato(colD);

					if (!colBTieneDato && !colCTieneDato && !colDTieneDato) {

						ultimaFilaConDatosHoja3 = indiceFila - 1; // para saber cual fue la ultima fila con datos
						indiceFila = terceraHoja.getLastRowNum();

					} else {
						// se valida que el indice sea númerico y consecutivo
						validaNumeroSecuencial(colA, indiceFila, 3, numeroEsperado, catalogoErrores);

						// valida el valor de la celda B sea 1, 8, 128, 2048

						String valB = null;
						boolean valValido = false;
						boolean isPosibleValidateRanges = true;
						if (colBTieneDato) {
							colB.setCellType(Cell.CELL_TYPE_STRING);
							valB = colB.getStringCellValue().trim();
							String[] allowedValues = { "1", "8", "128", "2048" };

							for (int i = 0; i < allowedValues.length; i++) {
								if (allowedValues[i].equals(valB)) {
									valValido = true;
									break;
								}
							}
						}

						if (!valValido) {
							ErroresFormato errorC = new ErroresFormato();
							errorC.setError("Rango inválido");
							errorC.setDescripcion(
									"La celda B" + (indiceFila + 1) + " de la hoja 3 tiene que ser 1, 8, 128 o 2048");
							catalogoErrores.add(errorC);
							isPosibleValidateRanges = false;
						}

						// COLUMNA (C) - Validamos la informacion de la segunda columna (C) donde se
						// encuentra el CPSN
						/** la celda C# debe de tener un valor de tipo NUMERICO **/
						if (colCTieneDato) {
							colC.setCellType(Cell.CELL_TYPE_STRING);
							/** la celda C# debe de tener un valor de longitug 14 */
							if (colC.getStringCellValue().length() != 14) {
								ErroresFormato errorC = new ErroresFormato();
								errorC.setError("Binario Inicial sin longitud de 14 dígitos");
								errorC.setDescripcion("La celda C" + (indiceFila + 1)
										+ " de la hoja 3 debe tener una longitud de 14");
								catalogoErrores.add(errorC);
								isPosibleValidateRanges = false;

							} else {

								if (!validaCodigoBinario(validaciones, colC, catalogoErrores, 3, indiceFila, "C")) {
									isPosibleValidateRanges = false;
								}
							}
						} else {
							ErroresFormato errorC = new ErroresFormato();
							errorC.setError("Binario Inicial sin longitud de 14 dígitos");
							errorC.setDescripcion(
									"La celda C" + (indiceFila + 1) + " de la hoja 3 debe tener una longitud de 14");
							catalogoErrores.add(errorC);
							isPosibleValidateRanges = false;
						}

						// COLUMNA (D) - Validamos la informacion de la segunda columna (D) donde se
						// encuentra el CPSN
						/** la celda D# debe de tener un valor de tipo NUMERICO **/
						if (colDTieneDato) {
							Cell celdaDx = fila.getCell(COLUMNA_D);
							celdaDx.setCellType(Cell.CELL_TYPE_STRING);
							/** la celda D# debe de tener un valor de longitug 14 */
							if (celdaDx.getStringCellValue().length() != 14) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("Binario Final sin longitud de 14 dígitos");
								errorD.setDescripcion("La celda D" + (indiceFila + 1)
										+ " de la hoja 3 debe tener una longitud de 14");
								catalogoErrores.add(errorD);
								isPosibleValidateRanges = false;

							} else {

								if (!validaCodigoBinario(validaciones, celdaDx, catalogoErrores, 3, indiceFila, "D")) {
									isPosibleValidateRanges = false;
								}
							}
						} else {
							ErroresFormato errorD = new ErroresFormato();
							errorD.setError("Binario Final sin longitud de 14 dígitos");
							errorD.setDescripcion(
									"La celda D" + (indiceFila + 1) + " de la hoja 3 debe tener una longitud de 14");
							catalogoErrores.add(errorD);
							isPosibleValidateRanges = false;
						}

						// valida que los valores estén dentro del rango
						if (isPosibleValidateRanges) {
							if (!validaRangoCorrectoHoja3(valB, colC.getStringCellValue().trim(),
									colD.getStringCellValue().trim())) {
								ErroresFormato errorD = new ErroresFormato();
								errorD.setError("Rango mayor");
								errorD.setDescripcion(
										"El rango que se pretende devolver es mayor al que tiene asignado, favor de validar");
								catalogoErrores.add(errorD);
							}
						}

						// Si ya hubo errores en el formato ya no continuamos con las validaciones de la
						// BD porque todas van a salir mal
						if (!catalogoErrores.isEmpty()) {
							continue;
						}

						// VALIDACIONES SOBRE LOS PUNTOS DE CEÑALIZACION SOBRE LA FILA
						this.validarPuntosParaLiberar(colC.getStringCellValue().trim(), codigosPSTByFet,
								catalogoErrores, NUMERO_HOJA_3, indiceFila,
								colBTieneDato ? Integer.parseInt(colB.getStringCellValue().trim()) : 0);
					}
				}
			}

			/*** Fin tercer hoja ***/

		} catch (Exception e) {
			LOGGER.error(
					"ERROR al procesar el formato " + CODIGO_FORMATO + " (CPSN) en la VALIDACION de la información");
			LOGGER.error("", e);

			ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion(
					"Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
			catalogoErrores.add(errorE);
			H3128.setErrores(catalogoErrores);
			archivo.close();

			return H3128;
		}

		LOGGER.info("Total de errores encontrados al procesar la información del formato " + CODIGO_FORMATO + ": "
				+ catalogoErrores.size());

		// Si hubo errores terminamos el proceso
		if (!catalogoErrores.isEmpty()) {

			archivo.close();
			H3128.setErrores(catalogoErrores);

			return H3128;
		}

		try {

			SolicitudLiberacionCpsn solicitudAsignacionCpsn = (SolicitudLiberacionCpsn) carga.getSolicitud();
			List<LiberacionSolicitadaCpsn> codigosSolicitados = new ArrayList<LiberacionSolicitadaCpsn>();

			// ID_TRAMITE CONTROL - la celda A7 se almacena en tabla sol_solcitud campo
			// ID_TRAMITE_CONTROL
			solicitudAsignacionCpsn.setIdTramiteControl(
					new BigDecimal((int) primerHoja.getRow(6).getCell(COLUMNA_A).getNumericCellValue()));

			// FET
			solicitudAsignacionCpsn.setFET(primerHoja.getRow(6).getCell(COLUMNA_C).getStringCellValue());

			// Clasificacion Archivistica
			ClasificacionArchivistica clasArch = cpsnFacade.getClasificacionArchivisticaByClaveTramite(CODIGO_FORMATO);
			solicitudAsignacionCpsn.setClasificacionArchivistica(clasArch);

			// Codigos hoja 2
			if (hojaTieneInformacion(archivo.getSheetAt(1)) && catalogoErrores.isEmpty()) {
				for (int i = 2; i <= ultimaFilaConDatosHoja2; i++) {

					Row fila = segundaHoja.getRow(i);
					LiberacionSolicitadaCpsn codigoSolicitado = new LiberacionSolicitadaCpsn();

					// SOLICITUD
					codigoSolicitado.setSolicitudLiberacion(solicitudAsignacionCpsn);

					codigoSolicitado.setFechaImplementacion(new Date());

					// ESTATUS
					EstadoLiberacionSolicitada estado = new EstadoLiberacionSolicitada();
					estado.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);
					estado.setDescripcion(EstadoLiberacionSolicitada.TXT_PENDIENTE);
					codigoSolicitado.setEstatus(estado);

					// INFORMACION DEL PUNTO DE CEÑALIZACION DESDE LA BD

					Cell celdaBx = fila.getCell(COLUMNA_B);
					Cell celdaCx = fila.getCell(COLUMNA_C);
					// this.obtenerInformacionPuntosLiberacion(codigoSolicitado,
					// celdaBx.getStringCellValue());

					codigosSolicitados.addAll( this.obtenerInformacionPuntosLiberacionHoja2(codigoSolicitado,
							celdaBx.getStringCellValue(), celdaCx.getStringCellValue()));
				}
			}

			// Codigos hoja 3
			if (hojaTieneInformacion(archivo.getSheetAt(2)) && catalogoErrores.isEmpty()) {
				for (int i = 2; i <= ultimaFilaConDatosHoja3; i++) {

					Row fila = terceraHoja.getRow(i);
					LiberacionSolicitadaCpsn codigoSolicitado = new LiberacionSolicitadaCpsn();

					// SOLICITUD
					codigoSolicitado.setSolicitudLiberacion(solicitudAsignacionCpsn);

					codigoSolicitado.setFechaImplementacion(new Date());

					// ESTATUS
					EstadoLiberacionSolicitada estado = new EstadoLiberacionSolicitada();
					estado.setCodigo(EstadoLiberacionSolicitada.PENDIENTE);
					estado.setDescripcion(EstadoLiberacionSolicitada.TXT_PENDIENTE);
					codigoSolicitado.setEstatus(estado);

					// INFORMACION DEL PUNTO DE CEÑALIZACION DESDE LA BD
					Cell celdaCx = fila.getCell(COLUMNA_C);
					this.obtenerInformacionPuntosLiberacion(codigoSolicitado, celdaCx.getStringCellValue());

					codigosSolicitados.add(codigoSolicitado);
				}
			}

			solicitudAsignacionCpsn.setLiberacionesSolicitadas(codigosSolicitados);
			carga.setSolicitud(solicitudAsignacionCpsn);

		} catch (Exception e) {
			LOGGER.error("ERROR al procesar el formato " + CODIGO_FORMATO
					+ " (CPSN) en la INSERCION de la información en la BD");
			LOGGER.error("", e);

			ErroresFormato errorE = new ErroresFormato();
			errorE.setError("ERROR INESPERADO");
			errorE.setDescripcion(
					"Hubo un error al procesar el archivo no esperado, favor de contactar al administrador");
			catalogoErrores.add(errorE);
			H3128.setErrores(catalogoErrores);
			archivo.close();

			return H3128;
		}

		archivo.close();
		LOGGER.info("Final del procesamiento del eFormato " + CODIGO_FORMATO);

		return H3128;
	}

	private boolean validaCodigoBinario(ValidacionesAutomaticas validacioens, Cell celda,
			List<ErroresFormato> catalogoErrores, int hoja, int indiceFila, String celdaLetra) {
		if (!celda.getStringCellValue().trim().matches("^[01]+$")) {
			ErroresFormato errorC = new ErroresFormato();
			errorC.setError("El valor no es binario");
			errorC.setDescripcion(
					"La celda " + celdaLetra + (indiceFila + 1) + " de la hoja " + hoja + " debe ser un valor binario");
			catalogoErrores.add(errorC);
			return false;

		}
		return true;
	}

	private boolean validaRangoCorrectoHoja3(String rango, String numInicial, String numFinal) {
		long rangoF = Long.parseLong(rango);
		long numInicalF = Long.parseLong(numInicial, 2);
		long numFinalF = Long.parseLong(numFinal, 2);
		long dif = (numFinalF - numInicalF) + 1;

		if (numFinalF < numInicalF) {
			return false;
		}

		return dif == rangoF;
	}

	private boolean validaRangoCorrectoHoja2(String numInicial, String numFinal) {
		long inicio = Long.parseLong(numInicial, 2);
		long fin = Long.parseLong(numFinal, 2);

		if (fin < inicio) {
			return false;
		}

		long rango = fin - inicio + 1;
		return rango >= 1;
	}

	/**
	 * Método que valida que un punto de ceñalización este asignado al proveedor
	 * 
	 * @param codigoBinario:   Codigo binario con el que se hace la busqueda
	 * @param cedente:         Proveedor que debe tener asignado el punto
	 * @param catalogoErrores: Lista donde se guardan los errores
	 * @param fila:            Numero de fila del formato que se esta validando
	 * @throws Exception
	 */
	private void validarPuntosParaLiberar(String codigoBinario, List<CatalogoCodigosPst> solicitanteByFET,
			List<ErroresFormato> catalogoErrores, int hoja, int fila, int bloque) throws Exception {

		Integer idPunto = Integer.parseInt(codigoBinario, 2);
		CodigoCPSN codigoEncontrado = codigoCPSNDao.getCodigoCPSNById(idPunto.toString());

		if (codigoEncontrado == null) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Código de señalización no encontrado");
			error.setDescripcion("El código de la fila " + (fila + 1) + " de la hoja " + hoja
					+ " solicitado para liberación no se encuentra registrada en el sistema, favor de validar la información");
			catalogoErrores.add(error);
			return;
		}

		if (codigoEncontrado != null) {
			Map<Integer, String> bloqueEsperado = new HashMap<>();
			bloqueEsperado.put(1, TipoBloqueCPSN.INDIVIDUAL);
			bloqueEsperado.put(8, TipoBloqueCPSN.BLOQUE_8);
			bloqueEsperado.put(128, TipoBloqueCPSN.BLOQUE_128);
			bloqueEsperado.put(2048, TipoBloqueCPSN.BLOQUE_2048);

			String tipoEsperado = bloqueEsperado.get(bloque);
			String tipoActual = codigoEncontrado.getTipoBloqueCPSN().getId();

			if (tipoEsperado != null && !tipoEsperado.equals(tipoActual)) {
				ErroresFormato error = new ErroresFormato();
				error.setError("Código no pertenece al bloque asignado");
				error.setDescripcion(
						"El código solicitado para liberación no pertenece al bloque asignado al proveedor capturado en el formato, favor de validar");
				catalogoErrores.add(error);
				return;
			}

		}

		Optional<CatalogoCodigosPst> codigoInvalido = solicitanteByFET.stream().filter(
				solicitante -> solicitante.getPst().getId().compareTo(codigoEncontrado.getProveedor().getId()) != 0)
				.findFirst();

		codigoInvalido.ifPresent(solicitante -> {
			ErroresFormato error = new ErroresFormato();
			error.setError("Código no pertenece al proveedor");
			error.setDescripcion("El código de la fila " + (fila + 1) + " de la hoja " + hoja
					+ " solicitado para liberación no se encuentra asignado al proveedor capturado en el formato, favor de validar");
			catalogoErrores.add(error);
		});

	}

	/**
	 * Método que valida que un punto de señalizacion fracionada por un usuario
	 * 
	 * @param codigoBinario:   Codigo binario con el que se hace la busqueda
	 * @param cedente:         Proveedor que debe tener asignado el punto
	 * @param catalogoErrores: Lista donde se guardan los errores
	 * @param fila:            Numero de fila del formato que se esta validando
	 * @throws Exception
	 */
	
	private void validarPuntosParaLiberarHoja2(String codigoBinarioInicio, String codigoBinarioFinal,
			List<CatalogoCodigosPst> solicitanteByFET, List<ErroresFormato> catalogoErrores, int hoja, int fila)
			throws Exception {

		Integer idPuntoInicio = Integer.parseInt(codigoBinarioInicio, 2);
		Integer idPuntoFinal = Integer.parseInt(codigoBinarioFinal, 2);

		CodigoCPSN codigoEncontrado;

		NumeracionAsignadaCpsn decimalDesde = null;
		NumeracionAsignadaCpsn decimalHasta = null;

		int total = idPuntoFinal - idPuntoInicio + 1;

		decimalDesde = codigoCPSNDao.consultaAsignacionDesde(new BigDecimal(idPuntoInicio));
		decimalHasta = codigoCPSNDao.consultaAsignacionHasta(new BigDecimal(idPuntoFinal));

		
		if (decimalDesde != null && decimalDesde.getIdCpsn() != null) {
			codigoEncontrado = codigoCPSNDao.getCodigoCPSNById(decimalDesde.getIdCpsn().toString());
		} else if (decimalHasta != null && decimalHasta.getIdCpsn() != null) {
			codigoEncontrado = codigoCPSNDao.getCodigoCPSNById(decimalHasta.getIdCpsn().toString());
		} else {
            codigoEncontrado = codigoCPSNDao.getCodigoCPSNById(idPuntoInicio.toString());
		}

		if (total > 1) {

			if (decimalDesde != null) {
				boolean inicioCoincide = decimalDesde.getDecimalDesde().equals(idPuntoInicio);
				boolean finDentroDeRango = idPuntoFinal <= decimalDesde.getDecimalHasta();

				if (!inicioCoincide || !finDentroDeRango) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Rango mayor");
					error.setDescripcion(
							"El rango que se pretende devolver es mayor al que tiene asignado, favor de validar");
					catalogoErrores.add(error);
				}

			}

			if (decimalHasta != null) {
				boolean inicioValido = idPuntoInicio >= decimalHasta.getDecimalDesde();
				boolean finCoincide = decimalHasta.getDecimalHasta().equals(idPuntoFinal);

				if (!inicioValido || !finCoincide) {
					ErroresFormato error = new ErroresFormato();
					error.setError("Rango mayor");
					error.setDescripcion(
							"El rango que se pretende devolver es mayor al que tiene asignado, favor de validar");
					catalogoErrores.add(error);
				}

			}
		}

		if (codigoEncontrado == null) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Código de señalización no encontrado");
			error.setDescripcion("El código de la fila " + (fila + 1) + " de la hoja " + hoja
					+ " solicitado para liberación no se encuentra registrada en el sistema, favor de validar la información");
			catalogoErrores.add(error);
			return;
		}

		Optional<CatalogoCodigosPst> codigoInvalido = Optional.ofNullable(solicitanteByFET)
				.orElse(Collections.emptyList()).stream()
				.filter(solicitante -> solicitante != null && solicitante.getPst() != null
						&& solicitante.getPst().getId() != null && codigoEncontrado != null
						&& codigoEncontrado.getProveedor() != null && codigoEncontrado.getProveedor().getId() != null
						&& solicitante.getPst().getId().compareTo(codigoEncontrado.getProveedor().getId()) != 0)
				.findFirst();

		codigoInvalido.ifPresent(solicitante -> {
			ErroresFormato error = new ErroresFormato();
			error.setError("Código no pertenece al proveedor");
			error.setDescripcion("El código de la fila " + (fila + 1) + " de la hoja " + hoja
					+ " solicitado para liberación no se encuentra asignado al proveedor capturado en el formato, favor de validar");
			catalogoErrores.add(error);
		});

	}

	/**
	 * Método para obtener la información del punto de ceñalizacion de la base de
	 * datos para pasarla a la solicitud del punto
	 * 
	 * @param cpsnCesionSolicitada
	 * @param codigoBinario
	 */
	private void obtenerInformacionPuntosLiberacion(LiberacionSolicitadaCpsn codigoSolicitado, String codigoBinario) {

		Integer idPunto = Integer.parseInt(codigoBinario, 2);

		NumeracionAsignadaCpsn codigoEncontrado = codigoCPSNDao.consultaAsignacion(new BigDecimal(idPunto));

		// BINARIO
		codigoSolicitado.setBinario(codigoBinario);

		// ID_CPSN
		codigoSolicitado.setIdCpsn(codigoEncontrado.getIdCpsn());

		// TIPO_BLOQUE
		codigoSolicitado.setTipoBloqueCpsn(codigoEncontrado.getTipoBloqueCpsn());

		// DECIMAL_RED
		codigoSolicitado.setDecimalRed(codigoEncontrado.getDecimalRed());

		// DECIMAL_TOTAL
		codigoSolicitado.setDecimalTotal(codigoEncontrado.getDecimalTotal());

		// DECIMAL_DESDE
		codigoSolicitado.setDecimalDesde(codigoEncontrado.getDecimalDesde());

		// DECIMAL_HASTA
		codigoSolicitado.setDecimalHasta(codigoEncontrado.getDecimalHasta());
	}

	/**
	 * Funcion para las devoluciones fraccionadas
	 * 
	 */

	private List<LiberacionSolicitadaCpsn> obtenerInformacionPuntosLiberacionHoja2(
			LiberacionSolicitadaCpsn codigoSolicitado, String binInicio, String binFin) {

		long inicio = Long.parseLong(binInicio, 2);
		long fin = Long.parseLong(binFin, 2);
		long total = fin - inicio + 1;

		CodigoCPSN codigoEncontrado;
		NumeracionAsignadaCpsn decimalDesde = null;
		NumeracionAsignadaCpsn decimalHasta = null;

		decimalDesde = codigoCPSNDao.consultaAsignacionDesde(new BigDecimal(inicio));
		decimalHasta = codigoCPSNDao.consultaAsignacionHasta(new BigDecimal(fin));
		
		if (decimalDesde != null) {
			codigoSolicitado.setIdCpsn(decimalDesde.getIdCpsn());
		} else if (decimalHasta != null) {
			codigoSolicitado.setIdCpsn(decimalHasta.getIdCpsn());

		} else {
			codigoEncontrado = codigoCPSNDao.getCodigoCPSNById(inicio + "");
			codigoSolicitado.setIdCpsn(codigoEncontrado.getId());
		}

		
		int[] tamanios = { 2048, 128, 8, 1 };

		Map<Integer, Long> gruposCantidad = new LinkedHashMap<>();

		long restante = total;
		for (int tamaño : tamanios) {
			long cantidad = restante / tamaño;
			gruposCantidad.put(tamaño, cantidad);
			restante %= tamaño;
		}

		List<LiberacionSolicitadaCpsn> bloques = new ArrayList<>();
		long actual = inicio;

		for (int tamanio : tamanios) {
			long cantidad = gruposCantidad.get(tamanio);
			for (long i = 0; i < cantidad; i++) {
				bloques.add(generaBloque(tamanio, actual, (actual + tamanio - 1), codigoSolicitado));
				actual += tamanio;
			}
		}

		return bloques;
	}

	private LiberacionSolicitadaCpsn generaBloque(int tamBloque, long decimalDesde, long decimalHasta,
			LiberacionSolicitadaCpsn codigoSolicitado) {

		TipoBloqueCPSN tipoBloque = new TipoBloqueCPSN();
		LiberacionSolicitadaCpsn bloque = new LiberacionSolicitadaCpsn();
		bloque.setSolicitudLiberacion(codigoSolicitado.getSolicitudLiberacion());
		bloque.setFechaImplementacion(codigoSolicitado.getFechaImplementacion());
		bloque.setEstatus(codigoSolicitado.getEstatus());
		bloque.setPeriodoCuarentena(codigoSolicitado.getPeriodoCuarentena());
		bloque.setPeriodoImplementacion(codigoSolicitado.getPeriodoImplementacion());
		bloque.setFechaFinCuarentena(codigoSolicitado.getFechaFinCuarentena());		
		bloque.setIdCpsn(codigoSolicitado.getIdCpsn());
		bloque.setTipoBloqueCpsn(tipoBloque);

		switch (tamBloque) {
		case 1:
			tipoBloque.setId(TipoBloqueCPSN.INDIVIDUAL);
			tipoBloque.setDescripcion(TipoBloqueCPSN.TXT_BLOQUE_INDIVIDUAL);
			bloque.setDecimalTotal((int) decimalDesde);
			bloque.setBinario(convertirBinarioPorBloque(decimalDesde, tamBloque)); 
			bloque.setDecimalRed(null);
			bloque.setDecimalDesde(null);
			bloque.setDecimalHasta(null);
			break;

		case 8:
			tipoBloque.setId(TipoBloqueCPSN.BLOQUE_8);
			tipoBloque.setDescripcion(TipoBloqueCPSN.TXT_BLOQUE_8);
			bloque.setDecimalTotal(null);
			bloque.setBinario(convertirBinarioPorBloque(decimalDesde, tamBloque));
			bloque.setDecimalRed(Integer.parseInt(convertirBinarioPorBloque(decimalDesde, tamBloque), 2));
			bloque.setDecimalDesde((int) decimalDesde);
			bloque.setDecimalHasta((int) decimalHasta);
			break;

		case 128:
			tipoBloque.setId(TipoBloqueCPSN.BLOQUE_128);
			tipoBloque.setDescripcion(TipoBloqueCPSN.TXT_BLOQUE_2048);
			bloque.setDecimalTotal(null);
			bloque.setBinario(convertirBinarioPorBloque(decimalDesde, tamBloque));
			bloque.setDecimalRed(Integer.parseInt(convertirBinarioPorBloque(decimalDesde, tamBloque), 2));
			bloque.setDecimalDesde((int) decimalDesde);
			bloque.setDecimalHasta((int) decimalHasta);
			break;

		case 2048:
			tipoBloque.setId(TipoBloqueCPSN.BLOQUE_2048);
			tipoBloque.setDescripcion(TipoBloqueCPSN.TXT_BLOQUE_2048);
			bloque.setDecimalTotal(null);
			bloque.setBinario(convertirBinarioPorBloque(decimalDesde, tamBloque));
			bloque.setDecimalRed(Integer.parseInt(convertirBinarioPorBloque(decimalDesde, tamBloque), 2));
			bloque.setDecimalDesde((int) decimalDesde);
			bloque.setDecimalHasta((int) decimalHasta);
			break;

		default:
			return null;
		}

		return bloque;
	}

	/**
	 * Segmento para validar que las hojas tengan información y no pasar los
	 * archivos en claro
	 * 
	 */

	public static boolean hojaTieneInformacion(Sheet hoja) {
		if (hoja == null)
			return false;

		for (int i = 2; i <= hoja.getLastRowNum(); i++) {
			Row fila = hoja.getRow(i);
			if (fila == null)
				continue;

			int ultimaColumna = fila.getLastCellNum();

			for (int j = 1; j < ultimaColumna; j++) {
				Cell celda = fila.getCell(j, Row.RETURN_BLANK_AS_NULL);
				if (celda != null && celda.getCellType() != Cell.CELL_TYPE_BLANK) {

					return true;
				}
			}
		}

		return false;
	}

	private static boolean tieneDato(Cell cell) {
		if (cell == null)
			return false;

		switch (cell.getCellType()) {
		case Cell.CELL_TYPE_STRING:
			return !cell.getStringCellValue().trim().isEmpty();
		case Cell.CELL_TYPE_NUMERIC:
		case Cell.CELL_TYPE_BOOLEAN:
		case Cell.CELL_TYPE_FORMULA:
			return true;
		default:
			return false;
		}
	}

	private boolean validarCeldaFET(Cell celdaC7) {

		try {

			Pattern patternCodigoFET = Pattern.compile("^FET\\d{6}CO-\\d{6}$");
			if (!patternCodigoFET.matcher(celdaC7.getStringCellValue().trim()).matches()) {
				return true;
			}
		} catch (IllegalStateException | NullPointerException e) {
			LOGGER.error(e.getMessage());
			return true;
		}
		return false;
	}

	/**
	 * Funcion para validar que una celda lleve el numero del identificador correcto
	 * 
	 * @param celda
	 * @return
	 */

	private boolean validaNumeroSecuencial(Cell celdaA, int indiceFila, int indicePagina, int numeroEsperado,
			List<ErroresFormato> catalogoErrores) {
		if (celdaA == null || celdaA.getCellType() != Cell.CELL_TYPE_NUMERIC) {

			ErroresFormato error = new ErroresFormato();
			error.setError("Número consecutivo sin valor numérico");
			error.setDescripcion(
					"La celda A" + (indiceFila + 1) + " de la hoja " + (indicePagina) + " debe ser numérico");
			catalogoErrores.add(error);
			return false;
		}

		double valorNumerico = celdaA.getNumericCellValue();

		if (valorNumerico != Math.floor(valorNumerico)) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Número consecutivo sin valor numérico");
			error.setDescripcion(
					"La celda A" + (indiceFila + 1) + " de la hoja " + (indicePagina) + " debe ser numérico");
			catalogoErrores.add(error);
			return false;
		}

		int valorCelda = (int) valorNumerico;

		if (valorCelda <= 0) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Número consecutivo sin valor numérico");
			error.setDescripcion(
					"La celda A" + (indiceFila + 1) + " de la hoja " + (indicePagina) + " debe ser numérico");
			catalogoErrores.add(error);
			return false;
		}

		if (valorCelda != numeroEsperado) {
			ErroresFormato error = new ErroresFormato();
			error.setError("Número consecutivo incorrecto");
			error.setDescripcion(
					"La celda A" + (indiceFila + 1) + " de la hoja " + (indicePagina) + " no es correcto.");
			catalogoErrores.add(error);
			return false;
		}

		return true;
	}

	private String convertirBinarioPorBloque(long valor, int bloque) {
	    // Convertimos a binario de 14 bits con ceros a la izquierda
	    String binario14 = String.format("%14s", Long.toBinaryString(valor)).replace(' ', '0');

	    // Determinar cuántos bits conservar según el tipo de bloque
	    int bitsAConservar;
	    switch (bloque) {
	        case 1:
	            bitsAConservar = 14;
	            break;
	        case 8:
	            bitsAConservar = 11;
	            break;
	        case 128:
	            bitsAConservar = 7;
	            break;
	        case 2048:
	            bitsAConservar = 3;
	            break;
	        default:
	            throw new IllegalArgumentException("Bloque no soportado: " + bloque);
	    }

	    // Retornar el binario truncado
	    return binario14.substring(0, bitsAConservar);
	}

}
