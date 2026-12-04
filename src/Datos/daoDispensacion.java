package Datos;

import Logica.DetalleDispensacion;
import Logica.Dispensacion;
import java.sql.*;

public class daoDispensacion {

    public boolean insertar(Dispensacion disp) throws SQLException {
        String sqlDisp = "INSERT INTO dispensaciones (fecha, id_receta, id_farmaceutico) VALUES (?, ?, ?)";
        String sqlDet = "INSERT INTO detalle_dispensacion (id_dispensacion, id_medicamento, id_lote, cantidad_entregada) VALUES (?, ?, ?, ?)";

        try (Connection cn = dConexion.conectar()) {
            cn.setAutoCommit(false);
            try (PreparedStatement psDisp = cn.prepareStatement(sqlDisp, Statement.RETURN_GENERATED_KEYS)) {
                psDisp.setTimestamp(1, Timestamp.valueOf(disp.getFecha()));
                psDisp.setInt(2, disp.getReceta().getIdReceta());
                psDisp.setInt(3, disp.getFarmaceutico().getIdUsuario());
                psDisp.executeUpdate();

                try (ResultSet rs = psDisp.getGeneratedKeys()) {
                    if (rs.next()) {
                        disp.setIdDispensacion(rs.getInt(1));
                    }
                }

                try (PreparedStatement psDet = cn.prepareStatement(sqlDet)) {
                    for (DetalleDispensacion d : disp.getDetalles()) {
                        psDet.setInt(1, disp.getIdDispensacion());
                        psDet.setInt(2, d.getMedicamento().getIdMedicamento());
                        psDet.setInt(3, d.getLote().getIdLote());
                        psDet.setInt(4, d.getCantidadEntregada());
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
}
