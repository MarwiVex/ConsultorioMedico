package consultorio.controller;

import consultorio.admon.UsuarioAdmon;
import consultorio.configuracion.SesionUsuario;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class PerfilUsuarioController implements Initializable {
    @FXML
    private TextField textFieldID;
    @FXML
    private TextField textFieldUsuario;
    @FXML
    private TextField textFieldNombre;
    @FXML
    private TextField textFieldTelefono;
    @FXML
    private TextField textFieldCorreo;
    @FXML
    private PasswordField passwordFieldActual;
    @FXML
    private PasswordField passwordFieldNueva;
    @FXML
    private PasswordField passwordFieldConfirmar;

    private SesionUsuario sesionActual;
    private Usuario usuarioActual;
    private UsuarioAdmon usuarioAdmon;

    PerfilUsuarioController(){
        sesionActual = SesionUsuario.getInstance();
        usuarioActual = sesionActual.getUsuarioLogueado();
        usuarioAdmon = new UsuarioAdmon();

        textFieldNombre.setText(usuarioActual.getNombre());
        textFieldTelefono.setText(usuarioActual.getTelefono());
        textFieldCorreo.setText(usuarioActual.getCorreo());
        textFieldID.setText(String.valueOf(usuarioActual.getId()));
        textFieldUsuario.setText(usuarioActual.getUsername());
    }

    public void clicGuardarDatos(ActionEvent event) {
        if(Ventanas.mostrarConfirmacion("Confirmar para cambiar sus datos")){
            usuarioActual.setNombre(textFieldNombre.getText());
            usuarioActual.setTelefono(textFieldTelefono.getText());
            usuarioActual.setCorreo(textFieldCorreo.getText());

            usuarioAdmon.actualizarPerfil(usuarioActual);
        }
    }

    public void clicCambiarContrasenia(ActionEvent event) {
        if(passwordFieldConfirmar.getText().equals(passwordFieldNueva.getText()) && passwordFieldActual.getText().equals(usuarioActual.getContrasena())){
            if(Ventanas.mostrarConfirmacion("Confirmar para cambiar contrasña")){
                usuarioActual.setContrasena(passwordFieldNueva.getText());
                usuarioAdmon.cambiarContrasenia(Integer.valueOf(textFieldID.getId()), passwordFieldNueva.getText());
            }
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
    }
}
