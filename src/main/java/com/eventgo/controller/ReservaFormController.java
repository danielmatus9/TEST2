package com.eventgo.controller;

import com.eventgo.Contexto;
import com.eventgo.Navegacion;
import com.eventgo.dao.PersistenciaException;
import com.eventgo.model.Evento;
import com.eventgo.model.Reserva;
import com.eventgo.repository.EventoRepository;
import com.eventgo.repository.ReservaRepository;
import com.eventgo.util.Formato;
import com.eventgo.util.Mensajes;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

// Pantalla reserva.fxml: sirve para crear, modificar o ver el detalle de una reserva.
// Quien abre la pantalla le entrega los datos llamando a prepararNueva(...) o prepararExistente(...).
public class ReservaFormController extends BaseController {

    private final EventoRepository eventoRepositorio = Contexto.eventos();
    private final ReservaRepository reservaRepositorio = Contexto.reservas();

    @FXML private Button navNueva;
    @FXML private Button navAdministrar;
    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;

    @FXML private ComboBox<Evento> cbEvento;
    @FXML private Label lblCategoria;
    @FXML private Label lblNombreEvento;
    @FXML private Label lblFecha;
    @FXML private Label lblLugar;
    @FXML private Label lblPrecio;
    @FXML private Label lblCupos;

    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCantidad;
    @FXML private Button btnMenos;
    @FXML private Button btnMas;
    @FXML private Label lblMaximo;

    @FXML private Label lblPrecioUnitario;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Button btnConfirmar;
    @FXML private Label lblMensaje;

    // null = se está creando una reserva nueva
    private Reserva reserva;

    @FXML
    private void initialize() {
        cbEvento.valueProperty().addListener((obs, anterior, actual) -> mostrarEvento());
        txtCantidad.textProperty().addListener((obs, anterior, actual) -> actualizarTotal());
        mostrarEvento();
    }

