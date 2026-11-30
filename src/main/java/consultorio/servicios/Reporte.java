package consultorio.servicios;

import consultorio.configuracion.ConexionBD;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

import java.sql.Connection;
import java.util.Map;

public class Reporte {
    public static void generarReporte(String rutaReporte, Map<String, Object> parametros) {
        try{
            Connection conexion = ConexionBD.getInstance().getConexion();
            JasperPrint reporte = JasperFillManager.fillReport(rutaReporte, parametros, conexion);
            JasperViewer vista = new JasperViewer(reporte, false);
            vista.setVisible(true);
        } catch (JRException e) {
            System.err.println(e.getMessage());
        }
    }
}
