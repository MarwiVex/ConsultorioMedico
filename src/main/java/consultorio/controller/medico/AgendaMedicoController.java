package consultorio.controller.medico;

import consultorio.admon.CitaAdmon;
import consultorio.admon.PacienteAdmon;
import consultorio.configuracion.SesionUsuario;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Cita;
import consultorio.modelo.enums.EstadoCita;
import consultorio.servicios.Reporte;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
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
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.ResourceBundle;

public class AgendaMedicoController implements Initializable {
    @FXML
    private DatePicker datePickerFecha;
    @FXML
    private ComboBox<String> comboBoxPeriodo;
    @FXML
    private ComboBox<String> comboBoxEstado;
    @FXML
    private TextField textFieldBuscarPaciente;
    @FXML
    private TableView<Cita> tableViewCitas;

    private TableColumn<Cita, Integer> tcId;
    private TableColumn<Cita, String> tcPaciente;
    private TableColumn<Cita, LocalDateTime> tcFechaHora;
    private TableColumn<Cita, EstadoCita> tcEstado;
    private TableColumn<Cita, String> tcObservaciones;

    private CitaAdmon citaAdmon;
    private PacienteAdmon pacienteAdmon;
    private SesionUsuario sesionUsuario;

    public AgendaMedicoController() {
        citaAdmon = new CitaAdmon();
        pacienteAdmon = new PacienteAdmon();
        sesionUsuario = SesionUsuario.getInstance();
    }

    public void clicFiltrar(ActionEvent event) {
        LinkedList<Cita> citas = new LinkedList<>();
        LinkedList<Cita> citasFiltro = new LinkedList<>();
        citas = citaAdmon.obtenerCitas();

        for(Cita cita: citas){
            Boolean coincide = true;

            if(!cita.getMedicoID().equals(sesionUsuario.getUsuarioLogueado().getId())){
                coincide = false;
            }

            if(!textFieldBuscarPaciente.getText().isEmpty()){
                String buscar = textFieldBuscarPaciente.getText();
                String nombrePaciente = pacienteAdmon.obtenerPacientePorId(cita.getPacienteID()).getNombre();
                String pacienteID = String.valueOf(cita.getPacienteID());
                if(!nombrePaciente.contains(textFieldBuscarPaciente.getText()) && !pacienteID.contains(textFieldBuscarPaciente.getText())){
                    coincide = false;
                }
            }

            if(comboBoxEstado.getSelectionModel().getSelectedItem()!=null && !comboBoxEstado.getSelectionModel().getSelectedItem().equalsIgnoreCase("Todas")){
                if(!cita.getEstado().toString().equalsIgnoreCase(comboBoxEstado.getSelectionModel().getSelectedItem()))
                    coincide=false;
            }

            if(datePickerFecha.getValue()!=null){
                LocalDate fechaFiltro = datePickerFecha.getValue();
                LocalDate fechaCita = cita.getFechaHora().toLocalDate();

                if(comboBoxPeriodo.getSelectionModel().getSelectedItem()!=null){
                    if(comboBoxPeriodo.getSelectionModel().getSelectedItem().equalsIgnoreCase("Semana")){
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

    public void clicLimpiar(ActionEvent event) {
        textFieldBuscarPaciente.clear();
        datePickerFecha.setValue(null);
        comboBoxPeriodo.getSelectionModel().clearSelection();
        comboBoxEstado.getSelectionModel().clearSelection();
        cargarTabla();
    }

    public void clicAtenderCita(ActionEvent event) {
        if(tableViewCitas.getSelectionModel().getSelectedItem()!=null){
            sesionUsuario.setCitaGuardada((Cita)tableViewCitas.getSelectionModel().getSelectedItem());
            Ventanas.abrirVentanaModal("/fxml/medico/registroConsulta.fxml", "Atender Consulta");
        } else {
            Ventanas.mostrarInfo("Seleccionar una cita de la tabla");
        }
    }

    public void clicReporteAgenda(ActionEvent event) {
        String fecha = datePickerFecha.getValue() != null ? datePickerFecha.getValue().toString() : LocalDate.now().toString();
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("fecha", fecha);
        parametros.put("medico_id", sesionUsuario.getUsuarioLogueado().getId());
        Reporte.generarReporte("src/main/resources/reportes/agenda_diaria.jasper", parametros);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        inicializarTabla();
        cargarTabla();

        comboBoxPeriodo.getItems().setAll("Día", "Semana");
        comboBoxEstado.getItems().setAll("Todas", "Programada", "Atendida", "Cancelada");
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


        tcPaciente = new TableColumn<>("Paciente");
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

        tableViewCitas.getColumns().setAll(tcId, tcPaciente, tcFechaHora, tcEstado, tcObservaciones);
    }

    public void cargarTabla() {
        LinkedList<Cita>citas = new LinkedList<>();
        citas = citaAdmon.obtenerCitas();
        LinkedList<Cita> citasMedico = new LinkedList<>();

        for(Cita cita: citas){
            if(cita.getMedicoID().equals(sesionUsuario.getUsuarioLogueado().getId())){
                citasMedico.add(cita);
            }
        }

        try {
            tableViewCitas.getItems().setAll(citasMedico);
        } catch (Exception e) {
            System.err.println("error al cargar tabla");
        }
    }


}
