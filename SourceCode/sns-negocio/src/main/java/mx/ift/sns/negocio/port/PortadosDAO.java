package mx.ift.sns.negocio.port;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import mx.ift.sns.negocio.conf.IParametrosService;
import mx.ift.sns.negocio.ng.model.ResultadoValidacionCSV;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mx.ift.sns.modelo.port.NumeroPortado;
import mx.ift.sns.utils.dbConnection.ConnectionBD;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.Query;
import javax.sql.DataSource;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;


@Stateless
public class PortadosDAO {

	private static final Logger LOGGER = LoggerFactory.getLogger(PortadosDAO.class);

	public static class ControlResultado {
		private final int totalOrigen;
		private final int totalInsertados;
		private final int totalActualizados;
		private final int totalFallidos;
		private final int totalOk;
		private final int totalDiferentes;
		private final int totalFallidosLista;
		private final java.nio.file.Path csvFallidosPath;

		public ControlResultado(int totalOrigen,
								int totalInsertados,
								int totalActualizados,
								int totalFallidos,
								int totalOk,
								int totalDiferentes,
								int totalFallidosLista,
								java.nio.file.Path csvFallidosPath) {
			this.totalOrigen = totalOrigen;
			this.totalInsertados = totalInsertados;
			this.totalActualizados = totalActualizados;
			this.totalFallidos = totalFallidos;
			this.totalOk = totalOk;
			this.totalDiferentes = totalDiferentes;
			this.totalFallidosLista = totalFallidosLista;
			this.csvFallidosPath = csvFallidosPath;
		}

		public int getTotalOrigen() {
			return totalOrigen;
		}

		public int getTotalInsertados() {
			return totalInsertados;
		}

		public int getTotalActualizados() {
			return totalActualizados;
		}

		public int getTotalFallidos() {
			return totalFallidos;
		}

		public int getTotalOk() {
			return totalOk;
		}

		public int getTotalDiferentes() {
			return totalDiferentes;
		}

		public int getTotalFallidosLista() {
			return totalFallidosLista;
		}

		public java.nio.file.Path getCsvFallidosPath() {
			return csvFallidosPath;
		}
	}

	private String buildPlaceholders(int n) {
		StringBuilder sb = new StringBuilder();
		for (int j = 0; j < n; j++) {
			if (j > 0) sb.append(',');
			sb.append('?');
		}
		return sb.toString();
	}


	//FJAH 26052025
	public PortadosDAO() {
		// Constructor vacío requerido por EJB
	}

	final int BATCH_SIZE = 5000;

	@Resource(lookup = "jdbc/SNS")
	private DataSource dataSource;

	private final ReentrantLock lock = new ReentrantLock();
	private static final long LOCK_TIMEOUT = 30; // segundos

	/**
	 * Servicio configuracion.
	 */
	@EJB
	private IParametrosService paramService;

