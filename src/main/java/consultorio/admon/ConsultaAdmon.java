package consultorio.admon;

import consultorio.configuracion.ConexionBD;
import consultorio.modelo.Consulta;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedList;

public class ConsultaAdmon {
    private ConexionBD conexion = ConexionBD.getInstance();

    public Boolean registrarConsulta(Consulta consulta) {
        String sintomas = consulta.getSintomas() != null ? consulta.getSintomas() : "";
        String observaciones = consulta.getObservaciones() != null ? consulta.getObservaciones() : "";
        String tratamiento = consulta.getTratamiento() != null ? consulta.getTratamiento() : "";
        String fecha = consulta.getFecha() != null ? consulta.getFecha().toString() : LocalDate.now().toString();

        String sql = String.format("INSERT INTO consultas (cita_id, paciente_id, medico_id, fecha, sintomas, diagnostico, observaciones, tratamiento) VALUES (%d, %d, %d, '%s', '%s', '%s', '%s', '%s');",
                consulta.getCitaID(), consulta.getPacienteID(), consulta.getMedicoID(), fecha, sintomas, consulta.getDiagnostico(), observaciones, tratamiento);

        Connection conn = conexion.getConexion();
        try {
            conn.setAutoCommit(false);

            if (!conexion.ejecutarInstruccion(sql)) {
                conn.rollback();
                return false;
            }

            int consultaId = obtenerUltimoId();
            if (consultaId == -1) {
                conn.rollback();
                return false;
            }
            consulta.setId(consultaId);

            if (consulta.getPrescripciones() != null && !consulta.getPrescripciones().isEmpty()) {
                PrescripcionAdmon prescripcionAdmon = new PrescripcionAdmon();
                if (!prescripcionAdmon.registrarPrescripciones(consulta.getPrescripciones(), consultaId)) {
                    conn.rollback();
                    return false;
                }
            }

            CitaAdmon citaAdmon = new CitaAdmon();
            if (!citaAdmon.atenderCita(consulta.getCitaID())) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.err.println(ex.getMessage());
            }
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    public Boolean actualizarObservaciones(int id, String observaciones) {
        String obs = observaciones != null ? observaciones : "";
        String sql = String.format("UPDATE consultas SET observaciones = '%s' WHERE id = %d;", obs, id);
        return conexion.ejecutarInstruccion(sql);
    }

    public int obtenerUltimoId() {
        String consulta = "SELECT last_insert_rowid() AS id;";
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            if (resultado.next()) {
                return resultado.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return -1;
    }

    public LinkedList<Consulta> obtenerConsultas() {
        LinkedList<Consulta> consultas = new LinkedList<>();
        String sql = "SELECT * FROM consultas ORDER BY fecha DESC;";
        try {
            ResultSet resultado = conexion.ejecutarConsulta(sql);
            while (resultado.next()) {
                Integer id = resultado.getInt("id");
                Integer pacienteId = resultado.getInt("paciente_id");
                Integer citaId = resultado.getInt("cita_id");
                Integer medicoId = resultado.getInt("medico_id");
                String fechaStr = resultado.getString("fecha");
                LocalDate fecha = fechaStr != null ? LocalDate.parse(fechaStr) : LocalDate.now();
                String sintomas = resultado.getString("sintomas");
                String diagnostico = resultado.getString("diagnostico");
                String observaciones = resultado.getString("observaciones");
                String tratamiento = resultado.getString("tratamiento");

                Consulta c = new Consulta(id, pacienteId, medicoId, citaId, fecha, diagnostico, observaciones, tratamiento, sintomas);
                consultas.add(c);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return consultas;
    }
}
