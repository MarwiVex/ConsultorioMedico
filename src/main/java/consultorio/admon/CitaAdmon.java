package consultorio.admon;

import consultorio.configuracion.ConexionBD;
import consultorio.modelo.Cita;
import consultorio.modelo.enums.EstadoCita;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedList;

public class CitaAdmon {
    private ConexionBD conexion = ConexionBD.getInstance();

    public LinkedList<Cita> obtenerCitas() {
        LinkedList<Cita> citas = new LinkedList<>();
        String consulta = "SELECT * FROM citas;";
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            while (resultado.next()) {
                Integer id = resultado.getInt("id");
                Integer pacienteId = resultado.getInt("paciente_id");
                Integer medicoId = resultado.getInt("medico_id");
                Integer asistenteId = resultado.getInt("asistente_id");
                String fechaHoraStr = resultado.getString("fecha_hora");
                int estadoInt = resultado.getInt("estado");
                String observaciones = resultado.getString("observaciones");

                LocalDateTime fechaHora = null;
                if (fechaHoraStr != null && !fechaHoraStr.isEmpty()) {
                    fechaHora = LocalDateTime.parse(fechaHoraStr.replace(" ", "T"));
                }

                EstadoCita estado = EstadoCita.values()[estadoInt - 1];
                Cita cita = new Cita(id, pacienteId, medicoId, asistenteId, fechaHora, estado, observaciones);
                citas.add(cita);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return citas;
    }

    public Boolean registrarCita(Cita cita) {
        int estado = cita.getEstado().ordinal() + 1;
        String fechaHora = cita.getFechaHora().toString().replace("T", " ");
        String observaciones = cita.getObservaciones() != null ? cita.getObservaciones() : "";
        String sql = String.format("INSERT INTO citas (paciente_id, medico_id, asistente_id, fecha_hora, estado, observaciones) VALUES (%d, %d, %d, '%s', %d, '%s');", cita.getPacienteID(), cita.getMedicoID(), cita.getAsistenteID(), fechaHora, estado, observaciones);
        return conexion.ejecutarInstruccion(sql);
    }

    public Boolean editarCita(Cita cita) {
        int estado = cita.getEstado().ordinal() + 1;
        String fechaHora = cita.getFechaHora().toString().replace("T", " ");
        String observaciones = cita.getObservaciones() != null ? cita.getObservaciones() : "";
        String sql = String.format("UPDATE citas SET paciente_id = %d, medico_id = %d, fecha_hora = '%s', estado = %d, observaciones = '%s' WHERE id = %d;", cita.getPacienteID(), cita.getMedicoID(), fechaHora, estado, observaciones, cita.getId());
        return conexion.ejecutarInstruccion(sql);
    }

    public Boolean cancelarCita(Integer id) {
        String sql = String.format("UPDATE citas SET estado = 3 WHERE id = %d;", id);
        return conexion.ejecutarInstruccion(sql);
    }

    public Boolean atenderCita(Integer id) {
        String sql = String.format("UPDATE citas SET estado = 2 WHERE id = %d;", id);
        return conexion.ejecutarInstruccion(sql);
    }

    public Boolean registrarLlegada(Integer id, String observaciones) {
        String sql = String.format("UPDATE citas SET observaciones = '%s' WHERE id = %d;", observaciones, id);
        return conexion.ejecutarInstruccion(sql);
    }

    public Cita obtenerCitaPorId(Integer id) {
        String consulta = String.format("SELECT * FROM citas WHERE id = %d;", id);
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            if (resultado.next()) {
                Integer pacienteId = resultado.getInt("paciente_id");
                Integer medicoId = resultado.getInt("medico_id");
                Integer asistenteId = resultado.getInt("asistente_id");
                String fechaHoraStr = resultado.getString("fecha_hora");
                int estadoInt = resultado.getInt("estado");
                String observaciones = resultado.getString("observaciones");

                LocalDateTime fechaHora = null;
                if (fechaHoraStr != null && !fechaHoraStr.isEmpty()) {
                    fechaHora = LocalDateTime.parse(fechaHoraStr.replace(" ", "T"));
                }

                EstadoCita estado = EstadoCita.values()[estadoInt - 1];
                return new Cita(id, pacienteId, medicoId, asistenteId, fechaHora, estado, observaciones);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    public LinkedList<Cita> obtenerCitasPorMedico(Integer medicoId) {
        LinkedList<Cita> citas = new LinkedList<>();
        String consulta = String.format("SELECT * FROM citas WHERE medico_id = %d;", medicoId);
        try {
            ResultSet resultado = conexion.ejecutarConsulta(consulta);
            while (resultado.next()) {
                Integer id = resultado.getInt("id");
                Integer pacienteId = resultado.getInt("paciente_id");
                Integer asistenteId = resultado.getInt("asistente_id");
                String fechaHoraStr = resultado.getString("fecha_hora");
                int estadoInt = resultado.getInt("estado");
                String observaciones = resultado.getString("observaciones");

                LocalDateTime fechaHora = null;
                if (fechaHoraStr != null && !fechaHoraStr.isEmpty()) {
                    fechaHora = LocalDateTime.parse(fechaHoraStr.replace(" ", "T"));
                }

                EstadoCita estado = EstadoCita.values()[estadoInt - 1];
                citas.add(new Cita(id, pacienteId, medicoId, asistenteId, fechaHora, estado, observaciones));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return citas;
    }
}