	public void update(NumeroPortado numero) throws SQLException {
		LOGGER.debug("Iniciando actualización para número: {}", numero.getNumberFrom());

		if (!acquireLockWithTimeout()) {
			throw new SQLException("No se pudo adquirir el lock para actualización");
		}

		try {
			executeUpdateTransaction(numero);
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

	private void executeUpdateTransaction(NumeroPortado numero) throws SQLException {
		try (Connection conn = dataSource.getConnection()) {
			if (existeNumeroPortado(conn, numero.getNumberFrom())) {
				actualizarNumeroPortado(conn, numero);
			} else {
				insertarNumeroPortado(conn, numero);
			}
		}
	}

	private void insertarNumeroPortado(Connection conn, NumeroPortado numero) throws SQLException {
		final String sql = "INSERT INTO port_num_portado (PORTID, PORTTYPE, ACTION, NUMBERFROM, " +
				"NUMBERTO, ISMPP, RIDA, RCR, DIDA, DCR, ACTIONDATE) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			setInsertParameters(ps, numero);
			int affectedRows = ps.executeUpdate();
			LOGGER.debug("Número {} insertado correctamente. Filas afectadas: {}",
					numero.getNumberFrom(), affectedRows);
		}
	}

	private void setInsertParameters(PreparedStatement ps, NumeroPortado numero) throws SQLException {
		ps.setString(1, numero.getPortId());
		ps.setString(2, numero.getPortType());
		ps.setString(3, numero.getAction());
		ps.setString(4, numero.getNumberFrom());
		ps.setString(5, numero.getNumberTo());
		ps.setString(6, numero.getIsMpp());
		ps.setInt(7, toInt(numero.getRida()));
		ps.setInt(8, toInt(numero.getRcr()));

		// Manejo especial para DIDA y DCR como en el código original
		if (numero.getDida() != null && !"null".equals(numero.getDida().toString())) {
			ps.setInt(9, toInt(numero.getDida()));
		} else {
			ps.setNull(9, java.sql.Types.INTEGER);
			//LOGGER.info("+++++++-------------Dida null");
		}

		if (numero.getDcr() != null && !"null".equals(numero.getDcr().toString())) {
			ps.setInt(10, toInt(numero.getDcr()));
		} else {
			ps.setNull(10, java.sql.Types.INTEGER);
			//LOGGER.info("+++++++-------------DCR null");
		}

		ps.setTimestamp(11, numero.getActionDate());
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

	private void actualizarNumeroPortado(Connection conn, NumeroPortado numero) throws SQLException {
		final String sql = "UPDATE port_num_portado SET PORTID=?, PORTTYPE=?, ACTION=?, "
				+ "NUMBERFROM=?, NUMBERTO=?, ISMPP=?, RIDA=?, RCR=?, DIDA=?, DCR=?, "
				+ "ACTIONDATE=? WHERE NUMBERFROM=?";

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			setUpdateParameters(ps, numero);
			int affectedRows = ps.executeUpdate();
			LOGGER.debug("Número {} actualizado correctamente. Filas afectadas: {}",
					numero.getNumberFrom(), affectedRows);
		}
	}

	private void setUpdateParameters(PreparedStatement ps, NumeroPortado numero) throws SQLException {
		ps.setString(1, numero.getPortId());
		ps.setString(2, numero.getPortType());
		ps.setString(3, numero.getAction());
		ps.setString(4, numero.getNumberFrom());
		ps.setString(5, numero.getNumberTo());
		ps.setString(6, numero.getIsMpp());
		ps.setInt(7, toInt(numero.getRida()));
		ps.setInt(8, toInt(numero.getRcr()));
		ps.setObject(9, numero.getDida(), java.sql.Types.INTEGER);
		ps.setObject(10, numero.getDcr(), java.sql.Types.INTEGER);
		ps.setTimestamp(11, numero.getActionDate());
		ps.setString(12, numero.getNumberFrom());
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

	@PostConstruct
	public void init() {

	}

	// =========================================================
	// SNAPSHOTS HIBRIDO FALLBACK 27.08.2025
	// =========================================================

	// =========================================================
	// Paso Sub0: limpiar snapshots persistentes
	// =========================================================
	public void limpiarSnapshotPortado() {
		final String SQL = "DELETE FROM SS_PORT_NUM_PORTADO";
		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(SQL)) {

			int borrados = ps.executeUpdate();

		} catch (Exception e) {
			LOGGER.error("Error limpiando SS_PORT_NUM_PORTADO", e);
		}
	}

	/**
	 * Paso 1: Inserta en snapshot las filas originales del archivo procesado (estado ORIGEN).
	 */
	public void insertSnapshotOrigen(List<NumeroPortado> lote) throws SQLException {
		final String SQL =
				"INSERT INTO SS_PORT_NUM_PORTADO " +
						"(PORTID, PORTTYPE, ACTION, NUMBERFROM, NUMBERTO, ISMPP, RIDA, RCR, DIDA, DCR, ACTIONDATE, ESTADO, FECHA_SNAPSHOT) " +
						"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'ORIGEN', SYSDATE)";

		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = dataSource.getConnection();
			ps = conn.prepareStatement(SQL);

			for (NumeroPortado n : lote) {
				ps.setString(1, n.getPortId());
				ps.setString(2, n.getPortType());
				ps.setString(3, n.getAction());

				//Trim en los números para que no entren con espacios
				ps.setString(4, n.getNumberFrom() != null ? n.getNumberFrom().trim() : null);
				ps.setString(5, n.getNumberTo() != null ? n.getNumberTo().trim() : null);

				ps.setString(6, n.getIsMpp());
				ps.setBigDecimal(7, n.getRida());
				ps.setBigDecimal(8, n.getRcr());
				ps.setBigDecimal(9, n.getDida());
				ps.setBigDecimal(10, n.getDcr());
				ps.setTimestamp(11, n.getActionDate());
				ps.addBatch();
			}
			ps.executeBatch();
		} finally {
			if (ps != null) try {
				ps.close();
			} catch (Exception ignore) {
			}
			if (conn != null) try {
				conn.close();
			} catch (Exception ignore) {
			}
		}
	}

