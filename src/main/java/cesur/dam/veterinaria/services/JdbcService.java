package cesur.dam.veterinaria.services;

import cesur.dam.veterinaria.records.VisitaRecord;
import cesur.dam.veterinaria.records.MascotaRecord;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    // Constantes para simplificar el examen; en un proyecto real irían en variables de entorno.
    private static final String URL = "jdbc:mysql://localhost:3310/veterinaria?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USUARIO = "user";
    private static final String CLAVE = "pwd";

    private Connection abrirConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public boolean probarConexion() {
        try (Connection conexion = abrirConexion()) {
            return conexion.isValid(2);
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo conectar con la base de datos", e);
        }
    }

    public int importarMascotas(List<MascotaRecord> mascotas) {
        int importados = 0;
        try (Connection conexion = abrirConexion()) {
            conexion.setAutoCommit(false);
            try {
                for (MascotaRecord mascota : mascotas) {
                    if (!existeMascota(conexion, mascota.nombre(), mascota.nombreDueno())) {
                        int mascotaId = insertarMascota(conexion, mascota);
                        for (VisitaRecord visita : mascota.visitas()) {
                            insertarVisita(conexion, mascotaId, visita.fecha(), visita.motivo(), visita.importe());
                        }
                        importados++;
                    }
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al importar los mascotas", e);
        }
        return importados;
    }

    private boolean existeMascota(Connection conexion, String nombre, String nombreDueno) throws SQLException {
        String sql = "SELECT id FROM mascota WHERE nombre = ? AND nombre_dueno = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, nombreDueno);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int insertarMascota(Connection conexion, MascotaRecord mascota) throws SQLException {
        String sql = "INSERT INTO mascota (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, mascota.nombre());
            ps.setString(2, mascota.especie());
            // setObject acepta LocalDate y null; con setDate habría que convertir a java.sql.Date.
            ps.setObject(3, mascota.fechaNacimiento());
            ps.setString(4, mascota.nombreDueno());
            ps.setString(5, mascota.telefonoDueno());
            ps.setObject(6, mascota.ultimaVisita());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    private void insertarVisita(Connection conexion, int mascotaId, LocalDate fecha, String motivo, BigDecimal importe)
            throws SQLException {
        String sql = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setObject(1, fecha);
            ps.setString(2, motivo);
            ps.setBigDecimal(3, importe);
            ps.setInt(4, mascotaId);
            ps.executeUpdate();
        }
    }

    public boolean registrarVisita(Integer mascotaId, LocalDate fecha, String motivo, BigDecimal importe) {
        if (mascotaId == null || fecha == null || importe == null) {
            throw new IllegalArgumentException("El mascota, la fecha y el importe son obligatorios");
        }
        try (Connection conexion = abrirConexion()) {
            conexion.setAutoCommit(false);
            try {
                if (!existeMascotaPorId(conexion, mascotaId)) {
                    return false;
                }
                insertarVisita(conexion, mascotaId, fecha, motivo, importe);
                actualizarUltimaVisita(conexion, mascotaId, fecha);
                conexion.commit();
                return true;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar la visita", e);
        }
    }

    private boolean existeMascotaPorId(Connection conexion, int mascotaId) throws SQLException {
        String sql = "SELECT id FROM mascota WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, mascotaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void actualizarUltimaVisita(Connection conexion, int mascotaId, LocalDate fecha) throws SQLException {
        String sql = "UPDATE mascota SET ultima_visita = ? WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setObject(1, fecha);
            ps.setInt(2, mascotaId);
            ps.executeUpdate();
        }
    }

    public Map<Integer, BigDecimal> facturacionPorMascota() {
        String sql = "SELECT cl.id, COALESCE(SUM(ci.importe), 0) AS total "
                + "FROM mascota cl LEFT JOIN visita ci ON ci.mascota_id = cl.id "
                + "GROUP BY cl.id ORDER BY cl.id";
        Map<Integer, BigDecimal> totales = new HashMap<>();
        try (Connection conexion = abrirConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                totales.put(rs.getInt("id"), rs.getBigDecimal("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al calcular la facturación", e);
        }
        return totales;
    }
}