    // Modo "nueva reserva". Si viene un evento, queda preseleccionado.
    public void prepararNueva(Evento preseleccionado) {
        reserva = null;
        try {
            for (Evento evento : eventoRepositorio.obtenerTodos()) {
                if (evento.isDisponible()) {
                    cbEvento.getItems().add(evento);
                }
            }
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
        txtCantidad.setText("1");

        if (preseleccionado != null) {
            for (Evento evento : cbEvento.getItems()) {
                if (evento.getIdEvento() == preseleccionado.getIdEvento()) {
                    cbEvento.setValue(evento);
                }
            }
        }
        mostrarEvento();
    }

    // Modo "modificar" o "solo lectura" de una reserva existente
    public void prepararExistente(Reserva existente, boolean soloLectura) {
        reserva = existente;
        navNueva.getStyleClass().remove("nav-activo");
        navAdministrar.getStyleClass().add("nav-activo");

        boolean editable = !soloLectura && reserva.isConfirmada() && !reserva.getEvento().isRealizado();
        btnConfirmar.setVisible(editable);
        btnConfirmar.setManaged(editable);

        if (editable) {
            lblTitulo.setText("Modificar reserva " + reserva.getCodigo());
            lblSubtitulo.setText("Cambia los datos del cliente o la cantidad. El evento no se puede cambiar.");
            btnConfirmar.setText("Guardar cambios");
        } else {
            lblTitulo.setText("Detalle de reserva " + reserva.getCodigo());
            lblSubtitulo.setText("Solo lectura · Estado: " + reserva.getEstado());
            if (reserva.getEvento().isRealizado()) {
                lblSubtitulo.setText(lblSubtitulo.getText() + " · El evento ya se realizó");
            }
        }

        txtNombre.setText(reserva.getUsuario().getNombre());
        txtCorreo.setText(reserva.getUsuario().getCorreo());
        txtTelefono.setText(reserva.getUsuario().getTelefono());
        txtCantidad.setText(String.valueOf(reserva.getCantidadEntradas()));
        cbEvento.getItems().add(reserva.getEvento());
        cbEvento.setValue(reserva.getEvento());

        cbEvento.setDisable(true);
        txtNombre.setDisable(!editable);
        txtCorreo.setDisable(!editable);
        txtTelefono.setDisable(!editable);
        txtCantidad.setDisable(!editable);
        btnMenos.setDisable(!editable);
        btnMas.setDisable(!editable);
        mostrarEvento();
    }

    @FXML
    private void onMenos() {
        int cantidad = leerCantidadOCero();
        if (cantidad > 1) {
            txtCantidad.setText(String.valueOf(cantidad - 1));
        } else {
            txtCantidad.setText("1");
        }
    }

    @FXML
    private void onMas() {
        txtCantidad.setText(String.valueOf(leerCantidadOCero() + 1));
    }

    @FXML
    private void onVolver() {
        if (reserva == null) {
            irEventos();
        } else {
            irAdministrar();
        }
    }

    @FXML
    private void onConfirmar() {
        try {
            int cantidad = leerCantidad();
            String mensaje;
            if (reserva == null) {
                Reserva nueva = reservaRepositorio.crearReserva(cbEvento.getValue(), txtNombre.getText(),
                        txtCorreo.getText(), txtTelefono.getText(), cantidad);
                mensaje = "Reserva " + nueva.getCodigo() + " registrada correctamente. Total: "
                        + Formato.pesos(nueva.getTotal()) + ".";
            } else {
                reservaRepositorio.modificarReserva(reserva, txtNombre.getText(), txtCorreo.getText(),
                        txtTelefono.getText(), cantidad);
                mensaje = "Reserva " + reserva.getCodigo() + " actualizada correctamente. Nuevo total: "
                        + Formato.pesos(reserva.getTotal()) + ".";
            }
            // Se abre la pantalla de administración y se le entrega el mensaje a mostrar
            AdministrarReservasController administrar = Navegacion.irA("administrar-reservas.fxml");
            administrar.mostrarExito(mensaje);
        } catch (IllegalArgumentException | PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    private void mostrarEvento() {
        Evento evento = cbEvento.getValue();
        if (evento == null) {
            lblCategoria.setText("Sin evento");
            lblNombreEvento.setText("Elige un evento");
            lblFecha.setText("-");
            lblLugar.setText("-");
            lblPrecio.setText("-");
            lblCupos.setText("-");
            btnConfirmar.setDisable(true);
        } else {
            lblCategoria.setText(evento.getCategoria().getNombre());
            lblNombreEvento.setText(evento.getNombre());
            lblFecha.setText(Formato.fecha(evento.getFecha()));
            lblLugar.setText(evento.getLugar());
            lblPrecio.setText(Formato.pesos(evento.getPrecio()));
            lblCupos.setText(Formato.cupos(evento));
            Mensajes.pintarChip(lblCupos, evento.isDisponible());
            btnConfirmar.setDisable(false);
        }
        actualizarTotal();
    }

    private void actualizarTotal() {
        Evento evento = cbEvento.getValue();
        int cantidad = leerCantidadOCero();
        int precio = 0;
        int total = 0;
        if (evento != null) {
            precio = evento.getPrecio();
            if (cantidad > 0) {
                // Cada tipo de evento calcula su total a su manera (polimorfismo)
                total = evento.calcularPrecioFinal(cantidad);
            }
        }
        lblPrecioUnitario.setText(Formato.pesos(precio));
        lblCantidad.setText("× " + cantidad);
        lblTotal.setText(Formato.pesos(total));

        if (evento == null) {
            lblMaximo.setText("Primero elige un evento.");
        } else if (reserva == null) {
            lblMaximo.setText("Máximo " + evento.getCuposDisponibles() + " (cupos disponibles) · "
                    + evento.getDetalleTarifa());
        } else if (btnConfirmar.isVisible()) {
            int diferencia = cantidad - reserva.getCantidadEntradas();
            lblMaximo.setText("Antes: " + reserva.getCantidadEntradas() + " entradas ("
                    + Formato.pesos(reserva.getTotal()) + ") · Máximo " + reservaRepositorio.calcularMaximo(reserva)
                    + " · Cupos del evento: " + evento.getCuposDisponibles()
                    + " → " + (evento.getCuposDisponibles() - diferencia)
                    + " · " + evento.getDetalleTarifa());
        } else {
            lblMaximo.setText("Fecha de la reserva: " + reserva.getFechaReserva().toLocalDate());
        }
    }

    private int leerCantidad() {
        try {
            return Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La cantidad de entradas debe ser un número entero.");
        }
    }

    private int leerCantidadOCero() {
        try {
            return leerCantidad();
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }
}
