package consultorio.controller.asistente;

import consultorio.admon.CitaAdmon;
import consultorio.admon.MedicoAdmon;
import consultorio.admon.PacienteAdmon;
import consultorio.admon.UsuarioAdmon;
import consultorio.configuracion.ConfiguracionPropiedades;
import consultorio.configuracion.SesionUsuario;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Asistente;
import consultorio.modelo.Cita;
import consultorio.modelo.Medico;
import consultorio.modelo.Paciente;
import consultorio.modelo.enums.EstadoCita;
import consultorio.servicios.Reporte;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.util.Callback;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.ResourceBundle;

public class GestionCitasController implements Initializable {
    @FXML
    private TextField textFieldID;
    @FXML
    private ComboBox<Paciente> comboBoxPaciente;
    @FXML
    private ComboBox<Medico> comboBoxMedico;
    @FXML
    private DatePicker datePickerFecha;
    @FXML
    private ComboBox<String> comboBoxHora;
    @FXML
    private ComboBox<String> comboBoxEstado;
    @FXML
    private TextField textFieldObservaciones;
    @FXML
    private DatePicker datePickerFiltroFecha;
    @FXML
    private ComboBox<String> comboBoxFiltroPeriodo;
    @FXML
    private ComboBox<String> comboBoxFiltroEstado;
    @FXML
    private TextField textFieldBuscarPaciente;
    @FXML
    private TableView<Cita> tableViewCitas;

    private TableColumn<Cita, Integer> tcId;
    private TableColumn<Cita, LocalDateTime> tcFechaHora;
    private TableColumn<Cita, EstadoCita> tcEstado;
    private TableColumn<Cita, String> tcObservaciones;
    private TableColumn<Cita, String> tcPaciente;
    private TableColumn<Cita, String> tcMedico;

    private CitaAdmon citaAdmon;
    private PacienteAdmon pacienteAdmon;
    private UsuarioAdmon usuarioAdmon;
    private MedicoAdmon medicoAdmon;
    private SesionUsuario sesionUsuario;

    public GestionCitasController() {
        citaAdmon = new CitaAdmon();
        pacienteAdmon = new PacienteAdmon();
        usuarioAdmon = new UsuarioAdmon();
        medicoAdmon= new MedicoAdmon();
        sesionUsuario = SesionUsuario.getInstance();
    }

    public void clicTabla(MouseEvent event) {
        Cita cita = (Cita) tableViewCitas.getSelectionModel().getSelectedItem();
        if (cita == null) {
            return;
        }

        textFieldID.setText(String.valueOf(cita.getId()));
        datePickerFecha.setValue(cita.getFechaHora().toLocalDate());
        comboBoxHora.getSelectionModel().select(cita.getFechaHora().toLocalTime().toString());
        comboBoxEstado.getSelectionModel().select(cita.getEstado().ordinal());
        textFieldObservaciones.setText(cita.getObservaciones());

        for (Paciente paciente : comboBoxPaciente.getItems()) {
            if (paciente.getId().equals(cita.getPacienteID())) {
                comboBoxPaciente.getSelectionModel().select(paciente);
                break;
            }
        }

        for (Medico medico : comboBoxMedico.getItems()) {
            if (medico.getId().equals(cita.getMedicoID())) {
                comboBoxMedico.getSelectionModel().select(medico);
                break;
            }
        }
    }

    public void clicFiltrar(ActionEvent event) {
        LinkedList<Cita> citas = new LinkedList<>();
        LinkedList<Cita> citasFiltro = new LinkedList<>();
        citas = citaAdmon.obtenerCitas();

        for(Cita cita: citas){
            Boolean coincide = true;

            if(!textFieldBuscarPaciente.getText().isEmpty()){
                String buscar = textFieldBuscarPaciente.getText();
                String nombrePaciente = pacienteAdmon.obtenerPacientePorId(cita.getPacienteID()).getNombre();
                String pacienteID = String.valueOf(cita.getPacienteID());
                if(!nombrePaciente.contains(textFieldBuscarPaciente.getText()) && !pacienteID.contains(textFieldBuscarPaciente.getText())){
                    coincide = false;
                }
            }

            if(comboBoxFiltroEstado.getSelectionModel().getSelectedItem()!=null && !comboBoxFiltroEstado.getSelectionModel().getSelectedItem().equalsIgnoreCase("Todas")){
                if(!cita.getEstado().toString().equalsIgnoreCase(comboBoxFiltroEstado.getSelectionModel().getSelectedItem()))
                coincide=false;
            }

            if(datePickerFiltroFecha.getValue()!=null){
                LocalDate fechaFiltro = datePickerFiltroFecha.getValue();
                LocalDate fechaCita = cita.getFechaHora().toLocalDate();

                if(comboBoxFiltroPeriodo.getSelectionModel().getSelectedItem()!=null){
                    if(comboBoxFiltroPeriodo.getSelectionModel().getSelectedItem().equalsIgnoreCase("Semana")){
                        LocalDate fechaFin = fechaFiltro.plusDays(6);
                        if(fechaCita.isAfter(fechaFin) || fechaCita.isBefore(fechaFiltro)){
                            coincide = false;
                        }
                    }
                    else if(!fechaFiltro.equals(fechaCita)){
                        coincide =false;
                    }
                }
            }

            if(coincide){
                citasFiltro.add(cita);
            }
        }
        tableViewCitas.getItems().setAll(citasFiltro);
    }

