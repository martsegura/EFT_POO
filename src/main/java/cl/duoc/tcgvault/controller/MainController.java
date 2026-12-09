package cl.duoc.tcgvault.controller;

import cl.duoc.tcgvault.dao.CartaDAO;
import cl.duoc.tcgvault.dao.CartaJdbcDAO;
import cl.duoc.tcgvault.dao.ColeccionistaDAO;
import cl.duoc.tcgvault.dao.ColeccionistaJdbcDAO;
import cl.duoc.tcgvault.dao.PersistenciaException;
import cl.duoc.tcgvault.model.Carta;
import cl.duoc.tcgvault.model.CartaMagic;
import cl.duoc.tcgvault.model.CartaMitos;
import cl.duoc.tcgvault.model.CartaOnePiece;
import cl.duoc.tcgvault.model.CartaPokemon;
import cl.duoc.tcgvault.model.Coleccionista;
import cl.duoc.tcgvault.model.Condicion;
import cl.duoc.tcgvault.model.EstadoCarta;
import cl.duoc.tcgvault.model.Juego;
import cl.duoc.tcgvault.model.Rareza;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la ventana principal: formulario, tabla, búsqueda,
 * filtro por juego y área de mensajes.
 * Solo accede a los datos a través de las interfaces CartaDAO y ColeccionistaDAO.
 */
