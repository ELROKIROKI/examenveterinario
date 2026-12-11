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
}
