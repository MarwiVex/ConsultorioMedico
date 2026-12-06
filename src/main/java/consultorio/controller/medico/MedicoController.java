package consultorio.controller.medico;

import consultorio.configuracion.Idioma;
import consultorio.configuracion.Ventanas;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

public class MedicoController {
    @FXML
    private StackPane panelContenido;

    public void clicAgenda(ActionEvent event) {
        Ventanas.cargarVistaEnPanel(panelContenido, "/fxml/medico/agendaMedico.fxml");
    }

    public void clicHistorial(ActionEvent event) {
        Ventanas.cargarVistaEnPanel(panelContenido, "/fxml/medico/historialClinico.fxml");
    }

    public void clicPerfil(ActionEvent event) {
        Ventanas.abrirVentanaModal("/fxml/perfilUsuario.fxml", Idioma.getInstance().get("comun.miPerfil"));
    }

    public void clickCerrarSesion(ActionEvent event) {
        Ventanas.cerrarSesion(event);
    }
}