	/**
	 * PASO 2: Clasifica los registros del snapshot ORIGEN como INSERTAR o ACTUALIZAR.
	 */
	public void clasificarSnapshot() throws SQLException {
		final String SQL =
				"UPDATE SS_PORT_NUM_PORTADO s " +
						"SET ESTADO = ( " +
						"   SELECT CASE WHEN COUNT(*) > 0 THEN 'ACTUALIZAR' ELSE 'INSERTAR' END " +
						"   FROM PORT_NUM_PORTADO t " +
						"   WHERE t.NUMBERFROM = s.NUMBERFROM " +
						") " +
						"WHERE s.ESTADO = 'ORIGEN'";

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(SQL)) {
			ps.executeUpdate();
		}
	}

	/**
	 * PASO 3: Actualiza PORT_NUM_PORTADO de maner hibridad
	 * HIBRIDO lectura directa SNAPSHOT_PORT_NUM_PORTADO
	 * FALLBACK lectura directa del CSV
	 */

	public int upsertHibrido(List<NumeroPortado> origen, int totalFilasCsv) throws SQLException {

		int totalExitos = 0;

		try (Connection conn = dataSource.getConnection();
			 Statement st = conn.createStatement()) {

			// 1. Validar snapshot vs total CSV
			int totalSnapshot = 0;
			try (ResultSet rs = st.executeQuery(
					"SELECT COUNT(*) FROM SS_PORT_NUM_PORTADO")) {
				if (rs.next()) {
					totalSnapshot = rs.getInt(1);
				}
			}

			// 2. Si coincide → intentar MERGE único desde snapshot
			if (totalSnapshot == totalFilasCsv) {

				String sql =
						"MERGE INTO PORT_NUM_PORTADO t " +
								"USING ( " +
								"  SELECT portid, porttype, action, numberfrom, numberto, actiondate, " +
								"         ismpp, rida, rcr, dida, dcr " +
								"  FROM SS_PORT_NUM_PORTADO " +
								") s " +
								"ON (t.numberfrom = s.numberfrom) " +  //Sin TRIM(), índice usable
								"WHEN MATCHED THEN UPDATE SET " +
								"   t.portid     = s.portid, " +
								"   t.porttype   = s.porttype, " +
								"   t.action     = s.action, " +
								"   t.numberto   = s.numberto, " +
								"   t.actiondate = s.actiondate, " +
								"   t.ismpp      = s.ismpp, " +
								"   t.rida       = s.rida, " +
								"   t.rcr        = s.rcr, " +
								"   t.dida       = s.dida, " +
								"   t.dcr        = s.dcr " +
								"WHEN NOT MATCHED THEN INSERT " +
								" (portid, porttype, action, numberfrom, numberto, actiondate, ismpp, rida, rcr, dida, dcr) " +
								"VALUES (s.portid, s.porttype, s.action, s.numberfrom, s.numberto, " +
								"        s.actiondate, s.ismpp, s.rida, s.rcr, s.dida, s.dcr)";

				try {
					totalExitos = st.executeUpdate(sql);

				} catch (SQLException ex) {
					//Aquí se cambia de estrategia
					LOGGER.error("MERGE express falló → rollback automático aplicado. "
							+ "Reintentando con modo seguro (recorrido CSV + fallback).", ex);

					totalExitos = upsertMergeBatchUnionAll(origen);
				}

			} else {
				// 3. Si NO coincide → fallback directo
				LOGGER.warn("Snapshot incompleto ({} vs {}). Ejecutando modo seguro (recorrido CSV)...",
						totalSnapshot, totalFilasCsv);

				totalExitos = upsertMergeBatchUnionAll(origen);
			}
		}

		return totalExitos;
	}

	/**
	 * Upsert con MERGE en bloques de 5,000 filas.
	 * - Construye dinámicamente un MERGE con SELECT ... UNION ALL ...
	 * - Cada bloque se ejecuta como un único SQL (rápido en Oracle).
	 * - Si un bloque falla, hace fallback fila a fila.
	 *
	 * @param origen lista de registros a procesar
	 * @return total de filas exitosas
	 */

	public int upsertMergeBatchUnionAll(List<NumeroPortado> origen) throws SQLException {
		final int BLOCK_SIZE = 500;
		int totalExitos = 0;

		try (Connection conn = dataSource.getConnection();
			 Statement st = conn.createStatement()) {

			for (int start = 0; start < origen.size(); start += BLOCK_SIZE) {
				int end = Math.min(start + BLOCK_SIZE, origen.size());
				List<NumeroPortado> subList = origen.subList(start, end);

				// Log normal o especial si es el último bloque
				if (end == origen.size() && (end - start) < BLOCK_SIZE) {
					LOGGER.info("Procesando último bloque SOBRANTE: {} filas ({}-{})",
							subList.size(), start, end - 1);
				} else {
					LOGGER.info("Procesando bloque completo: {} filas ({}-{})",
							subList.size(), start, end - 1);
				}

				// Armar SQL dinámico con UNION ALL
				StringBuilder sb = new StringBuilder();
				sb.append("MERGE INTO PORT_NUM_PORTADO t ")
						.append("USING (");

				for (int i = 0; i < subList.size(); i++) {
					NumeroPortado n = subList.get(i);
					if (i > 0) sb.append(" UNION ALL ");

					sb.append("SELECT ")
							.append(quote(n.getPortId())).append(" AS portid, ")
							.append(quote(n.getPortType())).append(" AS porttype, ")
							.append(quote(n.getAction())).append(" AS action, ")
							.append(quote(n.getNumberFrom())).append(" AS nf, ")
							.append(quote(n.getNumberTo())).append(" AS nt, ")
							.append(toSqlTimestamp(n.getActionDate())).append(" AS ad, ")
							.append(quote(n.getIsMpp())).append(" AS mp, ")
							.append(toSqlNumber(n.getRida())).append(" AS rida, ")
							.append(toSqlNumber(n.getRcr())).append(" AS rcr, ")
							.append(toSqlNumber(n.getDida())).append(" AS dida, ")
							.append(toSqlNumber(n.getDcr())).append(" AS dcr ")
							.append("FROM dual");
				}

				sb.append(") s ")
						.append("ON (TRIM(t.numberfrom) = TRIM(s.nf)) ")
						.append("WHEN MATCHED THEN UPDATE SET ")
						.append(" t.portid = s.portid, ")
						.append(" t.porttype = s.porttype, ")
						.append(" t.action = s.action, ")
						.append(" t.numberto = s.nt, ")
						.append(" t.actiondate = s.ad, ")
						.append(" t.ismpp = s.mp, ")
						.append(" t.rida = s.rida, ")
						.append(" t.rcr = s.rcr, ")
						.append(" t.dida = s.dida, ")
						.append(" t.dcr = s.dcr ")
						.append("WHEN NOT MATCHED THEN INSERT ")
						.append(" (portid, porttype, action, numberfrom, numberto, actiondate, ismpp, rida, rcr, dida, dcr) ")
						.append("VALUES (s.portid, s.porttype, s.action, s.nf, s.nt, s.ad, s.mp, s.rida, s.rcr, s.dida, s.dcr)");

				String sql = sb.toString();

				try {
					int rows = st.executeUpdate(sql);
					totalExitos += rows;
				} catch (SQLException ex) {
					LOGGER.error("Error en bloque {}-{}, entrando a fallback fila por fila", start, end - 1, ex);
					for (int j = start; j < end; j++) {
						try {
							NumeroPortado n = origen.get(j);
							int r = mergeSingle(conn, n);
							totalExitos += r;
						} catch (SQLException e2) {
							LOGGER.warn("Falló fila {} con numberFrom={}", j, origen.get(j).getNumberFrom(), e2);
						}
					}
				}
			}
		}
		return totalExitos;
	}

	/**
	 * Escapa strings para SQL (maneja NULL y comillas simples).
	 */
	private String quote(String val) {
		if (val == null) return "NULL";
		return "'" + val.trim().replace("'", "''") + "'";
	}

	/**
	 * Convierte BigDecimal a SQL literal.
	 */
	private String toSqlNumber(BigDecimal val) {
		return (val != null) ? val.toPlainString() : "NULL";
	}

	/**
	 * Convierte Timestamp a SQL TO_TIMESTAMP.
	 */
	private String toSqlTimestamp(Timestamp ts) {
		if (ts == null) return "NULL";
		String formatted = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(ts);
		return "TO_TIMESTAMP('" + formatted + "', 'YYYY-MM-DD HH24:MI:SS')";
	}

	/**
	 * MERGE individual como fallback.
	 */
	private int mergeSingle(Connection conn, NumeroPortado n) throws SQLException {
		final String SQL =
				"MERGE INTO PORT_NUM_PORTADO t " +
						"USING (SELECT ? nf, ? portid, ? porttype, ? action, ? nt, ? ad, ? mp, ? rida, ? rcr, ? dida, ? dcr FROM dual) s " +
						"ON (TRIM(t.numberfrom) = TRIM(s.nf)) " +
						"WHEN MATCHED THEN UPDATE SET " +
						" t.portid = s.portid, " +
						" t.porttype = s.porttype, " +
						" t.action = s.action, " +
						" t.numberto = s.nt, " +
						" t.actiondate = s.ad, " +
						" t.ismpp = s.mp, " +
						" t.rida = s.rida, " +
						" t.rcr = s.rcr, " +
						" t.dida = s.dida, " +
						" t.dcr = s.dcr " +
						"WHEN NOT MATCHED THEN INSERT " +
						" (numberfrom, portid, porttype, action, numberto, actiondate, ismpp, rida, rcr, dida, dcr) " +
						"VALUES (s.nf, s.portid, s.porttype, s.action, s.nt, s.ad, s.mp, s.rida, s.rcr, s.dida, s.dcr)";

		try (PreparedStatement ps = conn.prepareStatement(SQL)) {
			ps.setString(1, n.getNumberFrom());
			ps.setString(2, n.getPortId());
			ps.setString(3, n.getPortType());
			ps.setString(4, n.getAction());
			ps.setString(5, n.getNumberTo());
			ps.setTimestamp(6, n.getActionDate());
			ps.setString(7, n.getIsMpp());
			ps.setBigDecimal(8, n.getRida());
			ps.setBigDecimal(9, n.getRcr());
			ps.setBigDecimal(10, n.getDida());
			ps.setBigDecimal(11, n.getDcr());
			return ps.executeUpdate();
		}
	}

	/**
	 * PASO 4.1: Actualiza ESTADO_FINAL para registros con ESTADO=INSERTAR.
	 * Si existen en PORT_NUM_PORTADO → INSERTADO, si no → FALLIDO.
	 */
	public void actualizarEstadoFinalInsertar() throws SQLException {
		final String SQL =
				"UPDATE SS_PORT_NUM_PORTADO s " +
						"SET ESTADO_FINAL = ( " +
						"   SELECT CASE WHEN COUNT(*) > 0 THEN 'INSERTADO' ELSE 'FALLIDO' END " +
						"   FROM PORT_NUM_PORTADO t " +
						"   WHERE t.NUMBERFROM = s.NUMBERFROM " +
						") " +
						"WHERE s.ESTADO = 'INSERTAR'";

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(SQL)) {
			ps.executeUpdate();
		}
	}

	/**
	 * PASO 4.2: Actualiza ESTADO_FINAL para registros con ESTADO=ACTUALIZAR.
	 * - Si no existe en PORT_NUM_PORTADO → FALLIDO
	 * - Si existe con todos los campos iguales → ACTUALIZADO
	 * - Si existe pero hay diferencias → FALLIDO
	 */
	public void actualizarEstadoFinalActualizar() throws SQLException {
		final String SQL =
				"UPDATE SS_PORT_NUM_PORTADO s " +
						"SET ESTADO_FINAL = ( " +
						"   SELECT CASE " +
						"            WHEN NOT EXISTS ( " +
						"               SELECT 1 FROM PORT_NUM_PORTADO t WHERE t.NUMBERFROM = s.NUMBERFROM " +
						"            ) THEN 'FALLIDO' " +
						"            WHEN EXISTS ( " +
						"               SELECT 1 FROM PORT_NUM_PORTADO t " +
						"               WHERE t.NUMBERFROM = s.NUMBERFROM " +
						"                 AND NVL(s.PORTID,'x')   = NVL(t.PORTID,'x') " +
						"                 AND NVL(s.PORTTYPE,'x') = NVL(t.PORTTYPE,'x') " +
						"                 AND NVL(s.ACTION,'x')   = NVL(t.ACTION,'x') " +
						"                 AND NVL(s.NUMBERTO,'x') = NVL(t.NUMBERTO,'x') " +
						"                 AND NVL(s.ISMPP,'x')    = NVL(t.ISMPP,'x') " +
						"                 AND NVL(s.RIDA,-1)      = NVL(t.RIDA,-1) " +
						"                 AND NVL(s.RCR,-1)       = NVL(t.RCR,-1) " +
						"                 AND NVL(s.DIDA,-1)      = NVL(t.DIDA,-1) " +
						"                 AND NVL(s.DCR,-1)       = NVL(t.DCR,-1) " +
						"            ) THEN 'ACTUALIZADO' " +
						"            ELSE 'FALLIDO' " +
						"          END " +
						"   FROM dual " +
						") " +
						"WHERE s.ESTADO = 'ACTUALIZAR'";

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(SQL)) {
			int updated = ps.executeUpdate();
		}
	}

	/**
	 * Paso 5: Totales desde snapshot PORTADOS
	 */
	public ResultadoValidacionCSV getTotalesSnapshotPortados() {
		ResultadoValidacionCSV resultado = new ResultadoValidacionCSV();

		String sql =
				"SELECT " +
						" COUNT(*) AS TOTAL_ORIGEN, " +
						" SUM(CASE WHEN ESTADO_FINAL = 'INSERTADO' THEN 1 ELSE 0 END) AS TOTAL_INSERTADOS, " +
						" SUM(CASE WHEN ESTADO_FINAL = 'ACTUALIZADO' THEN 1 ELSE 0 END) AS TOTAL_ACTUALIZADOS, " +
						" SUM(CASE WHEN ESTADO_FINAL = 'FALLIDO' THEN 1 ELSE 0 END) AS TOTAL_NOPERSISTIDOS, " +
						" SUM(CASE WHEN ESTADO = 'INSERTAR' THEN 1 ELSE 0 END) AS TOTAL_PENDIENTES_INSERTAR, " +
						" SUM(CASE WHEN ESTADO = 'ACTUALIZAR' THEN 1 ELSE 0 END) AS TOTAL_PENDIENTES_ACTUALIZAR " +
						"FROM SS_PORT_NUM_PORTADO";

		try (Connection conn = dataSource.getConnection();
			 Statement st = conn.createStatement();
			 ResultSet rs = st.executeQuery(sql)) {

			if (rs.next()) {
				//resultado.setTotalOrigen(rs.getInt("TOTAL_ORIGEN"));
				resultado.setTotalProcesados(rs.getInt("TOTAL_INSERTADOS") + rs.getInt("TOTAL_ACTUALIZADOS"));
				resultado.setTotalInsertados(rs.getInt("TOTAL_INSERTADOS"));
				resultado.setTotalActualizados(rs.getInt("TOTAL_ACTUALIZADOS"));
				resultado.setTotalNoPersistidos(rs.getInt("TOTAL_NOPERSISTIDOS"));

				// Nuevas variables que pediste
				resultado.setTotalPendientesInsertar(rs.getInt("TOTAL_PENDIENTES_INSERTAR"));
				resultado.setTotalPendientesActualizar(rs.getInt("TOTAL_PENDIENTES_ACTUALIZAR"));
			}

		} catch (Exception e) {
			LOGGER.error("Error obteniendo totales snapshot portados", e);
		}

		return resultado;
	}

	/**
	 * PASO 7: Genera un XML con los no persistidos (fallidos),
	 * usando BufferedWriter + StringBuilder para máxima velocidad.
	 * Solo se genera cuando hay registros fallidos.
	 */
	public void generarXmlFallidosBatch() throws Exception {

		final String SQL_SELECT =
				"SELECT PORTID, PORTTYPE, ACTION, NUMBERFROM, NUMBERTO, ISMPP, " +
						"       RIDA, RCR, DIDA, DCR, ACTIONDATE " +
						"FROM SS_PORT_NUM_PORTADO " +
						"WHERE ESTADO_FINAL='FALLIDO'";

		// Ruta salida
		String basePath = paramService.getParamByName("port_XMLLOG_path.portados");
		if (StringUtils.isEmpty(basePath)) {
			LOGGER.warn("Parametro port_XMLLOG_path.portados no definido, usando directorio actual");
			basePath = ".";
		}
		File dir = new File(basePath);
		if (!dir.exists()) {
			LOGGER.warn("Directorio {} no existe, verificar configuración de parámetros", basePath);
		}

		// Nombre archivo: fecha actual -1
		Calendar calArchivo = Calendar.getInstance();
		calArchivo.add(Calendar.DATE, -1);
		String fechaArchivo = new SimpleDateFormat("yyyyMMdd").format(calArchivo.getTime());
		File outFile = new File(dir, "NumbersPorted-" + fechaArchivo + ".xml");

		// Timestamp encabezado: fecha actual -1 (con hora)
		String tsEncabezado = new SimpleDateFormat("yyyyMMddHHmmss").format(calArchivo.getTime());

		// ActionDate por registro: fecha/hora actual
		String actionDateActual = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

		int total = 0;
		StringBuilder xmlContent = new StringBuilder(1024 * 1024); // buffer inicial de 1 MB

		// Encabezado inicial
		xmlContent.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		xmlContent.append("<NPCData>\n");
		xmlContent.append("  <MessageName>Porting Data</MessageName>\n");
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
						.append("      <ActionDate>").append(actionDateActual).append("</ActionDate>\n")
						.append("    </PortData>\n");

				if (total % 10000 == 0) {
					LOGGER.info("Escritos {} registros en XML (portados)...", total);
				}
			}
		}

		if (total == 0) {
			LOGGER.error("No se generó XML de portados fallidos: no hay registros.");
			return;
		}

		xmlContent.append("  </PortDataList>\n");
		xmlContent.append("</NPCData>\n");

		// Reemplazar el marcador con el total real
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
