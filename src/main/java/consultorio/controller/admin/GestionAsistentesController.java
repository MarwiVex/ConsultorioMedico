package consultorio.controller.admin;

import consultorio.admon.UsuarioAdmon;
import consultorio.configuracion.ConexionBD;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Asistente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.util.LinkedList;
import java.util.ResourceBundle;

public class GestionAsistentesController implements Initializable {
    @FXML
    private TextField textFieldID;
    @FXML
    private TextField textFieldNombre;
    @FXML
    private TextField textFieldTelefono;
    @FXML
    private TextField textFieldCorreo;
    @FXML
    private TextField textFieldUsuario;
    @FXML
    private PasswordField textFieldContrasenia;
    @FXML
    private ComboBox<String> comboBoxEstado;
    @FXML
    private TableView<Asistente> tableViewAsistentes;

    private TableColumn<Asistente, Integer> tcId;
    private TableColumn<Asistente, String> tcNombre;
    private TableColumn<Asistente, String> tcTelefono;
    private TableColumn<Asistente, String> tcCorreo;
    private TableColumn<Asistente, String> tcUsuario;
    private TableColumn<Asistente, String> tcEstado;

    private UsuarioAdmon usuarioAdmon;
    private ResourceBundle resources;

    public GestionAsistentesController(){
        usuarioAdmon = new UsuarioAdmon();
    }

    public void clicTabla(MouseEvent event) {
        Asistente asistente = (Asistente) tableViewAsistentes.getSelectionModel().getSelectedItem();
        if (asistente == null) {
            return;
        }

        textFieldID.setText(String.valueOf(asistente.getId()));
        textFieldNombre.setText(asistente.getNombre());
        textFieldTelefono.setText(asistente.getTelefono());
        textFieldUsuario.setText(asistente.getUsername());
        textFieldContrasenia.clear();
        textFieldCorreo.setText(asistente.getCorreo());
        if (asistente.getEstado()) {
            comboBoxEstado.getSelectionModel().select(resources.getString("opcion.activo"));
        } else {
            comboBoxEstado.getSelectionModel().select(resources.getString("opcion.inactivo"));
        }
    }

    public void clicAgregar(ActionEvent event) {
        if (camposEstanLlenos(textFieldNombre, textFieldTelefono, textFieldUsuario, textFieldContrasenia, textFieldCorreo) && comboBoxEstado.getSelectionModel().getSelectedItem() != null) {
            Boolean estado = true;
            if (comboBoxEstado.getValue().equalsIgnoreCase(resources.getString("opcion.inactivo"))) {
                estado = false;
            }

            Asistente nuevoAsistente = new Asistente(textFieldNombre.getText(), textFieldTelefono.getText(), textFieldCorreo.getText(), textFieldUsuario.getText(), textFieldContrasenia.getText());
            nuevoAsistente.setEstado(estado);

            Boolean registrado = usuarioAdmon.registrarUsuario(nuevoAsistente);

            if (registrado) {
                cargarTabla();
                clicLimpiar(null);
                Ventanas.mostrarInfo(resources.getString("mensaje.usuarioAgregado"));
            } else {
                Ventanas.mostrarError(resources.getString("error.agregarUsuario"));
            }
        } else{
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
        }
    }

    public void clicActivarDesactivar(ActionEvent event) {
        if (!textFieldID.getText().isEmpty()) {
            Boolean editado = usuarioAdmon.cambiarEstadoUsuario(Integer.valueOf(textFieldID.getText()));
            if (editado) {
                cargarTabla();
                clicLimpiar(null);
                Ventanas.mostrarInfo(resources.getString("mensaje.estadoActualizado"));
            }
        }
    }

    public void clicLimpiar(ActionEvent event) {
        textFieldID.clear();
        textFieldNombre.clear();
        textFieldTelefono.clear();
        textFieldCorreo.clear();
        textFieldUsuario.clear();
        textFieldContrasenia.clear();
        comboBoxEstado.getSelectionModel().clearSelection();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
        inicializarTabla();
        cargarTabla();
        comboBoxEstado.getItems().setAll(resources.getString("opcion.activo"), resources.getString("opcion.inactivo"));
    }

    public void inicializarTabla(){
        tcId = new TableColumn<>(resources.getString("tabla.id"));
        tcId.setCellValueFactory(new PropertyValueFactory<>("id"));

        tcNombre = new TableColumn<>(resources.getString("tabla.nombre"));
        tcNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        tcTelefono = new TableColumn<>(resources.getString("comun.telefono.prompt"));
        tcTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        tcCorreo = new TableColumn<>(resources.getString("tabla.correo"));
        tcCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        tcUsuario = new TableColumn<>(resources.getString("comun.usuario.prompt"));
        tcUsuario.setCellValueFactory(new PropertyValueFactory<>("username"));

        tcEstado = new TableColumn<>(resources.getString("comun.estado.prompt"));
        tcEstado.setCellValueFactory(new PropertyValueFactory<>("estadoTexto"));

        tableViewAsistentes.getColumns().setAll(tcId, tcNombre, tcTelefono, tcCorreo, tcUsuario, tcEstado);
    }

    public void cargarTabla(){
        try{
        tableViewAsistentes.getItems().setAll(usuarioAdmon.obtenerAsistentes());
        } catch (Exception e) {
            System.err.println("error al cargar tabla");
        }
    }

    public Boolean camposEstanLlenos(TextField ... textos){
        for (TextField textField: textos){
            if (textField.getText().equalsIgnoreCase("") || textField.getText().isEmpty()){
                return false;
            }
        }
        return true;
    }
}
