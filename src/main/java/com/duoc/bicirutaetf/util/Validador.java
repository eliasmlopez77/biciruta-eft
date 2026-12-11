package com.duoc.bicirutaetf.util;

import java.util.Locale;

public class Validador {
    //Vaidador formato RUT
    public static String validadortRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El rut es obligatorio");
        }
        String limpio = rut.trim().replace(".", "").toUpperCase();
        //primera parte: 7 u 8 dígitos, guion obligatorio, dígito verificador (0-9 o K)
        if (!limpio.matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("RUT inválido. El formato debe ser XXXXXXXX-X o XXXXXXXX-K");
        }
        return limpio;
    }

    //Validador Texto (NULOS Y VACÍOS)
    //String nombreCampo: Nombre del campo que se está validando, para mostrarlo en el mensaje de error(opcional, pero es para ser más descriptivo)
    public static String validarTexto(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio");
        }
        return texto.trim();


    }

    //Validar telefono 9 dígitos exactos.
    public static String validarTelefono(String telefono){
        // \\d{9} -> 9 dígitos exactos, obliga el usuario a no cometer errores de formato, como espacios, guiones, paréntesis, etc.
        if(telefono == null||!telefono.trim().matches("\\d{9}")){
            throw new IllegalArgumentException("El teléfono debe contener 9 dígitos");
        }
        return telefono.trim();
    }
    // Valida formato básico de correo electrónico (texto@texto.texto)
    public static  String validarCorreo(String correo){
        // .+@.+\\..+ -> al menos un caracter antes de la arroba, al menos un caracter entre la arroba y el punto, y al menos un caracter después del punto
        if(correo==null||!correo.trim().matches(".+@.+\\..+")){
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido");
        }
        return correo.trim().toLowerCase();
    }
    //Validar el código y su pratón 'BIC-' seguido de 4 dígitos
    public static String validarCodigo(String codigo){
        // BIC-\\d{4} -> BIC- seguido de 4 dígitos exactos
        if(codigo==null||!codigo.trim().toUpperCase().matches("BIC-\\d{4}")){
            throw new IllegalArgumentException("El código debe tener el formato BIC-XXXX, donde XXXX son 4 dígitos");
        }
        return codigo.trim().toUpperCase();
    }
    //Validar que un numero esté dentro de un rango minimo y máximo.
    public  static int validarRango(int valor, int min, int max, String nombreCampo){
        if(valor < min || valor > max){
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe estar entre " + min + " y " + max);
        }
        return valor;
    }


}

