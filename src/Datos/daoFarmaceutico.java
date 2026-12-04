package Datos;

import Logica.Farmaceutico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class daoFarmaceutico {

    public Farmaceutico autenticar(String usuario, String password) throws Exception {
        String sql = "SELECT id_usuario, nombre, matricula FROM farmaceuticos WHERE usuario = ? AND password = ?";
        try (Connection con = dConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Farmaceutico(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("matricula")
                    );
                }
            }
        }
        return null;
    }
}