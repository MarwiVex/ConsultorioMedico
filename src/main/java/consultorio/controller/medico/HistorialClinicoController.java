package consultorio.controller.medico;

import consultorio.admon.ConsultaAdmon;
import consultorio.admon.PacienteAdmon;
import consultorio.admon.PrescripcionAdmon;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Consulta;
import consultorio.modelo.Paciente;
import consultorio.modelo.Prescripcion;
import consultorio.servicios.Reporte;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.ResourceBundle;

public class HistorialClinicoController implements Initializable {
    @FXML
    private TextField textFieldBuscar;
    @FXML
    private TextField textFieldID;
    @FXML
    private TextField textFieldNombre;
    @FXML
    private TextField textFieldFechaNacimiento;
    @FXML
    private TextField textFieldSexo;
    @FXML
    private TextField textFieldTelefono;
    @FXML
    private TableView<Consulta> tableViewConsultas;
    @FXML
    private TextArea textAreaSintomas;
    @FXML
    private TextArea textAreaDiagnostico;
    @FXML
    private TableView<Prescripcion> tableViewPrescripciones;
    @FXML
    private ComboBox comboBoxPaciente;

    private TableColumn<Consulta, Integer> tcConsultaId;
    private TableColumn<Consulta, LocalDate> tcConsultaFecha;
    private TableColumn<Consulta, Integer> tcConsultaMedico;
    private TableColumn<Consulta, String> tcConsultaDiagnostico;
    private TableColumn<Consulta, String> tcConsultaTratamiento;
    private TableColumn<Consulta, String> tcConsultaObservaciones;

    private TableColumn<Prescripcion, Integer> tcPrescMedicamento;
    private TableColumn<Prescripcion, String> tcPrescDosis;
    private TableColumn<Prescripcion, String> tcPrescFrecuencia;
    private TableColumn<Prescripcion, String> tcPrescDuracion;
    private TableColumn<Prescripcion, String> tcPrescIndicaciones;

    private PacienteAdmon pacienteAdmon;
    private ConsultaAdmon consultaAdmon;
    private PrescripcionAdmon prescripcionAdmon;

    public HistorialClinicoController(){
        pacienteAdmon = new PacienteAdmon();
        consultaAdmon = new ConsultaAdmon();
        prescripcionAdmon = new PrescripcionAdmon();
    }

    public void clicBuscar(ActionEvent event) {
        LinkedList<Paciente>pacientes = pacienteAdmon.obtenerPacientes();

        for(Paciente paciente: pacientes){
            if(String.valueOf(paciente.getId()).equals(textFieldBuscar.getText()) || paciente.getNombre().equalsIgnoreCase(textFieldBuscar.getText())){
                llenarDatosPaciente(paciente);
                Ventanas.mostrarInfo("Paciente encontrado");
                cargarTablaConsultas(paciente);

                tableViewPrescripciones.getItems().clear();
                textAreaDiagnostico.clear();
                textAreaSintomas.clear();
                return;
            }
        }
        Ventanas.mostrarInfo("No se encontro paciente");
    }

    public void clicSeleccionar(ActionEvent actionEvent) {
        if(comboBoxPaciente.getSelectionModel().getSelectedItem() == null){
            Ventanas.mostrarError("Seleccionar un paciente");
            return;
        }
        llenarDatosPaciente((Paciente)comboBoxPaciente.getSelectionModel().getSelectedItem());
        cargarTablaConsultas((Paciente)comboBoxPaciente.getSelectionModel().getSelectedItem());

        tableViewPrescripciones.getItems().clear();
        textAreaDiagnostico.clear();
        textAreaSintomas.clear();
    }

    public void clicLimpiar(ActionEvent event) {
        textFieldBuscar.clear();
        comboBoxPaciente.getSelectionModel().clearSelection();
        textFieldID.clear();
        textFieldNombre.clear();
        textFieldFechaNacimiento.clear();
        textFieldSexo.clear();
        textFieldTelefono.clear();
        tableViewConsultas.getItems().clear();
        tableViewPrescripciones.getItems().clear();
        textAreaDiagnostico.clear();
        textAreaSintomas.clear();
    }

    public void clicTablaConsultas(MouseEvent event) {
        Consulta consulta = (Consulta) tableViewConsultas.getSelectionModel().getSelectedItem();
        if (consulta != null) {
            cargarTablaPrescripciones(consulta);
            textAreaDiagnostico.setText(consulta.getDiagnostico());
            textAreaSintomas.setText(consulta.getSintomas());
        }
    }

