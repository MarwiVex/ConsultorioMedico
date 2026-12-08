package consultorio.controller.medico;

import consultorio.admon.ConsultaAdmon;
import consultorio.admon.MedicamentoAdmon;
import consultorio.admon.PacienteAdmon;
import consultorio.configuracion.ConfiguracionPropiedades;
import consultorio.configuracion.SesionUsuario;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Cita;
import consultorio.modelo.Consulta;
import consultorio.modelo.Medicamento;
import consultorio.modelo.Prescripcion;
import consultorio.servicios.Reporte;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.ResourceBundle;

public class RegistroConsultaController implements Initializable {
    @FXML
    private TextField textFieldCitaID;
    @FXML
    private TextField textFieldPaciente;
    @FXML
    private DatePicker datePickerFecha;
    @FXML
    private TextArea textAreaSintomas;
    @FXML
    private TextArea textAreaDiagnostico;
    @FXML
    private TextArea textAreaTratamiento;
    @FXML
    private TextField textFieldObservaciones;
    @FXML
    private ComboBox<Medicamento> comboBoxMedicamento;
    @FXML
    private TextField textFieldDosis;
    @FXML
    private TextField textFieldFrecuencia;
    @FXML
    private TextField textFieldDuracion;
    @FXML
    private TextField textFieldIndicaciones;
    @FXML
    private TableView<Prescripcion> tableViewPrescripciones;

    private TableColumn<Prescripcion, Integer> tcMedicamento;
    private TableColumn<Prescripcion, String> tcDosis;
    private TableColumn<Prescripcion, String> tcFrecuencia;
    private TableColumn<Prescripcion, String> tcDuracion;
    private TableColumn<Prescripcion, String> tcIndicaciones;

    private PacienteAdmon pacienteAdmon;
    private SesionUsuario sesionUsuario;
    private MedicamentoAdmon medicamentoAdmon;
    private ConsultaAdmon consultaAdmon;
    private LinkedList<Prescripcion>prescripciones;
    private ResourceBundle resources;

    public RegistroConsultaController(){
        pacienteAdmon = new PacienteAdmon();
        medicamentoAdmon=new MedicamentoAdmon();
        sesionUsuario = SesionUsuario.getInstance();
        consultaAdmon = new ConsultaAdmon();
        prescripciones=new LinkedList<>();
    }

    public void clicAgregarPrescripcion(ActionEvent event) {
        if(camposEstanLlenosTextField(textFieldDosis, textFieldFrecuencia, textFieldDuracion, textFieldIndicaciones) && comboBoxMedicamento.getSelectionModel().getSelectedItem() != null){
            prescripciones.add(new Prescripcion(comboBoxMedicamento.getSelectionModel().getSelectedItem().getId(), textFieldDosis.getText(), textFieldFrecuencia.getText(), textFieldDuracion.getText(), textFieldIndicaciones.getText()));
            cargarTabla();
            clicLimpiar(null);

            Ventanas.mostrarInfo(resources.getString("consulta.mensaje.prescripcionAgregada"));
        }
        else{Ventanas.mostrarError(resources.getString("error.camposVacios"));}

    }

    public void clicEliminarPrescripcion(ActionEvent event) {
        Prescripcion prescripcion = (Prescripcion) tableViewPrescripciones.getSelectionModel().getSelectedItem();

        if(prescripcion != null){
            prescripciones.remove(prescripcion);
            cargarTabla();
            Ventanas.mostrarInfo(resources.getString("consulta.mensaje.prescripcionBorrada"));
        }else{
            Ventanas.mostrarError(resources.getString("consulta.error.seleccionarPrescripcion"));
        }
    }
    
