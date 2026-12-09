package cl.duoc.bicilog.model;

import cl.duoc.bicilog.exception.ValidacionException;

public class Remitente {
    private String codigo;
    private String nombre;
    private String correo;

    public Remitente(String codigo, String nombre, String correo) throws ValidacionException {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().matches("^ENT-\\d{4}$")) {
            throw new ValidacionException("El código del remitente debe tener formato ENT-0001.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del remitente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() { return correo; }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidacionException("El correo del remitente no tiene un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
