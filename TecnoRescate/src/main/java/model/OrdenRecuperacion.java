package model;

public abstract class OrdenRecuperacion {

    private String codigo;
    private String descripcion;
    private int cantidadEquipos;
    private String estado;
    private Solicitante solicitante;

    public OrdenRecuperacion(String codigo, String descripcion, int cantidadEquipos, String estado, Solicitante solicitante) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadEquipos = cantidadEquipos;
        this.estado = estado;
        this.solicitante = solicitante;
    }

    public OrdenRecuperacion() {
        this.codigo = "NO Info";
        this.descripcion = "NO info";
        this.cantidadEquipos = 0;
        this.estado = "NO Info";
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("No puede estar vacio");
        }  else if (codigo.length() != 8) {
            throw new IllegalArgumentException("No puede ser menor o mayor a 8");
        } else if (!codigo.startsWith("REC-")) {
            throw new IllegalArgumentException("Tiene que empezar con REC-");
        } else if (!codigo.matches("REC-[0-9]{4}")) {
            throw new IllegalArgumentException("Tiene que tener 4 nuemeros");
        }
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(int cantidadEquipos) {
        this.cantidadEquipos = cantidadEquipos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante solicitante) {
        this.solicitante = solicitante;
    }

    public abstract double calcularValor();
}
