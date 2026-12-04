package Presentacion;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class pInicio extends JFrame {

    public pInicio() {
        setTitle("Hospital - Farmacia e Inventario de Medicamentos");
        setSize(520, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("Farmacia e Inventario Hospitalario", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new GridLayout(3, 1, 12, 12));

        JButton btnMedicamentos = new JButton("Gestionar Medicamentos y Lotes");
        JButton btnDispensacion = new JButton("Registrar Dispensacion (Receta Medica)");
        JButton btnAlertas = new JButton("Ver Alertas (Stock Minimo y Vencimientos)");

        btnMedicamentos.addActionListener(e -> new pMedicamento().setVisible(true));
        btnDispensacion.addActionListener(e -> new pDispensacion().setVisible(true));
        btnAlertas.addActionListener(e -> new pListarAlertas().setVisible(true));

        panelBotones.add(btnMedicamentos);
        panelBotones.add(btnDispensacion);
        panelBotones.add(btnAlertas);

        panelPrincipal.add(panelBotones, BorderLayout.CENTER);
        add(panelPrincipal);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new pInicio().setVisible(true));
  
    }
    

}


