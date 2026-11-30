package consultorio.admon;

import consultorio.configuracion.ConexionBD;
import consultorio.modelo.Prescripcion;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

public class PrescripcionAdmon {
    private ConexionBD conexion = ConexionBD.getInstance();

    public Boolean registrarPrescripcion(Prescripcion prescripcion) {
        String indicaciones = prescripcion.getIndicaciones() != null ? prescripcion.getIndicaciones() : "";
        String sql = String.format("INSERT INTO prescripciones (consulta_id, medicamento_id, dosis, frecuencia, duracion, indicaciones) VALUES (%d, %d, '%s', '%s', '%s', '%s');",
                prescripcion.getConsultaID(), prescripcion.getMedicamentoID(), prescripcion.getDosis(), prescripcion.getFrecuencia(), prescripcion.getDuracion(), indicaciones);
        return conexion.ejecutarInstruccion(sql);
    }

    public Boolean registrarPrescripciones(LinkedList<Prescripcion> prescripciones, int consultaId) {
        for (Prescripcion prescripcion : prescripciones) {
            prescripcion.setConsultaID(consultaId);
            if (!registrarPrescripcion(prescripcion)) {
                return false;
            }
        }
        return true;
    }

    public LinkedList<Prescripcion> obtenerPrescripciones() {
        LinkedList<Prescripcion> prescripciones = new LinkedList<>();
        String consulta = "SELECT * FROM prescripciones;";
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            while (resultado.next()) {
                int id = resultado.getInt("id");
                int consultaId = resultado.getInt("consulta_id");
                int medicamentoId = resultado.getInt("medicamento_id");
                String dosis = resultado.getString("dosis");
                String frecuencia = resultado.getString("frecuencia");
                String duracion = resultado.getString("duracion");
                String indicaciones = resultado.getString("indicaciones");
                Prescripcion prescripcion = new Prescripcion(id, consultaId, medicamentoId, dosis, frecuencia, duracion, indicaciones);
                prescripciones.add(prescripcion);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return prescripciones;
    }

    public Boolean eliminarPrescripcion(int id) {
        String sql = String.format("DELETE FROM prescripciones WHERE id = %d;", id);
        return conexion.ejecutarInstruccion(sql);
    }
}
