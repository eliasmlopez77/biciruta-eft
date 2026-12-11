package com.duoc.bicirutaetf.model;
//Contrato tarifario para los distintos tipos de bicicletas arrendables.
public interface Tarifable {

    //Valor base diario de arriendo
    int VALOR_BASE_DIA = 8000;
    // Cada subclase la aplica según sus caracteristicas
    int calcularCostoArriendo();
}
