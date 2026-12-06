package consultorio.controller.admin;

import consultorio.configuracion.Ventanas;
import consultorio.servicios.Reporte;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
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

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        datePickerInicio.setValue(LocalDate.now().withDayOfMonth(1));
        datePickerFin.setValue(LocalDate.now());
    }

    public void clicGenerarReporte(ActionEvent event) {
        if (datePickerInicio.getValue() == null || datePickerFin.getValue() == null) {
            Ventanas.mostrarError("Debe seleccionar ambas fechas.");
            return;
        }

        if (datePickerInicio.getValue().isAfter(datePickerFin.getValue())) {
            Ventanas.mostrarError("La fecha de inicio no puede ser posterior a la fecha de fin.");
            return;
        }

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("fechaInicio", datePickerInicio.getValue().toString());
        parametros.put("fechaFin", datePickerFin.getValue().toString());

        Reporte.generarReporte("src/main/resources/reportes/resumen_consultas.jasper", parametros);
    }

    public void clicCancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
