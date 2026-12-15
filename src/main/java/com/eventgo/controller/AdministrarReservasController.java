package com.eventgo.controller;

import com.eventgo.Contexto;
import com.eventgo.Navegacion;
import com.eventgo.dao.PersistenciaException;
import com.eventgo.model.Reserva;
import com.eventgo.repository.ReservaRepository;
import com.eventgo.util.Formato;
import com.eventgo.util.Mensajes;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.StageStyle;

import java.util.Optional;

// Pantalla administrar-reservas.fxml: lista, filtra, modifica, cancela y elimina reservas
public class AdministrarReservasController extends BaseController {

    private final ReservaRepository repositorio = Contexto.reservas();
    private final ObservableList<Reserva> reservas = FXCollections.observableArrayList();
    private final FilteredList<Reserva> reservasFiltradas = new FilteredList<>(reservas, r -> true);

    @FXML private TextField txtBuscar;
    @FXML private TableView<Reserva> tablaReservas;
    @FXML private TableColumn<Reserva, String> colId;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colEvento;
    @FXML private TableColumn<Reserva, Integer> colEntradas;
    @FXML private TableColumn<Reserva, String> colTotal;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private Label lblSeleccion;
    @FXML private Label lblSeleccionDetalle;
    @FXML private Button btnVerDetalle;
    @FXML private Button btnModificar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsuario().getNombre()));
        colEvento.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEvento().getNombre()));
        colEntradas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidadEntradas()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Formato.pesos(c.getValue().getTotal())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        mostrarEstadoComoChip();
        tablaReservas.setPlaceholder(new Label("No hay reservas para mostrar."));
        tablaReservas.setItems(reservasFiltradas);

        tablaReservas.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarSeleccion(actual));

        // Filtro en tiempo real sobre la colección observable, sin volver a consultar la base de datos
        txtBuscar.textProperty().addListener((obs, anterior, actual) ->
                reservasFiltradas.setPredicate(reserva -> coincide(reserva, actual)));

        recargarTabla();
        mostrarSeleccion(null);
    }

    // Lo usa el formulario de reserva para mostrar el resultado al volver a esta pantalla
    public void mostrarExito(String mensaje) {
        Mensajes.exito(lblMensaje, mensaje);
    }

    @FXML
    private void onVerDetalle() {
        abrirReserva(true);
    }

    @FXML
    private void onModificar() {
        abrirReserva(false);
    }

    private void abrirReserva(boolean soloLectura) {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Mensajes.error(lblMensaje, "Selecciona una reserva de la tabla.");
            return;
        }
        ReservaFormController formulario = Navegacion.irA("reserva.fxml");
        formulario.prepararExistente(seleccionada, soloLectura);
    }

    @FXML
    private void onCancelar() {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Mensajes.error(lblMensaje, "Selecciona una reserva de la tabla para cancelar.");
            return;
        }
        boolean confirmado = confirmar(
                "¿Cancelar la reserva " + seleccionada.getCodigo() + "?",
                "Se cancelará la reserva de " + seleccionada.getUsuario().getNombre()
                        + " y se devolverán " + seleccionada.getCantidadEntradas()
                        + " cupos al evento " + seleccionada.getEvento().getNombre() + ".",
                "Sí, cancelar");
        if (!confirmado) {
            return;
        }
        try {
            repositorio.cancelarReserva(seleccionada);
            recargarTabla();
            Mensajes.exito(lblMensaje, "Reserva " + seleccionada.getCodigo() + " cancelada. Se devolvieron "
                    + seleccionada.getCantidadEntradas() + " cupos al evento.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Mensajes.error(lblMensaje, "Selecciona una reserva de la tabla para eliminar.");
            return;
        }
        boolean confirmado = confirmar(
                "¿Eliminar la reserva " + seleccionada.getCodigo() + "?",
                "La reserva cancelada de " + seleccionada.getUsuario().getNombre()
                        + " se borrará definitivamente. Esta acción no se puede deshacer.",
                "Sí, eliminar");
        if (!confirmado) {
            return;
        }
        try {
            repositorio.eliminarReserva(seleccionada);
            recargarTabla();
            Mensajes.exito(lblMensaje, "Reserva " + seleccionada.getCodigo() + " eliminada correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    private void recargarTabla() {
        try {
            reservas.setAll(repositorio.obtenerTodas());
        } catch (PersistenciaException e) {
            reservas.clear();
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    // Busca por código de reserva, nombre del cliente o nombre del evento
    private boolean coincide(Reserva reserva, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return reserva.getCodigo().toLowerCase().contains(buscado)
                || reserva.getUsuario().getNombre().toLowerCase().contains(buscado)
                || reserva.getEvento().getNombre().toLowerCase().contains(buscado);
    }

    private void mostrarSeleccion(Reserva seleccionada) {
        if (seleccionada == null) {
            lblSeleccion.setText("Ninguna reserva seleccionada");
            lblSeleccionDetalle.setText("Haz clic en una fila de la tabla.");
            btnVerDetalle.setDisable(true);
            btnModificar.setDisable(true);
            btnCancelar.setDisable(true);
            btnEliminar.setDisable(true);
            return;
        }
        lblSeleccion.setText(seleccionada.getCodigo() + " · " + seleccionada.getUsuario().getNombre());
        lblSeleccionDetalle.setText(seleccionada.getEvento().getNombre() + " · "
                + seleccionada.getCantidadEntradas() + " entradas · " + Formato.pesos(seleccionada.getTotal())
                + " · " + seleccionada.getEstado());

        btnVerDetalle.setDisable(false);
        btnModificar.setDisable(!seleccionada.isConfirmada());
        btnCancelar.setDisable(!seleccionada.isConfirmada());
        btnEliminar.setDisable(seleccionada.isConfirmada());
    }

    private void mostrarEstadoComoChip() {
        colEstado.setCellFactory(col -> new TableCell<Reserva, String>() {
            @Override
            protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                if (vacia || texto == null) {
                    setGraphic(null);
                    return;
                }
                Label chip = new Label(texto);
                chip.getStyleClass().add("chip");
                Mensajes.pintarChip(chip, texto.equals(Reserva.CONFIRMADA));
                setGraphic(chip);
            }
        });
    }

    private boolean confirmar(String pregunta, String detalle, String textoBotonSi) {
        ButtonType botonVolver = new ButtonType("Volver", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType botonSi = new ButtonType(textoBotonSi, ButtonBar.ButtonData.OK_DONE);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, detalle, botonVolver, botonSi);
        alerta.setHeaderText(pregunta);
        alerta.initOwner(Navegacion.getVentana());

        alerta.initStyle(StageStyle.TRANSPARENT);
        alerta.setGraphic(null);
        DialogPane panel = alerta.getDialogPane();
        panel.getStylesheets().add(Navegacion.class.getResource("/css/estilos.css").toExternalForm());
        panel.getStyleClass().add("dialogo");
        panel.getScene().setFill(Color.TRANSPARENT);
        panel.lookupButton(botonVolver).getStyleClass().addAll("btn", "btn-sec");
        panel.lookupButton(botonSi).getStyleClass().addAll("btn", "btn-del");
        ButtonBar barra = (ButtonBar) panel.lookup(".button-bar");
        barra.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE);
        ButtonBar.setButtonUniformSize(panel.lookupButton(botonVolver), false);
        ButtonBar.setButtonUniformSize(panel.lookupButton(botonSi), false);

        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == botonSi;
    }
}
