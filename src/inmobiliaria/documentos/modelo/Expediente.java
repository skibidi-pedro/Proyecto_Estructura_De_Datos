package inmobiliaria.documentos.modelo;

import inmobiliaria.nucleo.estructuras.ListaSimple;

public class Expediente {
    private String documentoIdentidadArrendatario;
    private ListaSimple<Documento> documentosRequeridos;

    public Expediente(String documentoIdentidadArrendatario) {
        this.documentoIdentidadArrendatario = documentoIdentidadArrendatario;
        this.documentosRequeridos = new ListaSimple<>();
    }

    public String getDocumentoIdentidadArrendatario() { return documentoIdentidadArrendatario; }

    public ListaSimple<Documento> getDocumentos() { return documentosRequeridos; }

    public void agregarDocumento(Documento doc) {
        documentosRequeridos.agregar(doc);
    }

    public Documento buscarPorTipo(TipoDocumento tipo) {
        for (int i = 0; i < documentosRequeridos.getTamano(); i++) {
            Documento d = documentosRequeridos.obtener(i);
            if (d.getTipo() == tipo) return d;
        }
        return null;
    }

    public boolean estaCompleto() {
        Documento id = buscarPorTipo(TipoDocumento.IDENTIDAD);
        return id != null && id.getEstado() == EstadoDocumento.RECIBIDO;
    }
}