    public void clicGuardarConsulta(ActionEvent event) {
        if (camposEstanLlenosTextField(textFieldPaciente) && camposEstanLlenosTextArea(textAreaSintomas, textAreaTratamiento, textAreaDiagnostico)) {
            Consulta consulta = new Consulta(sesionUsuario.getCitaGuardada().getPacienteID(), sesionUsuario.getCitaGuardada().getMedicoID(), Integer.valueOf(textFieldCitaID.getText()), textAreaDiagnostico.getText(), textAreaSintomas.getText(), textFieldObservaciones.getText(), textAreaTratamiento.getText());
            consulta.setPrescripciones(prescripciones);

            Boolean guardado = consultaAdmon.registrarConsulta(consulta);
            if (guardado) {
                if(Ventanas.mostrarConfirmacion(resources.getString("consulta.confirmar.imprimirReceta"))){
                    Map parametros = new HashMap();
                    parametros.put("consultorio_nombre", ConfiguracionPropiedades.getInstance().getNombre());
                    parametros.put("consulta_id", consulta.getId());
                    Reporte.generarReporte("src/main/resources/reportes/receta_medica.jasper", parametros);
                }
                Ventanas.mostrarInfo(resources.getString("consulta.mensaje.guardada"));
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.close();
            } else {
                Ventanas.mostrarError(resources.getString("consulta.error.guardar"));
            }
        } else {
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
        }
    }

    public void clicLimpiar(ActionEvent event) {
        comboBoxMedicamento.getSelectionModel().clearSelection();
        textFieldDosis.clear();
        textFieldFrecuencia.clear();
        textFieldDuracion.clear();
        textFieldIndicaciones.clear();
    }

    public void clicTablaPrescripciones(MouseEvent event) {
        Prescripcion prescripcion = tableViewPrescripciones.getSelectionModel().getSelectedItem();
        if (prescripcion == null) {
            return;
        }

        textFieldDosis.setText(prescripcion.getDosis());
        textFieldFrecuencia.setText(prescripcion.getFrecuencia());
        textFieldDuracion.setText(prescripcion.getDuracion());
        textFieldIndicaciones.setText(prescripcion.getIndicaciones());
        for (Medicamento medicamento : comboBoxMedicamento.getItems()) {
            if (medicamento.getId() == prescripcion.getMedicamentoID()) {
                comboBoxMedicamento.getSelectionModel().select(medicamento);
                break;
            }
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
        Cita cita = sesionUsuario.getCitaGuardada();
        textFieldCitaID.setText(String.valueOf(cita.getId()));
        textFieldPaciente.setText(pacienteAdmon.obtenerPacientePorId(cita.getPacienteID()).getNombre());

        datePickerFecha.setValue(LocalDate.now());
        comboBoxMedicamento.getItems().setAll(medicamentoAdmon.obtenerMedicamentos());
        inicializarTabla();
    }

    public void inicializarTabla() {
        tcMedicamento = new TableColumn<>(resources.getString("tabla.idMedicamento"));
        tcMedicamento.setCellValueFactory(new PropertyValueFactory<>("medicamentoID"));

        tcDosis = new TableColumn<>(resources.getString("tabla.dosis"));
        tcDosis.setCellValueFactory(new PropertyValueFactory<>("dosis"));

        tcFrecuencia = new TableColumn<>(resources.getString("tabla.frecuencia"));
        tcFrecuencia.setCellValueFactory(new PropertyValueFactory<>("frecuencia"));

        tcDuracion = new TableColumn<>(resources.getString("tabla.duracion"));
        tcDuracion.setCellValueFactory(new PropertyValueFactory<>("duracion"));

        tcIndicaciones = new TableColumn<>(resources.getString("tabla.indicaciones"));
        tcIndicaciones.setCellValueFactory(new PropertyValueFactory<>("indicaciones"));

        tableViewPrescripciones.getColumns().setAll(tcMedicamento, tcDosis, tcFrecuencia, tcDuracion, tcIndicaciones);
    }

    public Boolean camposEstanLlenosTextField(TextField ... textos){
        for (TextField textField: textos){
            if (textField.getText().equalsIgnoreCase("") || textField.getText().isEmpty()){
                return false;
            }
        }
        return true;
    }

    public Boolean camposEstanLlenosTextArea(TextArea ... textos){
        for (TextArea textArea: textos){
            if (textArea.getText().equalsIgnoreCase("") || textArea.getText().isEmpty()){
                return false;
            }
        }
        return true;
    }

    public void cargarTabla() {
        tableViewPrescripciones.getItems().setAll(prescripciones);
    }
}
