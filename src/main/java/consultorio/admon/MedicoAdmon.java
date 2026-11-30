package consultorio.admon;

import consultorio.configuracion.ConexionBD;
import consultorio.modelo.Medico;
import consultorio.modelo.enums.Rol;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedList;

public class MedicoAdmon {
    private ConexionBD conexion = ConexionBD.getInstance();

    public LinkedList<Medico> obtenerMedicos() {
        LinkedList<Medico> medicos = new LinkedList<>();
        String consulta = "SELECT * FROM usuarios WHERE rol = 3;";
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            while (resultado.next()) {
                Integer id = resultado.getInt("id");
                String nombre = resultado.getString("nombre");
                String telefono = resultado.getString("telefono");
                String correo = resultado.getString("correo");
                String username = resultado.getString("username");
                String contrasenia = resultado.getString("password_hash");
                LocalDateTime fechaAlta = LocalDateTime.now();
                Boolean estado = true;
                Integer especialidadID = resultado.getInt("especialidad_id");
                if (resultado.getInt("activo") != 1) {
                    estado = false;
                }
                Medico medico = new Medico(id, nombre, telefono, correo, username, contrasenia, estado, Rol.MEDICO, fechaAlta, especialidadID);
                medicos.add(medico);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return medicos;
    }

    public Medico obtenerMedicoPorId(int id) {
        String consulta = String.format("SELECT * FROM usuarios WHERE id = %d AND rol = 3;", id);
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            if (resultado.next()) {
                String nombre = resultado.getString("nombre");
                String telefono = resultado.getString("telefono");
                String correo = resultado.getString("correo");
                String username = resultado.getString("username");
                String contrasenia = resultado.getString("password_hash");
                LocalDateTime fechaAlta = LocalDateTime.now();
                Boolean estado = true;
                if (resultado.getInt("activo") != 1) {
                    estado = false;
                }
                Integer especialidadID = resultado.getInt("especialidad_id");
                return new Medico(id, nombre, telefono, correo, username, contrasenia, estado, Rol.MEDICO, fechaAlta, especialidadID);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }
}
