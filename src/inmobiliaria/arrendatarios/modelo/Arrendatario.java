package inmobiliaria.arrendatarios.modelo;

import inmobiliaria.nucleo.persistencia.Persistible;

public class Arrendatario implements Persistible {
    private String documentoIdentidad;
    private String nombresCompletos;
    private String telefono;
    private String correo;
    private EstadoArrendatario estado;

    public Arrendatario() {
    }

    public Arrendatario(String documentoIdentidad, String nombresCompletos, String telefono,
                        String correo) {
        this.documentoIdentidad = documentoIdentidad;
        this.nombresCompletos = limpiar(nombresCompletos);
        this.telefono = limpiar(telefono);
        this.correo = limpiar(correo);
        this.estado = EstadoArrendatario.ACTIVO;
    }

    public String getDocumentoIdentidad() { return documentoIdentidad; }
    public String getNombresCompletos() { return nombresCompletos; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public EstadoArrendatario getEstado() { return estado; }

    public void setNombresCompletos(String v) { this.nombresCompletos = limpiar(v); }
    public void setTelefono(String v) { this.telefono = limpiar(v); }
    public void setCorreo(String v) { this.correo = limpiar(v); }
    public void setEstado(EstadoArrendatario estado) { this.estado = estado; }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim().replace(";", ",");
    }

    @Override
    public String aLineaCSV() {
        return documentoIdentidad + ";" + nombresCompletos + ";" + telefono + ";"
                + correo + ";" + estado;
    }

    @Override
    public void desdeLineaCSV(String linea) {
        String[] p = linea.split(";", -1);
        documentoIdentidad = p[0];
        nombresCompletos = p[1];
        telefono = p[2];
        correo = p[3];

        estado = EstadoArrendatario.valueOf(p[p.length - 1]);
    }

    @Override
    public String toString() {
        return nombresCompletos + " (" + documentoIdentidad + ")";
    }
}
