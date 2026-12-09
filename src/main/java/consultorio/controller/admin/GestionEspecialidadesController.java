package consultorio.controller.admin;

import consultorio.admon.EspecialidadAdmon;
import consultorio.admon.UsuarioAdmon;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Especialidad;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.util.LinkedList;
import java.util.ResourceBundle;

public class GestionEspecialidadesController implements Initializable {
    @FXML
    private TextField textFieldID;
    @FXML
    private TextField textFieldNombre;
    @FXML
    private TextField textFieldDescripcion;
    @FXML
    private ComboBox<String> comboBoxEstado;
    @FXML
    private TableView<Especialidad> tableViewEspecialidades;
    @FXML
    private ListView<String> listViewMedicos;

    private TableColumn<Especialidad, Integer> tcId;
    private TableColumn<Especialidad, String> tcNombre;
    private TableColumn<Especialidad, String> tcDescripcion;
    private TableColumn<Especialidad, String> tcEstado;

    private UsuarioAdmon usuarioAdmon;
    private EspecialidadAdmon especialidadAdmon;
    private ResourceBundle resources;

    public GestionEspecialidadesController(){
        usuarioAdmon = new UsuarioAdmon();
        especialidadAdmon = new EspecialidadAdmon();
    }

    public void clicTabla(MouseEvent event) {
        Especialidad especialidad = (Especialidad) tableViewEspecialidades.getSelectionModel().getSelectedItem();
        if (especialidad == null) {
            return;
        }

        textFieldID.setText(String.valueOf(especialidad.getId()));
        textFieldNombre.setText(especialidad.getNombre());
        textFieldDescripcion.setText(especialidad.getDescripcion());
        if(especialidad.getEstado()){
            comboBoxEstado.getSelectionModel().select(resources.getString("opcion.activo"));
        }else {
            comboBoxEstado.getSelectionModel().select(resources.getString("opcion.inactivo"));
        }

        LinkedList<String> nombres = new LinkedList<>();
        nombres = usuarioAdmon.obtenerNombresMedicosPorEspecialidad(especialidad.getId());
        listViewMedicos.getItems().setAll(nombres);
        if(nombres.isEmpty()){
            listViewMedicos.getItems().setAll(String.format(resources.getString("especialidades.sinMedicos"), especialidad.getNombre()));
        }
    }

    public void clicAgregar(ActionEvent event) {
        if(camposEstanLlenos(textFieldNombre, textFieldDescripcion) && comboBoxEstado.getSelectionModel().getSelectedItem()!=null){
            Especialidad especialidad = new Especialidad(textFieldNombre.getText(), textFieldDescripcion.getText());
            Boolean estado = true;
            if (comboBoxEstado.getSelectionModel().getSelectedItem().equalsIgnoreCase(resources.getString("opcion.inactivo"))){
                estado = false;
            }
            especialidad.setEstado(estado);

            Boolean registrado = especialidadAdmon.registrarEspecialidad(especialidad);
            if(registrado){
                cargarTabla();
                clicLimpiar(null);
                Ventanas.mostrarInfo(resources.getString("especialidades.mensaje.agregada"));
            }else {
                Ventanas.mostrarError(resources.getString("especialidades.error.agregar"));
            }
        } else{
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
        }
    }

    public void clicModificar(ActionEvent event) {
        if(camposEstanLlenos(textFieldNombre, textFieldDescripcion, textFieldID) && comboBoxEstado.getSelectionModel().getSelectedItem()!=null){

            Boolean estado = true;
            if (comboBoxEstado.getSelectionModel().getSelectedItem().equalsIgnoreCase(resources.getString("opcion.inactivo"))){
                estado = false;
            }
            Especialidad especialidad = new Especialidad(Integer.valueOf(textFieldID.getText()), textFieldNombre.getText(), textFieldDescripcion.getText(), estado);

            Boolean registrado = especialidadAdmon.editarEspecialidad(especialidad);
            if(registrado){
                cargarTabla();
                clicLimpiar(null);
                Ventanas.mostrarInfo(resources.getString("especialidades.mensaje.editada"));
            }else {
                Ventanas.mostrarError(resources.getString("especialidades.error.editar"));
            }
        } else{
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
        }
    }

    public void clicActivarDesactivar(ActionEvent event) {
        if (!textFieldID.getText().isEmpty()) {
            Boolean editado = especialidadAdmon.cambiarEstadoEspecialidad(Integer.valueOf(textFieldID.getText()));
            if (editado) {
                cargarTabla();
                clicLimpiar(null);
                Ventanas.mostrarInfo(resources.getString("mensaje.estadoActualizado"));
            }
        }
    }

    public void clicLimpiar(ActionEvent event) {
        textFieldID.clear();
        textFieldDescripcion.clear();
        textFieldNombre.clear();
        comboBoxEstado.getSelectionModel().clearSelection();
        listViewMedicos.getItems().clear();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
        inicializarTabla();
        cargarTabla();
        comboBoxEstado.getItems().setAll(resources.getString("opcion.activo"), resources.getString("opcion.inactivo"));
    }

    public void inicializarTabla() {
        tcId = new TableColumn<>(resources.getString("tabla.id"));
        tcId.setCellValueFactory(new PropertyValueFactory<>("id"));

        tcNombre = new TableColumn<>(resources.getString("tabla.nombre"));
        tcNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        tcDescripcion = new TableColumn<>(resources.getString("especialidades.descripcion.prompt"));
        tcDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));

        tcEstado = new TableColumn<>(resources.getString("comun.estado.prompt"));
        tcEstado.setCellValueFactory(new PropertyValueFactory<>("estadoTexto"));

        tableViewEspecialidades.getColumns().setAll(tcId, tcNombre, tcDescripcion, tcEstado);
    }

    public void cargarTabla(){
        try{
            tableViewEspecialidades.getItems().setAll(especialidadAdmon.obtenerEspecialidades());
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
