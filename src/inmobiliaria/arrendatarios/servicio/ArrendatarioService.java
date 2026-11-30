package inmobiliaria.arrendatarios.servicio;

import inmobiliaria.arrendatarios.estructuras.TablaHash;
import inmobiliaria.arrendatarios.modelo.Arrendatario;
import inmobiliaria.arrendatarios.modelo.EstadoArrendatario;
import inmobiliaria.nucleo.estructuras.ListaSimple;
import inmobiliaria.nucleo.historial.Historial;
import inmobiliaria.nucleo.persistencia.GestorCSV;
import inmobiliaria.nucleo.persistencia.Persistible;
import inmobiliaria.nucleo.util.Validador;

public class ArrendatarioService {
    private static final String ARCHIVO = "arrendatarios.txt";
    private static final int CAPACIDAD = 101;

    private TablaHash tabla = new TablaHash(CAPACIDAD);
    private Historial historial;

    public ArrendatarioService(Historial historial) {
        this.historial = historial;
    }

    public Arrendatario registrar(String documento, String nombres, String telefono,
                                  String correo) {
        if (!Validador.esTextoValido(documento) || !Validador.esTextoValido(nombres))
            throw new IllegalArgumentException("Documento y nombres son obligatorios");
        documento = documento.trim();
        if (documento.contains(";") || documento.contains(" "))
            throw new IllegalArgumentException("El documento no puede tener espacios ni ';'");
        if (tabla.buscar(documento) != null)
            throw new IllegalArgumentException("Ya existe un arrendatario con documento " + documento);

        Arrendatario a = new Arrendatario(documento, nombres, telefono, correo);
        tabla.insertar(a);
        historial.registrarOperacion("Arrendatario registrado: " + documento);
        return a;
    }

    public Arrendatario actualizar(String documento, String nombres, String telefono,
                                   String correo) {
        Arrendatario a = buscarObligatorio(documento);
        if (!Validador.esTextoValido(nombres))
            throw new IllegalArgumentException("Los nombres son obligatorios");
        a.setNombresCompletos(nombres);
        a.setTelefono(telefono);
        a.setCorreo(correo);
        historial.registrarOperacion("Arrendatario actualizado: " + documento);
        return a;
    }

    public void cambiarEstado(String documento, EstadoArrendatario estado) {
        Arrendatario a = buscarObligatorio(documento);
        a.setEstado(estado);
        historial.registrarOperacion("Arrendatario " + documento + " pasa a " + estado);
    }

    public void eliminar(String documento) {
        buscarObligatorio(documento);
        tabla.eliminar(documento);
        historial.registrarOperacion("Arrendatario eliminado: " + documento);
    }

    public Arrendatario buscar(String documento) {
        if (documento == null) return null;
        return tabla.buscar(documento.trim());
    }

    public ListaSimple<Arrendatario> listar() {
        return tabla.todos();
    }

    private Arrendatario buscarObligatorio(String documento) {
        Arrendatario a = buscar(documento);
        if (a == null) throw new IllegalArgumentException("No existe el arrendatario " + documento);
        return a;
    }

    public void cargar() {
        ListaSimple<String> lineas = new ListaSimple<>();
        GestorCSV.cargar(ARCHIVO, lineas);
        for (int i = 0; i < lineas.getTamano(); i++) {
            Arrendatario a = new Arrendatario();
            a.desdeLineaCSV(lineas.obtener(i));
            tabla.insertar(a);
        }
    }

    public void guardar() {
        ListaSimple<Arrendatario> todos = tabla.todos();
        ListaSimple<Persistible> lista = new ListaSimple<>();
        for (int i = 0; i < todos.getTamano(); i++) lista.agregar(todos.obtener(i));
        GestorCSV.guardar(ARCHIVO, lista);
    }
}
