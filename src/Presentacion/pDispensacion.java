package Presentacion;

import Datos.daoDispensacion;
import Datos.daoLote;
import Datos.daoReceta;
import Logica.Alerta;
import Logica.DetalleDispensacion;
import Logica.DetalleReceta;
import Logica.Dispensacion;
import Logica.Farmaceutico;
import Logica.Lote;
import Logica.Medicamento;
import Logica.RecetaMedica;
import Logica.lFarmacia;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class pDispensacion extends JFrame {

    private JTextField txtIdReceta;
    private JTextField txtIdFarmaceutico;
    private JTextArea areaDetalleReceta;
    private JComboBox<String> cmbLotes;
    private JTextField txtCantidadEntregar;

    private RecetaMedica recetaActual;
    private List<Lote> lotesCargados;

    private final daoReceta dReceta = new daoReceta();
    private final daoLote dLote = new daoLote();
    private final daoDispensacion dDispensacion = new daoDispensacion();
    private final lFarmacia logicaFarmacia = new lFarmacia();

    public pDispensacion() {
        setTitle("Registrar Dispensacion");
        setSize(540, 440);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtIdReceta = new JTextField("1", 8);
        JButton btnBuscar = new JButton("Buscar Receta");
        btnBuscar.addActionListener(e -> buscarReceta());

        panelBuscar.add(new JLabel("ID Receta:"));
        panelBuscar.add(txtIdReceta);
        panelBuscar.add(btnBuscar);

        areaDetalleReceta = new JTextArea(8, 40);
        areaDetalleReceta.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaDetalleReceta);
        scroll.setBorder(BorderFactory.createTitledBorder("Detalle de la Receta"));

        JPanel panelEntrega = new JPanel(new GridLayout(4, 2, 8, 8));
        panelEntrega.setBorder(BorderFactory.createTitledBorder("Datos de Entrega"));

        txtIdFarmaceutico = new JTextField("1");
        cmbLotes = new JComboBox<>();
        txtCantidadEntregar = new JTextField();
        JButton btnRegistrar = new JButton("Registrar Dispensacion");
        btnRegistrar.addActionListener(e -> registrarDispensacion());

        panelEntrega.add(new JLabel("ID Farmaceutico:"));
        panelEntrega.add(txtIdFarmaceutico);
        panelEntrega.add(new JLabel("Lote disponible:"));
        panelEntrega.add(cmbLotes);
        panelEntrega.add(new JLabel("Cantidad a entregar:"));
        panelEntrega.add(txtCantidadEntregar);
        panelEntrega.add(new JLabel(""));
        panelEntrega.add(btnRegistrar);

        panelPrincipal.add(panelBuscar, BorderLayout.NORTH);
        panelPrincipal.add(scroll, BorderLayout.CENTER);
        panelPrincipal.add(panelEntrega, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    private void buscarReceta() {
        try {
            int idReceta = Integer.parseInt(txtIdReceta.getText().trim());
            recetaActual = dReceta.buscarPorId(idReceta);

            if (recetaActual == null) {
                JOptionPane.showMessageDialog(this, "Receta no encontrada.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Receta #").append(recetaActual.getIdReceta())
              .append(" | Estado: ").append(recetaActual.getEstado())
              .append(" | Fecha: ").append(recetaActual.getFechaEmision()).append("\n\n");

            cmbLotes.removeAllItems();
            lotesCargados = null;

            for (DetalleReceta det : recetaActual.getDetalles()) {
                Medicamento m = det.getMedicamento();
                sb.append("- ").append(m.getNombre())
                  .append(" (ID Med: ").append(m.getIdMedicamento()).append(")")
                  .append(" | Prescrito: ").append(det.getCantidadPrescrita())
                  .append(" | Posologia: ").append(det.getPosologia()).append("\n");

                if (lotesCargados == null) {
                    lotesCargados = dLote.listarPorMedicamento(m.getIdMedicamento());
                    for (Lote l : lotesCargados) {
                        cmbLotes.addItem("ID " + l.getIdLote() + " | Lote " + l.getNumeroLote()
                                + " | Vence: " + l.getFechaVencimiento()
                                + " | Stock: " + l.getCantidad());
                    }
                }
            }
            areaDetalleReceta.setText(sb.toString());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingresa un ID de receta numerico.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al consultar receta: " + ex.getMessage());
        }
    }

    private void registrarDispensacion() {
        try {
            if (recetaActual == null) {
                JOptionPane.showMessageDialog(this, "Primero busca una receta valida.");
                return;
            }
            if (recetaActual.getDetalles().isEmpty()) {
                JOptionPane.showMessageDialog(this, "La receta no tiene medicamentos detallados.");
                return;
            }
            if (lotesCargados == null || lotesCargados.isEmpty() || cmbLotes.getSelectedIndex() < 0) {
                JOptionPane.showMessageDialog(this, "No hay lotes disponibles para este medicamento.");
                return;
            }

            int idFarm = Integer.parseInt(txtIdFarmaceutico.getText().trim());
            int cantidad = Integer.parseInt(txtCantidadEntregar.getText().trim());
            Lote loteSeleccionado = lotesCargados.get(cmbLotes.getSelectedIndex());
            Medicamento med = recetaActual.getDetalles().get(0).getMedicamento();

            Farmaceutico farm = new Farmaceutico();
            farm.setIdUsuario(idFarm);

            Dispensacion disp = new Dispensacion(0, LocalDateTime.now(), recetaActual, farm);
            disp.agregarDetalle(new DetalleDispensacion(0, med, loteSeleccionado, cantidad));

            List<Alerta> alertas = logicaFarmacia.procesarDispensacion(disp, 30);
            dDispensacion.insertar(disp);

            String msg = "Dispensacion registrada correctamente (ID: " + disp.getIdDispensacion() + ").";
            if (!alertas.isEmpty()) {
                msg += "\n\nAlertas generadas:\n";
                for (Alerta a : alertas) {
                    msg += "- [" + a.getTipo() + "] " + a.getMensaje() + "\n";
                }
            }
            JOptionPane.showMessageDialog(this, msg);
            buscarReceta();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Verifica que ID de farmaceutico y cantidad sean numeros enteros.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo registrar la dispensacion: " + ex.getMessage());
        }
    }
}
