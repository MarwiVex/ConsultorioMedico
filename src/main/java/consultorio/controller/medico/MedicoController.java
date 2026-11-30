package consultorio.controller.medico;

import consultorio.configuracion.Ventanas;
import javafx.event.ActionEvent;

public class MedicoController {

    public void clicAgenda(ActionEvent event) {
        Ventanas.abrirVentanaModal("/fxml/medico/agendaMedico.fxml", "Agenda de Citas");
    }

    public void clicHistorial(ActionEvent event) {
        Ventanas.abrirVentanaModal("/fxml/medico/historialClinico.fxml", "Historial Clínico");
    }

    public void clicPerfil(ActionEvent event) {
        Ventanas.abrirVentanaModal("/fxml/perfilUsuario.fxml", "Mi Perfil");
    }

    public void clickCerrarSesion(ActionEvent event) {
        Ventanas.cerrarSesion(event);
    }
}
