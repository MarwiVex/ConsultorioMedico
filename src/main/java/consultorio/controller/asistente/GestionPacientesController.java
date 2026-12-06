package consultorio.controller.asistente;

import consultorio.admon.PacienteAdmon;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Especialidad;
import consultorio.modelo.Medico;
import consultorio.modelo.Paciente;
import consultorio.modelo.enums.Sexo;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.util.Callback;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.ResourceBundle;

public class GestionPacientesController implements Initializable {
    @FXML
    private TextField textFieldID;
    @FXML
    private TextField textFieldNombre;
    @FXML
    private DatePicker datePickerFechaNacimiento;
    @FXML
    private ComboBox<String> comboBoxSexo;
    @FXML
    private TextField textFieldTelefono;
    @FXML
    private TextField textFieldCorreo;
    @FXML
    private TextField textFieldBuscar;
    @FXML
    private TableView<Paciente> tableViewPacientes;

    private TableColumn<Paciente, Integer> tcId;
    private TableColumn<Paciente, String> tcNombre;
    private TableColumn<Paciente, LocalDate> tcFechaNacimiento;
    private TableColumn<Paciente, String> tcTelefono;
    private TableColumn<Paciente, String> tcCorreo;
    private TableColumn<Paciente, Sexo> tcSexo;

    private PacienteAdmon pacienteAdmon;
    private ResourceBundle resources;

    public GestionPacientesController(){
        pacienteAdmon = new PacienteAdmon();
    }

    public void clicTabla(MouseEvent event) {
        Paciente paciente = (Paciente) tableViewPacientes.getSelectionModel().getSelectedItem();
        if(paciente == null){
            return;
        }

        textFieldID.setText(String.valueOf(paciente.getId()));
        textFieldNombre.setText(paciente.getNombre());
        datePickerFechaNacimiento.setValue(paciente.getFechaNacimiento());
        comboBoxSexo.getSelectionModel().select(paciente.getSexo().ordinal());
        textFieldTelefono.setText(paciente.getTelefono());
        textFieldCorreo.setText(paciente.getCorreo());

    }

    public void clicAgregar(ActionEvent event) {
        if(camposEstanLlenos(textFieldNombre, textFieldTelefono, textFieldCorreo) && comboBoxSexo.getSelectionModel().getSelectedItem() != null && datePickerFechaNacimiento.getValue()!=null)  {
            Sexo sexo = Sexo.values()[comboBoxSexo.getSelectionModel().getSelectedIndex()];
            Paciente paciente = new Paciente(textFieldNombre.getText(), textFieldTelefono.getText(), textFieldCorreo.getText(), datePickerFechaNacimiento.getValue(), sexo);

            Boolean registrado = pacienteAdmon.registrarPaciente(paciente);

            if(registrado){
                cargarTabla();
                clicLimpiar(null);
                Ventanas.mostrarInfo(resources.getString("pacientes.mensaje.agregado"));
            } else {
                Ventanas.mostrarError(resources.getString("pacientes.error.agregar"));
            }
        } else{
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
        }
    }

    public void clicModificar(ActionEvent event) {
        if(camposEstanLlenos(textFieldID, textFieldNombre, textFieldTelefono, textFieldCorreo) && comboBoxSexo.getSelectionModel().getSelectedItem() != null && datePickerFechaNacimiento.getValue()!=null)  {
            Sexo sexo = Sexo.values()[comboBoxSexo.getSelectionModel().getSelectedIndex()];
            Paciente paciente = new Paciente(Integer.valueOf(textFieldID.getText()), textFieldNombre.getText(), textFieldTelefono.getText(), textFieldCorreo.getText(), datePickerFechaNacimiento.getValue(), LocalDate.now(), sexo);

            Boolean editado = pacienteAdmon.editarPaciente(paciente);

            if(editado){
                cargarTabla();
                clicLimpiar(null);
                Ventanas.mostrarInfo(resources.getString("pacientes.mensaje.editado"));
            } else {
                Ventanas.mostrarError(resources.getString("pacientes.error.editar"));
            }
        } else{
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
        }
    }

    public void clicBuscar(ActionEvent event) {
        LinkedList<Paciente> pacientes = pacienteAdmon.obtenerPacientes();
        LinkedList<Paciente> pacientesFiltro = new LinkedList<>();
        String criterio = textFieldBuscar.getText().toLowerCase();

        for(Paciente paciente : pacientes){
            if(paciente.getNombre().toLowerCase().contains(criterio) || paciente.getTelefono().toLowerCase().contains(criterio) || String.valueOf(paciente.getId()).contains(criterio)){
                pacientesFiltro.add(paciente);
            }
        }

        if (pacientesFiltro.isEmpty()) {
            Ventanas.mostrarInfo(resources.getString("pacientes.mensaje.sinResultados"));
            return;
        }
        tableViewPacientes.getItems().setAll(pacientesFiltro);
    }

    public void clicLimpiar(ActionEvent event) {
        textFieldID.clear();
        textFieldNombre.clear();
        textFieldTelefono.clear();
        textFieldCorreo.clear();
        textFieldBuscar.clear();
        datePickerFechaNacimiento.setValue(null);
        comboBoxSexo.getSelectionModel().clearSelection();
        cargarTabla();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
        inicializarTabla();
        cargarTabla();

        comboBoxSexo.getItems().setAll(resources.getString("sexo.masculino"), resources.getString("sexo.femenino"), resources.getString("sexo.otro"), resources.getString("sexo.noEspecificado"));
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


        tcSexo = new TableColumn<>(resources.getString("comun.sexo.prompt"));
        tcSexo.setCellValueFactory(new PropertyValueFactory<>("sexo"));

        tcFechaNacimiento = new TableColumn<>(resources.getString("tabla.fechaNacimiento"));
        tcFechaNacimiento.setCellValueFactory(new PropertyValueFactory<>("fechaNacimiento"));

        tableViewPacientes.getColumns().setAll(tcId, tcNombre, tcTelefono, tcCorreo, tcSexo, tcFechaNacimiento);
    }

    public void cargarTabla(){
        try {
            tableViewPacientes.getItems().setAll(pacienteAdmon.obtenerPacientes());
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
