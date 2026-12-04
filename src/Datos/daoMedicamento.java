package Datos;

import Logica.Medicamento;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class daoMedicamento {
    private daoLote dLote = new daoLote();

    public boolean insertar(Medicamento med) throws SQLException {
        String sql = "INSERT INTO medicamentos (nombre, descripcion, stock_minimo) VALUES (?, ?, ?)";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, med.getNombre());
            ps.setString(2, med.getDescripcion());
            ps.setInt(3, med.getStockMinimo());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        med.setIdMedicamento(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public Medicamento buscarPorId(int idMedicamento) throws SQLException {
        String sql = "SELECT id_medicamento, nombre, descripcion, stock_minimo FROM medicamentos WHERE id_medicamento = ?";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idMedicamento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Medicamento med = new Medicamento(
                        rs.getInt("id_medicamento"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getInt("stock_minimo")
                    );
                    med.setLotes(dLote.listarPorMedicamento(idMedicamento));
                    return med;
                }
            }
        }
        return null;
    }

    public List<Medicamento> listarTodos() throws SQLException {
        List<Medicamento> lista = new ArrayList<>();
        String sql = "SELECT id_medicamento, nombre, descripcion, stock_minimo FROM medicamentos";
        try (Connection cn = dConexion.conectar();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Medicamento med = new Medicamento(
                    rs.getInt("id_medicamento"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getInt("stock_minimo")
                );
                med.setLotes(dLote.listarPorMedicamento(med.getIdMedicamento()));
                lista.add(med);
            }
        }
        return lista;
    }
}
