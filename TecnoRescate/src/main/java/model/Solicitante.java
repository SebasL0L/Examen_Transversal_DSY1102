package model;

public class Solicitante {
    private String codigo;
    private String nombre;
    private String correo;


    public Solicitante(String codigo, String nombre, String correo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
    }

    public Solicitante() {
        this.codigo = "NO INFO";
        this.nombre = "NO INFO";
        this.correo = "NO INFO";
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("No puede estar vacio");
        }  else if (codigo.length() != 8) {
            throw new IllegalArgumentException("No puede ser menor o mayor a 8");
        } else if (!codigo.startsWith("ENT-")) {
            throw new IllegalArgumentException("Tiene que empezar con ENT-");
        } else if (!codigo.matches("ENT-[0-9]{4}")) {
            throw new IllegalArgumentException("Tiene que tener 4 nuemeros");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

}
