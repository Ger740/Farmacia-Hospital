package Datos;

import Logica.Lote;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class daoLote {

    public boolean insertar(Lote lote) throws SQLException {
        String sql = "INSERT INTO lotes (id_medicamento, numero_lote, fecha_vencimiento, cantidad) VALUES (?, ?, ?, ?)";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, lote.getIdMedicamento());
            ps.setString(2, lote.getNumeroLote());
            ps.setDate(3, Date.valueOf(lote.getFechaVencimiento()));
            ps.setInt(4, lote.getCantidad());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        lote.setIdLote(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public List<Lote> listarPorMedicamento(int idMedicamento) throws SQLException {
        List<Lote> lista = new ArrayList<>();
        String sql = "SELECT id_lote, id_medicamento, numero_lote, fecha_vencimiento, cantidad FROM lotes WHERE id_medicamento = ? ORDER BY fecha_vencimiento ASC";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idMedicamento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Lote l = new Lote(
                        rs.getInt("id_lote"),
                        rs.getInt("id_medicamento"),
                        rs.getString("numero_lote"),
                        rs.getDate("fecha_vencimiento").toLocalDate(),
                        rs.getInt("cantidad")
                    );
                    lista.add(l);
                }
            }
        }
        return lista;
    }

    public boolean actualizarCantidad(int idLote, int nuevaCantidad) throws SQLException {
        String sql = "UPDATE lotes SET cantidad = ? WHERE id_lote = ?";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, nuevaCantidad);
            ps.setInt(2, idLote);
            return ps.executeUpdate() > 0;
        }
    }
}
