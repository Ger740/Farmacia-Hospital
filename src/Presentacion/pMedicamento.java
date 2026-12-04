package Presentacion;

import Datos.daoLote;
import Datos.daoMedicamento;
import Logica.Lote;
import Logica.Medicamento;
import Logica.lFarmacia;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class pMedicamento extends JFrame {

    private JTextField txtNombreMed;
    private JTextField txtDescripcion;
    private JTextField txtStockMinimo;

    private JTextField txtIdMedicamentoLote;
    private JTextField txtNumeroLote;
    private JTextField txtFechaVencimiento;
    private JTextField txtCantidadLote;

    private final daoMedicamento dMedicamento = new daoMedicamento();
    private final daoLote dLote = new daoLote();
    private final lFarmacia logicaFarmacia = new lFarmacia();

    public pMedicamento() {
        setTitle("Medicamentos y Lotes");
        setSize(480, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel contenedor = new JPanel(new GridLayout(2, 1, 10, 10));
        contenedor.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelMed = new JPanel(new GridLayout(4, 2, 8, 8));
        panelMed.setBorder(BorderFactory.createTitledBorder("Registrar Medicamento"));

        txtNombreMed = new JTextField();
        txtDescripcion = new JTextField();
        txtStockMinimo = new JTextField("10");
        JButton btnGuardarMed = new JButton("Guardar Medicamento");
        btnGuardarMed.addActionListener(e -> guardarMedicamento());

        panelMed.add(new JLabel("Nombre:"));
        panelMed.add(txtNombreMed);
        panelMed.add(new JLabel("Descripcion:"));
        panelMed.add(txtDescripcion);
        panelMed.add(new JLabel("Stock minimo:"));
        panelMed.add(txtStockMinimo);
        panelMed.add(new JLabel(""));
        panelMed.add(btnGuardarMed);

        JPanel panelLote = new JPanel(new GridLayout(5, 2, 8, 8));
        panelLote.setBorder(BorderFactory.createTitledBorder("Agregar Lote a Medicamento"));

        txtIdMedicamentoLote = new JTextField();
        txtNumeroLote = new JTextField();
        txtFechaVencimiento = new JTextField("2027-06-30");
        txtCantidadLote = new JTextField();
        JButton btnGuardarLote = new JButton("Guardar Lote");
        btnGuardarLote.addActionListener(e -> guardarLote());

        panelLote.add(new JLabel("ID Medicamento:"));
        panelLote.add(txtIdMedicamentoLote);
        panelLote.add(new JLabel("Numero de lote:"));
        panelLote.add(txtNumeroLote);
        panelLote.add(new JLabel("Vencimiento (AAAA-MM-DD):"));
        panelLote.add(txtFechaVencimiento);
        panelLote.add(new JLabel("Cantidad:"));
        panelLote.add(txtCantidadLote);
        panelLote.add(new JLabel(""));
        panelLote.add(btnGuardarLote);

        contenedor.add(panelMed);
        contenedor.add(panelLote);
        add(contenedor, BorderLayout.CENTER);
    }

    private void guardarMedicamento() {
        try {
            String nombre = txtNombreMed.getText().trim();
            String desc = txtDescripcion.getText().trim();
            int stockMin = Integer.parseInt(txtStockMinimo.getText().trim());

            if (nombre.isEmpty() || stockMin < 0) {
                JOptionPane.showMessageDialog(this, "Ingresa un nombre valido y stock minimo >= 0.");
                return;
            }

            Medicamento med = new Medicamento(0, nombre, desc, stockMin);
            if (dMedicamento.insertar(med)) {
                txtIdMedicamentoLote.setText(String.valueOf(med.getIdMedicamento()));
                JOptionPane.showMessageDialog(this, "Medicamento registrado con ID: " + med.getIdMedicamento());
                txtNombreMed.setText("");
                txtDescripcion.setText("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El stock minimo debe ser un numero entero.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en base de datos: " + ex.getMessage());
        }
    }

    private void guardarLote() {
        try {
            int idMed = Integer.parseInt(txtIdMedicamentoLote.getText().trim());
            String numLote = txtNumeroLote.getText().trim();
            LocalDate fechaVenc = LocalDate.parse(txtFechaVencimiento.getText().trim());
            int cantidad = Integer.parseInt(txtCantidadLote.getText().trim());

            if (numLote.isEmpty() || cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "Ingresa numero de lote y cantidad mayor a 0.");
                return;
            }

            Medicamento med = dMedicamento.buscarPorId(idMed);
            if (med == null) {
                JOptionPane.showMessageDialog(this, "No existe el medicamento con ID " + idMed);
                return;
            }

            Lote lote = new Lote(0, idMed, numLote, fechaVenc, cantidad);
            if (dLote.insertar(lote)) {
                try { logicaFarmacia.auditarInventario(30); } catch (Exception ignored) {}
                JOptionPane.showMessageDialog(this, "Lote registrado correctamente (ID: " + lote.getIdLote() + ").");
                txtNumeroLote.setText("");
                txtCantidadLote.setText("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID de medicamento y cantidad deben ser numeros enteros.");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "La fecha debe tener el formato AAAA-MM-DD.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en base de datos: " + ex.getMessage());
        }
    }
}
