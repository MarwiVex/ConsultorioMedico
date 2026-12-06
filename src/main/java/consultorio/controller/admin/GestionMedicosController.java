package consultorio.controller.admin;

import consultorio.admon.EspecialidadAdmon;
import consultorio.admon.UsuarioAdmon;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Especialidad;
import consultorio.modelo.Medico;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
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
import javafx.util.Callback;

import java.net.URL;
import java.util.LinkedList;
import java.util.ResourceBundle;

public class GestionMedicosController implements Initializable {
    @FXML
    private TextField textFieldID;
    @FXML
    private TextField textFieldNombre;
    @FXML
    private TextField textFieldTelefono;
    @FXML
    private TextField textFieldCorreo;
    @FXML
    private ComboBox<Especialidad> comboBoxEspecialidad;
    @FXML
    private TextField textFieldUsuario;
    @FXML
    private PasswordField textFieldContrasenia;
    @FXML
    private ComboBox<String> comboBoxEstado;
    @FXML
    private TableView<Medico> tableViewMedicos;

    private TableColumn<Medico, Integer> tcId;
    private TableColumn<Medico, String> tcNombre;
    private TableColumn<Medico, String> tcTelefono;
    private TableColumn<Medico, String> tcCorreo;
    private TableColumn<Medico, String> tcUsuario;
    private TableColumn<Medico, String> tcEstado;
    private TableColumn<Medico, String> tcEspecialidad;

    private EspecialidadAdmon especialidadAdmon = new EspecialidadAdmon();
    private UsuarioAdmon usuarioAdmon = new UsuarioAdmon();
    LinkedList<Especialidad> especialidades;
    private ResourceBundle resources;

    public GestionMedicosController(){
        especialidadAdmon= new EspecialidadAdmon();
        usuarioAdmon= new UsuarioAdmon();
        especialidades = especialidadAdmon.obtenerEspecialidadesActivas();
    }

    public void clicTabla(MouseEvent event) {
        Medico medico = (Medico) tableViewMedicos.getSelectionModel().getSelectedItem();
        if (medico == null){
            return;
        }
        textFieldID.setText(String.valueOf(medico.getId()));
        textFieldNombre.setText(medico.getNombre());
        textFieldTelefono.setText(medico.getTelefono());
        textFieldUsuario.setText(medico.getUsername());
        textFieldContrasenia.clear();
        textFieldCorreo.setText(medico.getCorreo());
        if (medico.getEstado()) {
            comboBoxEstado.getSelectionModel().select(resources.getString("opcion.activo"));
        } else {
            comboBoxEstado.getSelectionModel().select(resources.getString("opcion.inactivo"));
        }
        for(Especialidad especialidad : comboBoxEspecialidad.getItems()){
            if(especialidad.getId() == medico.getEspecialidadID()){
                comboBoxEspecialidad.getSelectionModel().select(especialidad);
                break;
            }
        }
    }

    public void clicAgregar(ActionEvent event) {
        if (camposEstanLlenos(textFieldNombre, textFieldTelefono, textFieldUsuario, textFieldContrasenia, textFieldCorreo) && comboBoxEspecialidad.getSelectionModel().getSelectedItem() != null && comboBoxEstado.getSelectionModel().getSelectedItem() != null) {
            Boolean estado = true;
            if (comboBoxEstado.getValue().equalsIgnoreCase(resources.getString("opcion.inactivo"))) {
                estado = false;
            }

            Medico nuevoMedico = new Medico(textFieldNombre.getText(), textFieldTelefono.getText(), textFieldCorreo.getText(), textFieldUsuario.getText(), textFieldContrasenia.getText(), comboBoxEspecialidad.getSelectionModel().getSelectedItem().getId());
            nuevoMedico.setEstado(estado);

            Boolean registrado = usuarioAdmon.registrarUsuario(nuevoMedico);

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
        comboBoxEspecialidad.getSelectionModel().clearSelection();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
        inicializarTabla();
        cargarTabla();
        comboBoxEspecialidad.getItems().setAll(especialidades);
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

        tcEspecialidad = new TableColumn<>(resources.getString("comun.especialidad.prompt"));
        tcEspecialidad.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Medico, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Medico, String> param) {
                Integer especialidadID = ((Medico) param.getValue()).getEspecialidadID();
                String especialidadNombre = especialidadAdmon.obtenerNombrePorId(especialidadID);
                if(especialidadNombre!=null){
                    return new SimpleStringProperty(especialidadNombre);
                }
                return new SimpleStringProperty("-");
            }
        });

        tableViewMedicos.getColumns().setAll(tcId, tcNombre, tcTelefono, tcCorreo, tcUsuario, tcEstado, tcEspecialidad);
    }

    public void cargarTabla(){
        try {
            tableViewMedicos.getItems().setAll(usuarioAdmon.obtenerMedicos());
        }catch (Exception e){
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
