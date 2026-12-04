package Datos;

import Logica.Alerta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class daoAlerta {

    public boolean insertar(Alerta alerta) throws SQLException {
        String sql = "INSERT INTO alertas (tipo, mensaje, fecha, atendida) VALUES (?, ?, ?, ?)";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, alerta.getTipo());
            ps.setString(2, alerta.getMensaje());
            ps.setDate(3, Date.valueOf(alerta.getFecha()));
            ps.setBoolean(4, alerta.isAtendida());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        alerta.setIdAlerta(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean existeAlertaPendienteSimilar(String tipo, String textoClave) throws SQLException {
        String sql = "SELECT COUNT(*) FROM alertas WHERE atendida = FALSE AND tipo = ? AND mensaje LIKE ?";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ps.setString(2, "%" + textoClave + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Alerta> listarPendientes() throws SQLException {
        List<Alerta> lista = new ArrayList<>();
        String sql = "SELECT id_alerta, tipo, mensaje, fecha, atendida FROM alertas WHERE atendida = FALSE ORDER BY id_alerta DESC";
        try (Connection cn = dConexion.conectar();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Alerta(
                    rs.getInt("id_alerta"),
                    rs.getString("tipo"),
                    rs.getString("mensaje"),
                    rs.getDate("fecha").toLocalDate(),
                    rs.getBoolean("atendida")
                ));
            }
        }
        return lista;
    }

    public boolean marcarAtendida(int idAlerta) throws SQLException {
        String sql = "UPDATE alertas SET atendida = TRUE WHERE id_alerta = ?";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idAlerta);
            return ps.executeUpdate() > 0;
        }
    }
}
