package consultorio.controller.admin;

import consultorio.configuracion.Ventanas;
import consultorio.servicios.Reporte;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class ReporteConsultasController implements Initializable {
    @FXML
    private DatePicker datePickerInicio;
    @FXML
    private DatePicker datePickerFin;
    @FXML
    private Button buttonGenerar;
    @FXML
    private Button buttonCancelar;

    private ResourceBundle resources;

    public ReporteConsultasController() {
    }

    public void clicGenerarReporte(ActionEvent event) {
        LocalDate inicio = datePickerInicio.getValue();
        LocalDate fin = datePickerFin.getValue();

        if (inicio == null || fin == null) {
            Ventanas.mostrarError(resources.getString("error.camposVacios"));
            return;
        }
        if (inicio.isAfter(fin)) {
            Ventanas.mostrarError(resources.getString("reporteConsultas.error.rangoFechas"));
            return;
        }

        Map parametros = new HashMap();
        parametros.put("fechaInicio", inicio.toString());
        parametros.put("fechaFin", fin.toString());

        Reporte.generarReporte("src/main/resources/reportes/resumen_consultas.jasper", parametros);
    }

    public void clicCancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
    }
}
