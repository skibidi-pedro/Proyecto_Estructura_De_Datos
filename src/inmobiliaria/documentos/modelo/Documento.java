package inmobiliaria.documentos.modelo;

import inmobiliaria.nucleo.persistencia.Persistible;

public class Documento implements Persistible {
    private String documentoArrendatario;
    private TipoDocumento tipo;
    private EstadoDocumento estado;
    private String fechaRegistro;
    private String rutaArchivo;

    public Documento() {
    }

    public Documento(String documentoArrendatario, TipoDocumento tipo, EstadoDocumento estado,
                     String fechaRegistro, String rutaArchivo) {
        this.documentoArrendatario = documentoArrendatario;
        this.tipo = tipo;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
        this.rutaArchivo = limpiar(rutaArchivo);
    }

    public String getDocumentoArrendatario() { return documentoArrendatario; }
    public TipoDocumento getTipo() { return tipo; }
    public EstadoDocumento getEstado() { return estado; }
    public String getFechaRegistro() { return fechaRegistro; }
    public String getRutaArchivo() { return rutaArchivo; }

    public void setEstado(EstadoDocumento estado) { this.estado = estado; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = limpiar(rutaArchivo); }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim().replace(";", ",");
    }

    @Override
    public String aLineaCSV() {
        return documentoArrendatario + ";" + tipo + ";" + estado + ";" + fechaRegistro + ";" + rutaArchivo;
    }

    @Override
    public void desdeLineaCSV(String linea) {
        String[] p = linea.split(";", -1);
        documentoArrendatario = p[0];
        tipo = TipoDocumento.valueOf(p[1]);
        estado = EstadoDocumento.valueOf(p[2]);
        fechaRegistro = p[3];
        rutaArchivo = p[4];
    }

    @Override
    public String toString() {
        return tipo + " | " + estado + " | " + fechaRegistro + " | " + rutaArchivo;
    }
}
