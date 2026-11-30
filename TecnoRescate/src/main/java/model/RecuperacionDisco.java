package model;

public class RecuperacionDisco extends OrdenRecuperacion implements Resumible {

    private int gigabytes;
    private String prioridad;

    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos, String estado, Solicitante solicitante, int gigabytes, String prioridad) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        this.gigabytes = gigabytes;
        this.prioridad = prioridad;
    }

    public RecuperacionDisco() {
        super();
        this.gigabytes = 0;
        this.prioridad = "No info";
    }

    public int getGigabytes() {
        return gigabytes;
    }

    public void setGigabytes(int gigabytes) {
        this.gigabytes = gigabytes;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }

    @Override
    public double calcularValor() {
        double tarifa = 0;
        if (gigabytes > 100) {
            tarifa = 150;
            prioridad = "Urgente";
        } else {
            tarifa = 50;
            prioridad = "Normal";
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
