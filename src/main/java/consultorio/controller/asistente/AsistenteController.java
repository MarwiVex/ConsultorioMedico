package consultorio.controller.asistente;

import consultorio.configuracion.Idioma;
import consultorio.configuracion.Ventanas;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

public class AsistenteController {
    @FXML
    private StackPane panelContenido;

    public void clicPacientes(ActionEvent event) {
        Ventanas.cargarVistaEnPanel(panelContenido, "/fxml/asistente/gestionPacientes.fxml");
    }

    public void clicCitas(ActionEvent event) {
        Ventanas.cargarVistaEnPanel(panelContenido, "/fxml/asistente/gestionCitas.fxml");
    }

    public void clicPerfil(ActionEvent event) {
        Ventanas.abrirVentanaModal("/fxml/perfilUsuario.fxml", Idioma.getInstance().get("comun.miPerfil"));
    }

    public void clickCerrarSesion(ActionEvent event) {
        Ventanas.cerrarSesion(event);
    }
}
