package com.example.terminal.controller;

import com.example.terminal.dao.BusDAO;
import com.example.terminal.dao.PersistenciaException;
import com.example.terminal.model.Bus;
import com.example.terminal.model.EventoHistorial;
import com.example.terminal.model.ResumenHistorial;
import com.example.terminal.model.TipoMicro;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/**
 * Controlador (C de MVC): conecta la vista FXML con BusDAO.
 */
public class BusController {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML
    private TextField patenteField;
    @FXML
    private TextField conductorField;
    @FXML
    private TextField edadField;
    @FXML
    private ComboBox<TipoMicro> tipoCombo;
    @FXML
    private RadioButton electricoSiRadio;
    @FXML
    private RadioButton electricoNoRadio;
    @FXML
    private Button registrarButton;
    @FXML
    private Button cancelarEdicionButton;
    @FXML
    private TextField filtroPatenteField;
    @FXML
    private ComboBox<TipoMicro> filtroTipoCombo;
    @FXML
    private TableView<Bus> busTable;
    @FXML
    private TableColumn<Bus, String> patenteColumn;
    @FXML
    private TableColumn<Bus, String> conductorColumn;
    @FXML
    private TableColumn<Bus, String> edadColumn;
    @FXML
    private TableColumn<Bus, String> tipoColumn;
    @FXML
    private TableColumn<Bus, String> electricoColumn;
    @FXML
    private Label statusLabel;
    @FXML
    private TableView<EventoHistorial> historialTable;
    @FXML
    private TableColumn<EventoHistorial, String> fechaHistorialColumn;
    @FXML
    private TableColumn<EventoHistorial, String> eventoHistorialColumn;
    @FXML
    private TableColumn<EventoHistorial, String> patenteHistorialColumn;
    @FXML
    private TableColumn<EventoHistorial, String> conductorHistorialColumn;
    @FXML
    private TableColumn<EventoHistorial, String> edadHistorialColumn;
    @FXML
    private TableColumn<EventoHistorial, String> tipoHistorialColumn;
    @FXML
    private TableColumn<EventoHistorial, String> electricoHistorialColumn;
    @FXML
    private Label resumenHistorialLabel;

    private final BusDAO busDAO = new BusDAO();
    private final ObservableList<Bus> buses = FXCollections.observableArrayList();
    private final ObservableList<EventoHistorial> eventos = FXCollections.observableArrayList();

    /**
     * Patente del bus que se está editando, o {@code null} si el formulario
     * está en modo registro.
     */
    private String patenteEnEdicion;

    @FXML
    private void initialize() {
        tipoCombo.getItems().setAll(TipoMicro.values());
        filtroTipoCombo.getItems().setAll(TipoMicro.values());

        ToggleGroup grupoElectrico = new ToggleGroup();
        electricoSiRadio.setToggleGroup(grupoElectrico);
        electricoNoRadio.setToggleGroup(grupoElectrico);
        electricoNoRadio.setSelected(true);

        configurarColumna(patenteColumn, Bus::patente);
        configurarColumna(conductorColumn, Bus::conductor);
        configurarColumna(edadColumn, bus -> String.valueOf(bus.edadConductor()));
        configurarColumna(tipoColumn, bus -> bus.tipoMicro().getEtiqueta());
        configurarColumna(electricoColumn, bus -> bus.electrico() ? "Sí" : "No");
        busTable.setItems(buses);

        configurarColumna(fechaHistorialColumn, evento -> evento.fecha().format(FORMATO_FECHA));
        configurarColumna(eventoHistorialColumn, evento -> evento.tipo().getEtiqueta());
        configurarColumna(patenteHistorialColumn, EventoHistorial::patente);
        configurarColumna(conductorHistorialColumn, EventoHistorial::conductor);
        configurarColumna(edadHistorialColumn, evento -> String.valueOf(evento.edadConductor()));
        configurarColumna(tipoHistorialColumn, evento -> evento.tipoMicro().getEtiqueta());
        configurarColumna(electricoHistorialColumn, evento -> evento.electrico() ? "Sí" : "No");
        historialTable.setItems(eventos);

        filtroPatenteField.textProperty().addListener((obs, antes, ahora) -> refrescarTabla());
        filtroTipoCombo.valueProperty().addListener((obs, antes, ahora) -> refrescarTabla());

        refrescarTabla();
        refrescarHistorial();
    }