    public void clicVerTodas(ActionEvent event) {
        clicLimpiar(null);
        cargarTabla();
    }

    public void clicAgendar(ActionEvent event) {
        if(comboBoxPaciente.getSelectionModel().getSelectedItem() != null && comboBoxMedico.getSelectionModel().getSelectedItem() != null && datePickerFecha.getValue() != null && comboBoxHora.getSelectionModel().getSelectedItem() != null){
            String diaEspanol="";
            switch (datePickerFecha.getValue().getDayOfWeek()){
                case MONDAY: diaEspanol = "LUNES"; break;
                case TUESDAY: diaEspanol = "MARTES"; break;
                case WEDNESDAY: diaEspanol = "MIERCOLES"; break;
                case THURSDAY: diaEspanol = "JUEVES"; break;
                case FRIDAY: diaEspanol = "VIERNES"; break;
                case SATURDAY: diaEspanol = "SABADO"; break;
                case SUNDAY: diaEspanol = "DOMINGO"; break;
            }
            if(ConfiguracionPropiedades.getInstance().getDiasAtencion().contains(diaEspanol)){
                if(!datePickerFecha.getValue().isBefore(LocalDate.now())){
                    Cita nuevaCita = new Cita(comboBoxPaciente.getSelectionModel().getSelectedItem().getId(), comboBoxMedico.getSelectionModel().getSelectedItem().getId(), sesionUsuario.getUsuarioLogueado().getId(), LocalDateTime.of(datePickerFecha.getValue(), LocalTime.parse(comboBoxHora.getSelectionModel().getSelectedItem())), textFieldObservaciones.getText());
                    Boolean registrado = citaAdmon.registrarCita(nuevaCita);

                    if(registrado){
                        cargarTabla();
                        clicLimpiar(null);
                        Ventanas.mostrarInfo("Cita agendada correctamente");
                    }else{
                        Ventanas.mostrarError("No se pudo agendar la cita");
                    }
                }else{Ventanas.mostrarError("No se puede agendar en una fecha anterior");}
            }else{Ventanas.mostrarError(String.format("No se trabajan los %s", diaEspanol));}
        }else{
            Ventanas.mostrarError("Llene todos los campos requeridos");
        }
    }

    public void clicModificar(ActionEvent event) {
        if(!textFieldID.getText().isEmpty() && comboBoxPaciente.getSelectionModel().getSelectedItem() != null && comboBoxMedico.getSelectionModel().getSelectedItem() != null && datePickerFecha.getValue() != null && comboBoxHora.getSelectionModel().getSelectedItem() != null && comboBoxEstado.getSelectionModel().getSelectedItem() != null){
            String diaEspanol="";
            switch (datePickerFecha.getValue().getDayOfWeek()){
                case MONDAY: diaEspanol = "LUNES"; break;
                case TUESDAY: diaEspanol = "MARTES"; break;
                case WEDNESDAY: diaEspanol = "MIERCOLES"; break;
                case THURSDAY: diaEspanol = "JUEVES"; break;
                case FRIDAY: diaEspanol = "VIERNES"; break;
                case SATURDAY: diaEspanol = "SABADO"; break;
                case SUNDAY: diaEspanol = "DOMINGO"; break;
            }
            if(ConfiguracionPropiedades.getInstance().getDiasAtencion().contains(diaEspanol)){
                if(!datePickerFecha.getValue().isBefore(LocalDate.now())){
                    Cita cita = new Cita(Integer.valueOf(textFieldID.getText()), comboBoxPaciente.getSelectionModel().getSelectedItem().getId(), comboBoxMedico.getSelectionModel().getSelectedItem().getId(), sesionUsuario.getUsuarioLogueado().getId(), LocalDateTime.of(datePickerFecha.getValue(), LocalTime.parse(comboBoxHora.getSelectionModel().getSelectedItem())), EstadoCita.values()[comboBoxEstado.getSelectionModel().getSelectedIndex()], textFieldObservaciones.getText());
                    Boolean editado = citaAdmon.editarCita(cita);

                    if(editado){
                        cargarTabla();
                        clicLimpiar(null);
                        Ventanas.mostrarInfo("Cita modificada correctamente");
                    }else{
                        Ventanas.mostrarError("No se pudo modificar la cita");
                    }
                }else{Ventanas.mostrarError("No se puede agendar en una fecha anterior");}
            }else{Ventanas.mostrarError(String.format("No se trabajan los %s", diaEspanol));}
        }else{
            Ventanas.mostrarError("Llene todos los campos requeridos");
        }
    }

