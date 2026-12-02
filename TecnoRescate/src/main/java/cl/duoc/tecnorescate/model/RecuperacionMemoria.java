package cl.duoc.tecnorescate.model;

public class RecuperacionMemoria extends OrdenRecuperacion implements Resumible {

    private String medio;
    private String entrega;

    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos, Solicitante solicitante, String medio, String entrega) {
        super(codigo, descripcion, cantidadEquipos, solicitante);
        setMedio(medio);
        setEntrega(entrega);
    }

    public String getMedio() {
        return medio;
    }

    public void setMedio(String medio) {
        if (medio == null ||
                (!medio.equalsIgnoreCase("USB") && !medio.equalsIgnoreCase("SD"))) {
            throw new IllegalArgumentException("Medio no valido, debe ser USB o SD");
        }
        this.medio = medio;
    }

    public String getEntrega() {
        return entrega;
    }

    public void setEntrega(String entrega) {
        if (entrega == null || !entrega.equalsIgnoreCase("digital") && !entrega.equalsIgnoreCase("copia física")) {
            throw new IllegalArgumentException("Entrega no valido, debe ser digital o copia física");
        }
        this.entrega = entrega;
    }

    @Override
    public double calcularValor() {
        double tarifa = 0;
        double recargo = 0;
        if (medio.equalsIgnoreCase("USB")) {
            tarifa = 2000;
        } else if (medio.equalsIgnoreCase("SD")) {
            tarifa = 3500;
        }
        if (entrega.equalsIgnoreCase("digital")) {
            recargo = 0;
        } else if (entrega.equalsIgnoreCase("copia física")) {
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
