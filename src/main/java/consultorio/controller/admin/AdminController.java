package consultorio.controller.admin;

import consultorio.configuracion.Ventanas;
import javafx.event.ActionEvent;

public class AdminController {
    public void clicEspecialidades(ActionEvent actionEvent) {
        Ventanas.abrirVentanaModal("/fxml/admin/gestionEspecialidades.fxml", "Gestión de Especialidades");
    }

    public void clicMedicos(ActionEvent actionEvent) {
        Ventanas.abrirVentanaModal("/fxml/admin/gestionMedicos.fxml", "Gestión de Medicos");
    }

    public void clickAsistentes(ActionEvent actionEvent) {
        Ventanas.abrirVentanaModal("/fxml/admin/gestionAsistentes.fxml", "Gestión de Asistentes");
    }

    public void clickReportes(ActionEvent actionEvent) {
        Ventanas.abrirVentanaModal("/fxml/admin/reporteConsultas.fxml", "Reporte de Consultas");
    }

    public void clicPerfil(ActionEvent actionEvent) {
        Ventanas.abrirVentanaModal("/fxml/perfilUsuario.fxml", "Mi Perfil");
    }

    public void clickCerrarSesion(ActionEvent actionEvent) {
        Ventanas.cerrarSesion(actionEvent);
    }
}