    @FXML
    private void onRegistrar() {
        try {
            int edad = parsearEdad();
            boolean electrico = electricoSiRadio.isSelected();
            if (patenteEnEdicion == null) {
                Bus bus = busDAO.registrar(patenteField.getText(), conductorField.getText(),
                        edad, tipoCombo.getValue(), electrico);
                statusLabel.setText("Bus " + bus.patente() + " registrado correctamente.");
            } else {
                Bus bus = busDAO.actualizar(patenteEnEdicion, patenteField.getText(),
                        conductorField.getText(), edad, tipoCombo.getValue(), electrico);
                salirDeEdicion();
                statusLabel.setText("Bus " + bus.patente() + " actualizado correctamente.");
            }
            refrescarTabla();
            refrescarHistorial();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError("Datos inválidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Bus seleccionado = busTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Sin selección", "Selecciona un bus de la tabla para editarlo.");
            return;
        }
        patenteEnEdicion = seleccionado.patente();
        patenteField.setText(seleccionado.patente());
        conductorField.setText(seleccionado.conductor());
        edadField.setText(String.valueOf(seleccionado.edadConductor()));
        tipoCombo.setValue(seleccionado.tipoMicro());
        (seleccionado.electrico() ? electricoSiRadio : electricoNoRadio).setSelected(true);
        registrarButton.setText("Guardar cambios");
        cancelarEdicionButton.setVisible(true);
        cancelarEdicionButton.setManaged(true);
        statusLabel.setText("Editando el bus " + seleccionado.patente()
                + ". Modifica los datos y pulsa \"Guardar cambios\".");
        conductorField.requestFocus();
    }

    @FXML
    private void onCancelarEdicion() {
        salirDeEdicion();
        limpiarFormulario();
        statusLabel.setText("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Bus seleccionado = busTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Sin selección", "Selecciona un bus de la tabla para eliminarlo.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el bus con patente " + seleccionado.patente() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                busDAO.eliminar(seleccionado.patente());
            } catch (PersistenciaException e) {
                mostrarError("Error de base de datos", e.getMessage());
                return;
            }
            if (seleccionado.patente().equals(patenteEnEdicion)) {
                salirDeEdicion();
                limpiarFormulario();
            }
            refrescarTabla();
            refrescarHistorial();
            statusLabel.setText("Bus " + seleccionado.patente() + " eliminado.");
        }
    }

    @FXML
    private void onLimpiarFiltros() {
        filtroPatenteField.clear();
        filtroTipoCombo.getSelectionModel().clearSelection();
        refrescarTabla();
    }

    @FXML
    private void onActualizarHistorial() {
        refrescarHistorial();
    }

    /**
     * Asigna a una columna el texto que muestra cada fila de la tabla.
     */
    private static <T> void configurarColumna(
            TableColumn<T, String> columna, Function<T, String> valor) {
        columna.setCellValueFactory(fila -> new ReadOnlyStringWrapper(valor.apply(fila.getValue())));
    }

    private int parsearEdad() {
        String texto = edadField.getText();
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("La edad del conductor es obligatoria.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La edad del conductor debe ser un número entero.");
        }
    }

    private void refrescarTabla() {
        try {
            buses.setAll(busDAO.buscar(filtroPatenteField.getText(), filtroTipoCombo.getValue()));
        } catch (PersistenciaException e) {
            buses.clear();
            statusLabel.setText("Error de base de datos: " + e.getMessage());
            busTable.setPlaceholder(new Label("No se pudo cargar la lista de buses."));
            return;
        }
        boolean hayFiltro = !filtroPatenteField.getText().isBlank() || filtroTipoCombo.getValue() != null;
        busTable.setPlaceholder(new Label(hayFiltro
                ? "No hay buses que coincidan con el filtro."
                : "No hay buses registrados."));
    }

    private void refrescarHistorial() {
        try {
            eventos.setAll(busDAO.listarHistorial());
            ResumenHistorial resumen = busDAO.obtenerResumen();
            resumenHistorialLabel.setText(resumen.formatear());
        } catch (PersistenciaException e) {
            eventos.clear();
            resumenHistorialLabel.setText("No se pudo cargar el historial: " + e.getMessage());
        }
    }

    private void salirDeEdicion() {
        patenteEnEdicion = null;
        registrarButton.setText("Registrar");
        cancelarEdicionButton.setVisible(false);
        cancelarEdicionButton.setManaged(false);
    }

    private void limpiarFormulario() {
        patenteField.clear();
        conductorField.clear();
        edadField.clear();
        tipoCombo.getSelectionModel().clearSelection();
        electricoNoRadio.setSelected(true);
        patenteField.requestFocus();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
