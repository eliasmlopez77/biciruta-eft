package com.duoc.bicirutaetf.model;

import com.duoc.bicirutaetf.util.Validador;

// Clase hija de Bicicleta que representa una bicicleta eléctrica, con atributos específicos como autonomía y potencia.
public class BicicletaElectrica extends Bicicleta {

    public static final int TARIFA_DIARIA = 15000;
    public static final int RECARGO_ALTA_POTENCIA = 3000;

    private int autonomiaKm;
    private int potenciaWatts;

    // Constructor vacío
    public BicicletaElectrica() {
    }

    // Constructor para crear una nueva bicicleta eléctrica sin id_bicicleta porque este se genera automáticamente en MySQL
    public BicicletaElectrica(String codigo, Cliente cliente, String marca, int diasArriendo,
                              EstadoArriendo estado, int autonomiaKm, int potenciaWatts) {
        super(codigo, cliente, marca, diasArriendo, estado);
        setAutonomiaKm(autonomiaKm);
        setPotenciaWatts(potenciaWatts);
    }

    // Reconstruye un registro leído desde MySQL incluyendo su id_bicicleta
    public BicicletaElectrica(int idBicicleta, String codigo, Cliente cliente, String marca, int diasArriendo,
                              EstadoArriendo estado, int autonomiaKm, int potenciaWatts) {
        super(idBicicleta, codigo, cliente, marca, diasArriendo, estado);
        setAutonomiaKm(autonomiaKm);
        setPotenciaWatts(potenciaWatts);
    }

    // Devuelve 2 para la columna id_tipo de MySQL
    @Override
    public int getIdTipo() {
        return 2;
    }

    // Devuelve el texto legible para mostrar en la TableView
    @Override
    public String getTipoDescripcion() {
        return "Eléctrica";
    }

    // Calcula el costo total del arriendo eléctrico, con recargo si la potencia es mayor a 500 watts
    @Override
    public double calcularCostoArriendo(); {
        int total = getDiasArriendo() * TARIFA_DIARIA;
        if (potenciaWatts > 500) {
            total += RECARGO_ALTA_POTENCIA;
        }
        return total;
    }

    public int getAutonomiaKm() {
        return autonomiaKm;
    }

    public void setAutonomiaKm(int autonomiaKm) {
        this.autonomiaKm = Validador.validarRango(autonomiaKm, 20, 120, "Autonomía (km)");
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    // Valida que la potencia esté entre 250 y 1000 watts, aquí se utiliza el metodo validarRango de la clase Validador para asegurar que el valor ingresado cumpla con los límites establecidos
    public void setPotenciaWatts(int potenciaWatts) {
        this.potenciaWatts = Validador.validarRango(potenciaWatts, 250, 1000, "Potencia (watts)");
    }
}