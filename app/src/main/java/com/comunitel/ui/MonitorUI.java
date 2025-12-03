package com.comunitel.ui;

import com.comunitel.core.FrequencyManager;
import com.comunitel.core.ReportGenerator;
import javax.swing.*;
import javax.swing.border.TitledBorder; // 🛑 IMPORTACIÓN CORREGIDA AÑADIDA
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;

/**
 * Interfaz Gráfica de Usuario (GUI) Swing para monitorear y consultar
 * las frecuencias de palabras.
 */
public class MonitorUI extends JFrame {
    
    private final FrequencyManager manager;
    
    private JTextField wordConsultField;
    private JLabel frequencyResultLabel;
    private JTable top10Table;
    private DefaultTableModel tableModel;

    private static final String REPORT_FILE_NAME = "reporte_final.txt"; 

    public MonitorUI(FrequencyManager manager) {
        this.manager = manager;
        
        setupFrame();
        
        // Usamos BorderLayout para una organización clara de las secciones.
        add(createTitlePanel(), BorderLayout.NORTH);
        add(createMainContentPanel(), BorderLayout.CENTER);
        add(createActionPanel(), BorderLayout.SOUTH);
        
        // Lógica de visualización inicial
        updateTop10Table();
        pack(); // Ajusta el tamaño de la ventana a los componentes.
        setLocationRelativeTo(null); // Centra la ventana en la pantalla.
        addShutdownHook(); // Maneja la serialización al cerrar.
    }

    private void setupFrame() {
        setTitle("Inversiones Comunitel: Monitor de Tendencias");
        // DO_NOTHING_ON_CLOSE nos permite controlar el cierre en addShutdownHook.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); 
        setLayout(new BorderLayout(15, 15)); // Espaciado entre componentes
    }
    
    private JPanel createTitlePanel() {
        JLabel title = new JLabel("Monitor de Frecuencias de Palabras", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 60, 90)); // Azul oscuro
        title.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255)); // Fondo claro
        panel.add(title, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMainContentPanel() {
        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 20, 20)); // 2 filas, 1 columna
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        mainPanel.setBackground(Color.WHITE);

        // ------------------ Panel de Búsqueda (Superior) ------------------
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(173, 216, 230)), 
            "Búsqueda de Palabras Clave", 
            TitledBorder.LEFT, TitledBorder.TOP, // Línea 75: Ahora corregida
            new Font("Arial", Font.BOLD, 14), new Color(30, 60, 90)
        ));
        
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        wordConsultField = new JTextField(20);
        JButton consultButton = new JButton("Consultar");
        consultButton.setBackground(new Color(135, 206, 250));
        consultButton.setForeground(Color.BLACK);
        consultButton.setFocusPainted(false);
        consultButton.addActionListener(e -> consultWordFrequency());

        inputPanel.add(new JLabel("Palabra Clave:"));
        inputPanel.add(wordConsultField);
        inputPanel.add(consultButton);
        
        frequencyResultLabel = new JLabel("Frecuencia: (Esperando consulta...)");
        frequencyResultLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        
        searchPanel.add(inputPanel);
        JPanel resultPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        resultPanel.add(frequencyResultLabel);
        searchPanel.add(resultPanel);

        // ------------------ Panel Top 10 (Inferior) ------------------
        JPanel top10Container = new JPanel(new BorderLayout());
        top10Container.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(173, 216, 230)), 
            "Top 10 Palabras Más Frecuentes",
            TitledBorder.LEFT, TitledBorder.TOP, // Línea 104: Ahora corregida
            new Font("Arial", Font.BOLD, 14), new Color(30, 60, 90)
        ));
        
        String[] columnNames = {"Rank", "Palabra", "Frecuencia"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        top10Table = new JTable(tableModel);
        top10Table.setFillsViewportHeight(true);
        top10Table.setPreferredScrollableViewportSize(new Dimension(550, 200));
        JScrollPane scrollPane = new JScrollPane(top10Table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(173, 216, 230)));
        top10Container.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(searchPanel);
        mainPanel.add(top10Container);
        
        return mainPanel;
    }

    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 15));
        actionPanel.setBackground(new Color(240, 248, 255));
        
        JButton updateButton = new JButton("Actualizar Top 10");
        updateButton.setFont(new Font("Arial", Font.PLAIN, 12));
        updateButton.addActionListener(e -> updateTop10Table());
        
        JButton generateReportButton = new JButton("Generar Reporte Completo");
        generateReportButton.setFont(new Font("Arial", Font.PLAIN, 12));
        generateReportButton.addActionListener(e -> generateReport());
        
        actionPanel.add(updateButton);
        actionPanel.add(generateReportButton);
        
        return actionPanel;
    }

    // --- Lógica de Interacción ---

    private void consultWordFrequency() {
        String word = wordConsultField.getText().trim();
        if (word.isEmpty()) {
            frequencyResultLabel.setText("Frecuencia: Ingrese una palabra.");
            return;
        }

        // Obtiene la frecuencia usando el nuevo método del Manager
        int frequency = manager.getWordFrequency(word);
        frequencyResultLabel.setText(String.format("Frecuencia de '%s': %d", word.toLowerCase(), frequency));
    }

    private void updateTop10Table() {
        tableModel.setRowCount(0); // Limpiar la tabla
        
        // Usa el método de utilidad ReportGenerator para obtener el Top 10
        List<Map.Entry<String, Integer>> top10List = 
            ReportGenerator.getTop10Words(manager.getFrequencies()); 
        
        int rank = 1;
        for (Map.Entry<String, Integer> entry : top10List) {
            Object[] row = {rank++, entry.getKey(), entry.getValue()};
            tableModel.addRow(row);
        }
    }
    
    private void generateReport() {
        // Llama al método estático que genera el reporte_final.txt
        ReportGenerator.generateFullReport(manager.getFrequencies()); 
        
        JOptionPane.showMessageDialog(this, 
            "Reporte completo generado con éxito en '" + REPORT_FILE_NAME + "'.",
            "Reporte Generado", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void addShutdownHook() {
        // Requisito 5: Serializar el estado antes de cerrar.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent windowEvent) {
                try {
                    manager.serializeState(); 
                    System.out.println("Estado del sistema serializado antes de cerrar.");
                } catch (Exception ex) {
                    System.err.println("Advertencia: No se pudo serializar el estado al cerrar: " + ex.getMessage());
                }
                // Importante: forzar la salida después de la serialización
                System.exit(0); 
            }
        });
    }
}