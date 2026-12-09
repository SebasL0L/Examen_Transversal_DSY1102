package cl.duoc.tecnorescate.model;

public class Solicitante {
    private String codigo;
    private String nombre;
    private String correo;


    public Solicitante(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }


    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("ENT-[0-9]{4}")) {
            throw new IllegalArgumentException(
                    "El codigo debe tener el formato ENT-0001");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("No puede estar vacio");
        }
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo no puede estar vacio");
        }
        if (!correo.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) { // esto permite que antes o despues siempre permita letras u numeros pero demostrando de que requiere de @ y . en el correo
            throw new IllegalArgumentException("El correo es invalido");
        }
        this.correo = correo;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