public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final CartaDAO cartaDAO = new CartaJdbcDAO();
    private final ColeccionistaDAO coleccionistaDAO = new ColeccionistaJdbcDAO();

    @FXML private ComboBox<Juego> cbJuego;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<Rareza> cbRareza;
    @FXML private ComboBox<Condicion> cbCondicion;
    @FXML private TextField txtPrecio;
    @FXML private DatePicker dpFechaIngreso;
    @FXML private ComboBox<EstadoCarta> cbEstado;
    @FXML private ComboBox<Coleccionista> cbColeccionista;

    @FXML private VBox panelPokemon;
    @FXML private ComboBox<CartaPokemon.TipoPokemon> cbTipoPokemon;
    @FXML private ComboBox<CartaPokemon.EtapaPokemon> cbEtapaPokemon;

    @FXML private VBox panelMagic;
    @FXML private ComboBox<CartaMagic.ColorMagic> cbColorMagic;
    @FXML private ComboBox<CartaMagic.TipoMagic> cbTipoMagic;

    @FXML private VBox panelMitos;
    @FXML private ComboBox<CartaMitos.RazaMitos> cbRazaMitos;
    @FXML private ComboBox<CartaMitos.TipoMitos> cbTipoMitos;

    @FXML private VBox panelOnePiece;
    @FXML private ComboBox<CartaOnePiece.ColorOnePiece> cbColorOnePiece;
    @FXML private ComboBox<CartaOnePiece.TipoOnePiece> cbTipoOnePiece;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroJuego;

    @FXML private TableView<Carta> tabla;
    @FXML private TableColumn<Carta, Integer> colId;
    @FXML private TableColumn<Carta, String> colJuego;
    @FXML private TableColumn<Carta, String> colCodigo;
    @FXML private TableColumn<Carta, String> colNombre;
    @FXML private TableColumn<Carta, String> colColeccionista;
    @FXML private TableColumn<Carta, String> colEstado;
    @FXML private TableColumn<Carta, String> colPrecio;
    @FXML private TableColumn<Carta, String> colDetalle;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblVistaPrevia;
    @FXML private Label lblMensaje;

    private final ObservableList<Carta> todas = FXCollections.observableArrayList();
    private final FilteredList<Carta> filtradas = new FilteredList<>(todas, carta -> true);

    /** Carta que se está editando; null cuando el formulario registra una nueva. */
    private Carta cartaEnEdicion;

    /** Evita limpiar los campos del juego mientras se completa el formulario al editar. */
    private boolean cargandoFormulario;

    @FXML
    private void initialize() {
        cbJuego.setItems(FXCollections.observableArrayList(Juego.values()));
        cbRareza.setItems(FXCollections.observableArrayList(Rareza.values()));
        cbCondicion.setItems(FXCollections.observableArrayList(Condicion.values()));

        cbTipoPokemon.setItems(FXCollections.observableArrayList(CartaPokemon.TipoPokemon.values()));
        cbEtapaPokemon.setItems(FXCollections.observableArrayList(CartaPokemon.EtapaPokemon.values()));
        cbColorMagic.setItems(FXCollections.observableArrayList(CartaMagic.ColorMagic.values()));
        cbTipoMagic.setItems(FXCollections.observableArrayList(CartaMagic.TipoMagic.values()));
        cbRazaMitos.setItems(FXCollections.observableArrayList(CartaMitos.RazaMitos.values()));
        cbTipoMitos.setItems(FXCollections.observableArrayList(CartaMitos.TipoMitos.values()));
        cbColorOnePiece.setItems(FXCollections.observableArrayList(CartaOnePiece.ColorOnePiece.values()));
        cbTipoOnePiece.setItems(FXCollections.observableArrayList(CartaOnePiece.TipoOnePiece.values()));

        List<String> filtros = new ArrayList<>();
        filtros.add("Todos");
        for (Juego juego : Juego.values()) {
            filtros.add(juego.getNombre());
        }
        cbFiltroJuego.setItems(FXCollections.observableArrayList(filtros));
        cbFiltroJuego.setValue("Todos");

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colJuego.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colColeccionista.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getColeccionista().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getTexto()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioVenta())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().generarEtiqueta()));

        tabla.setItems(filtradas);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("No hay cartas para mostrar."));

        cbJuego.valueProperty().addListener((obs, anterior, actual) -> {
            if (!cargandoFormulario) {
                limpiarCombosJuego();
            }
            actualizarPanelesJuego();
        });
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> actualizarFiltro());
        cbFiltroJuego.valueProperty().addListener((obs, anterior, actual) -> actualizarFiltro());

        cbTipoPokemon.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());
        cbEtapaPokemon.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());
        cbColorMagic.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());
        cbTipoMagic.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());
        cbRazaMitos.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());
        cbTipoMitos.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());
        cbColorOnePiece.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());
        cbTipoOnePiece.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            boolean vendida = actual != null && actual.getEstado() == EstadoCarta.VENDIDA;
            btnEditar.setDisable(vendida);
            btnEliminar.setDisable(vendida);
            if (vendida) {
                mostrarInfo("La carta " + actual.getCodigo()
                        + " está vendida: no se puede editar ni eliminar.");
            }
        });

        limpiarFormulario();
        cargarColeccionistas();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Carta carta;
        try {
            carta = crearCartaDesdeFormulario();
            if (cartaEnEdicion == null && carta.getEstado() != EstadoCarta.RECIBIDA) {
                throw new IllegalArgumentException("Una carta nueva debe quedar en estado Recibida.");
            }
            if (cartaEnEdicion != null) {
                validarTransicion(cartaEnEdicion, carta);
            }
            int idExcluir = cartaEnEdicion == null ? 0 : cartaEnEdicion.getId();
            if (cartaDAO.existeCodigo(carta.getCodigo(), idExcluir)) {
                throw new IllegalArgumentException("El código " + carta.getCodigo()
                        + " ya está registrado.");
            }
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (cartaEnEdicion == null) {
                cartaDAO.insertar(carta);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Carta " + carta.getCodigo() + " registrada correctamente.");
            } else {
                carta.setId(cartaEnEdicion.getId());
                cartaDAO.actualizar(carta);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Carta " + carta.getCodigo() + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Carta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una carta de la tabla para editar.");
            return;
        }
        if (seleccionada.getEstado() == EstadoCarta.VENDIDA) {
            mostrarError("Una carta vendida no se puede modificar.");
            return;
        }

        cartaEnEdicion = seleccionada;
        cargandoFormulario = true;
        try {
            cbJuego.setValue(seleccionada.getJuego());
            cbJuego.setDisable(true);
            txtCodigo.setText(seleccionada.getCodigo());
            txtCodigo.setDisable(true);
            txtNombre.setText(seleccionada.getNombre());
            cbRareza.setValue(seleccionada.getRareza());
            cbCondicion.setValue(seleccionada.getCondicion());
            txtPrecio.setText(String.valueOf(seleccionada.getPrecioBase()));
            dpFechaIngreso.setValue(seleccionada.getFechaIngreso());
            cbColeccionista.setValue(null);
            seleccionarColeccionista(seleccionada.getColeccionista().getId());

            List<EstadoCarta> estados = new ArrayList<>();
            estados.add(seleccionada.getEstado());
            if (seleccionada.getEstado().siguiente() != null) {
                estados.add(seleccionada.getEstado().siguiente());
            }
            cbEstado.setItems(FXCollections.observableArrayList(estados));
            cbEstado.setValue(seleccionada.getEstado());
            cbEstado.setDisable(false);

            if (seleccionada instanceof CartaPokemon pokemon) {
                cbTipoPokemon.setValue(pokemon.getTipoPokemon());
                cbEtapaPokemon.setValue(pokemon.getEtapa());
            } else if (seleccionada instanceof CartaMagic magic) {
                cbColorMagic.setValue(magic.getColorMagic());
                cbTipoMagic.setValue(magic.getTipoMagic());
            } else if (seleccionada instanceof CartaMitos mitos) {
                cbRazaMitos.setValue(mitos.getRazaMitos());
                cbTipoMitos.setValue(mitos.getTipoMitos());
            } else if (seleccionada instanceof CartaOnePiece onePiece) {
                cbColorOnePiece.setValue(onePiece.getColorOnePiece());
                cbTipoOnePiece.setValue(onePiece.getTipoOnePiece());
            }
        } finally {
            cargandoFormulario = false;
        }

        actualizarPanelesJuego();
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando la carta " + seleccionada.getCodigo()
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Formulario restablecido.");
    }

    @FXML
    private void onEliminar() {
        Carta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una carta de la tabla para eliminar.");
            return;
        }
        if (seleccionada.getEstado() == EstadoCarta.VENDIDA) {
            mostrarError("Una carta vendida no se puede eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar la carta " + seleccionada.getCodigo());
        confirmacion.setContentText("Se eliminará \"" + seleccionada.getNombre()
                + "\". Esta acción no se puede deshacer.");
        confirmacion.initOwner(tabla.getScene().getWindow());
        confirmacion.initModality(Modality.APPLICATION_MODAL);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            cartaDAO.eliminar(seleccionada.getId());
            if (cartaEnEdicion != null && cartaEnEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Carta " + seleccionada.getCodigo() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNuevoColeccionista() {
        Dialog<Coleccionista> dialogo = new Dialog<>();
        dialogo.initOwner(tabla.getScene().getWindow());
        dialogo.initModality(Modality.APPLICATION_MODAL);
        dialogo.setTitle("Nuevo coleccionista");
        dialogo.setHeaderText("Registra los datos del coleccionista");

        ButtonType btGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(btGuardar, ButtonType.CANCEL);

        TextField rut = new TextField();
        rut.setPromptText("12.345.678-9");
        TextField nombre = new TextField();
        TextField telefono = new TextField();
        telefono.setPromptText("912345678");
        TextField correo = new TextField();
        correo.setPromptText("nombre@correo.cl");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12));
        grid.add(new Label("RUT"), 0, 0);
        grid.add(rut, 1, 0);
        grid.add(new Label("Nombre"), 0, 1);
        grid.add(nombre, 1, 1);
        grid.add(new Label("Teléfono"), 0, 2);
        grid.add(telefono, 1, 2);
        grid.add(new Label("Correo"), 0, 3);
        grid.add(correo, 1, 3);
        dialogo.getDialogPane().setContent(grid);

        Coleccionista[] creado = new Coleccionista[1];
        Button guardar = (Button) dialogo.getDialogPane().lookupButton(btGuardar);
        guardar.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                Coleccionista nuevo = new Coleccionista(rut.getText(), nombre.getText(),
                        telefono.getText(), correo.getText());
                if (coleccionistaDAO.existeRut(nuevo.getRut())) {
                    throw new IllegalArgumentException("El RUT " + nuevo.getRut()
                            + " ya está registrado.");
                }
                coleccionistaDAO.insertar(nuevo);
                creado[0] = nuevo;
            } catch (IllegalArgumentException | PersistenciaException e) {
                mostrarAlerta(e.getMessage());
                evento.consume();
            }
        });

        dialogo.setResultConverter(boton -> boton == btGuardar ? creado[0] : null);
        Optional<Coleccionista> resultado = dialogo.showAndWait();
        resultado.ifPresent(nuevo -> {
            cbColeccionista.getItems().add(nuevo);
            cbColeccionista.setValue(nuevo);
            mostrarExito("Coleccionista " + nuevo.getNombre() + " registrado correctamente.");
        });
    }

    // ---------------------------------------------------------------- apoyo

    private Carta crearCartaDesdeFormulario() {
        Juego juego = cbJuego.getValue();
        if (juego == null) {
            throw new IllegalArgumentException("Selecciona el juego de la carta.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        Rareza rareza = cbRareza.getValue();
        Condicion condicion = cbCondicion.getValue();
        int precioBase = leerPrecio(txtPrecio.getText());
        LocalDate fechaIngreso = dpFechaIngreso.getValue();
        EstadoCarta estado = cbEstado.getValue();
        Coleccionista coleccionista = cbColeccionista.getValue();

        return switch (juego) {
            case POKEMON -> new CartaPokemon(codigo, nombre, rareza, condicion, precioBase,
                    fechaIngreso, estado, coleccionista,
                    cbTipoPokemon.getValue(), cbEtapaPokemon.getValue());
            case MAGIC -> new CartaMagic(codigo, nombre, rareza, condicion, precioBase,
                    fechaIngreso, estado, coleccionista,
                    cbColorMagic.getValue(), cbTipoMagic.getValue());
            case MITOS -> new CartaMitos(codigo, nombre, rareza, condicion, precioBase,
                    fechaIngreso, estado, coleccionista,
                    cbRazaMitos.getValue(), cbTipoMitos.getValue());
            case ONE_PIECE -> new CartaOnePiece(codigo, nombre, rareza, condicion, precioBase,
                    fechaIngreso, estado, coleccionista,
                    cbColorOnePiece.getValue(), cbTipoOnePiece.getValue());
        };
    }

    /**
     * Aplica la regla R1: una carta solo puede mantenerse en su estado actual
     * o avanzar al siguiente. Una carta vendida no se modifica.
     */
    private void validarTransicion(Carta anterior, Carta nueva) {
        if (anterior.getEstado() == EstadoCarta.VENDIDA) {
            throw new IllegalArgumentException("Una carta vendida no se puede modificar.");
        }
        EstadoCarta siguiente = anterior.getEstado().siguiente();
        if (nueva.getEstado() != anterior.getEstado()
                && (siguiente == null || nueva.getEstado() != siguiente)) {
            throw new IllegalArgumentException("La carta solo puede avanzar al estado "
                    + (siguiente == null ? "final" : siguiente.getTexto()) + ".");
        }
    }

    private int leerPrecio(String texto) {
        try {
            String limpio = texto == null ? "" : texto.trim()
                    .replace("$", "")
                    .replace(".", "")
                    .replace(" ", "");
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio base debe ser un número entero.");
        }
    }

    private void actualizarPanelesJuego() {
        Juego juego = cbJuego.getValue();
        panelPokemon.setVisible(juego == Juego.POKEMON);
        panelPokemon.setManaged(juego == Juego.POKEMON);
        panelMagic.setVisible(juego == Juego.MAGIC);
        panelMagic.setManaged(juego == Juego.MAGIC);
        panelMitos.setVisible(juego == Juego.MITOS);
        panelMitos.setManaged(juego == Juego.MITOS);
        panelOnePiece.setVisible(juego == Juego.ONE_PIECE);
        panelOnePiece.setManaged(juego == Juego.ONE_PIECE);
        txtCodigo.setPromptText(juego == null ? "Ej: PKM-0001" : "Ej: " + juego.getPrefijo() + "-0001");
        actualizarVistaPrevia();
    }

    /**
     * Muestra en el formulario la misma etiqueta que se usará en la tabla.
     */
    private void actualizarVistaPrevia() {
        Juego juego = cbJuego.getValue();
        if (juego == null) {
            lblVistaPrevia.setText("Selecciona un juego para ver la vista previa.");
            return;
        }
        String texto = switch (juego) {
            case POKEMON -> CartaPokemon.generarEtiqueta(
                    cbTipoPokemon.getValue(), cbEtapaPokemon.getValue());
            case MAGIC -> CartaMagic.generarEtiqueta(
                    cbColorMagic.getValue(), cbTipoMagic.getValue());
            case MITOS -> CartaMitos.generarEtiqueta(
                    cbRazaMitos.getValue(), cbTipoMitos.getValue());
            case ONE_PIECE -> CartaOnePiece.generarEtiqueta(
                    cbColorOnePiece.getValue(), cbTipoOnePiece.getValue());
        };
        lblVistaPrevia.setText(texto);
    }

    private void actualizarFiltro() {
        String texto = normalizar(txtBuscar.getText());
        String juegoSeleccionado = cbFiltroJuego.getValue();

        filtradas.setPredicate(carta -> {
            boolean coincideTexto = texto.isEmpty()
                    || normalizar(carta.getCodigo()).contains(texto)
                    || normalizar(carta.getNombre()).contains(texto)
                    || normalizar(carta.getColeccionista().getNombre()).contains(texto)
                    || normalizar(carta.getColeccionista().getRut()).contains(texto);
            boolean coincideJuego = juegoSeleccionado == null
                    || "Todos".equals(juegoSeleccionado)
                    || carta.getTipo().equals(juegoSeleccionado);
            return coincideTexto && coincideJuego;
        });
    }

    /**
     * Unifica mayúsculas y quita tildes para que la búsqueda no dependa de
     * la forma exacta en que se escribió el dato.
     */
    private static String normalizar(String texto) {
        String base = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(base, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private void cargarTabla() {
        try {
            todas.setAll(cartaDAO.obtenerTodas());
        } catch (PersistenciaException e) {
            todas.clear();
            mostrarError("Error al leer las cartas: " + e.getMessage());
        }
    }

    private void cargarColeccionistas() {
        try {
            cbColeccionista.setItems(FXCollections.observableArrayList(coleccionistaDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError("Error al leer los coleccionistas: " + e.getMessage());
        }
    }

    private void seleccionarColeccionista(int id) {
        for (Coleccionista coleccionista : cbColeccionista.getItems()) {
            if (coleccionista.getId() == id) {
                cbColeccionista.setValue(coleccionista);
                return;
            }
        }
    }

    private void limpiarCombosJuego() {
        cbTipoPokemon.setValue(null);
        cbEtapaPokemon.setValue(null);
        cbColorMagic.setValue(null);
        cbTipoMagic.setValue(null);
        cbRazaMitos.setValue(null);
        cbTipoMitos.setValue(null);
        cbColorOnePiece.setValue(null);
        cbTipoOnePiece.setValue(null);
    }

    private void limpiarFormulario() {
        cartaEnEdicion = null;
        cargandoFormulario = true;
        try {
            cbJuego.setDisable(false);
            cbJuego.setValue(null);
            txtCodigo.setDisable(false);
            txtCodigo.clear();
            txtNombre.clear();
            cbRareza.setValue(null);
            cbCondicion.setValue(null);
            txtPrecio.clear();
            dpFechaIngreso.setValue(LocalDate.now());
            cbEstado.setItems(FXCollections.observableArrayList(EstadoCarta.RECIBIDA));
            cbEstado.setValue(EstadoCarta.RECIBIDA);
            cbEstado.setDisable(true);
            cbColeccionista.setValue(null);
            limpiarCombosJuego();
            btnRegistrar.setText("Registrar");
            btnCancelar.setDisable(true);
            tabla.getSelectionModel().clearSelection();
        } finally {
            cargandoFormulario = false;
        }
        actualizarPanelesJuego();
    }

    private String formatearPrecio(long precio) {
        return String.format(LOCALE_CL, "$%,d", precio);
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Datos del coleccionista");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        if (tabla.getScene() != null) {
            alerta.initOwner(tabla.getScene().getWindow());
        }
        alerta.showAndWait();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
