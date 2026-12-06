package consultorio.controller.admin;

import consultorio.configuracion.Idioma;
import consultorio.configuracion.Ventanas;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

public class AdminController {
    @FXML
    private StackPane panelContenido;

    public void clicEspecialidades(ActionEvent actionEvent) {
        Ventanas.cargarVistaEnPanel(panelContenido, "/fxml/admin/gestionEspecialidades.fxml");
    }

    public void clicMedicos(ActionEvent actionEvent) {
        Ventanas.cargarVistaEnPanel(panelContenido, "/fxml/admin/gestionMedicos.fxml");
    }

    public void clickAsistentes(ActionEvent actionEvent) {
        Ventanas.cargarVistaEnPanel(panelContenido, "/fxml/admin/gestionAsistentes.fxml");
    }

    public void clickReportes(ActionEvent actionEvent) {
        Ventanas.abrirVentanaModal("/fxml/admin/reporteConsultas.fxml", Idioma.getInstance().get("reporteConsultas.titulo"));
    }

    public void clicPerfil(ActionEvent actionEvent) {
        Ventanas.abrirVentanaModal("/fxml/perfilUsuario.fxml", Idioma.getInstance().get("comun.miPerfil"));
    }

    public void clickCerrarSesion(ActionEvent actionEvent) {
        Ventanas.cerrarSesion(actionEvent);
    }
}
