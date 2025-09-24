package mx.ift.sns.negocio.port;

import java.io.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.ng.model.ResultadoValidacionCSV;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.port.NumeroCancelado;
import mx.ift.sns.utils.dbConnection.ConnectionBD;

import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.sql.DataSource;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;

import java.util.Date;


@Stateless
public class CanceladosDAO {

	public CanceladosDAO() {
		// Constructor vacío requerido por EJB
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(CanceladosDAO.class);

	//private static Connection conn = ConnectionBD.getConnection();

	/**
	 * FJAH 23052025 Refactorización 25.07.2025 Fix duplicada Port_num_cancelado
	 * Sin campos estáticos de conexión.
	 * Cada método abre y cierra su propia conexión.
	 * Manejo seguro de autoCommit:
	 * Se pone en false para transacción manual.
	 * Se hace rollback en caso de excepción.
	 * Se restaura autoCommit a true antes de cerrar conexión (buena práctica con pools).
	 * Todos los recursos se cierran en el bloque finally.
	 * Thread-safe:
	 * No hay variables de instancia ni estáticas compartidas.
	 */

	@Resource(lookup = "jdbc/SNS")
	private DataSource dataSource;

	/** Servicio configuracion. */
	@EJB
	private IParametrosService paramService;

	final int BATCH_SIZE = 5000;

	private final ReentrantLock lock = new ReentrantLock();
	private static final long LOCK_TIMEOUT = 30; // segundos

	public void delete(String numero) throws SQLException {
		LOGGER.debug("Iniciando eliminación para número: {}", numero);

		if (!acquireLockWithTimeout()) {
			throw new SQLException("No se pudo adquirir el lock para eliminación");
		}

		try {
			executeDeleteTransaction(numero);
		} finally {
			releaseLock();
		}
	}

	public void insert(NumeroCancelado numero) throws SQLException {
		LOGGER.debug("Iniciando inserción para número: {}", numero.getNumberFrom());

		if (!acquireLockWithTimeout()) {
			throw new SQLException("No se pudo adquirir el lock para inserción");
		}

		try {
			executeInsertTransaction(numero);
		} finally {
			releaseLock();
		}
	}

	private boolean acquireLockWithTimeout() throws SQLException {
		try {
			if (!lock.tryLock()) {
				LOGGER.warn("Lock no disponible inmediatamente, esperando...");
				return lock.tryLock(LOCK_TIMEOUT, TimeUnit.SECONDS);
			}
			return true;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new SQLException("Interrupción durante la espera del lock", e);
		}
	}

	private void executeDeleteTransaction(String numero) throws SQLException {
		try (Connection conn = dataSource.getConnection()) {

			if (existeNumeroPortado(conn, numero)) {
				eliminarNumeroPortado(conn, numero);
				LOGGER.debug("Número {} eliminado correctamente de port_num_portado", numero);
			}

		}
	}

	private void executeInsertTransaction(NumeroCancelado numero) throws SQLException {
		try (Connection conn = dataSource.getConnection()) {

			insertarNumeroCancelado(conn, numero);
			LOGGER.debug("Número {} insertado correctamente en port_num_cancelado", numero.getNumberFrom());

		}
	}

	private boolean existeNumeroPortado(Connection conn, String numberFrom) throws SQLException {
		final String sql = "SELECT count(1) FROM port_num_portado WHERE numberfrom=?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, numberFrom);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getInt(1) > 0;
			}
		}
	}

	private void eliminarNumeroPortado(Connection conn, String numero) throws SQLException {
		final String sql = "DELETE FROM port_num_portado WHERE NUMBERFROM=?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, numero);
			ps.executeUpdate();
		}
	}

	private void insertarNumeroCancelado(Connection conn, NumeroCancelado numero) throws SQLException {
		final String sql = "INSERT INTO port_num_cancelado (PORTID, PORTTYPE, ACTION, NUMBERFROM, " +
				"NUMBERTO, ISMPP, RIDA, RCR, DIDA, DCR, ACTIONDATE, ASSIGNEEIDA, ASSIGNEECR) " +
				"VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			// Validar campos obligatorios
			if (numero.getPortId() == null || numero.getNumberFrom() == null) {
				throw new SQLException("Campos obligatorios (PORTID o NUMBERFROM) son nulos");
			}
			ps.setString(1, numero.getPortId());
			ps.setString(2, numero.getPortType() != null ? numero.getPortType() : "");
			ps.setString(3, (numero.getAction() != null ? numero.getAction() : "") + "_test");
			ps.setString(4, numero.getNumberFrom());
			ps.setString(5, numero.getNumberTo() != null ? numero.getNumberTo() : "");
			ps.setString(6, numero.getIsMpp() != null ? numero.getIsMpp() : "N");
			ps.setInt(7, toInt(numero.getRida()));
			ps.setInt(8, toInt(numero.getRcr()));
			ps.setObject(9, numero.getDida(), java.sql.Types.INTEGER);
			ps.setObject(10, numero.getDcr(), java.sql.Types.INTEGER);
			ps.setTimestamp(11, numero.getActionDate() != null ? numero.getActionDate() : new java.sql.Timestamp(System.currentTimeMillis()));
			ps.setBigDecimal(12, numero.getAssigneeIda() != null ? numero.getAssigneeIda() : BigDecimal.ZERO);
			ps.setBigDecimal(13, numero.getAssigneeCr() != null ? numero.getAssigneeCr() : BigDecimal.ZERO);

			ps.executeUpdate();
		}
	}

	private int toInt(Object value) {
		if (value == null) return 0;
		try {
			return new BigDecimal(value.toString()).intValue();
		} catch (NumberFormatException e) {
			LOGGER.warn("Error al convertir valor numérico: {}", value);
			return 0;
		}
	}

	private void releaseLock() {
		if (lock.isHeldByCurrentThread()) {
			lock.unlock();
			LOGGER.debug("Lock liberado");
		}
	}

	public int procesarCanceladosConLimpiezaPorFecha(List<NumeroCancelado> numeros) throws SQLException {
		int totalInsertados = 0;
		int totalBorradosDePortados = 0;
		Connection conn = null;
		PreparedStatement psInsert = null;
		PreparedStatement psDeletePortados = null;

		String insertSQL = "INSERT INTO PORT_NUM_CANCELADO " +
				"(PORTID, PORTTYPE, ACTION, NUMBERFROM, NUMBERTO, ISMPP, RIDA, RCR, DIDA, DCR, ACTIONDATE, ASSIGNEEIDA, ASSIGNEECR) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		String deletePortadosSQL = "DELETE FROM PORT_NUM_PORTADO WHERE NUMBERFROM = ?";

		int batchCountInsert = 0;
		int batchCountDelete = 0;

		try {
			conn = dataSource.getConnection();
			psInsert = conn.prepareStatement(insertSQL);
			psDeletePortados = conn.prepareStatement(deletePortadosSQL);

			for (NumeroCancelado num : numeros) {
				// INSERT
				psInsert.setString(1, num.getPortId());
				psInsert.setString(2, num.getPortType());
				psInsert.setString(3, num.getAction());
				psInsert.setString(4, num.getNumberFrom());
				psInsert.setString(5, num.getNumberTo());
				psInsert.setString(6, num.getIsMpp());
				psInsert.setBigDecimal(7, num.getRida());
				psInsert.setBigDecimal(8, num.getRcr());
				psInsert.setBigDecimal(9, num.getDida());
				psInsert.setBigDecimal(10, num.getDcr());
				psInsert.setTimestamp(11, num.getActionDate());
				psInsert.setBigDecimal(12, num.getAssigneeIda());
				psInsert.setBigDecimal(13, num.getAssigneeCr());
				psInsert.addBatch();
				batchCountInsert++;

				// DELETE de portados
				psDeletePortados.setString(1, num.getNumberFrom());
				psDeletePortados.addBatch();
				batchCountDelete++;

				if (batchCountInsert >= BATCH_SIZE) {
					int[] insertResults = psInsert.executeBatch();
					for (int r : insertResults) if (r > 0) totalInsertados++;
					psInsert.clearBatch();
					batchCountInsert = 0;
				}

				if (batchCountDelete >= BATCH_SIZE) {
					int[] deleteResults = psDeletePortados.executeBatch();
					for (int r : deleteResults) if (r > 0) totalBorradosDePortados++;
					psDeletePortados.clearBatch();
					batchCountDelete = 0;
				}
			}

			// Lotes finales
			if (batchCountInsert > 0) {
				int[] insertResults = psInsert.executeBatch();
				for (int r : insertResults) if (r > 0) totalInsertados++;
				psInsert.clearBatch();
			}

			if (batchCountDelete > 0) {
				int[] deleteResults = psDeletePortados.executeBatch();
				for (int r : deleteResults) if (r > 0) totalBorradosDePortados++;
				psDeletePortados.clearBatch();
			}

			LOGGER.info("Proceso finalizado: {} insertados en cancelados, {} borrados de portados.", totalInsertados, totalBorradosDePortados);
		} catch (SQLException ex) {
			LOGGER.error("Error global al procesar cancelados con limpieza: {}", ex.getMessage(), ex);
			throw ex;
		} finally {
			try { if (psInsert != null) psInsert.close(); } catch (Exception e) {}
			try { if (psDeletePortados != null) psDeletePortados.close(); } catch (Exception e) {}
			try { if (conn != null) conn.close(); } catch (Exception e) {}
		}

		return totalInsertados;
	}

	public int deleteCanceladosPorFechaStr(String fechaStr) throws SQLException {
		String sql = "DELETE FROM PORT_NUM_CANCELADO WHERE TRUNC(actiondate) = TO_DATE(?, 'YYYY-MM-DD')";
		int total = 0;

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, fechaStr);
			total = ps.executeUpdate();

		} catch (SQLException ex) {
			LOGGER.error("Error SQL eliminando cancelados por fecha {}", fechaStr, ex);
			throw ex;
		}

		//LOGGER.info("Cancelados eliminados por fecha {}: {}", fechaStr, total);
		return total;
	}

	// =========================================================
	// SNAPSHOTS HIBRIDO FALLBACK 27.08.2025
	// =========================================================

	// =========================================================
	// Paso Sub0: limpiar snapshots persistentes
	// =========================================================
	public void limpiarSnapshotCancelado() {
		final String SQL = "DELETE FROM SS_PORT_NUM_CANCELADO";
		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(SQL)) {

			int borrados = ps.executeUpdate();
			LOGGER.info("Tabla SS_PORT_NUM_CANCELADO limpiada. Registros eliminados={}", borrados);

		} catch (Exception e) {
			LOGGER.error("Error limpiando SS_PORT_NUM_CANCELADO", e);
		}
	}

	// =======================================
	// Paso 1: Insertar Snapshot ORIGEN (cancelados)
	// =======================================
	public void insertSnapshotOrigen(List<NumeroCancelado> lote) {
		String sql = "INSERT INTO SS_PORT_NUM_CANCELADO (" +
				"PORTID, PORTTYPE, ACTION, NUMBERFROM, NUMBERTO, ISMPP," +
				"RIDA, RCR, DIDA, DCR, ACTIONDATE, ASSIGNEEIDA, ASSIGNEECR, ESTADO) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'ORIGEN')";

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {

			for (NumeroCancelado n : lote) {
				ps.setString(1, n.getPortId());
				ps.setString(2, n.getPortType());
				ps.setString(3, n.getAction());
				ps.setString(4, n.getNumberFrom());
				ps.setString(5, n.getNumberTo());
				ps.setString(6, n.getIsMpp());

				if (n.getRida() != null) ps.setBigDecimal(7, n.getRida()); else ps.setNull(7, Types.NUMERIC);
				if (n.getRcr() != null)  ps.setBigDecimal(8, n.getRcr());  else ps.setNull(8, Types.NUMERIC);
				if (n.getDida() != null) ps.setBigDecimal(9, n.getDida()); else ps.setNull(9, Types.NUMERIC);
				if (n.getDcr() != null)  ps.setBigDecimal(10, n.getDcr()); else ps.setNull(10, Types.NUMERIC);

				if (n.getActionDate() != null)
					ps.setTimestamp(11, new Timestamp(n.getActionDate().getTime()));
				else
					ps.setNull(11, Types.TIMESTAMP);

				if (n.getAssigneeIda() != null) ps.setBigDecimal(12, n.getAssigneeIda()); else ps.setNull(12, Types.NUMERIC);
				if (n.getAssigneeCr() != null)  ps.setBigDecimal(13, n.getAssigneeCr());  else ps.setNull(13, Types.NUMERIC);

				ps.addBatch();
			}
			ps.executeBatch();
			//LOGGER.info("Snapshot ORIGEN (cancelados) insertado: {} registros", lote.size());
		} catch (Exception e) {
			LOGGER.error("Error insertando snapshot origen cancelados", e);
		}
	}

	// =======================================
	// Paso 2: Borrar de PORT_NUM_CANCELADO por fechaProceso
	// =======================================
	public void deleteCanceladosPorFecha(Date fechaProceso) {
		String sql = "DELETE FROM PORT_NUM_CANCELADO WHERE ACTIONDATE = ?";
		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setTimestamp(1, new Timestamp(fechaProceso.getTime()));
			int eliminados = ps.executeUpdate();

			LOGGER.info("Cancelados borrados en PORT_NUM_CANCELADO para fecha {}: {} registros",
					fechaProceso, eliminados);

		} catch (Exception e) {
			LOGGER.error("Error borrando cancelados por fecha {}", fechaProceso, e);
		}
	}

	// =======================================
	// Paso 3: Insertar en PORT_NUM_CANCELADO (batch con fallback)
	// =======================================
	public int upsertHibridoCancelados(List<NumeroCancelado> origen, int totalFilasCsv) throws SQLException {
		int totalExitos = 0;

		try (Connection conn = dataSource.getConnection();
			 Statement st = conn.createStatement()) {

			// 1. Validar snapshot vs total CSV
			int totalSnapshot = 0;
			try (ResultSet rs = st.executeQuery(
					"SELECT COUNT(*) FROM SS_PORT_NUM_CANCELADO")) {
				if (rs.next()) {
					totalSnapshot = rs.getInt(1);
				}
			}

			//LOGGER.info("Validación snapshot vs CSV Cancelados -> Snapshot={}, CSV={}", totalSnapshot, totalFilasCsv);

			// 2. Si coincide → intentar MERGE express único desde snapshot
			if (totalSnapshot == totalFilasCsv) {
				//LOGGER.info("Snapshot completo Cancelados. Ejecutando MERGE express (único desde snapshot)...");

				String sql =
						"MERGE INTO PORT_NUM_CANCELADO t " +
								"USING ( " +
								"  SELECT portid, porttype, action, numberfrom, numberto, ismpp, " +
								"         rida, rcr, dida, dcr, actiondate, assigneeida, assigneecr " +
								"  FROM SS_PORT_NUM_CANCELADO " +
								") s " +
								"ON (t.numberfrom = s.numberfrom AND TRUNC(t.actiondate) = TRUNC(s.actiondate)) " +
								"WHEN MATCHED THEN UPDATE SET " +
								"   t.portid       = s.portid, " +
								"   t.porttype     = s.porttype, " +
								"   t.action       = s.action, " +
								"   t.numberto     = s.numberto, " +
								"   t.ismpp        = s.ismpp, " +
								"   t.rida         = s.rida, " +
								"   t.rcr          = s.rcr, " +
								"   t.dida         = s.dida, " +
								"   t.dcr          = s.dcr, " +
								//Se elimina actiondate del UPDATE
								"   t.assigneeida  = s.assigneeida, " +
								"   t.assigneecr   = s.assigneecr " +
								"WHEN NOT MATCHED THEN INSERT ( " +
								"   portid, porttype, action, numberfrom, numberto, ismpp, " +
								"   rida, rcr, dida, dcr, actiondate, assigneeida, assigneecr) " +
								"VALUES (s.portid, s.porttype, s.action, s.numberfrom, s.numberto, s.ismpp, " +
								"        s.rida, s.rcr, s.dida, s.dcr, s.actiondate, s.assigneeida, s.assigneecr)";

				try {
					totalExitos = st.executeUpdate(sql);
					//LOGGER.info("MERGE express ejecutado correctamente en Cancelados. Filas afectadas={}", totalExitos);

				} catch (SQLException ex) {
					//Aquí se cambia de estrategia
					LOGGER.error("MERGE express falló en Cancelados → rollback automático aplicado. "
							+ "Reintentando con modo seguro (batch+fallback).", ex);

					totalExitos = insertCanceladosBatchFallback(origen);
				}

			} else {
				// 3. Si NO coincide → fallback directo
				LOGGER.warn("Snapshot incompleto en Cancelados ({} vs {}). Ejecutando modo seguro (batch+fallback)...",
						totalSnapshot, totalFilasCsv);

				totalExitos = insertCanceladosBatchFallback(origen);
			}
		}

		return totalExitos;
	}


	// =======================================
	// Paso BATCH: inserción cancelados con fallback fila a fila
	// =======================================
	public int insertCanceladosBatchFallback(List<NumeroCancelado> lote) {
		final int BATCH_SIZE = 5000;
		int totalInsertados = 0;
		String sql = "INSERT INTO PORT_NUM_CANCELADO (" +
				"PORTID, PORTTYPE, ACTION, NUMBERFROM, NUMBERTO, ISMPP," +
				"RIDA, RCR, DIDA, DCR, ACTIONDATE, ASSIGNEEIDA, ASSIGNEECR) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {

			List<NumeroCancelado> bloque = new ArrayList<>();
			for (NumeroCancelado n : lote) {
				try {
					ps.setString(1, n.getPortId());
					ps.setString(2, n.getPortType());
					ps.setString(3, n.getAction());
					ps.setString(4, n.getNumberFrom());
					ps.setString(5, n.getNumberTo());
					ps.setString(6, n.getIsMpp());

					if (n.getRida() != null) ps.setBigDecimal(7, n.getRida()); else ps.setNull(7, Types.NUMERIC);
					if (n.getRcr() != null)  ps.setBigDecimal(8, n.getRcr());  else ps.setNull(8, Types.NUMERIC);
					if (n.getDida() != null) ps.setBigDecimal(9, n.getDida()); else ps.setNull(9, Types.NUMERIC);
					if (n.getDcr() != null)  ps.setBigDecimal(10, n.getDcr()); else ps.setNull(10, Types.NUMERIC);

					if (n.getActionDate() != null)
						ps.setTimestamp(11, new Timestamp(n.getActionDate().getTime()));
					else
						ps.setNull(11, Types.TIMESTAMP);

					if (n.getAssigneeIda() != null) ps.setBigDecimal(12, n.getAssigneeIda()); else ps.setNull(12, Types.NUMERIC);
					if (n.getAssigneeCr() != null)  ps.setBigDecimal(13, n.getAssigneeCr());  else ps.setNull(13, Types.NUMERIC);

					ps.addBatch();
					bloque.add(n);

					if (bloque.size() == BATCH_SIZE) {
						totalInsertados += ejecutarBatchConFallback(conn, sql, ps, bloque);
						bloque.clear();
					}
				} catch (Exception exFila) {
					LOGGER.warn("Error preparando fila cancelado {}: {}", n.getNumberFrom(), exFila.getMessage());
				}
			}

			// pendientes
			if (!bloque.isEmpty()) {
				totalInsertados += ejecutarBatchConFallback(conn, sql, ps, bloque);
			}

		} catch (Exception e) {
			LOGGER.error("Error general insertando cancelados batch", e);
		}
		return totalInsertados;
	}

	private int ejecutarBatchConFallback(Connection conn, String sql, PreparedStatement ps, List<NumeroCancelado> bloque) {
		int insertados = 0;
		try {
			ps.executeBatch();
			insertados = bloque.size();
			LOGGER.debug("Batch {} cancelados insertados OK", insertados);
		} catch (Exception exBatch) {
			LOGGER.error("Error batch {} cancelados, fallback fila a fila", bloque.size(), exBatch);
			for (NumeroCancelado f : bloque) {
				try (PreparedStatement psSingle = conn.prepareStatement(sql)) {
					psSingle.setString(1, f.getPortId());
					psSingle.setString(2, f.getPortType());
					psSingle.setString(3, f.getAction());
					psSingle.setString(4, f.getNumberFrom());
					psSingle.setString(5, f.getNumberTo());
					psSingle.setString(6, f.getIsMpp());

					if (f.getRida() != null) psSingle.setBigDecimal(7, f.getRida()); else psSingle.setNull(7, Types.NUMERIC);
					if (f.getRcr() != null)  psSingle.setBigDecimal(8, f.getRcr());  else psSingle.setNull(8, Types.NUMERIC);
					if (f.getDida() != null) psSingle.setBigDecimal(9, f.getDida()); else psSingle.setNull(9, Types.NUMERIC);
					if (f.getDcr() != null)  psSingle.setBigDecimal(10, f.getDcr()); else psSingle.setNull(10, Types.NUMERIC);

					if (f.getActionDate() != null)
						psSingle.setTimestamp(11, new Timestamp(f.getActionDate().getTime()));
					else
						psSingle.setNull(11, Types.TIMESTAMP);

					if (f.getAssigneeIda() != null) psSingle.setBigDecimal(12, f.getAssigneeIda()); else psSingle.setNull(12, Types.NUMERIC);
					if (f.getAssigneeCr() != null)  psSingle.setBigDecimal(13, f.getAssigneeCr());  else psSingle.setNull(13, Types.NUMERIC);

					psSingle.executeUpdate();
					insertados++;

					// log cada 10k
					if (insertados % 10000 == 0) {
						//LOGGER.info("Escritos {} registros en XML (cancelados)...", insertados);
					}

				} catch (Exception exFila) {
					LOGGER.warn("Fallo insertando cancelado {} en fallback: {}", f.getNumberFrom(), exFila.getMessage());
				}
			}
		}
		return insertados;
	}



	// =======================================
	// Paso 4: Eliminar de PORT_NUM_PORTADO (híbrido: express + batch+fallback)
	// =======================================
	public int deleteHibridoPortados(List<NumeroCancelado> origen, int totalFilasCsv) throws SQLException {
		int totalEliminados = 0;

		try (Connection conn = dataSource.getConnection();
			 Statement st = conn.createStatement()) {

			// 1. Validar snapshot vs total CSV
			int totalSnapshot = 0;
			try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM SS_PORT_NUM_CANCELADO")) {
				if (rs.next()) {
					totalSnapshot = rs.getInt(1);
				}
			}

			//LOGGER.info("Validación snapshot vs CSV (delete portados) -> Snapshot={}, CSV={}", totalSnapshot, totalFilasCsv);

			// 2. Si coincide → intentar DELETE express desde snapshot
			if (totalSnapshot == totalFilasCsv) {
				//LOGGER.info("Snapshot completo. Ejecutando DELETE express en PORT_NUM_PORTADO...");

				String sql =
						"DELETE FROM PORT_NUM_PORTADO p " +
								"WHERE EXISTS ( " +
								"   SELECT 1 FROM SS_PORT_NUM_CANCELADO s " +
								"   WHERE s.numberfrom = p.numberfrom " +
								")";

				try {
					totalEliminados = st.executeUpdate(sql);
					//LOGGER.info("DELETE express ejecutado correctamente. Filas eliminadas={}", totalEliminados);

				} catch (SQLException ex) {
					LOGGER.error("DELETE express falló → rollback automático aplicado. "
							+ "Reintentando con modo seguro (batch+fallback).", ex);

					totalEliminados = deleteFromPortadosBatchFallback(origen);
				}

			} else {
				// 3. Si NO coincide → fallback directo
				LOGGER.warn("Snapshot incompleto ({} vs {}). Ejecutando delete batch+fallback...",
						totalSnapshot, totalFilasCsv);

				totalEliminados = deleteFromPortadosBatchFallback(origen);
			}
		}

		return totalEliminados;
	}

	// =======================================
	// Paso 4: Batch con fallback por fila
	// =======================================
	private int deleteFromPortadosBatchFallback(List<NumeroCancelado> lote) {
		String sql = "DELETE FROM PORT_NUM_PORTADO WHERE NUMBERFROM=?";
		final int BATCH_SIZE = 5000;
		int totalEliminados = 0;

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {

			List<NumeroCancelado> bloque = new ArrayList<>();

			for (NumeroCancelado n : lote) {
				try {
					ps.setString(1, n.getNumberFrom());
					ps.setTimestamp(2, new Timestamp(n.getActionDate().getTime()));
					ps.addBatch();
					bloque.add(n);

					if (bloque.size() == BATCH_SIZE) {
						totalEliminados += ejecutarDeleteBatchConFallback(conn, sql, bloque);
						bloque.clear();
						ps.clearBatch();
					}
				} catch (Exception exFila) {
					LOGGER.warn("Error preparando fila portado {}: {}", n.getNumberFrom(), exFila.getMessage());
				}
			}

			// pendientes
			if (!bloque.isEmpty()) {
				totalEliminados += ejecutarDeleteBatchConFallback(conn, sql, bloque);
			}

		} catch (Exception e) {
			LOGGER.error("Error general borrando de portados", e);
		}
		return totalEliminados;
	}

	private int ejecutarDeleteBatchConFallback(Connection conn, String sql, List<NumeroCancelado> bloque) {
		int eliminados = 0;
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			for (NumeroCancelado n : bloque) {
				ps.setString(1, n.getNumberFrom());
				ps.setTimestamp(2, new Timestamp(n.getActionDate().getTime()));
				ps.addBatch();
			}
			ps.executeBatch();
			eliminados = bloque.size();
			LOGGER.debug("Batch {} portados eliminados OK", eliminados);
		} catch (Exception exBatch) {
			LOGGER.error("Error en batch delete {} portados, fallback fila a fila", bloque.size(), exBatch);
			for (NumeroCancelado f : bloque) {
				try (PreparedStatement psSingle = conn.prepareStatement(sql)) {
					psSingle.setString(1, f.getNumberFrom());
					psSingle.setTimestamp(2, new Timestamp(f.getActionDate().getTime()));
					psSingle.executeUpdate();
					eliminados++;

					// log cada 10k
					if (eliminados % 10000 == 0) {
						LOGGER.info("Escritos {} registros en XML (cancelados)...", eliminados);
					}

				} catch (Exception exFila) {
					LOGGER.warn("Fallo eliminando portado {} en fallback: {}", f.getNumberFrom(), exFila.getMessage());
				}
			}
		}
		return eliminados;
	}

	// =======================================
	// Paso 5: Updates de snapshot estadoFinalCanc
	// =======================================
	public void updateSnapshotEstadoFinalCanc() {
		try (Connection conn = dataSource.getConnection();
			 Statement st = conn.createStatement()) {

			// 1. Marcar como INSERTADO si el registro existe en PORT_NUM_CANCELADO
			st.executeUpdate(
					"UPDATE SS_PORT_NUM_CANCELADO s " +
							"SET ESTADO_FINAL_CANC = 'INSERTADO' " +
							"WHERE EXISTS ( " +
							"  SELECT 1 FROM PORT_NUM_CANCELADO c " +
							"  WHERE c.NUMBERFROM = s.NUMBERFROM " +
							"    AND TRUNC(c.ACTIONDATE) = TRUNC(s.ACTIONDATE) " +
							")"
			);

			// 2. Marcar como FALLIDO los que no se insertaron
			st.executeUpdate(
					"UPDATE SS_PORT_NUM_CANCELADO " +
							"SET ESTADO_FINAL_CANC = 'FALLIDO' " +
							"WHERE ESTADO_FINAL_CANC IS NULL"
			);

		} catch (Exception e) {
			LOGGER.error("Error actualizando ESTADO_FINAL_CANC", e);
		}
	}

	// =======================================
	// Paso 6: Updates de snapshot estadoFinalPort
	// =======================================
	public void updateSnapshotEstadoFinalPort() {
		try (Connection conn = dataSource.getConnection();
			 Statement st = conn.createStatement()) {

			// 1. Marcar como ELIMINADO cuando el número YA NO existe en portados
			st.executeUpdate(
					"UPDATE SS_PORT_NUM_CANCELADO s " +
							"SET ESTADO_FINAL_PORT = 'ELIMINADO' " +
							"WHERE NOT EXISTS ( " +
							"  SELECT 1 FROM PORT_NUM_PORTADO p " +
							"  WHERE p.NUMBERFROM = s.NUMBERFROM " +
							"    AND p.ACTIONDATE = s.ACTIONDATE)"
			);

			// 2. Los que queden sin estado_final_port se marcan como FALLIDO
			st.executeUpdate(
					"UPDATE SS_PORT_NUM_CANCELADO " +
							"SET ESTADO_FINAL_PORT = 'FALLIDO' " +
							"WHERE ESTADO_FINAL_PORT IS NULL"
			);

		} catch (Exception e) {
			LOGGER.error("Error actualizando ESTADO_FINAL_PORT", e);
		}
	}

	// =======================================
	// Paso 7: Totales desde snapshot CANCELADOS
	// =======================================
	public ResultadoValidacionCSV getTotalesSnapshot() {
		ResultadoValidacionCSV resultado = new ResultadoValidacionCSV();

		String sql =
				"SELECT " +
						" COUNT(*) AS TOTAL_ORIGEN, " +
						" SUM(CASE WHEN ESTADO_FINAL_CANC = 'INSERTADO' THEN 1 ELSE 0 END) AS TOTAL_INSERTADOS, " +
						" SUM(CASE WHEN ESTADO_FINAL_PORT = 'ELIMINADO' THEN 1 ELSE 0 END) AS TOTAL_ELIMINADOS, " +
						" SUM(CASE WHEN ESTADO_FINAL_CANC = 'FALLIDO' THEN 1 ELSE 0 END) AS TOTAL_FALLIDOS_INSERCION, " +
						" SUM(CASE WHEN ESTADO_FINAL_PORT = 'FALLIDO' THEN 1 ELSE 0 END) AS TOTAL_FALLIDOS_ELIMINACION, " +
						" SUM(CASE WHEN ESTADO_FINAL_CANC = 'INSERTADO' AND ESTADO_FINAL_PORT = 'ELIMINADO' THEN 1 ELSE 0 END) AS TOTAL_PROCESADOS " +
						"FROM SS_PORT_NUM_CANCELADO";

		try (Connection conn = dataSource.getConnection();
			 Statement st = conn.createStatement();
			 ResultSet rs = st.executeQuery(sql)) {

			if (rs.next()) {
				//resultado.setTotalOrigenCanc(rs.getInt("TOTAL_ORIGEN"));
				resultado.setTotalInsertadosCanc(rs.getInt("TOTAL_INSERTADOS"));
				resultado.setTotalEliminadosCanc(rs.getInt("TOTAL_ELIMINADOS"));
				resultado.setTotalFallidosInsercionCanc(rs.getInt("TOTAL_FALLIDOS_INSERCION"));
				resultado.setTotalFallidosEliminacionCanc(rs.getInt("TOTAL_FALLIDOS_ELIMINACION"));
				resultado.setTotalProcesadosCanc(rs.getInt("TOTAL_PROCESADOS"));
				//No seteamos totalFallidosCanc aquí,
				//se calcula automáticamente en ResultadoValidacionCSV
			}

		} catch (Exception e) {
			LOGGER.error("Error obteniendo totales snapshot cancelados", e);
		}

		return resultado;
	}

	// =======================================
	// PASO 9: Genera un XML con los cancelados fallidos,
	// usando BufferedWriter + StringBuilder para máxima velocidad.
	// =======================================

	/**
	 * Genera un XML con los cancelados fallidos (modo batch).
	 * Solo se genera cuando hay registros fallidos.
	 */
	public void generarXmlFallidosCanceladosBatch() throws Exception {
		//LOGGER.info("Iniciando generación de XML con cancelados fallidos (modo batch)...");

		final String SQL_SELECT =
				"SELECT PORTID, PORTTYPE, ACTION, NUMBERFROM, NUMBERTO, ISMPP, " +
						"       RIDA, RCR, DIDA, DCR, ACTIONDATE, ASSIGNEEIDA, ASSIGNEECR " +
						"FROM SS_PORT_NUM_CANCELADO " +
						"WHERE ESTADO_FINAL_PORT = 'FALLIDO'";

		String basePath = paramService.getParamByName("port_XMLLOG_path.portados");
		if (StringUtils.isEmpty(basePath)) {
			LOGGER.warn("Parametro port_XMLLOG_path.portados no definido, usando directorio actual");
			basePath = ".";
		}
		File dir = new File(basePath);
		if (!dir.exists()) {
			LOGGER.warn("Directorio {} no existe, verificar configuración de parámetros", basePath);
		}

		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, -1);
		String fechaArchivo = new SimpleDateFormat("yyyyMMdd").format(cal.getTime());
		File outFile = new File(dir, "NumbersDeleted-" + fechaArchivo + ".xml");

		SimpleDateFormat sdfActionDate = new SimpleDateFormat("yyyyMMddHHmmss");

		int total = 0;
		StringBuilder xmlContent = new StringBuilder(1024 * 1024);

		xmlContent.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		xmlContent.append("<NPCData>\n");
		xmlContent.append("  <MessageName>Porting Data - Cancelados</MessageName>\n");

		// Timestamp = fecha actual -1
		String tsEncabezado = new SimpleDateFormat("yyyyMMddHHmmss").format(cal.getTime());
		xmlContent.append("  <Timestamp>").append(tsEncabezado).append("</Timestamp>\n");

		xmlContent.append("  <NumberOfMessages>PLACEHOLDER</NumberOfMessages>\n");
		xmlContent.append("  <PortDataList>\n");

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(SQL_SELECT,
					 ResultSet.TYPE_FORWARD_ONLY,
					 ResultSet.CONCUR_READ_ONLY);
			 ResultSet rs = ps.executeQuery()) {

			ps.setFetchSize(2000);

			while (rs.next()) {
				total++;
				xmlContent.append("    <PortData>\n")
						.append("      <PortID>").append(rs.getString("PORTID")).append("</PortID>\n")
						.append("      <PortType>").append(rs.getString("PORTTYPE")).append("</PortType>\n")
						.append("      <Action>").append(rs.getString("ACTION")).append("</Action>\n")
						.append("      <NumberRanges>\n")
						.append("        <NumberRange>\n")
						.append("          <NumberFrom>").append(rs.getString("NUMBERFROM")).append("</NumberFrom>\n")
						.append("          <NumberTo>").append(rs.getString("NUMBERTO")).append("</NumberTo>\n")
						.append("          <isMPP>").append(rs.getString("ISMPP")).append("</isMPP>\n")
						.append("        </NumberRange>\n")
						.append("      </NumberRanges>\n")
						.append("      <RIDA>").append(rs.getString("RIDA")).append("</RIDA>\n")
						.append("      <RCR>").append(rs.getString("RCR")).append("</RCR>\n")
						.append("      <DIDA>").append(rs.getString("DIDA")).append("</DIDA>\n")
						.append("      <DCR>").append(rs.getString("DCR")).append("</DCR>\n")
						.append("      <AssigneeIDA>").append(rs.getString("ASSIGNEEIDA")).append("</AssigneeIDA>\n")
						.append("      <AssigneeCR>").append(rs.getString("ASSIGNEECR")).append("</AssigneeCR>\n")
						.append("      <ActionDate>").append(sdfActionDate.format(new Date())).append("</ActionDate>\n")
						.append("    </PortData>\n");
			}
		}

		if (total == 0) {
			//("No se generó XML de cancelados fallidos: no hay registros.");
			return;
		}

		xmlContent.append("  </PortDataList>\n");
		xmlContent.append("</NPCData>\n");

		// Reemplazar placeholder con el total real
		int idx = xmlContent.indexOf("PLACEHOLDER");
		if (idx != -1) {
			xmlContent.replace(idx, idx + "PLACEHOLDER".length(), String.valueOf(total));
		}

		try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
				new FileOutputStream(outFile), "UTF-8"), 131072)) {
			writer.write(xmlContent.toString());
		}

	}



}
