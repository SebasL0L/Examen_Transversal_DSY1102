package model;

public class RecuperacionMemoria extends OrdenRecuperacion implements Resumible {

    private String medio;
    private String entrega;

    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos, String estado, Solicitante solicitante, String medio, String entrega) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        this.medio = medio;
        this.entrega = entrega;
    }

    public RecuperacionMemoria() {
        super();
        this.medio = "NO INFO";
        this.entrega= "NO INFO";
    }

    public String getMedio() {
        return medio;
    }

    public void setMedio(String medio) {
        this.medio = medio;
    }

    public String getEntrega() {
        return entrega;
    }

    public void setEntrega(String entrega) {
        this.entrega = entrega;
    }

    @Override
    public double calcularValor() {
        double tarifa = 0;
        double recargo = 0;
        if (medio.equals("USB")) {
            tarifa = 2000;
        } else if (medio.equals("SD")) {
            tarifa = 3500;
        }
        if (entrega.equals("digital")) {
            recargo = 0;
        } else if (entrega.equals("fisico")) {
            recargo = 500;
        }
        return getCantidadEquipos()*(tarifa+recargo);
    }

    @Override
    public String obtenerResumen() {
        return "Codigo:" + getCodigo()
                + "\n Descripcion:" + getDescripcion()
                + "\n Cantidad De Equipos:" + getCantidadEquipos()
                + "\n Estado:" + getEstado()
                + "\n Solicitante:"
                + "\n Correo Solicitante:" + getSolicitante().getCorreo()
                + "\n Nombre Solicitante:" + getSolicitante().getNombre()
                + "\n Codigo Solicitante:" + getSolicitante().getCodigo()
                + "\n Medio:" + getMedio()
                + "\n Entrega:" + getEntrega();
    }
}