    public void clicImprimirHistorial(ActionEvent event) {
        if (!textFieldID.getText().isEmpty()) {
            int pacienteId = Integer.parseInt(textFieldID.getText());
            Map<String, Object> parametros = new HashMap<>();
            parametros.put("paciente_id", pacienteId);
            Reporte.generarReporte("src/main/resources/reportes/historial_clinico.jasper", parametros);
        }else{Ventanas.mostrarError("seleccionar un paciente primero");}
    }

    public void clicImprimirReceta(ActionEvent event) {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        inicializarTablas();
        comboBoxPaciente.getItems().setAll(pacienteAdmon.obtenerPacientes());
    }

    public void inicializarTablas() {
        tcConsultaId = new TableColumn<>("ID");
        tcConsultaId.setCellValueFactory(new PropertyValueFactory<>("id"));

        tcConsultaFecha = new TableColumn<>("Fecha");
        tcConsultaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));

        tcConsultaMedico = new TableColumn<>("ID Médico");
        tcConsultaMedico.setCellValueFactory(new PropertyValueFactory<>("medicoID"));

        tcConsultaDiagnostico = new TableColumn<>("Diagnóstico");
        tcConsultaDiagnostico.setCellValueFactory(new PropertyValueFactory<>("diagnostico"));

        tcConsultaTratamiento = new TableColumn<>("Tratamiento");
        tcConsultaTratamiento.setCellValueFactory(new PropertyValueFactory<>("tratamiento"));

        tcConsultaObservaciones = new TableColumn<>("Observaciones");
        tcConsultaObservaciones.setCellValueFactory(new PropertyValueFactory<>("observaciones"));

        tableViewConsultas.getColumns().setAll(tcConsultaId, tcConsultaFecha, tcConsultaMedico, tcConsultaDiagnostico, tcConsultaTratamiento, tcConsultaObservaciones);

        tcPrescMedicamento = new TableColumn<>("ID Medicamento");
        tcPrescMedicamento.setCellValueFactory(new PropertyValueFactory<>("medicamentoID"));

        tcPrescDosis = new TableColumn<>("Dosis");
        tcPrescDosis.setCellValueFactory(new PropertyValueFactory<>("dosis"));

        tcPrescFrecuencia = new TableColumn<>("Frecuencia");
        tcPrescFrecuencia.setCellValueFactory(new PropertyValueFactory<>("frecuencia"));

        tcPrescDuracion = new TableColumn<>("Duración");
        tcPrescDuracion.setCellValueFactory(new PropertyValueFactory<>("duracion"));

        tcPrescIndicaciones = new TableColumn<>("Indicaciones");
        tcPrescIndicaciones.setCellValueFactory(new PropertyValueFactory<>("indicaciones"));

        tableViewPrescripciones.getColumns().setAll(tcPrescMedicamento, tcPrescDosis, tcPrescFrecuencia, tcPrescDuracion, tcPrescIndicaciones);
    }

    public void llenarDatosPaciente(Paciente paciente) {
        textFieldID.setText(String.valueOf(paciente.getId()));
        textFieldNombre.setText(paciente.getNombre());
        textFieldFechaNacimiento.setText(String.valueOf(paciente.getFechaNacimiento()));
        textFieldSexo.setText(String.valueOf(paciente.getSexo()));
        textFieldTelefono.setText(paciente.getTelefono());
    }

    public void cargarTablaConsultas(Paciente paciente) {
        LinkedList<Consulta>consultas = consultaAdmon.obtenerConsultas();
        LinkedList<Consulta>consultasPaciente= new LinkedList<>();

        for (Consulta consulta: consultas){
            if(consulta.getPacienteID().equals(paciente.getId())){
                consultasPaciente.add(consulta);
            }
        }

        tableViewConsultas.getItems().setAll(consultasPaciente);
    }

    public void cargarTablaPrescripciones(Consulta consulta) {
        LinkedList<Prescripcion> prescripciones = prescripcionAdmon.obtenerPrescripciones();
        LinkedList<Prescripcion> prescripcionesConsulta = new LinkedList<>();

        for(Prescripcion prescripcion: prescripciones){
            if(prescripcion.getConsultaID().equals(consulta.getId())){
                prescripcionesConsulta.add(prescripcion);
            }
        }

        tableViewPrescripciones.getItems().setAll(prescripcionesConsulta);
    }
}
