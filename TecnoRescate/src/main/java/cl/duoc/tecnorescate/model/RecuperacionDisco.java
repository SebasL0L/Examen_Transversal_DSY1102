package cl.duoc.tecnorescate.model;

public class RecuperacionDisco extends OrdenRecuperacion implements Resumible {

    private int gigabytes;
    private String prioridad;

    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos, Solicitante solicitante, int gigabytes, String prioridad) {
        super(codigo, descripcion, cantidadEquipos, solicitante);
        setGigabytes(gigabytes);
        setPrioridad(prioridad);
    }

    public int getGigabytes() {
        return gigabytes;
    }

    public void setGigabytes(int gigabytes) {
        if (gigabytes < 1 || gigabytes > 500) {
            throw new IllegalArgumentException("Los gigabyes deben ser entre 1 y 500");
        }
        this.gigabytes = gigabytes;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        if (prioridad == null ||
                (!prioridad.equalsIgnoreCase("normal")
                && !prioridad.equalsIgnoreCase("urgente") )) {
            throw new IllegalArgumentException("La prioridad debe ser normal o urgente");
        }
        this.prioridad = prioridad;
    }

    @Override
    public double calcularValor() {
        double tarifa = 0;
        if (prioridad.equalsIgnoreCase("normal")) {
            tarifa = 50;
        } else {
            tarifa = 150;
        }
        return getCantidadEquipos()*gigabytes*tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Codigo:" + getCodigo()
                + "\n Descripcion:" + getDescripcion()
                + "\n Cantidad De Equipos:" + getCantidadEquipos()
                + "\n Estado:" + getEstado()
                + "\n Solicitante:"
                + "\n Correo Solicitante:"+getSolicitante().getCorreo()
                + "\n Nombre Solicitante:"+getSolicitante().getNombre()
                + "\n Codigo Solicitante:"+getSolicitante().getCodigo()
                + "\n Gigabytes:" + getGigabytes()
                + "\n Prioridad:" + getPrioridad();
    }
}
