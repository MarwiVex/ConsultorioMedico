package consultorio.controller;

import consultorio.admon.EspecialidadAdmon;
import consultorio.admon.UsuarioAdmon;
import consultorio.configuracion.SesionUsuario;
import consultorio.configuracion.Ventanas;
import consultorio.modelo.Medico;
import consultorio.modelo.Usuario;
import consultorio.modelo.enums.Rol;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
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
    private Label labelEspecialidad;
    @FXML
    private TextField textFieldEspecialidad;
    @FXML
    private PasswordField passwordFieldActual;
    @FXML
    private PasswordField passwordFieldNueva;
    @FXML
    private PasswordField passwordFieldConfirmar;

    private SesionUsuario sesionActual;
    private Usuario usuarioActual;
    private UsuarioAdmon usuarioAdmon;
    private ResourceBundle resources;

    public PerfilUsuarioController(){
        sesionActual = SesionUsuario.getInstance();
        usuarioActual = sesionActual.getUsuarioLogueado();
        usuarioAdmon = new UsuarioAdmon();
    }

    public void clicGuardarDatos(ActionEvent event) {
        if(Ventanas.mostrarConfirmacion(resources.getString("perfil.confirmar.datos"))){
            usuarioActual.setNombre(textFieldNombre.getText());
            usuarioActual.setTelefono(textFieldTelefono.getText());
            usuarioActual.setCorreo(textFieldCorreo.getText());

            usuarioAdmon.actualizarPerfil(usuarioActual);
        }
    }

    public void clicCambiarContrasenia(ActionEvent event) {
        if(passwordFieldConfirmar.getText().equals(passwordFieldNueva.getText())){
            if(passwordFieldActual.getText().equals(usuarioActual.getContrasena())){
                if(Ventanas.mostrarConfirmacion(resources.getString("perfil.confirmar.contrasena"))){
                    usuarioActual.setContrasena(passwordFieldNueva.getText());
                    usuarioAdmon.cambiarContrasenia(Integer.valueOf(textFieldID.getText()), passwordFieldNueva.getText());

                    passwordFieldActual.clear();
                    passwordFieldConfirmar.clear();
                    passwordFieldNueva.clear();
                }
            }else{Ventanas.mostrarError(resources.getString("perfil.error.contrasenaActual"));}
        }else{Ventanas.mostrarError(resources.getString("perfil.error.contrasenasNoCoinciden"));}
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.resources = resources;
        textFieldNombre.setText(usuarioActual.getNombre());
        textFieldTelefono.setText(usuarioActual.getTelefono());
        textFieldCorreo.setText(usuarioActual.getCorreo());
        textFieldID.setText(String.valueOf(usuarioActual.getId()));
        textFieldUsuario.setText(usuarioActual.getUsername());

        labelEspecialidad.setVisible(false);
        textFieldEspecialidad.setVisible(false);
        if(usuarioActual.getRol().equals(Rol.MEDICO)){
            labelEspecialidad.setVisible(true);
            textFieldEspecialidad.setVisible(true);
            EspecialidadAdmon especialidadAdmon = new EspecialidadAdmon();
            Medico medico = (Medico) usuarioActual;
            textFieldEspecialidad.setText(especialidadAdmon.obtenerNombrePorId(medico.getEspecialidadID()));
        }
    }
}
