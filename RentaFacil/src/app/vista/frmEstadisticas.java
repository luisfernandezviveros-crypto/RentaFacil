package app.vista;

import java.awt.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;

public class frmEstadisticas extends JFrame {

    private Map<String, Integer> estadisticas;

    public frmEstadisticas() {
        setTitle("Estadísticas - Renta Fácil");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(173, 216, 230)); // azul cielo
        setLayout(new BorderLayout());

        // Título superior
        JLabel titulo = new JLabel("Estadísticas de Reservas por Tipo de Vehículo", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Color.DARK_GRAY);
        add(titulo, BorderLayout.NORTH);

        // Datos y gráfico
        estadisticas = obtenerDatosDesdeBD();
        JPanel panelGrafico = new PanelGrafico(estadisticas);
        add(panelGrafico, BorderLayout.CENTER);

        // --- BOTÓN RETROCEDER ---
        JButton btnAtras = new JButton("⬅ Volver");
        btnAtras.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAtras.setBackground(new Color(0, 102, 204));
        btnAtras.setForeground(Color.WHITE);
        btnAtras.setFocusPainted(false);

        // Acción del botón
        btnAtras.addActionListener(e -> {
            this.dispose(); // Cierra la ventana actual
            new PanelUsuarioEmpleado().setVisible(true); // Abre la anterior
        });

        // Panel inferior para el botón
        JPanel panelBoton = new JPanel();
        panelBoton.setBackground(new Color(173, 216, 230));
        panelBoton.add(btnAtras);
        add(panelBoton, BorderLayout.SOUTH);
    }

    // Método para obtener datos de la base de datos
    private Map<String, Integer> obtenerDatosDesdeBD() {
        Map<String, Integer> datos = new LinkedHashMap<>();
        try (Connection conexion = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/RentaFacilDB", "root", "3145947536")) {
            
            Statement st = conexion.createStatement();
            ResultSet rs = st.executeQuery("""
                SELECT v.tipo AS tipoVehiculo, COUNT(r.idReserva) AS cantidadReservas
                FROM Vehiculo v
                LEFT JOIN Reserva r ON v.placa = r.placa
                GROUP BY v.tipo
            """);

            while (rs.next()) {
                String tipo = rs.getString("tipoVehiculo");
                int cantidad = rs.getInt("cantidadReservas");
                datos.put(tipo, cantidad);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al obtener estadísticas: " + e.getMessage());
        }

        // Si no hay datos, ponemos valores por defecto
        if (datos.isEmpty()) {
            datos.put("Carro", 0);
            datos.put("Bicicleta", 0);
            datos.put("Monopatín eléctrico", 0);
        }

        return datos;
    }

    // Panel personalizado para dibujar el gráfico
    private class PanelGrafico extends JPanel {
        private final Map<String, Integer> datos;

        public PanelGrafico(Map<String, Integer> datos) {
            this.datos = datos;
            setBackground(new Color(173, 216, 230)); // azul cielo
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int ancho = getWidth();
            int alto = getHeight();
            int margen = 80;
            int maxValor = datos.values().stream().max(Integer::compare).orElse(1);
            int anchoBarra = (ancho - 2 * margen) / datos.size();
            int x = margen;

            g.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            for (Map.Entry<String, Integer> entry : datos.entrySet()) {
                String tipo = entry.getKey();
                int valor = entry.getValue();
                int alturaBarra = (int) ((double) valor / maxValor * (alto - 150));
                int y = alto - alturaBarra - 80;

                g.setColor(new Color(0, 102, 204)); // azul oscuro para barras
                g.fillRect(x, y, anchoBarra - 20, alturaBarra);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, y, anchoBarra - 20, alturaBarra);

                // Etiqueta debajo de la barra
                g.setColor(Color.BLACK);
                g.drawString(tipo, x + 5, alto - 50);

                // Valor encima de la barra
                g.setColor(Color.BLACK);
                g.drawString(String.valueOf(valor), x + 15, y - 10);

                x += anchoBarra;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frmEstadisticas().setVisible(true));
    }
}