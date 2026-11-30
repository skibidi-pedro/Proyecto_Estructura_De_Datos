package inmobiliaria;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import inmobiliaria.alertas.AlertaService;
import inmobiliaria.arrendatarios.servicio.ArrendatarioService;
import inmobiliaria.cobranza.servicio.MoraService;
import inmobiliaria.cobranza.servicio.PagoService;
import inmobiliaria.contratos.servicio.ContratoService;
import inmobiliaria.documentos.servicio.ExpedienteService;
import inmobiliaria.nucleo.historial.Historial;
import inmobiliaria.propiedades.servicio.PropiedadService;
import inmobiliaria.reportes.ReporteService;

public class Main {
    public static void main(String[] args) {
        Historial historial = new Historial();
        PropiedadService propiedades = new PropiedadService(historial);
        ContratoService contratos = new ContratoService(historial);
        PagoService pagos = new PagoService(historial);
        MoraService mora = new MoraService(pagos);
        ArrendatarioService arrendatarios = new ArrendatarioService(historial);
        ExpedienteService expedientes = new ExpedienteService(historial);
        ReporteService reportes = new ReporteService(contratos, pagos, mora, propiedades);
        AlertaService alertas = new AlertaService(contratos, pagos, mora);

        try {
            historial.cargar();
            propiedades.cargar();
            contratos.cargar();
            pagos.cargar();
            arrendatarios.cargar();
            expedientes.cargar();
        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(null,
                "No se pudieron cargar los archivos de la carpeta data/:\n" + e,
                "Error al cargar", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() ->
            new MenuPrincipal(propiedades, contratos, pagos, mora, arrendatarios, expedientes,
                    reportes, alertas, historial).setVisible(true));
    }
}
