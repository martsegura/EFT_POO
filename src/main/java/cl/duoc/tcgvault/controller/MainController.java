package cl.duoc.tcgvault.controller;

import cl.duoc.tcgvault.dao.CartaDAO;
import cl.duoc.tcgvault.dao.CartaJdbcDAO;
import cl.duoc.tcgvault.dao.ColeccionistaDAO;
import cl.duoc.tcgvault.dao.ColeccionistaJdbcDAO;
import cl.duoc.tcgvault.dao.PersistenciaException;
import cl.duoc.tcgvault.model.Carta;
import cl.duoc.tcgvault.model.CartaMagic;
import cl.duoc.tcgvault.model.CartaMitos;
import cl.duoc.tcgvault.model.CartaPokemon;
import cl.duoc.tcgvault.model.Coleccionista;
import cl.duoc.tcgvault.model.Condicion;
import cl.duoc.tcgvault.model.EstadoCarta;
import cl.duoc.tcgvault.model.IndicadoresCarta;
import cl.duoc.tcgvault.model.Juego;
import cl.duoc.tcgvault.model.LimiteColeccionistaException;
import cl.duoc.tcgvault.model.Rareza;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la ventana principal: formulario, tabla, búsqueda
 * y área de mensajes.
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

    @FXML private VBox panelRegistro;
    @FXML private VBox formularioCarta;
    @FXML private VBox formularioColeccionista;
    @FXML private TextField txtRut;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtNombreColeccionista;
    @FXML private TextField txtCorreo;

    @FXML private VBox panelPokemon;
    @FXML private ComboBox<CartaPokemon.TipoPokemon> cbTipoPokemon;
    @FXML private ComboBox<CartaPokemon.EtapaPokemon> cbEtapaPokemon;

    @FXML private VBox panelMagic;
    @FXML private ComboBox<CartaMagic.ColorMagic> cbColorMagic;
    @FXML private ComboBox<CartaMagic.TipoMagic> cbTipoMagic;

    @FXML private VBox panelMitos;
    @FXML private ComboBox<CartaMitos.RazaMitos> cbRazaMitos;
    @FXML private ComboBox<CartaMitos.TipoMitos> cbTipoMitos;

    @FXML private Button btnAgregarCarta;
    @FXML private Button btnAgregarColeccionista;
    @FXML private TextField txtBuscar;
    @FXML private Label lblCantidadCartas;
    @FXML private Label lblValorTotal;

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
    @FXML private Button btnGuardarColeccionista;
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
        inicializarCombos();
        configurarColumnasTabla();
        configurarTabla();
        registrarListeners();

        limpiarFormulario();
        cargarColeccionistas();
        cargarTabla();
    }

    private void inicializarCombos() {
        cbJuego.setItems(FXCollections.observableArrayList(Juego.values()));
        cbRareza.setItems(FXCollections.observableArrayList(Rareza.values()));
        cbCondicion.setItems(FXCollections.observableArrayList(Condicion.values()));

        cbTipoPokemon.setItems(FXCollections.observableArrayList(CartaPokemon.TipoPokemon.values()));
        cbEtapaPokemon.setItems(FXCollections.observableArrayList(CartaPokemon.EtapaPokemon.values()));
        cbColorMagic.setItems(FXCollections.observableArrayList(CartaMagic.ColorMagic.values()));
        cbTipoMagic.setItems(FXCollections.observableArrayList(CartaMagic.TipoMagic.values()));
        cbRazaMitos.setItems(FXCollections.observableArrayList(CartaMitos.RazaMitos.values()));
        cbTipoMitos.setItems(FXCollections.observableArrayList(CartaMitos.TipoMitos.values()));
    }

    private void configurarColumnasTabla() {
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
    }

    private void configurarTabla() {
        tabla.setItems(filtradas);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("No hay cartas para mostrar."));
    }

    private void registrarListeners() {
        cbJuego.valueProperty().addListener((obs, anterior, actual) -> {
            if (!cargandoFormulario) {
                limpiarCombosJuego();
            }
            actualizarPanelesJuego();
        });
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> actualizarFiltro());

        registrarListenerVistaPrevia(cbTipoPokemon);
        registrarListenerVistaPrevia(cbEtapaPokemon);
        registrarListenerVistaPrevia(cbColorMagic);
        registrarListenerVistaPrevia(cbTipoMagic);
        registrarListenerVistaPrevia(cbRazaMitos);
        registrarListenerVistaPrevia(cbTipoMitos);
    }

    private void registrarListenerVistaPrevia(ComboBox<?> combo) {
        combo.valueProperty().addListener((obs, anterior, actual) -> actualizarVistaPrevia());
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Carta carta;
        try {
            carta = prepararCartaParaGuardar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            guardarCarta(carta);
        } catch (LimiteColeccionistaException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private Carta prepararCartaParaGuardar() throws PersistenciaException {
        Carta carta = crearCartaDesdeFormulario();
        validarCartaNueva(carta);
        return carta;
    }

    private void validarCartaNueva(Carta carta) throws PersistenciaException {
        if (cartaEnEdicion == null && carta.getEstado() != EstadoCarta.RECIBIDA) {
            throw new IllegalArgumentException("Una carta nueva debe quedar en estado Recibida.");
        }
        int idExcluir = cartaEnEdicion == null ? 0 : cartaEnEdicion.getId();
        if (cartaDAO.existeCodigo(carta.getCodigo(), idExcluir)) {
            throw new IllegalArgumentException("El código " + carta.getCodigo()
                    + " ya está registrado.");
        }
    }

    private void guardarCarta(Carta carta) throws PersistenciaException {
        boolean esNueva = cartaEnEdicion == null;
        if (esNueva) {
            cartaDAO.insertar(carta);
        } else {
            carta.setId(cartaEnEdicion.getId());
            cartaDAO.actualizar(carta);
        }
        cargarTabla();
        limpiarFormulario();
        mostrarExito("Carta " + carta.getCodigo()
                + (esNueva ? " registrada" : " actualizada") + " correctamente.");
    }

    @FXML
    private void onToggleFormularioCarta() {
        if (!formularioCarta.isVisible()) {
            mostrarFormularioCarta();
        }
    }

    @FXML
    private void onToggleFormularioColeccionista() {
        if (!formularioColeccionista.isVisible()) {
            mostrarFormularioColeccionista();
        }
    }

    @FXML
    private void onCerrarFormulario() {
        ocultarFormularios();
    }

    @FXML
    private void onLimpiarFormularioCarta() {
        limpiarFormulario();
        mostrarInfo("Formulario de carta restablecido.");
    }

    @FXML
    private void onLimpiarFormularioColeccionista() {
        limpiarFormularioColeccionista();
        mostrarInfo("Formulario de coleccionista restablecido.");
    }

    private void mostrarFormularioCarta() {
        mostrarSoloFormulario(formularioCarta);
    }

    private void mostrarFormularioColeccionista() {
        mostrarSoloFormulario(formularioColeccionista);
    }

    private void mostrarSoloFormulario(VBox formulario) {
        mostrarNodo(panelRegistro, true);
        mostrarNodo(formularioCarta, formulario == formularioCarta);
        mostrarNodo(formularioColeccionista, formulario == formularioColeccionista);
    }

    private void ocultarFormularios() {
        mostrarNodo(panelRegistro, false);
        mostrarNodo(formularioCarta, false);
        mostrarNodo(formularioColeccionista, false);
    }

    private static void mostrarNodo(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    @FXML
    private void onEditar() {
        Carta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una carta de la tabla para editar.");
            return;
        }

        cargarCartaEnFormulario(seleccionada);
        activarModoEdicion(seleccionada);
    }

    private void cargarCartaEnFormulario(Carta carta) {
        cartaEnEdicion = carta;
        cargandoFormulario = true;
        try {
            cbJuego.setValue(carta.getJuego());
            cbJuego.setDisable(true);
            txtCodigo.setText(carta.getCodigo());
            txtCodigo.setDisable(true);
            txtNombre.setText(carta.getNombre());
            cbRareza.setValue(carta.getRareza());
            cbCondicion.setValue(carta.getCondicion());
            txtPrecio.setText(String.valueOf(carta.getPrecioBase()));
            dpFechaIngreso.setValue(carta.getFechaIngreso());
            cbColeccionista.setValue(null);
            seleccionarColeccionista(carta.getColeccionista().getId());

            cbEstado.setItems(FXCollections.observableArrayList(EstadoCarta.values()));
            cbEstado.setValue(carta.getEstado());
            cbEstado.setDisable(false);

            if (carta instanceof CartaPokemon pokemon) {
                cbTipoPokemon.setValue(pokemon.getTipoPokemon());
                cbEtapaPokemon.setValue(pokemon.getEtapa());
            } else if (carta instanceof CartaMagic magic) {
                cbColorMagic.setValue(magic.getColorMagic());
                cbTipoMagic.setValue(magic.getTipoMagic());
            } else if (carta instanceof CartaMitos mitos) {
                cbRazaMitos.setValue(mitos.getRazaMitos());
                cbTipoMitos.setValue(mitos.getTipoMitos());
            }
        } finally {
            cargandoFormulario = false;
        }
    }

    private void activarModoEdicion(Carta carta) {
        actualizarPanelesJuego();
        mostrarFormularioCarta();
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando la carta " + carta.getCodigo()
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
    private void onGuardarColeccionista() {
        try {
            Coleccionista nuevo = new Coleccionista(txtRut.getText(),
                    txtNombreColeccionista.getText(), txtTelefono.getText(), txtCorreo.getText());
            if (coleccionistaDAO.existeRut(nuevo.getRut())) {
                throw new IllegalArgumentException("El RUT " + nuevo.getRut()
                        + " ya está registrado.");
            }
            coleccionistaDAO.insertar(nuevo);
            cbColeccionista.getItems().add(nuevo);
            cbColeccionista.setValue(nuevo);
            limpiarFormularioColeccionista();
            mostrarFormularioCarta();
            mostrarExito("Coleccionista " + nuevo.getNombre()
                    + " registrado correctamente y seleccionado para la carta.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void limpiarFormularioColeccionista() {
        txtRut.clear();
        txtNombreColeccionista.clear();
        txtTelefono.clear();
        txtCorreo.clear();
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
        };
    }

    private int leerPrecio(String texto) {
        try {
            return Integer.parseInt(limpiarTextoPrecio(texto));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio base debe ser un número entero.");
        }
    }

    private static String limpiarTextoPrecio(String texto) {
        return texto == null ? "" : texto.trim()
                .replace("$", "")
                .replace(".", "")
                .replace(" ", "");
    }

    private void actualizarPanelesJuego() {
        Juego juego = cbJuego.getValue();
        mostrarNodo(panelPokemon, juego == Juego.POKEMON);
        mostrarNodo(panelMagic, juego == Juego.MAGIC);
        mostrarNodo(panelMitos, juego == Juego.MITOS);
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
        };
        lblVistaPrevia.setText(texto);
    }

    private void actualizarFiltro() {
        String texto = normalizarTextoBusqueda(txtBuscar.getText());
        filtradas.setPredicate(carta -> coincideConBusqueda(carta, texto));
    }

    private static boolean coincideConBusqueda(Carta carta, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        return normalizarTextoBusqueda(carta.getCodigo()).contains(texto)
                || normalizarTextoBusqueda(carta.getNombre()).contains(texto)
                || normalizarTextoBusqueda(carta.getColeccionista().getNombre()).contains(texto)
                || normalizarTextoBusqueda(carta.getColeccionista().getRut()).contains(texto);
    }

    /**
     * Unifica mayúsculas y quita tildes para que la búsqueda no dependa de
     * la forma exacta en que se escribió el dato.
     */
    private static String normalizarTextoBusqueda(String texto) {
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
        actualizarIndicadores();
    }

    /**
     * I4: los indicadores se calculan sobre todas las cartas registradas,
     * no sobre la lista filtrada por la búsqueda.
     */
    private void actualizarIndicadores() {
        lblCantidadCartas.setText("Cartas registradas: " + IndicadoresCarta.contar(todas));
        lblValorTotal.setText("Valor total calculado: "
                + formatearPrecio(IndicadoresCarta.sumarPrecioCalculado(todas)));
    }

    private void cargarColeccionistas() {
        try {
            cbColeccionista.setItems(FXCollections.observableArrayList(coleccionistaDAO.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError("Error al leer los coleccionistas: " + e.getMessage());
        }
    }

    private void seleccionarColeccionista(int id) {
        cbColeccionista.getItems().stream()
                .filter(coleccionista -> coleccionista.getId() == id)
                .findFirst()
                .ifPresent(cbColeccionista::setValue);
    }

    private void limpiarCombosJuego() {
        cbTipoPokemon.setValue(null);
        cbEtapaPokemon.setValue(null);
        cbColorMagic.setValue(null);
        cbTipoMagic.setValue(null);
        cbRazaMitos.setValue(null);
        cbTipoMitos.setValue(null);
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

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, EstiloMensaje.EXITO);
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, EstiloMensaje.INFO);
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, EstiloMensaje.ERROR);
    }

    private void mostrarMensaje(String mensaje, EstiloMensaje estilo) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + estilo.fondo
                + "; -fx-border-color: " + estilo.borde + "; -fx-text-fill: " + estilo.texto + ";");
        lblMensaje.setText(mensaje);
    }

    private enum EstiloMensaje {
        EXITO("#eef5ec", "#a9cfa1", "#1e4620"),
        INFO("#eef3f8", "#a8c1d9", "#1f3a56"),
        ERROR("#fbeeee", "#e0a3a3", "#8a1f1f");

        private final String fondo;
        private final String borde;
        private final String texto;

        EstiloMensaje(String fondo, String borde, String texto) {
            this.fondo = fondo;
            this.borde = borde;
            this.texto = texto;
        }
    }
}
