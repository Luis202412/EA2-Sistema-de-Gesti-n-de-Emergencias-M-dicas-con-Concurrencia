package com.emergencias.ui;

import com.emergencias.model.*;
import com.emergencias.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class PanelPrincipal extends JFrame {
    private final GestorEmergencias gestorEmergencias;
    private final GeneradorEmergencias generadorEmergencias;
    private final MonitorSistema monitorSistema;

    private JTable tablaEmergencias;
    private JTable tablaRecursos;
    private JTextArea areaEstadisticas;
    private JTextArea areaComunicaciones;
    private DefaultTableModel modeloEmergencias;
    private DefaultTableModel modeloRecursos;

    private Timer actualizadorUI;
    private JButton btnIniciarGenerador;
    private JButton btnDetenerGenerador;
    private JButton btnAgregarEmergencia;
    private JSpinner spinnerIntervalo;

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    public PanelPrincipal() {
        gestorEmergencias = new GestorEmergencias(3, 3);
        generadorEmergencias = new GeneradorEmergencias(gestorEmergencias);
        monitorSistema = new MonitorSistema(gestorEmergencias);

        inicializarUI();
        iniciarSistema();
    }

    private void inicializarUI() {
        setTitle("Sistema de Gestión de Emergencias Médicas - IUDigital");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel panelSuperior = crearPanelControl();
        add(panelSuperior, BorderLayout.NORTH);

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPrincipal.setLeftComponent(crearPanelEmergencias());
        splitPrincipal.setRightComponent(crearPanelRecursos());
        splitPrincipal.setDividerLocation(800);

        JPanel panelComunicaciones = crearPanelComunicaciones();
        JSplitPane splitConComunicaciones = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitConComunicaciones.setLeftComponent(splitPrincipal);
        splitConComunicaciones.setRightComponent(panelComunicaciones);
        splitConComunicaciones.setDividerLocation(1100);

        add(splitConComunicaciones, BorderLayout.CENTER);

        JPanel panelInferior = crearPanelEstadisticas();
        add(panelInferior, BorderLayout.SOUTH);

        actualizadorUI = new Timer(1000, e -> actualizarUI());
        actualizadorUI.start();
    }

    private JPanel crearPanelControl() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Control del Sistema"));

        btnIniciarGenerador = new JButton("Iniciar Generador Automático");
        btnDetenerGenerador = new JButton("Detener Generador");
        btnDetenerGenerador.setEnabled(false);
        btnAgregarEmergencia = new JButton("Agregar Emergencia Manual");

        JLabel lblIntervalo = new JLabel("Intervalo (seg):");
        spinnerIntervalo = new JSpinner(new SpinnerNumberModel(5, 2, 30, 1));

        btnIniciarGenerador.addActionListener(e -> iniciarGenerador());
        btnDetenerGenerador.addActionListener(e -> detenerGenerador());
        btnAgregarEmergencia.addActionListener(e -> mostrarDialogoAgregarEmergencia());

        panel.add(lblIntervalo);
        panel.add(spinnerIntervalo);
        panel.add(btnIniciarGenerador);
        panel.add(btnDetenerGenerador);
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(btnAgregarEmergencia);

        return panel;
    }

    private JPanel crearPanelEmergencias() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Emergencias Activas"));

        String[] columnas = {"ID", "Hora", "Descripción", "Gravedad", "Zona", "Estado", "Recurso", "Prioridad"};
        modeloEmergencias = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaEmergencias = new JTable(modeloEmergencias);
        tablaEmergencias.setAutoCreateRowSorter(true);
        tablaEmergencias.getColumnModel().getColumn(0).setPreferredWidth(40);
        tablaEmergencias.getColumnModel().getColumn(1).setPreferredWidth(70);
        tablaEmergencias.getColumnModel().getColumn(2).setPreferredWidth(250);
        tablaEmergencias.getColumnModel().getColumn(3).setPreferredWidth(80);
        tablaEmergencias.getColumnModel().getColumn(4).setPreferredWidth(100);
        tablaEmergencias.getColumnModel().getColumn(5).setPreferredWidth(100);
        tablaEmergencias.getColumnModel().getColumn(6).setPreferredWidth(120);
        tablaEmergencias.getColumnModel().getColumn(7).setPreferredWidth(70);

        JScrollPane scrollPane = new JScrollPane(tablaEmergencias);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelRecursos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recursos Disponibles"));

        String[] columnas = {"ID", "Tipo", "Estado", "Zona Actual", "Emergencia Asignada"};
        modeloRecursos = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaRecursos = new JTable(modeloRecursos);
        tablaRecursos.setAutoCreateRowSorter(true);
        tablaRecursos.getColumnModel().getColumn(0).setPreferredWidth(40);
        tablaRecursos.getColumnModel().getColumn(1).setPreferredWidth(180);
        tablaRecursos.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaRecursos.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaRecursos.getColumnModel().getColumn(4).setPreferredWidth(150);

        JScrollPane scrollPane = new JScrollPane(tablaRecursos);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Estadísticas del Sistema"));

        areaEstadisticas = new JTextArea(4, 50);
        areaEstadisticas.setEditable(false);
        areaEstadisticas.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(areaEstadisticas);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void iniciarSistema() {
        gestorEmergencias.iniciar();
        monitorSistema.iniciar(2);
    }

    private void iniciarGenerador() {
        int intervalo = (Integer) spinnerIntervalo.getValue();
        generadorEmergencias.iniciar(intervalo);
        gestorEmergencias.activarSimulacionFallos(true);
        btnIniciarGenerador.setEnabled(false);
        btnDetenerGenerador.setEnabled(true);
        spinnerIntervalo.setEnabled(false);
    }

    private void detenerGenerador() {
        generadorEmergencias.detener();
        gestorEmergencias.activarSimulacionFallos(false);
        btnIniciarGenerador.setEnabled(true);
        btnDetenerGenerador.setEnabled(false);
        spinnerIntervalo.setEnabled(true);
    }

    private void mostrarDialogoAgregarEmergencia() {
        JDialog dialogo = new JDialog(this, "Agregar Nueva Emergencia", true);
        dialogo.setLayout(new GridBagLayout());
        dialogo.setSize(500, 400);
        dialogo.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextArea txtDescripcion = new JTextArea(3, 30);
        JComboBox<Gravedad> cmbGravedad = new JComboBox<>(Gravedad.values());
        JTextField txtZona = new JTextField(20);
        JSpinner spnLatitud = new JSpinner(new SpinnerNumberModel(6.25, 6.10, 6.40, 0.01));
        JSpinner spnLongitud = new JSpinner(new SpinnerNumberModel(-75.57, -75.70, -75.40, 0.01));

        gbc.gridx = 0; gbc.gridy = 0;
        dialogo.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 1;
        dialogo.add(new JScrollPane(txtDescripcion), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialogo.add(new JLabel("Gravedad:"), gbc);
        gbc.gridx = 1;
        dialogo.add(cmbGravedad, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialogo.add(new JLabel("Zona:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtZona, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialogo.add(new JLabel("Latitud:"), gbc);
        gbc.gridx = 1;
        dialogo.add(spnLatitud, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialogo.add(new JLabel("Longitud:"), gbc);
        gbc.gridx = 1;
        dialogo.add(spnLongitud, gbc);

        JButton btnAceptar = new JButton("Crear Emergencia");
        JButton btnCancelar = new JButton("Cancelar");

        btnAceptar.addActionListener(e -> {
            String descripcion = txtDescripcion.getText().trim();
            if (descripcion.isEmpty()) {
                JOptionPane.showMessageDialog(dialogo, "Debe ingresar una descripción");
                return;
            }

            Gravedad gravedad = (Gravedad) cmbGravedad.getSelectedItem();
            String zona = txtZona.getText().trim();
            double lat = (Double) spnLatitud.getValue();
            double lon = (Double) spnLongitud.getValue();

            Ubicacion ubicacion = new Ubicacion(lat, lon, zona.isEmpty() ? "Desconocida" : zona);
            Emergencia emergencia = new Emergencia(descripcion, gravedad, ubicacion);
            gestorEmergencias.ingresarLlamada(emergencia);

            dialogo.dispose();
            JOptionPane.showMessageDialog(this, "Emergencia registrada exitosamente");
        });

        btnCancelar.addActionListener(e -> dialogo.dispose());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnAceptar);
        panelBotones.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        dialogo.add(panelBotones, gbc);

        dialogo.setVisible(true);
    }

    private void actualizarUI() {
        SwingUtilities.invokeLater(() -> {
            actualizarTablaEmergencias();
            actualizarTablaRecursos();
            actualizarEstadisticas();
            actualizarComunicaciones();
        });
    }

    private void actualizarTablaEmergencias() {
        modeloEmergencias.setRowCount(0);

        for (Emergencia emergencia : gestorEmergencias.getEmergenciasActivas()) {
            Object[] fila = {
                emergencia.getId(),
                emergencia.getHoraLlamada().format(FORMATO_HORA),
                emergencia.getDescripcion(),
                emergencia.getGravedad(),
                emergencia.getUbicacion().getZona(),
                emergencia.getEstado(),
                emergencia.getRecursoAsignado() != null ? emergencia.getRecursoAsignado().getNombre() : "Sin asignar",
                emergencia.getPrioridad()
            };
            modeloEmergencias.addRow(fila);

            int fila_idx = modeloEmergencias.getRowCount() - 1;
            if (emergencia.getGravedad() == Gravedad.CRITICO) {
                tablaEmergencias.setRowHeight(fila_idx, 25);
            }
        }
    }

    private void actualizarTablaRecursos() {
        modeloRecursos.setRowCount(0);

        for (Recurso recurso : gestorEmergencias.getRecursos()) {
            Object[] fila = {
                recurso.getId(),
                recurso.getTipo(),
                recurso.getEstado(),
                recurso.getUbicacionActual().getZona(),
                recurso.getEmergenciaAsignada() != null ? "#" + recurso.getEmergenciaAsignada().getId() : "-"
            };
            modeloRecursos.addRow(fila);
        }
    }

    private void actualizarEstadisticas() {
        MonitorSistema.EstadisticasSistema stats = monitorSistema.getEstadisticas();

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("EMERGENCIAS TOTALES: %d  |  ACTIVAS: %d  |  COMPLETADAS: %d\n",
            stats.totalEmergencias, stats.emergenciasActivas, stats.emergenciasCompletadas));
        sb.append(String.format("PENDIENTES: %d  |  EN CAMINO: %d  |  EN ATENCIÓN: %d\n",
            stats.emergenciasPendientes, stats.emergenciasEnCamino, stats.emergenciasEnAtencion));
        sb.append(String.format("RECURSOS - DISPONIBLES: %d  |  EN CAMINO: %d  |  OCUPADOS: %d\n",
            stats.recursosDisponibles, stats.recursosEnCamino, stats.recursosOcupados));
        sb.append(String.format("TIEMPO PROMEDIO DE ESPERA: %.1f minutos",
            stats.tiempoPromedioEsperaMinutos));

        areaEstadisticas.setText(sb.toString());
    }

    private JPanel crearPanelComunicaciones() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Comunicaciones"));

        areaComunicaciones = new JTextArea(20, 30);
        areaComunicaciones.setEditable(false);
        areaComunicaciones.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(areaComunicaciones);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void actualizarComunicaciones() {
        StringBuilder sb = new StringBuilder();
        for (String m : gestorEmergencias.getMensajes()) {
            sb.append(m).append("\n");
        }
        areaComunicaciones.setText(sb.toString());
    }
}
