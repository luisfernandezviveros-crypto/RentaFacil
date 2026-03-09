/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package app.vista;

import LoginVista.SesionUsuario;
import app.controlador.ReservaControlador;
import app.controlador.VehiculoControlador;
import app.modelo.Reserva;
import app.modelo.Vehiculo;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author USER
 */
public class GestionDeReservas extends javax.swing.JFrame {

    
    private DefaultTableModel modelo;
    public GestionDeReservas() {
        initComponents();
        setLocationRelativeTo(null);
        this.setExtendedState(JFrame.NORMAL); // evita maximizar de golpe
        this.setResizable(true); // permite redimensionar
        this.pack(); // ajusta tamaño a los componentes
        boxTipoFiltro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
            "Todos", "Carro", "Monopatín Eléctrico", "Bicicleta"
        }));
        boxMetodoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
            "Efectivo", "Tarjeta", "Transferencia"
        }));

        inicializarTabla();
        
        VehiculoControlador controlador = new VehiculoControlador();
        List<Vehiculo> lista = controlador.listarVehiculos();
        cargarVehiculosEnTabla(lista);
        
        btnFiltrarDisponibles = new javax.swing.JButton();
        btnFiltrarDisponibles.setText("Mostrar solo disponibles");
        btnFiltrarDisponibles.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFiltrarDisponiblesActionPerformed(evt);
            }
        });
        jPanel1.add(btnFiltrarDisponibles);
        
        btnFiltrarTipo.addActionListener(evt -> filtrarPorTipo());

        // 7️⃣ Botón recargar vehículos (BOSS)
        jButton3.addActionListener(evt -> {
            try {
                List<Vehiculo> todos = controlador.listarVehiculos();
                cargarVehiculosEnTabla(todos);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al cargar vehículos: " + e.getMessage());
                e.printStackTrace();
            }
        });

    }
    
    private void filtrarPorTipo() {
        try {
            String tipoSeleccionado = boxTipoFiltro.getSelectedItem().toString();
            VehiculoControlador vehCtrl = new VehiculoControlador();
            List<Vehiculo> listaFiltrada;

            if (tipoSeleccionado.equals("Todos")) {
                listaFiltrada = vehCtrl.listarVehiculos(); // todos
            } else {
                listaFiltrada = vehCtrl.listarVehiculosPorTipo(tipoSeleccionado);
            }

            cargarVehiculosEnTabla(listaFiltrada);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al filtrar vehículos: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void inicializarTabla() {
        modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // evita que se puedan editar las celdas
            }

            @Override
            public Class<?> getColumnClass(int column) {
                // La columna 5 es la de imagen
                if (column == 5) {
                    return javax.swing.ImageIcon.class;
                }
                return Object.class;
            }
        };

        // Definimos los títulos de las columnas
        modelo.setColumnIdentifiers(new Object[]{"Placa", "Marca", "Modelo", "Precio Dia", "Tipo", "Imagen"});

        TablaVehiculos.setModel(modelo);

        // Ajustamos la altura de las filas para que se vea la imagen
        TablaVehiculos.setRowHeight(100);
    }
    
    public void cargarVehiculosEnTabla(List<Vehiculo> lista) {
        modelo.setRowCount(0); // limpia la tabla antes de cargar

        for (Vehiculo v : lista) {
            // Creamos el ImageIcon y lo escalamos al tamaño de la celda
            ImageIcon icono = new ImageIcon(new ImageIcon(v.getImagen()).getImage().getScaledInstance(100, 100, java.awt.Image.SCALE_SMOOTH));

            modelo.addRow(new Object[]{
                v.getPlaca(),
                v.getMarca(),
                v.getModelo(),
                v.getPrecioDia(),
                v.getTipo(),
                icono
            });
        }
    }
    
    
    
    private void imprimirComprobante(Reserva reserva, Vehiculo vehiculo, String nombreCliente) {
        try {
            // Crear el contenido a imprimir
            String contenido = generarTextoComprobante(reserva, vehiculo, nombreCliente);

            // Crear un JTextArea temporal para imprimir
            JTextArea areaImpresion = new JTextArea(contenido);
            areaImpresion.setFont(new Font("Monospaced", Font.PLAIN, 10));

            // Intentar imprimir
            boolean completado = areaImpresion.print();

            if (completado) {
                JOptionPane.showMessageDialog(this,
                        "Comprobante enviado a la impresora",
                        "Impresión Exitosa",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Impresión cancelada por el usuario",
                        "Impresión",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al imprimir: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String generarTextoComprobante(Reserva reserva, Vehiculo vehiculo, String nombreCliente) {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        sb.append("════════════════════════════════════════════════════\n");
        sb.append("              RENTA FÁCIL - COMPROBANTE             \n");
        sb.append("════════════════════════════════════════════════════\n\n");

        sb.append("FECHA DE EMISIÓN: ").append(LocalDateTime.now().format(formatter)).append("\n");
        sb.append("NÚMERO DE RESERVA: ").append(String.format("%06d", reserva.getIdReserva())).append("\n\n");

        sb.append("────────────────────────────────────────────────────\n");
        sb.append("DATOS DEL CLIENTE\n");
        sb.append("────────────────────────────────────────────────────\n");
        sb.append("Nombre:        ").append(nombreCliente).append("\n");
        sb.append("ID Cliente:    ").append(reserva.getIdCliente()).append("\n\n");

        sb.append("────────────────────────────────────────────────────\n");
        sb.append("DATOS DEL VEHÍCULO\n");
        sb.append("────────────────────────────────────────────────────\n");
        sb.append("Placa:         ").append(vehiculo.getPlaca()).append("\n");
        sb.append("Marca:         ").append(vehiculo.getMarca()).append("\n");
        sb.append("Modelo:        ").append(vehiculo.getModelo()).append("\n");
        sb.append("Tipo:          ").append(vehiculo.getTipo()).append("\n");
        sb.append("Precio/Día:    $").append(String.format("%.2f", vehiculo.getPrecioDia())).append("\n\n");

        sb.append("────────────────────────────────────────────────────\n");
        sb.append("DETALLES DE LA RESERVA\n");
        sb.append("────────────────────────────────────────────────────\n");
        sb.append("Fecha Inicio:  ").append(reserva.getFechaInicio()).append("\n");
        sb.append("Fecha Entrega: ").append(reserva.getFechaEntrega()).append("\n");

        long dias = java.time.temporal.ChronoUnit.DAYS.between(
                reserva.getFechaInicio(), reserva.getFechaEntrega()) + 1;
        sb.append("Días totales:  ").append(dias).append("\n");
        sb.append("Estado:        ").append(reserva.getEstado()).append("\n");
        sb.append("Método Pago:   ").append(reserva.getMetodoPago()).append("\n\n");

        sb.append("════════════════════════════════════════════════════\n");
        sb.append("COSTO TOTAL:   $").append(String.format("%.2f", reserva.getCostoTotal())).append("\n");
        sb.append("════════════════════════════════════════════════════\n\n");

        sb.append("TÉRMINOS Y CONDICIONES:\n");
        sb.append("- El vehículo debe devolverse en la fecha acordada\n");
        sb.append("- Cualquier daño será responsabilidad del cliente\n");
        sb.append("- Presentar este comprobante al recoger el vehículo\n\n");

        sb.append("¡Gracias por su preferencia!\n");

        return sb.toString();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jSeparator1 = new javax.swing.JSeparator();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TablaVehiculos = new javax.swing.JTable();
        jButton4 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtPlaca = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtMarca = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtModelo = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtPrecioDia = new javax.swing.JTextField();
        txtTipo = new javax.swing.JTextField();
        jdcFechaInicio = new com.toedter.calendar.JDateChooser();
        jButton1 = new javax.swing.JButton();
        jdcFechaEntrega = new com.toedter.calendar.JDateChooser();
        jButton2 = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        boxMetodoPago = new javax.swing.JComboBox<>();
        txtImagen = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        btnCosto = new javax.swing.JButton();
        btnReservar = new javax.swing.JButton();
        btnMisReservas = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        btnFiltrarDisponibles = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        boxTipoFiltro = new javax.swing.JComboBox<>();
        btnFiltrarTipo = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 204, 255));

        jLabel1.setFont(new java.awt.Font("Arial", 0, 36)); // NOI18N
        jLabel1.setText("Catalogo de vehiculos - Renta Facil");
        jLabel1.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        TablaVehiculos.setBackground(new java.awt.Color(153, 204, 255));
        TablaVehiculos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Placa", "Marca", "Modelo", "Precio Dia", "Tipo", "Imagen"
            }
        ));
        TablaVehiculos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TablaVehiculosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(TablaVehiculos);

        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/salir2.png"))); // NOI18N
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jButton4)
                        .addGap(216, 216, 216)
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1)
                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 273, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(153, 204, 255));

        jLabel2.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jLabel2.setText("Datos Del Vehiculo");

        jLabel3.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel3.setText("Placa:");

        jLabel4.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel4.setText("Marca:");

        txtMarca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMarcaActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel5.setText("Modelo:");

        txtModelo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtModeloActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel6.setText("Precio Dia:");

        jLabel7.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel7.setText("Tipo:");

        jLabel8.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel8.setText("Fecha De Inicio:");

        jLabel9.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel9.setText("Fecha de Entrega:");

        txtPrecioDia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPrecioDiaActionPerformed(evt);
            }
        });

        txtTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTipoActionPerformed(evt);
            }
        });

        jButton1.setText("Mostra Fecha De Inicio");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Mostrar Fecha De entrega");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel10.setText("Metodo De Pago:");

        boxMetodoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        boxMetodoPago.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                boxMetodoPagoActionPerformed(evt);
            }
        });

        txtImagen.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(440, 440, 440))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtModelo, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(396, 396, 396))))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtPrecioDia, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(94, 94, 94)
                                .addComponent(jButton1))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jdcFechaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(63, 63, 63)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtMarca, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jButton2)
                                    .addComponent(jdcFechaEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(boxMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 253, Short.MAX_VALUE)
                .addComponent(txtImagen, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(84, 84, 84))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel2)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 13, Short.MAX_VALUE)
                        .addComponent(txtImagen, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(17, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jdcFechaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel3)
                                    .addComponent(txtPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel5)
                                    .addComponent(txtModelo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel4)
                                    .addComponent(txtMarca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(40, 40, 40)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel6)
                                    .addComponent(txtPrecioDia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7)
                                    .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jdcFechaEntrega, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(jButton2))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton1)))
                        .addGap(17, 17, 17)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(boxMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(19, 19, 19))))
        );

        jPanel3.setBackground(new java.awt.Color(153, 204, 255));

        btnCosto.setText("Calcular Costo");
        btnCosto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCostoActionPerformed(evt);
            }
        });

        btnReservar.setText("Reservar");
        btnReservar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReservarActionPerformed(evt);
            }
        });

        btnMisReservas.setText("Mis Reservas");
        btnMisReservas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMisReservasActionPerformed(evt);
            }
        });

        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnFiltrarDisponibles.setText("Filtra Disponibles");
        btnFiltrarDisponibles.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFiltrarDisponiblesActionPerformed(evt);
            }
        });

        jButton3.setText("Cargar Vehiculos");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        boxTipoFiltro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnFiltrarTipo.setText("Filtrar Tipo De Vehiculo");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnCosto)
                .addGap(18, 18, 18)
                .addComponent(btnReservar, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnMisReservas, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnFiltrarDisponibles)
                .addGap(18, 18, 18)
                .addComponent(jButton3)
                .addGap(18, 18, 18)
                .addComponent(boxTipoFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnFiltrarTipo)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCosto)
                    .addComponent(btnReservar)
                    .addComponent(btnMisReservas)
                    .addComponent(btnCancelar)
                    .addComponent(btnFiltrarDisponibles)
                    .addComponent(boxTipoFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFiltrarTipo)
                    .addComponent(jButton3))
                .addContainerGap(39, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(28, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtMarcaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMarcaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMarcaActionPerformed

    private void txtModeloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtModeloActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtModeloActionPerformed

    private void txtPrecioDiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioDiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioDiaActionPerformed

    private void txtTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTipoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTipoActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // Validar que la fecha no sea nula
        Date mFecha = jdcFechaInicio.getDate();

        if (mFecha == null) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, seleccione primero una fecha de inicio",
                    "Fecha no seleccionada",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        long fecha = mFecha.getTime();
        java.sql.Date fecha_sql = new java.sql.Date(fecha);

        JOptionPane.showMessageDialog(this,
                "Fecha de Inicio seleccionada:\n" + fecha_sql,
                "Fecha de Inicio",
                JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // Validar que la fecha no sea nula
        Date mFecha = jdcFechaEntrega.getDate();

        if (mFecha == null) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, seleccione primero una fecha de entrega",
                    "Fecha no seleccionada",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        long fecha = mFecha.getTime();
        java.sql.Date fecha_sql = new java.sql.Date(fecha);

        JOptionPane.showMessageDialog(this,
                "Fecha de Entrega seleccionada:\n" + fecha_sql,
                "Fecha de Entrega",
                JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
        
        try {
        String placa = txtPlaca.getText();
        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione la reserva que desea cancelar");
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this, "¿Desea cancelar la reserva?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) return;

        ReservaControlador reservaCtrl = new ReservaControlador();
        boolean exito = reservaCtrl.cancelarReservaPorPlaca(placa); // Método que debe actualizar estado o eliminar

        if(exito) {
            JOptionPane.showMessageDialog(this, "Reserva cancelada correctamente");
            VehiculoControlador vehCtrl = new VehiculoControlador();
            vehCtrl.actualizarEstadoVehiculo(placa, "Disponible");
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo cancelar la reserva");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnReservarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReservarActionPerformed
        // TODO add your handling code here:
       try {
        // 1️⃣ Verificar selección de vehículo
        String placa = txtPlaca.getText();
        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un vehículo de la tabla");
            return;
        }

        // 2️⃣ Validar fechas
        if (jdcFechaInicio.getDate() == null || jdcFechaEntrega.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione fechas válidas");
            return;
        }
        LocalDate fechaInicio = new java.sql.Date(jdcFechaInicio.getDate().getTime()).toLocalDate();
        LocalDate fechaEntrega = new java.sql.Date(jdcFechaEntrega.getDate().getTime()).toLocalDate();
        if (fechaEntrega.isBefore(fechaInicio)) {
            JOptionPane.showMessageDialog(this, "La fecha de entrega debe ser posterior a la fecha de inicio");
            return;
        }

        // 3️⃣ Validar método de pago
        String metodoPago = boxMetodoPago.getSelectedItem().toString();
        List<String> metodosValidos = List.of("Efectivo", "Tarjeta", "Transferencia");
        if (!metodosValidos.contains(metodoPago)) {
            JOptionPane.showMessageDialog(this, "Método de pago inválido: " + metodoPago);
            return;
        }

        // 4️⃣ Obtener cliente
        int idCliente = LoginVista.SesionUsuario.getIdUsuario();
        app.controlador.ClienteControlador clienteCtrl = new app.controlador.ClienteControlador();
        app.modelo.Cliente cliente = clienteCtrl.obtenerClientePorId(idCliente);
        
        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "El cliente no existe en la base de datos.");
            return;
        }

        // 5️⃣ Verificar disponibilidad del vehículo
        VehiculoControlador vehCtrl = new VehiculoControlador();
        String estadoVehiculo = vehCtrl.obtenerEstadoVehiculo(placa);
        if (!"Disponible".equals(estadoVehiculo)) {
            JOptionPane.showMessageDialog(this, "El vehículo no está disponible para la fecha seleccionada");
            return;
        }

        // 6️⃣ Calcular costo total
        double precioDia = Double.parseDouble(txtPrecioDia.getText());
        long dias = java.time.temporal.ChronoUnit.DAYS.between(fechaInicio, fechaEntrega) + 1;
        double costoTotal = precioDia * dias;

        // 7️⃣ Crear reserva
        Reserva nuevaReserva = new Reserva(idCliente, placa, fechaInicio, fechaEntrega, metodoPago, "Activa");
        nuevaReserva.setCostoTotal(costoTotal);

        // 8️⃣ Registrar reserva
        ReservaControlador reservaCtrl = new ReservaControlador();
        boolean exito = reservaCtrl.registrarReserva(nuevaReserva);

        if (exito) {
            // Actualizar estado del vehículo
            vehCtrl.actualizarEstadoVehiculo(placa, "Reservado");
            
            // 9️⃣ OBTENER DATOS COMPLETOS PARA EL COMPROBANTE
            Vehiculo vehiculo = vehCtrl.obtenerVehiculoPorPlaca(placa);
            String nombreCliente = cliente.getNombre(); // Ajusta según tu modelo Cliente
            
            // 🔟 PREGUNTAR SI DESEA IMPRIMIR EL COMPROBANTE
            Object[] opciones = {"Imprimir", "Ver Comprobante", "Solo Guardar"};
            int opcion = JOptionPane.showOptionDialog(this,
                "¡Reserva realizada con éxito!\n\n" +
                "Costo total: $" + String.format("%.2f", costoTotal) + "\n" +
                "Días: " + dias + "\n\n" +
                "¿Qué desea hacer con el comprobante?",
                "Reserva Exitosa",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                opciones,
                opciones[0]);
            
            switch (opcion) {
                case 0: // Imprimir
                    imprimirComprobante(nuevaReserva, vehiculo, nombreCliente);
                    break;
                    
                case 1: // Ver Comprobante
                    String textoComprobante = generarTextoComprobante(nuevaReserva, vehiculo, nombreCliente);
                    JTextArea area = new JTextArea(textoComprobante);
                    area.setFont(new Font("Monospaced", Font.PLAIN, 11));
                    area.setEditable(false);
                    javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(area);
                    scroll.setPreferredSize(new java.awt.Dimension(500, 600));
                    
                    JOptionPane.showMessageDialog(this, scroll, 
                        "Vista Previa del Comprobante", 
                        JOptionPane.PLAIN_MESSAGE);
                    
                    // Preguntar si desea imprimir después de ver
                    int imprimirAhora = JOptionPane.showConfirmDialog(this, 
                        "¿Desea imprimir el comprobante ahora?", 
                        "Imprimir", 
                        JOptionPane.YES_NO_OPTION);
                    if (imprimirAhora == JOptionPane.YES_OPTION) {
                        imprimirComprobante(nuevaReserva, vehiculo, nombreCliente);
                    }
                    break;
                    
                case 2: // Solo Guardar
                    JOptionPane.showMessageDialog(this, 
                        "Reserva guardada correctamente.\n" +
                        "Puede imprimir el comprobante desde 'Mis Reservas'");
                    break;
                    
                default: // Cerró el diálogo
                    JOptionPane.showMessageDialog(this, 
                        "Reserva guardada correctamente");
                    break;
            }
            
            // Limpiar campos después de reservar
            limpiarCampos();
            
        } else {
            JOptionPane.showMessageDialog(this, 
                "Error al realizar la reserva. Verifique datos y fechas.");
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Ingrese un precio válido");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        ex.printStackTrace();
    }
        

        
    }//GEN-LAST:event_btnReservarActionPerformed

    private void TablaVehiculosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TablaVehiculosMouseClicked
        // TODO add your handling code here:
        int fila = TablaVehiculos.getSelectedRow();
        if (fila >= 0) {
            // Obtener los valores de la fila seleccionada de forma segura
            Object placaObj = TablaVehiculos.getValueAt(fila, 0);
            Object marcaObj = TablaVehiculos.getValueAt(fila, 1);
            Object modeloObj = TablaVehiculos.getValueAt(fila, 2);
            Object precioDiaObj = TablaVehiculos.getValueAt(fila, 3);
            Object tipoObj = TablaVehiculos.getValueAt(fila, 4);
            Object imagenObj = TablaVehiculos.getValueAt(fila, 5);

            // Convertir a String si no es null
            String placa = (placaObj != null) ? placaObj.toString() : "";
            String marca = (marcaObj != null) ? marcaObj.toString() : "";
            String modelo = (modeloObj != null) ? modeloObj.toString() : "";
            String precioDia = (precioDiaObj != null) ? precioDiaObj.toString() : "";
            String tipo = (tipoObj != null) ? tipoObj.toString() : "";
            ImageIcon imagen = (imagenObj instanceof ImageIcon) ? (ImageIcon) imagenObj : null;

            // Llenar los campos de texto
            txtPlaca.setText(placa);
            txtMarca.setText(marca);
            txtModelo.setText(modelo);
            txtPrecioDia.setText(precioDia);
            txtTipo.setText(tipo);
            txtImagen.setIcon(imagen);
        }
      
    }//GEN-LAST:event_TablaVehiculosMouseClicked

    private void btnCostoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCostoActionPerformed
        // TODO add your handling code here:
        
        try {
            if (txtPrecioDia.getText().isEmpty() || jdcFechaInicio.getDate() == null || jdcFechaEntrega.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos primero");
                return;
            }

            double precioDia = Double.parseDouble(txtPrecioDia.getText());
            LocalDate fechaInicio = new java.sql.Date(jdcFechaInicio.getDate().getTime()).toLocalDate();
            LocalDate fechaEntrega = new java.sql.Date(jdcFechaEntrega.getDate().getTime()).toLocalDate();

            if (fechaEntrega.isBefore(fechaInicio)) {
                JOptionPane.showMessageDialog(this, "La fecha de entrega debe ser posterior a la fecha de inicio");
                return;
            }

            long dias = java.time.temporal.ChronoUnit.DAYS.between(fechaInicio, fechaEntrega) + 1;
            double costoTotal = precioDia * dias;

            JOptionPane.showMessageDialog(this, "El costo total será: $" + costoTotal);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un precio válido");
        }
    }//GEN-LAST:event_btnCostoActionPerformed

    private void btnMisReservasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMisReservasActionPerformed
        // TODO add your handling code here:
        frmMisReservas misReservas = new frmMisReservas();
        misReservas.setVisible(true);
    }//GEN-LAST:event_btnMisReservasActionPerformed

    private void btnFiltrarDisponiblesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarDisponiblesActionPerformed
        // TODO add your handling code here:
        try {
        VehiculoControlador vehCtrl = new VehiculoControlador();
        List<Vehiculo> disponibles = vehCtrl.listarVehiculosDisponibles(); // método que filtra solo "Disponible"
        cargarVehiculosEnTabla(disponibles); // recarga la tabla con los disponibles
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error al listar vehículos disponibles: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnFiltrarDisponiblesActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        VehiculoControlador controlador = new VehiculoControlador();
        List<Vehiculo> lista = controlador.listarVehiculos();
        cargarVehiculosEnTabla(lista);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void boxMetodoPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_boxMetodoPagoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_boxMetodoPagoActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:

        PanelUsuarioCliente panel = new PanelUsuarioCliente();
        panel.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton4ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(GestionDeReservas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionDeReservas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionDeReservas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionDeReservas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GestionDeReservas().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TablaVehiculos;
    private javax.swing.JComboBox<String> boxMetodoPago;
    private javax.swing.JComboBox<String> boxTipoFiltro;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnCosto;
    private javax.swing.JButton btnFiltrarDisponibles;
    private javax.swing.JButton btnFiltrarTipo;
    private javax.swing.JButton btnMisReservas;
    private javax.swing.JButton btnReservar;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private com.toedter.calendar.JDateChooser jdcFechaEntrega;
    private com.toedter.calendar.JDateChooser jdcFechaInicio;
    private javax.swing.JLabel txtImagen;
    private javax.swing.JTextField txtMarca;
    private javax.swing.JTextField txtModelo;
    private javax.swing.JTextField txtPlaca;
    private javax.swing.JTextField txtPrecioDia;
    private javax.swing.JTextField txtTipo;
    // End of variables declaration//GEN-END:variables

    private void limpiarCampos() {
        txtPlaca.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtPrecioDia.setText("");
        txtTipo.setText("");
        txtImagen.setIcon(null);
        jdcFechaInicio.setDate(null);
        jdcFechaEntrega.setDate(null);
        boxMetodoPago.setSelectedIndex(0);
    }
}
