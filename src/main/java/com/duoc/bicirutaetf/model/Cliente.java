package com.duoc.bicirutaetf.model;

import com.duoc.bicirutaetf.util.Validador;
//importamos la clase Validador para poder usar sus métodos de validación en los setters de la clase Cliente

public class Cliente {
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;

    public Cliente() {
    }
    public  Cliente(String rut, String nombre, String telefono, String correo) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = Validador.validadortRut(rut);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.validarTexto(nombre, "nombre");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.validarTelefono(telefono);
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = Validador.validarCorreo(correo);
    }

    @Override
    public String toString() {
        return nombre + " ( " + rut + " )";
    }
}