    public void clicRegistrarLlegada(ActionEvent event) {
        if(camposEstanLlenos(textFieldID)){
            String observaciones = String.format("Llego. %s", textFieldObservaciones.getText());
            citaAdmon.registrarLlegada(Integer.valueOf(textFieldID.getText()), observaciones);
            Ventanas.mostrarInfo("Llegada de paciente registrada");
            cargarTabla();
            clicLimpiar(null);
        }else{
            Ventanas.mostrarError("Seleccionar un id de paciente");
        }
    }

    public void clicCancelar(ActionEvent event) {
        if (!textFieldID.getText().isEmpty()) {
            if (Ventanas.mostrarConfirmacion("Confirmar cancelación de la cita")) {
                Boolean cancelada = citaAdmon.cancelarCita(Integer.valueOf(textFieldID.getText()));
                if (cancelada) {
                    cargarTabla();
                    clicLimpiar(null);
                    Ventanas.mostrarInfo("Cita cancelada correctamente");
                } else {
                    Ventanas.mostrarError("No se pudo cancelar la cita");
                }
            }
        }
    }

    public void clicReporteAgenda(ActionEvent event) {
        String fecha = datePickerFiltroFecha.getValue() != null ? datePickerFiltroFecha.getValue().toString() : LocalDate.now().toString();
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("fecha", fecha);
        parametros.put("medico_id", 0);
        Reporte.generarReporte("src/main/resources/reportes/agenda_diaria.jasper", parametros);
    }

    public void clicLimpiar(ActionEvent event) {
        textFieldID.clear();
        comboBoxPaciente.getSelectionModel().clearSelection();
        comboBoxMedico.getSelectionModel().clearSelection();
        datePickerFecha.setValue(null);
        comboBoxHora.getSelectionModel().clearSelection();
        comboBoxEstado.getSelectionModel().clearSelection();
        textFieldObservaciones.clear();
        cargarTabla();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        inicializarTabla();
        cargarTabla();

        comboBoxPaciente.getItems().setAll(pacienteAdmon.obtenerPacientes());
        comboBoxMedico.getItems().setAll(usuarioAdmon.obtenerMedicos());
        comboBoxEstado.getItems().setAll("Programada", "Cancelada");
        comboBoxFiltroPeriodo.getItems().setAll("Día", "Semana");
        comboBoxFiltroEstado.getItems().setAll("Todas", "Programada", "Atendida", "Cancelada");

        try {
            ConfiguracionPropiedades config = ConfiguracionPropiedades.getInstance();
            LocalTime inicio = config.getHoraInicio();
            LocalTime fin = config.getHoraFin();
            while (!inicio.isAfter(fin)) {
                comboBoxHora.getItems().add(inicio.toString());
                inicio = inicio.plusHours(1);
            }
        } catch (Exception e) {
            System.err.println("error al cargar horas");
        }
    }

    public void inicializarTabla() {
        tcId = new TableColumn<>("ID");
        tcId.setCellValueFactory(new PropertyValueFactory<>("id"));

        tcFechaHora = new TableColumn<>("Fecha y Hora");
        tcFechaHora.setCellValueFactory(new PropertyValueFactory<>("fechaHora"));

        tcEstado = new TableColumn<>("Estado");
        tcEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        tcObservaciones = new TableColumn<>("Observaciones");
        tcObservaciones.setCellValueFactory(new PropertyValueFactory<>("observaciones"));

        tcMedico = new TableColumn<>("Medicos");
        tcMedico.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Cita, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Cita, String> param) {
                Integer medicoId = ((Cita)param.getValue()).getMedicoID();
                String nombreMedico = medicoAdmon.obtenerMedicoPorId(medicoId).getNombre();

                if(nombreMedico!=null){
                    return new SimpleStringProperty(nombreMedico);
                }
                return new SimpleStringProperty("-");
            }
        });

        tcPaciente = new TableColumn<>("Pacientes");
        tcPaciente.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<Cita, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<Cita, String> param) {
                Integer pacienteID = ((Cita)param.getValue()).getPacienteID();
                String nombrePaciente = pacienteAdmon.obtenerPacientePorId(pacienteID).getNombre();

                if(nombrePaciente!=null){
                    return new SimpleStringProperty(nombrePaciente);
                }
                return new SimpleStringProperty("-");
            }
        });

        tableViewCitas.getColumns().setAll(tcId, tcFechaHora, tcEstado, tcObservaciones, tcMedico, tcPaciente);
    }

    public void cargarTabla() {
        try {
            tableViewCitas.getItems().setAll(citaAdmon.obtenerCitas());
        } catch (Exception e) {
            System.err.println("error al cargar tabla");
        }
    }

    public Boolean camposEstanLlenos(TextField ... textos) {
        for (TextField textField: textos) {
            if (textField.getText().equalsIgnoreCase("") || textField.getText().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
