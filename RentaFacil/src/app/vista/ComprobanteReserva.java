package app.vista;

import app.modelo.Reserva;
import app.modelo.Vehiculo;
import java.awt.*;
import java.awt.print.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

public class ComprobanteReserva extends JDialog implements Printable {
    
    private Reserva reserva;
    private Vehiculo vehiculo;
    private String nombreCliente;
    private JTextArea areaComprobante;
    
    public ComprobanteReserva(JFrame parent, Reserva reserva, Vehiculo vehiculo, String nombreCliente) {
        super(parent, "Comprobante de Reserva", true);
        this.reserva = reserva;
        this.vehiculo = vehiculo;
        this.nombreCliente = nombreCliente;
        
        initComponents();
        generarTextoComprobante();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setSize(500, 650);
        getContentPane().setBackground(Color.WHITE);
        
        // Panel superior con título
        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(new Color(153, 204, 255));
        JLabel lblTitulo = new JLabel("COMPROBANTE DE RESERVA");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        panelTitulo.add(lblTitulo);
        add(panelTitulo, BorderLayout.NORTH);
        
        // Área de texto para el comprobante
        areaComprobante = new JTextArea();
        areaComprobante.setEditable(false);
        areaComprobante.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaComprobante.setMargin(new Insets(15, 15, 15, 15));
        JScrollPane scroll = new JScrollPane(areaComprobante);
        add(scroll, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        JButton btnImprimir = new JButton("Imprimir");
        btnImprimir.setBackground(new Color(153, 204, 255));
        btnImprimir.addActionListener(e -> imprimirComprobante());
        
        JButton btnGuardar = new JButton("Guardar TXT");
        btnGuardar.setBackground(new Color(153, 204, 255));
        btnGuardar.addActionListener(e -> guardarComoTxt());
        
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        
        panelBotones.add(btnImprimir);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCerrar);
        add(panelBotones, BorderLayout.SOUTH);
    }
    
    private void generarTextoComprobante() {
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
        sb.append("────────────────────────────────────────────────────\n");
        
        areaComprobante.setText(sb.toString());
    }
    
    private void imprimirComprobante() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        
        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(this, 
                    "Comprobante enviado a impresora", 
                    "Impresión", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error al imprimir: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void guardarComoTxt() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Comprobante");
        fileChooser.setSelectedFile(new java.io.File(
            "Comprobante_Reserva_" + reserva.getIdReserva() + ".txt"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.FileWriter writer = new java.io.FileWriter(
                    fileChooser.getSelectedFile());
                writer.write(areaComprobante.getText());
                writer.close();
                
                JOptionPane.showMessageDialog(this, 
                    "Comprobante guardado exitosamente", 
                    "Guardado", JOptionPane.INFORMATION_MESSAGE);
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error al guardar: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        
        Graphics2D g2d = (Graphics2D) graphics;
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
        
        // Configurar fuente
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
        
        // Dibujar el texto
        String[] lineas = areaComprobante.getText().split("\n");
        int y = 20;
        for (String linea : lineas) {
            g2d.drawString(linea, 10, y);
            y += 12;
        }
        
        return PAGE_EXISTS;
    }
}