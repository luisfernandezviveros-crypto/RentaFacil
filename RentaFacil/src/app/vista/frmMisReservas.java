package app.vista;

import LoginVista.SesionUsuario;
import app.controlador.ReservaControlador;
import app.modelo.Reserva;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class frmMisReservas extends javax.swing.JFrame {

    private final ReservaControlador reservaCtrl;

    public frmMisReservas() {
        initComponents();
        this.setLocationRelativeTo(null);
        this.setExtendedState(JFrame.NORMAL); // evita maximizar de golpe
        this.setResizable(true); // permite redimensionar
        this.pack(); // ajusta tamaño a los componentes
        reservaCtrl = new ReservaControlador();

        // Configurar columnas de tabla
        tablaReservas.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "ID", "Placa", "Fecha Inicio", "Fecha Entrega", "Método Pago", "Costo Total", "Estado"
                }
        ));
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaReservas = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        btnCargarReservas = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        jPanel1.setBackground(new java.awt.Color(51, 204, 255));

        tablaReservas.setBackground(new java.awt.Color(204, 255, 255));
        tablaReservas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Placa", "Fecha Inicio", "Fecha Entrega", "Método Pago", "Costo Total", "Estado"
            }
        ));
        jScrollPane1.setViewportView(tablaReservas);

        jLabel1.setFont(new java.awt.Font("Arial Black", 0, 18)); 
        jLabel1.setText("Mis Reservas");

        btnCargarReservas.setText("Cargar Reservas");
        btnCargarReservas.addActionListener(evt -> btnCargarReservasActionPerformed(evt));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 610, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 240, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(jLabel1)
                    .addComponent(btnCargarReservas))
                .addGap(0, 240, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(btnCargarReservas)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 361, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }

    // 🔹 BOTÓN: CARGAR RESERVAS
    private void btnCargarReservasActionPerformed(java.awt.event.ActionEvent evt) {                                                 
        try {
            int idCliente = SesionUsuario.getIdUsuario();

            List<Reserva> reservas = reservaCtrl.obtenerReservasPorCliente(idCliente);

            DefaultTableModel modelo = (DefaultTableModel) tablaReservas.getModel();
            modelo.setRowCount(0); // limpiar tabla

            for (Reserva r : reservas) {
                modelo.addRow(new Object[]{
                    r.getIdReserva(),
                    r.getPlaca(),
                    r.getFechaInicio(),
                    r.getFechaEntrega(),
                    r.getMetodoPago(),
                    r.getCostoTotal(),
                    r.getEstado()
                });
            }

            if (reservas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tienes reservas registradas.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar reservas: " + e.getMessage());
            e.printStackTrace();
        }
    }                                                

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new frmMisReservas().setVisible(true));
    }

    // Variables declaration
    private javax.swing.JButton btnCargarReservas;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tablaReservas;
    // End of variables declaration
}
