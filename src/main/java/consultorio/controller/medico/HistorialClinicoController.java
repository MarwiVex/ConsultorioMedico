package consultorio.controller.medico;

import consultorio.admon.ConsultaAdmon;
import consultorio.admon.EspecialidadAdmon;
import consultorio.admon.MedicoAdmon;
import consultorio.admon.PacienteAdmon;
import consultorio.admon.PrescripcionAdmon;
import consultorio.configuracion.ConfiguracionPropiedades;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Consulta;
import consultorio.modelo.Medico;
import consultorio.modelo.Paciente;
import consultorio.modelo.Prescripcion;
import consultorio.servicios.Reporte;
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
    private TextArea textAreaObservaciones;
    @FXML
    private TableView<Prescripcion> tableViewPrescripciones;
    @FXML
    private ComboBox comboBoxPaciente;

    private TableColumn<Consulta, Integer> tcConsultaId;
    private TableColumn<Consulta, LocalDate> tcConsultaFecha;
    private TableColumn<Consulta, String> tcConsultaMedico;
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
    private MedicoAdmon medicoAdmon;
    private EspecialidadAdmon especialidadAdmon;
    private ResourceBundle resources;

    public HistorialClinicoController(){
        pacienteAdmon = new PacienteAdmon();
        consultaAdmon = new ConsultaAdmon();
        prescripcionAdmon = new PrescripcionAdmon();
        medicoAdmon = new MedicoAdmon();
        especialidadAdmon = new EspecialidadAdmon();
    }

    public void clicBuscar(ActionEvent event) {
        String busqueda = textFieldBuscar.getText().trim().toLowerCase();
        if (busqueda.isEmpty()) {
            Ventanas.mostrarError(resources.getString("historial.error.buscarVacio"));
            return;
        }

        LinkedList<Paciente> pacientes = pacienteAdmon.obtenerPacientes();

        for (Paciente paciente : pacientes) {
            if (String.valueOf(paciente.getId()).equals(busqueda) || paciente.getNombre().toLowerCase().contains(busqueda)) {
                llenarDatosPaciente(paciente);
                Ventanas.mostrarInfo(resources.getString("historial.mensaje.encontrado"));
                cargarTablaConsultas(paciente);

                tableViewPrescripciones.getItems().clear();
                textAreaDiagnostico.clear();
                textAreaSintomas.clear();
                textAreaObservaciones.clear();
                return;
            }
        }
        Ventanas.mostrarInfo(resources.getString("historial.mensaje.noEncontrado"));
    }

    public void clicSeleccionar(ActionEvent actionEvent) {
        if(comboBoxPaciente.getSelectionModel().getSelectedItem() == null){
            Ventanas.mostrarError(resources.getString("error.seleccionarPaciente"));
            return;
        }
        llenarDatosPaciente((Paciente)comboBoxPaciente.getSelectionModel().getSelectedItem());
        cargarTablaConsultas((Paciente)comboBoxPaciente.getSelectionModel().getSelectedItem());

        tableViewPrescripciones.getItems().clear();
        textAreaDiagnostico.clear();
        textAreaSintomas.clear();
        textAreaObservaciones.clear();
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
        textAreaObservaciones.clear();
    }

    public void clicTablaConsultas(MouseEvent event) {
        Consulta consulta = (Consulta) tableViewConsultas.getSelectionModel().getSelectedItem();
        if (consulta != null) {
            cargarTablaPrescripciones(consulta);
            textAreaDiagnostico.setText(consulta.getDiagnostico());
            textAreaSintomas.setText(consulta.getSintomas());
            textAreaObservaciones.setText(consulta.getObservaciones() != null ? consulta.getObservaciones() : "");
        }
    }

    public void clicGuardarSeguimiento(ActionEvent event) {
        Consulta consulta = tableViewConsultas.getSelectionModel().getSelectedItem();
        if (consulta == null) {
            Ventanas.mostrarError(resources.getString("historial.error.seleccionarConsulta"));
            return;
        }
        String nuevasObservaciones = textAreaObservaciones.getText();
        if (consultaAdmon.actualizarObservaciones(consulta.getId(), nuevasObservaciones)) {
            consulta.setObservaciones(nuevasObservaciones);
            tableViewConsultas.refresh();
            Ventanas.mostrarInfo(resources.getString("historial.mensaje.seguimientoGuardado"));
        } else {
            Ventanas.mostrarError(resources.getString("historial.error.seguimiento"));
        }
    }

    public void clicImprimirHistorial(ActionEvent event) {
        String pacienteID = textFieldID.getText();
        if(!pacienteID.isEmpty()){
            Map parametros = new HashMap();
            parametros.put("paciente_id", Integer.valueOf(pacienteID));

            Reporte.generarReporte("src/main/resources/reportes/historial_clinico.jasper", parametros);
        }else{Ventanas.mostrarError(resources.getString("error.seleccionarPaciente"));}
    }

    public void clicImprimirReceta(ActionEvent event) {
        Consulta consulta = tableViewConsultas.getSelectionModel().getSelectedItem();
        if(consulta==null){
            Ventanas.mostrarError(resources.getString("historial.error.seleccionarConsulta"));
            return;
        }
        Map parametros = new HashMap();
        parametros.put("consultorio_nombre", ConfiguracionPropiedades.getInstance().getNombre());
        parametros.put("consulta_id", consulta.getId());

        Reporte.generarReporte("src/main/resources/reportes/receta_medica.jasper", parametros);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
        inicializarTablas();
        comboBoxPaciente.getItems().setAll(pacienteAdmon.obtenerPacientes());
    }

    public void inicializarTablas() {
        tcConsultaId = new TableColumn<>(resources.getString("tabla.id"));
        tcConsultaId.setCellValueFactory(new PropertyValueFactory<>("id"));

        tcConsultaFecha = new TableColumn<>(resources.getString("comun.fecha.prompt"));
        tcConsultaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));

        tcConsultaMedico = new TableColumn<>(resources.getString("tabla.medico"));
        tcConsultaMedico.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Consulta, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Consulta, String> param) {
                Integer medicoID = param.getValue().getMedicoID();
                Medico medico = medicoAdmon.obtenerMedicoPorId(medicoID);
                if (medico != null) {
                    String especialidad = especialidadAdmon.obtenerNombrePorId(medico.getEspecialidadID());
                    return new SimpleStringProperty(medico.getNombre() + " (" + especialidad + ")");
                }
                return new SimpleStringProperty("-");
            }
        });

        tcConsultaDiagnostico = new TableColumn<>(resources.getString("tabla.diagnostico"));
        tcConsultaDiagnostico.setCellValueFactory(new PropertyValueFactory<>("diagnostico"));

        tcConsultaTratamiento = new TableColumn<>(resources.getString("tabla.tratamiento"));
        tcConsultaTratamiento.setCellValueFactory(new PropertyValueFactory<>("tratamiento"));

        tcConsultaObservaciones = new TableColumn<>(resources.getString("tabla.observaciones"));
        tcConsultaObservaciones.setCellValueFactory(new PropertyValueFactory<>("observaciones"));

        tableViewConsultas.getColumns().setAll(tcConsultaId, tcConsultaFecha, tcConsultaMedico, tcConsultaDiagnostico, tcConsultaTratamiento, tcConsultaObservaciones);

        tcPrescMedicamento = new TableColumn<>(resources.getString("tabla.idMedicamento"));
        tcPrescMedicamento.setCellValueFactory(new PropertyValueFactory<>("medicamentoID"));

        tcPrescDosis = new TableColumn<>(resources.getString("tabla.dosis"));
        tcPrescDosis.setCellValueFactory(new PropertyValueFactory<>("dosis"));

        tcPrescFrecuencia = new TableColumn<>(resources.getString("tabla.frecuencia"));
        tcPrescFrecuencia.setCellValueFactory(new PropertyValueFactory<>("frecuencia"));

        tcPrescDuracion = new TableColumn<>(resources.getString("tabla.duracion"));
        tcPrescDuracion.setCellValueFactory(new PropertyValueFactory<>("duracion"));

        tcPrescIndicaciones = new TableColumn<>(resources.getString("tabla.indicaciones"));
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
