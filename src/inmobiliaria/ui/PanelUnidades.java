package inmobiliaria.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import inmobiliaria.nucleo.estructuras.ListaSimple;
import inmobiliaria.nucleo.util.GeneradorCodigo;
import inmobiliaria.propiedades.modelo.Edificio;
import inmobiliaria.propiedades.modelo.EstadoUnidad;
import inmobiliaria.propiedades.modelo.TipoUnidad;
import inmobiliaria.propiedades.modelo.Unidad;
import inmobiliaria.propiedades.servicio.PropiedadService;

/**
 * Unidades (departamentos, casas, locales, cuartos) de la propiedad seleccionada.
 * Usa PropiedadService (Integrante 2). Las unidades nacen NO ALQUILADAS; pasan a ALQUILADA cuando
 * el modulo de contratos activa uno y vuelven a NO ALQUILADA al finalizarlo (no se cambia a mano).
 * El codigo se asigna solo (UNI-001, ...) y no se muestra: la columna esta oculta pero sigue en el modelo.
 * Es un panel que MenuPrincipal muestra a la derecha de la ventana; se refresca solo cada segundo.
 */
public class PanelUnidades extends JPanel {
    private final PropiedadService propiedades;
    private final Edificio edificio;
    private final DefaultTableModel modelo =
            Dialogos.modelo("Codigo", "Direccion", "Tipo", "Precio (S/)", "Estado");
    private final JTable tabla = Dialogos.tabla(modelo);

    private TipoUnidad tipoFiltrado;
    private EstadoUnidad estadoFiltrado;
    private Double minimo, maximo;
    private final JButton filtros = new JButton("Filtros");

    public PanelUnidades(PropiedadService propiedades, Edificio edificio) {
        this.propiedades = propiedades;
        this.edificio = edificio;

        setLayout(new BorderLayout(8, 8));
        JPanel barra = Dialogos.barraBusqueda("  Propiedad: " + edificio, tabla, null);
        filtros.addActionListener(e -> editarFiltros());
        barra.add(filtros);
        add(barra, BorderLayout.NORTH);
        Dialogos.ocultarColumna(tabla, 0);
        // NO ALQUILADA en naranja, ALQUILADA en verde claro
        Dialogos.colorear(tabla, (fila, col) -> col != 4 ? null
                : modelo.getValueAt(fila, 4) == EstadoUnidad.ALQUILADA ? Dialogos.VERDE : Dialogos.NARANJA);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton nueva = new JButton("Nueva unidad");
        nueva.addActionListener(e -> nueva());
        JButton baja = new JButton("Dar de baja");
        baja.addActionListener(e -> baja());
        botones.add(nueva);
        botones.add(baja);
        add(botones, BorderLayout.SOUTH);

        refrescar();
        Dialogos.autoRefrescar(this, this::refrescar);
    }

    private void refrescar() {
        List<Object[]> filas = new ArrayList<>();
        ListaSimple<Unidad> lista = propiedades.unidadesDe(edificio.getCodigo());
        for (Unidad u : lista) {
            if ((tipoFiltrado != null && u.getTipo() != tipoFiltrado)
                    || (estadoFiltrado != null && u.getEstado() != estadoFiltrado)
                    || (minimo != null && u.getPrecio() < minimo)
                    || (maximo != null && u.getPrecio() > maximo)) continue;
            filas.add(new Object[] { u.getCodigo(), u.getDireccion(), u.getTipo(),
                    Dialogos.dinero(u.getPrecio()), u.getEstado() });
        }
        Dialogos.poblar(tabla, modelo, filas);
    }

