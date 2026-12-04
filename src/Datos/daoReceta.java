package Datos;

import Logica.DetalleReceta;
import Logica.Medicamento;
import Logica.Medico;
import Logica.Paciente;
import Logica.RecetaMedica;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class daoReceta {
    private daoMedicamento dMed = new daoMedicamento();

    public boolean insertar(RecetaMedica receta) throws SQLException {
        String sqlReceta = "INSERT INTO recetas_medicas (fecha_emision, estado, id_paciente, id_medico) VALUES (?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_receta (id_receta, id_medicamento, cantidad_prescrita, posologia) VALUES (?, ?, ?, ?)";

        try (Connection cn = dConexion.conectar()) {
            cn.setAutoCommit(false);
            try (PreparedStatement psRec = cn.prepareStatement(sqlReceta, Statement.RETURN_GENERATED_KEYS)) {
                psRec.setDate(1, Date.valueOf(receta.getFechaEmision()));
                psRec.setString(2, receta.getEstado());
                psRec.setInt(3, receta.getPaciente().getIdPaciente());
                psRec.setInt(4, receta.getMedico().getIdMedico());
                psRec.executeUpdate();

                try (ResultSet rs = psRec.getGeneratedKeys()) {
                    if (rs.next()) {
                        receta.setIdReceta(rs.getInt(1));
                    }
                }

                try (PreparedStatement psDet = cn.prepareStatement(sqlDetalle)) {
                    for (DetalleReceta d : receta.getDetalles()) {
                        psDet.setInt(1, receta.getIdReceta());
                        psDet.setInt(2, d.getMedicamento().getIdMedicamento());
                        psDet.setInt(3, d.getCantidadPrescrita());
                        psDet.setString(4, d.getPosologia());
                        psDet.addBatch();
                    }
                    psDet.executeBatch();
                }

                cn.commit();
                return true;
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    public boolean actualizarEstado(int idReceta, String nuevoEstado) throws SQLException {
        String sql = "UPDATE recetas_medicas SET estado = ? WHERE id_receta = ?";
        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idReceta);
            return ps.executeUpdate() > 0;
        }
    }

    public RecetaMedica buscarPorId(int idReceta) throws SQLException {
        String sql = "SELECT r.id_receta, r.fecha_emision, r.estado, " +
                     "p.id_paciente, p.nombre AS paciente_nombre, p.ci, " +
                     "m.id_medico, m.nombre AS medico_nombre, m.especialidad " +
                     "FROM recetas_medicas r " +
                     "JOIN pacientes p ON r.id_paciente = p.id_paciente " +
                     "JOIN medicos m ON r.id_medico = m.id_medico " +
                     "WHERE r.id_receta = ?";
        String sqlDet = "SELECT id_detalle, id_medicamento, cantidad_prescrita, posologia FROM detalle_receta WHERE id_receta = ?";

        try (Connection cn = dConexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idReceta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RecetaMedica rec = new RecetaMedica();
                    rec.setIdReceta(rs.getInt("id_receta"));
                    rec.setFechaEmision(rs.getDate("fecha_emision").toLocalDate());
                    rec.setEstado(rs.getString("estado"));
                    rec.setPaciente(new Paciente(rs.getInt("id_paciente"), rs.getString("paciente_nombre"), rs.getString("ci")));
                    rec.setMedico(new Medico(rs.getInt("id_medico"), rs.getString("medico_nombre"), rs.getString("especialidad")));

                    try (PreparedStatement psDet = cn.prepareStatement(sqlDet)) {
                        psDet.setInt(1, idReceta);
                        try (ResultSet rsDet = psDet.executeQuery()) {
                            while (rsDet.next()) {
                                Medicamento m = dMed.buscarPorId(rsDet.getInt("id_medicamento"));
                                DetalleReceta det = new DetalleReceta(
                                    rsDet.getInt("id_detalle"),
                                    m,
                                    rsDet.getInt("cantidad_prescrita"),
                                    rsDet.getString("posologia")
                                );
                                rec.agregarDetalle(det);
                            }
                        }
                    }
                    return rec;
                }
            }
        }
        return null;
    }

    public List<RecetaMedica> listarVigentes() throws SQLException {
        List<RecetaMedica> lista = new ArrayList<>();
        String sql = "SELECT id_receta FROM recetas_medicas WHERE estado = 'VIGENTE' ORDER BY id_receta ASC";
        try (Connection cn = dConexion.conectar();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                RecetaMedica r = buscarPorId(rs.getInt("id_receta"));
                if (r != null) {
                    lista.add(r);
                }
            }
        }
        return lista;
    }
}
