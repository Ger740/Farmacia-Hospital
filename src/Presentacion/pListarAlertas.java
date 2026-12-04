package Presentacion;

import Datos.daoAlerta;
import Logica.Alerta;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class pListarAlertas extends JFrame {

    private JTable tablaAlertas;
    private DefaultTableModel modeloTabla;
    private final daoAlerta dAlerta = new daoAlerta();

    public pListarAlertas() {
        setTitle("Alertas de Inventario y Vencimientos");
        setSize(640, 360);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        cargarAlertas();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "Tipo", "Mensaje", "Fecha"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaAlertas = new JTable(modeloTabla);
        panel.add(new JScrollPane(tablaAlertas), BorderLayout.CENTER);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnAtender = new JButton("Marcar Atendida");

        btnActualizar.addActionListener(e -> cargarAlertas());
        btnAtender.addActionListener(e -> marcarAtendida());

        panelAcciones.add(btnActualizar);
        panelAcciones.add(btnAtender);
        panel.add(panelAcciones, BorderLayout.SOUTH);

        add(panel);
    }

    private void cargarAlertas() {
        try {
            modeloTabla.setRowCount(0);
            List<Alerta> alertas = dAlerta.listarPendientes();
            for (Alerta a : alertas) {
                modeloTabla.addRow(new Object[]{
                    a.getIdAlerta(),
                    a.getTipo(),
                    a.getMensaje(),
                    a.getFecha()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar alertas: " + ex.getMessage());
        }
    }

    private void marcarAtendida() {
        int fila = tablaAlertas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una alerta de la tabla.");
            return;
        }
        try {
            int idAlerta = (int) modeloTabla.getValueAt(fila, 0);
            if (dAlerta.marcarAtendida(idAlerta)) {
                cargarAlertas();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar alerta: " + ex.getMessage());
        }
    }
}
