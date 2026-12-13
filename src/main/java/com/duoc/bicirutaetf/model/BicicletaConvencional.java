package com.duoc.bicirutaetf.model;

import com.duoc.bicirutaetf.util.Validador;

// Clase hija de Bicicleta, con sus atributos propios
public class BicicletaConvencional extends Bicicleta {

    public static final int TARIFA_DIARIA = 8000;
    public static final int RECARGO_MONTANA = 1500;

    private TipoTerreno tipoTerreno;
    private int cantidadCambios;

    public BicicletaConvencional() {
    }

    // Constructor para crear una nueva bicicleta convencional sin id_bicicleta porque este se genera automáticamente en MySQL
    public BicicletaConvencional(String codigo, Cliente cliente, String marca, int diasArriendo,
                                 EstadoArriendo estado, TipoTerreno tipoTerreno, int cantidadCambios) {
        super(codigo, cliente, marca, diasArriendo, estado);
        setTipoTerreno(tipoTerreno);
        setCantidadCambios(cantidadCambios);
    }

    // Reconstruye un arriendo convencional leído desde MySQL con su idBicicleta incluido
    public BicicletaConvencional(int idBicicleta, String codigo, Cliente cliente, String marca, int diasArriendo,
                                 EstadoArriendo estado, TipoTerreno tipoTerreno, int cantidadCambios) {
        super(idBicicleta, codigo, cliente, marca, diasArriendo, estado);
        setTipoTerreno(tipoTerreno);
        setCantidadCambios(cantidadCambios);
    }

    // Devuelve 1 para la columna id_tipo de MySQL
    @Override
    public int getIdTipo() {
        return 1;
    }

    // Devuelve el texto legible para mostrar en la TableView
    @Override
    public String getTipoDescripcion() {
        return "Convencional";
    }

    // Calcula el costo total del arriendo convencional con recargo si es de tipo montaña
    @Override
    public double calcularCostoArriendo() {
        int total = getDiasArriendo() * TARIFA_DIARIA;
        if (tipoTerreno == TipoTerreno.MONTANA) {
            total += RECARGO_MONTANA;
        }
        return total;
    }

    public TipoTerreno getTipoTerreno() {
        return tipoTerreno;
    }

    public void setTipoTerreno(TipoTerreno tipoTerreno) {
        if (tipoTerreno == null) {
            throw new IllegalArgumentException("El tipo de terreno es obligatorio.");
        }
        this.tipoTerreno = tipoTerreno;
    }

    public int getCantidadCambios() {
        return cantidadCambios;
    }

    // Valida que la cantidad de cambios esté entre 1 y 24, aquí se utiliza el metodo validarRango de la clase Validador para asegurar que el valor ingresado cumpla con los límites establecidos.
    public void setCantidadCambios(int cantidadCambios) {
        this.cantidadCambios = Validador.validarRango(cantidadCambios, 1, 24, "Cantidad de cambios");
    }
}