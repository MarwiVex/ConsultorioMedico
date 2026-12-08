package consultorio.controller.asistente;

import consultorio.admon.CitaAdmon;
import consultorio.admon.MedicoAdmon;
import consultorio.admon.PacienteAdmon;
import consultorio.admon.UsuarioAdmon;
import consultorio.configuracion.ConfiguracionPropiedades;
import consultorio.configuracion.Idioma;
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
    private ResourceBundle resources;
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
        if (cita.getEstado() == EstadoCita.PROGRAMADA) {
            comboBoxEstado.getSelectionModel().select(resources.getString("estadoCita.programada"));
        } else if (cita.getEstado() == EstadoCita.CANCELADA) {
            comboBoxEstado.getSelectionModel().select(resources.getString("estadoCita.cancelada"));
        } else {
            comboBoxEstado.getSelectionModel().clearSelection();
        }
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
                String buscar = textFieldBuscarPaciente.getText().trim().toLowerCase();
                String nombrePaciente = pacienteAdmon.obtenerPacientePorId(cita.getPacienteID()).getNombre().toLowerCase();
                String pacienteID = String.valueOf(cita.getPacienteID());
                if(!nombrePaciente.contains(buscar) && !pacienteID.contains(buscar)){
                    coincide = false;
                }
            }

            int idxEstado = comboBoxFiltroEstado.getSelectionModel().getSelectedIndex();
            if(idxEstado > 0 && cita.getEstado().ordinal() != idxEstado - 1){
                coincide=false;
            }

            if(datePickerFiltroFecha.getValue()!=null){
                LocalDate fechaFiltro = datePickerFiltroFecha.getValue();
                LocalDate fechaCita = cita.getFechaHora().toLocalDate();

                if(comboBoxFiltroPeriodo.getSelectionModel().getSelectedItem()!=null){
                    if(comboBoxFiltroPeriodo.getSelectionModel().getSelectedIndex() == 1){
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
                        Ventanas.mostrarInfo(resources.getString("citas.mensaje.agendada"));
                    }else{
                        Ventanas.mostrarError(resources.getString("citas.error.agendar"));
                    }
                }else{Ventanas.mostrarError(resources.getString("citas.error.fechaAnterior"));}
            }else{Ventanas.mostrarError(String.format(resources.getString("citas.error.diaNoLaboral"), diaEspanol));}
        }else{
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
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
                    Cita citaActual = citaAdmon.obtenerCitaPorId(Integer.valueOf(textFieldID.getText()));
                    if (citaActual != null && citaActual.getEstado() == EstadoCita.ATENDIDA) {
                        Ventanas.mostrarError(resources.getString("citas.error.modificar"));
                        return;
                    }
                    EstadoCita estadoSeleccionado = EstadoCita.PROGRAMADA;
                    if (comboBoxEstado.getSelectionModel().getSelectedItem().equals(resources.getString("estadoCita.cancelada"))) {
                        estadoSeleccionado = EstadoCita.CANCELADA;
                    }
                    Cita cita = new Cita(Integer.valueOf(textFieldID.getText()), comboBoxPaciente.getSelectionModel().getSelectedItem().getId(), comboBoxMedico.getSelectionModel().getSelectedItem().getId(), sesionUsuario.getUsuarioLogueado().getId(), LocalDateTime.of(datePickerFecha.getValue(), LocalTime.parse(comboBoxHora.getSelectionModel().getSelectedItem())), estadoSeleccionado, textFieldObservaciones.getText());
                    Boolean editado = citaAdmon.editarCita(cita);

                    if(editado){
                        cargarTabla();
                        clicLimpiar(null);
                        Ventanas.mostrarInfo(resources.getString("citas.mensaje.modificada"));
                    }else{
                        Ventanas.mostrarError(resources.getString("citas.error.modificar"));
                    }
                }else{Ventanas.mostrarError(resources.getString("citas.error.fechaAnterior"));}
            }else{Ventanas.mostrarError(String.format(resources.getString("citas.error.diaNoLaboral"), diaEspanol));}
        }else{
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
        }
    }

    public void clicRegistrarLlegada(ActionEvent event) {
        if(camposEstanLlenos(textFieldID)){
            String observaciones = String.format("%s. %s", Idioma.getInstance().get("citas.prefijo.llego"), textFieldObservaciones.getText());
            citaAdmon.registrarLlegada(Integer.valueOf(textFieldID.getText()), observaciones);
            Ventanas.mostrarInfo(resources.getString("citas.mensaje.llegada"));
            cargarTabla();
            clicLimpiar(null);
        }else{
            Ventanas.mostrarError(resources.getString("agendaMedico.error.seleccionarCita"));
        }
    }

    public void clicCancelar(ActionEvent event) {
        if (!textFieldID.getText().isEmpty()) {
            if (Ventanas.mostrarConfirmacion(resources.getString("citas.confirmar.cancelar"))) {
                Boolean cancelada = citaAdmon.cancelarCita(Integer.valueOf(textFieldID.getText()));
                if (cancelada) {
                    cargarTabla();
                    clicLimpiar(null);
                    Ventanas.mostrarInfo(resources.getString("citas.mensaje.cancelada"));
                } else {
                    Ventanas.mostrarError(resources.getString("citas.error.cancelar"));
                }
            }
        }
    }

    public void clicReporteAgenda(ActionEvent event) {
        LocalDate fecha = datePickerFiltroFecha.getValue();

        Map parametros = new HashMap();
        parametros.put("medico_id", 0);
        if(fecha==null){
            fecha=LocalDate.now();
        }
        parametros.put("fecha", fecha.toString());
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
        this.resources = resources;
        inicializarTabla();
        cargarTabla();

        comboBoxPaciente.getItems().setAll(pacienteAdmon.obtenerPacientes());
        comboBoxMedico.getItems().setAll(usuarioAdmon.obtenerMedicos());
        comboBoxEstado.getItems().setAll(resources.getString("estadoCita.programada"), resources.getString("estadoCita.cancelada"));
        comboBoxFiltroPeriodo.getItems().setAll(resources.getString("opcion.dia"), resources.getString("opcion.semana"));
        comboBoxFiltroEstado.getItems().setAll(resources.getString("opcion.todas"), resources.getString("estadoCita.programada"), resources.getString("estadoCita.atendida"), resources.getString("estadoCita.cancelada"));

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
        tcId = new TableColumn<>(resources.getString("tabla.id"));
        tcId.setCellValueFactory(new PropertyValueFactory<>("id"));

        tcFechaHora = new TableColumn<>(resources.getString("tabla.fechaHora"));
        tcFechaHora.setCellValueFactory(new PropertyValueFactory<>("fechaHora"));

        tcEstado = new TableColumn<>(resources.getString("comun.estado.prompt"));
        tcEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        tcObservaciones = new TableColumn<>(resources.getString("tabla.observaciones"));
        tcObservaciones.setCellValueFactory(new PropertyValueFactory<>("observaciones"));

        tcMedico = new TableColumn<>(resources.getString("tabla.medico"));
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