    private void editarFiltros() {
        JComboBox<Object> tipo = new JComboBox<>();
        tipo.addItem("Todos");
        for (TipoUnidad valor : TipoUnidad.values()) tipo.addItem(valor);
        if (tipoFiltrado != null) tipo.setSelectedItem(tipoFiltrado);

        JComboBox<Object> estado = new JComboBox<>();
        estado.addItem("Todos");
        for (EstadoUnidad valor : EstadoUnidad.values()) estado.addItem(valor);
        if (estadoFiltrado != null) estado.setSelectedItem(estadoFiltrado);

        JTextField desde = Dialogos.texto(minimo == null ? "" : minimo.toString());
        JTextField hasta = Dialogos.texto(maximo == null ? "" : maximo.toString());
        JPanel campos = new JPanel(new java.awt.GridLayout(0, 2, 8, 6));
        campos.add(new JLabel("Tipo")); campos.add(tipo);
        campos.add(new JLabel("Estado")); campos.add(estado);
        campos.add(new JLabel("Precio mínimo (S/)")); campos.add(desde);
        campos.add(new JLabel("Precio máximo (S/)")); campos.add(hasta);
        String[] opciones = { "Aplicar", "Limpiar filtros", "Cancelar" };
        while (true) {
            int opcion = JOptionPane.showOptionDialog(this, campos, "Filtros de unidades",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
            if (opcion != 0 && opcion != 1) return;
            try {
                Double inferior = opcion == 0 ? limite(desde, "Precio mínimo") : null;
                Double superior = opcion == 0 ? limite(hasta, "Precio máximo") : null;
                if (inferior != null && superior != null && inferior > superior)
                    throw new IllegalArgumentException("El precio mínimo supera al máximo.");
                minimo = inferior;
                maximo = superior;
                tipoFiltrado = opcion == 0 && tipo.getSelectedIndex() > 0
                        ? (TipoUnidad) tipo.getSelectedItem() : null;
                estadoFiltrado = opcion == 0 && estado.getSelectedIndex() > 0
                        ? (EstadoUnidad) estado.getSelectedItem() : null;
                boolean activos = minimo != null || maximo != null || tipoFiltrado != null || estadoFiltrado != null;
                filtros.setText(activos ? "Filtros activos" : "Filtros");
                refrescar();
                return;
            } catch (IllegalArgumentException ex) {
                Dialogos.error(this, ex.getMessage());
            }
        }
    }

    private Double limite(JTextField campo, String nombre) {
        if (campo.getText().trim().isEmpty()) return null;
        double valor = Dialogos.numero(campo, nombre);
        if (!Double.isFinite(valor) || valor < 0)
            throw new IllegalArgumentException(nombre + " debe ser un número mayor o igual a cero.");
        return valor;
    }

    private void nueva() {
        JTextField direccion = Dialogos.texto(edificio.getDireccion());
        JComboBox<TipoUnidad> tipo = new JComboBox<>(TipoUnidad.values());
        JTextField precio = Dialogos.texto("");

        if (!Dialogos.formulario(this, "Nueva unidad",
                new String[] { "Direccion", "Tipo", "Precio mensual (S/)" },
                new javax.swing.JComponent[] { direccion, tipo, precio })) return;
        try {
            String codigo = GeneradorCodigo.siguiente("UNI",
                    Dialogos.codigos(propiedades.listarUnidades(), Unidad::getCodigo));
            propiedades.registrarUnidad(edificio.getCodigo(), codigo, direccion.getText(),
                    (TipoUnidad) tipo.getSelectedItem(), Dialogos.numero(precio, "Precio"),
                    EstadoUnidad.NO_ALQUILADA);
            GeneradorCodigo.marcarUsado(codigo);
            refrescar();
        } catch (IllegalArgumentException ex) {
            Dialogos.error(this, ex.getMessage());
        }
    }

    private void baja() {
        Object codigo = Dialogos.seleccionado(tabla, 0);
        if (codigo == null) {
            Dialogos.error(this, "Seleccione una unidad de la tabla.");
            return;
        }
        if (!Dialogos.confirmar(this, "Dar de baja", "Dar de baja la unidad " + modelo.getValueAt(tabla.convertRowIndexToModel(tabla.getSelectedRow()), 1) + "?")) return;
        try {
            propiedades.bajaUnidad(codigo.toString());
            refrescar();
        } catch (IllegalArgumentException ex) {
            Dialogos.error(this, ex.getMessage());
        }
    }
}
