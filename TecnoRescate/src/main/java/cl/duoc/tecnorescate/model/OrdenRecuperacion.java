package cl.duoc.tecnorescate.model;

public abstract class OrdenRecuperacion {

    private String codigo;
    private String descripcion;
    private int cantidadEquipos;
    private String estado;
    private Solicitante solicitante;

    public OrdenRecuperacion(String codigo, String descripcion, int cantidadEquipos, Solicitante solicitante) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadEquipos(cantidadEquipos);
        setSolicitante(solicitante);
        this.estado = "Pendiente";

    }


    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("No puede estar vacio");
        }  else if (!codigo.matches("REC-[0-9]{4}")) {
            throw new IllegalArgumentException("Tiene que tener formato REC-[numeros], ejemplo: REC-0001");
        }
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La Descripcion no puede estar vacia");
        }
        this.descripcion = descripcion;
    }

    public int getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(int cantidadEquipos) {
        if (cantidadEquipos < 1 || cantidadEquipos > 100) {
            throw new IllegalArgumentException("La cantidad de equipo debe estar entre 1 e 100");
        }
        this.cantidadEquipos = cantidadEquipos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null ||estado.trim().isEmpty()) {
            throw new IllegalArgumentException("No puede estar vacio");
        } else if (!estado.equals("Pendiente") && !estado.equals("En proceso") && !estado.equals("Finalizada")) {
            throw new IllegalArgumentException("Estado Invalido");
        }
        this.estado = estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("Debe existir un solicitante");
        }
        this.solicitante = solicitante;
    }

    public abstract double calcularValor();
}
