package com.eventgo.controller;

import com.eventgo.Contexto;
import com.eventgo.Navegacion;
import com.eventgo.dao.PersistenciaException;
import com.eventgo.model.Evento;
import com.eventgo.repository.EventoRepository;
import com.eventgo.util.Formato;
import com.eventgo.util.Mensajes;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class EventosController extends BaseController {

    private static final String TODAS = "Todas";

    private final EventoRepository repositorio = Contexto.eventos();
    private final ObservableList<Evento> eventos = FXCollections.observableArrayList();
    private final FilteredList<Evento> eventosFiltrados = new FilteredList<>(eventos, e -> true);

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbCategoria;

    @FXML private TableView<Evento> tablaEventos;
    @FXML private TableColumn<Evento, String> colNombre;
    @FXML private TableColumn<Evento, String> colCategoria;
    @FXML private TableColumn<Evento, String> colFecha;
    @FXML private TableColumn<Evento, String> colLugar;
    @FXML private TableColumn<Evento, String> colPrecio;
    @FXML private TableColumn<Evento, String> colCupos;

    @FXML private Label lblEventoNombre;
    @FXML private Label lblEventoDetalle;
    @FXML private Button btnReservar;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria().getNombre()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(Formato.fecha(c.getValue().getFecha())));
        colLugar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLugar()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(Formato.pesos(c.getValue().getPrecio())));
        colCupos.setCellValueFactory(c -> new SimpleStringProperty(Formato.cupos(c.getValue())));
        mostrarCuposComoChip();
        tablaEventos.setPlaceholder(new Label("No hay eventos para mostrar."));
        tablaEventos.setItems(eventosFiltrados);

        tablaEventos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarSeleccion(actual));

        // Filtro en tiempo real: se recalcula con cada tecla o cambio de categoría
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> actualizarFiltro());
        cbCategoria.valueProperty().addListener((obs, anterior, actual) -> actualizarFiltro());

        cargarCategorias();
        cargarEventos();
        mostrarSeleccion(null);
    }

    @FXML
    private void onReservar() {
        Evento seleccionado = tablaEventos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Mensajes.error(lblMensaje, "Selecciona un evento de la tabla para reservar.");
            return;
        }
        ReservaFormController formulario = Navegacion.irA("reserva.fxml");
        formulario.prepararNueva(seleccionado);
    }

    private void cargarCategorias() {
        cbCategoria.getItems().add(TODAS);
        try {
            cbCategoria.getItems().addAll(repositorio.obtenerCategorias());
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
        cbCategoria.setValue(TODAS);
    }

    private void cargarEventos() {
        try {
            eventos.setAll(repositorio.obtenerTodos());
        } catch (PersistenciaException e) {
            eventos.clear();
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    private void actualizarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String categoria = cbCategoria.getValue() == null ? TODAS : cbCategoria.getValue();

        eventosFiltrados.setPredicate(evento -> coincideTexto(evento, texto)
                && (categoria.equals(TODAS) || categoria.equals(evento.getCategoria().getNombre())));
    }

    private boolean coincideTexto(Evento evento, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        boolean enNombre = evento.getNombre().toLowerCase().contains(texto);
        boolean enArtista = evento.getArtista() != null && evento.getArtista().toLowerCase().contains(texto);
        boolean enLugar = evento.getLugar().toLowerCase().contains(texto);
        return enNombre || enArtista || enLugar;
    }

    private void mostrarSeleccion(Evento evento) {
        if (evento == null) {
            lblEventoNombre.setText("Selecciona un evento de la tabla");
            lblEventoDetalle.setText("Verás aquí su precio por entrada, su tarifa y los cupos disponibles.");
            btnReservar.setText("Reservar");
            btnReservar.setDisable(true);
            return;
        }
        lblEventoNombre.setText(evento.getNombre());
        // getDetalleTarifa() es polimórfico: cada tipo de evento responde distinto
        lblEventoDetalle.setText(evento.getCategoria().getNombre() + " · " + Formato.fecha(evento.getFecha()) + " · "
                + evento.getLugar() + " · " + Formato.pesos(evento.getPrecio()) + " por entrada · "
                + Formato.cupos(evento) + " · " + evento.getDetalleTarifa());

        if (evento.isRealizado()) {
            btnReservar.setText("Finalizado");
            btnReservar.setDisable(true);
        } else if (evento.isAgotado()) {
            btnReservar.setText("Sin cupos");
            btnReservar.setDisable(true);
        } else {
            btnReservar.setText("Reservar");
            btnReservar.setDisable(false);
        }
    }

    private void mostrarCuposComoChip() {
        colCupos.setCellFactory(col -> new TableCell<Evento, String>() {
            @Override
            protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                if (vacia || texto == null) {
                    setGraphic(null);
                    return;
                }
                Label chip = new Label(texto);
                chip.getStyleClass().add("chip");
                Mensajes.pintarChip(chip, !(texto.equals("Agotado") || texto.equals("Finalizado")));
                setGraphic(chip);
            }
        });
    }
}
