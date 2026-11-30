package inmobiliaria;

import java.nio.file.Files;
import java.nio.file.Path;
import inmobiliaria.propiedades.modelo.EstadoUnidad;
import inmobiliaria.propiedades.modelo.TipoUnidad;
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

/**
 * Punto de entrada. Crea los servicios, carga los TXT (2.8) y arranca el menu Swing.
 * Los servicios comparten el Historial, que se ve en el menu Historial.
 *
 * Responsable: Integrante 1 - Francia Ramos Johan Mitziu
 */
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
            if (Boolean.getBoolean("inmobiliaria.debug") && Files.notExists(Path.of("data"))) {
                cargarCasoSkibidi(propiedades, arrendatarios);
            }
        } catch (RuntimeException e) {
            // Si un archivo esta danado se avisa y se sale: seguir y guardar al cerrar pisaria los datos
            JOptionPane.showMessageDialog(null,
                "No se pudieron cargar los archivos de la carpeta data/:\n" + e,
                "Error al cargar", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() ->
            new MenuPrincipal(propiedades, contratos, pagos, mora, arrendatarios, expedientes,
                    reportes, alertas, historial).setVisible(true));
    }
    private static void cargarCasoSkibidi(PropiedadService propiedades, ArrendatarioService arrendatarios) {
        propiedades.registrarPropietario("P001", "Rosa del Portal");
        propiedades.registrarEdificio("P001", "E001", "Residencial Pingüino", "Calle Skibidi 404");
        EstadoUnidad libre = EstadoUnidad.NO_ALQUILADA;
        propiedades.registrarUnidad("E001", "U001", "Departamento 101", TipoUnidad.DEPARTAMENTO, 800, libre);
        propiedades.registrarUnidad("E001", "U002", "Departamento 202", TipoUnidad.DEPARTAMENTO, 950, libre);
        propiedades.registrarUnidad("E001", "U003", "Local La Caché", TipoUnidad.LOCAL, 1200, libre);
        propiedades.registrarUnidad("E001", "U004", "Cuarto del WiFi", TipoUnidad.CUARTO, 450, libre);

        arrendatarios.registrar("00000001", "Johan Francia Ramos", "", "");
        arrendatarios.registrar("00000002", "Steven Zavaleta Calderón", "", "");
        arrendatarios.registrar("00000003", "Pedro Pucho Lizana", "", "");
    }
}
