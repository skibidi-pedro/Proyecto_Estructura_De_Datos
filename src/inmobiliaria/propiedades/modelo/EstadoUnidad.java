package inmobiliaria.propiedades.modelo;

public enum EstadoUnidad {
    NO_ALQUILADA("NO ALQUILADA"),
    ALQUILADA("ALQUILADA");

    private final String etiqueta;

    EstadoUnidad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public static EstadoUnidad desdeTexto(String texto) {
        if (texto.equals("ALQUILADA")) return ALQUILADA;
        return NO_ALQUILADA;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
