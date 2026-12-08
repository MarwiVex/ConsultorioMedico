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
    private ResourceBundle resources;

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
                String buscar = textFieldBuscarPaciente.getText().trim().toLowerCase();
                String nombrePaciente = pacienteAdmon.obtenerPacientePorId(cita.getPacienteID()).getNombre().toLowerCase();
                String pacienteID = String.valueOf(cita.getPacienteID());
                if(!nombrePaciente.contains(buscar) && !pacienteID.contains(buscar)){
                    coincide = false;
                }
            }

            int idxEstado = comboBoxEstado.getSelectionModel().getSelectedIndex();
            if(idxEstado > 0 && cita.getEstado().ordinal() != idxEstado - 1){
                coincide=false;
            }

            if(datePickerFecha.getValue()!=null){
                LocalDate fechaFiltro = datePickerFecha.getValue();
                LocalDate fechaCita = cita.getFechaHora().toLocalDate();

                if(comboBoxPeriodo.getSelectionModel().getSelectedItem()!=null){
                    if(comboBoxPeriodo.getSelectionModel().getSelectedIndex() == 1){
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
        Cita citaSeleccionada = tableViewCitas.getSelectionModel().getSelectedItem();
        if (citaSeleccionada != null) {
            if (citaSeleccionada.getEstado() != EstadoCita.PROGRAMADA) {
                Ventanas.mostrarError(resources.getString("agendaMedico.error.citaNoProgramada"));
                return;
            }
            sesionUsuario.setCitaGuardada(citaSeleccionada);
            Ventanas.abrirVentanaModal("/fxml/medico/registroConsulta.fxml", resources.getString("titulo.atenderConsulta"));
            cargarTabla();
        } else {
            Ventanas.mostrarError(resources.getString("agendaMedico.error.seleccionarCita"));
        }
    }

    public void clicReporteAgenda(ActionEvent event) {
        LocalDate fecha = datePickerFecha.getValue();

        Map parametros = new HashMap();
        parametros.put("medico_id", sesionUsuario.getUsuarioLogueado().getId());
        if(fecha==null){
            fecha=LocalDate.now();
        }
        parametros.put("fecha", fecha.toString());
        Reporte.generarReporte("src/main/resources/reportes/agenda_diaria.jasper", parametros);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
        inicializarTabla();
        cargarTabla();

        comboBoxPeriodo.getItems().setAll(resources.getString("opcion.dia"), resources.getString("opcion.semana"));
        comboBoxEstado.getItems().setAll(resources.getString("opcion.todas"), resources.getString("estadoCita.programada"), resources.getString("estadoCita.atendida"), resources.getString("estadoCita.cancelada"));
    }

    public void inicializarTabla() {
        tcId = new TableColumn<>(resources.getString("tabla.id"));
        tcId.setCellValueFactory(new PropertyValueFactory<>("id"));

        tcFechaHora = new TableColumn<>(resources.getString("tabla.fechaHora"));
        tcFechaHora.setCellValueFactory(new PropertyValueFactory<>("fechaHora"));

        tcEstado = new TableColumn<>(resources.getString("comun.estado.prompt"));
        tcEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        tcObservaciones = new TableColumn<>(resources.getString("tabla.observaciones"));
        tcObservaciones.setCellValueFactory(new PropertyValueFactory<>("observaciones"));


        tcPaciente = new TableColumn<>(resources.getString("tabla.paciente"));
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
