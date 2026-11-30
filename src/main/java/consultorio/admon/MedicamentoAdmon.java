package consultorio.admon;

import consultorio.configuracion.ConexionBD;
import consultorio.modelo.Medicamento;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

public class MedicamentoAdmon {
    private ConexionBD conexion = ConexionBD.getInstance();

    public String obtenerNombrePorId(int id) {
        String consulta = String.format("SELECT nombre FROM medicamentos WHERE id = %d;", id);
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            if (resultado.next()) {
                return resultado.getString("nombre");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return "-";
    }

    public Medicamento obtenerMedicamentoPorId(int id) {
        String consulta = String.format("SELECT * FROM medicamentos WHERE id = %d;", id);
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            if (resultado.next()) {
                boolean activo = resultado.getInt("activo") == 1;
                return new Medicamento(resultado.getInt("id"), resultado.getString("nombre"), resultado.getString("descripcion"), activo);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    public LinkedList<Medicamento> obtenerMedicamentos() {
        LinkedList<Medicamento> medicamentos = new LinkedList<>();
        String consulta = "SELECT * FROM medicamentos;";
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            while (resultado.next()) {
                int id = resultado.getInt("id");
                String nombre = resultado.getString("nombre");
                String descripcion = resultado.getString("descripcion");
                boolean activo = resultado.getInt("activo") == 1;
                Medicamento medicamento = new Medicamento(id, nombre, descripcion, activo);
                medicamentos.add(medicamento);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return medicamentos;
    }

    public LinkedList<Medicamento> obtenerMedicamentosActivos() {
        LinkedList<Medicamento> medicamentos = new LinkedList<>();
        String consulta = "SELECT * FROM medicamentos WHERE activo = 1;";
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            while (resultado.next()) {
                int id = resultado.getInt("id");
                String nombre = resultado.getString("nombre");
                String descripcion = resultado.getString("descripcion");
                boolean activo = true;
                Medicamento medicamento = new Medicamento(id, nombre, descripcion, activo);
                medicamentos.add(medicamento);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return medicamentos;
    }

    public Boolean registrarMedicamento(Medicamento medicamento) {
        int activo = medicamento.getEstado() ? 1 : 0;
        String sql = String.format("INSERT INTO medicamentos (nombre, descripcion, activo) VALUES ('%s', '%s', %d);", medicamento.getNombre(), medicamento.getDescripcion(), activo);
        return conexion.ejecutarInstruccion(sql);
    }

    public Boolean editarMedicamento(Medicamento medicamento) {
        int activo = medicamento.getEstado() ? 1 : 0;
        String sql = String.format("UPDATE medicamentos SET nombre = '%s', descripcion = '%s', activo = %d WHERE id = %d;", medicamento.getNombre(), medicamento.getDescripcion(), activo, medicamento.getId());
        return conexion.ejecutarInstruccion(sql);
    }
}
