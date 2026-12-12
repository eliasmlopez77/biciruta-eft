package com.duoc.bicirutaetf.model;

import com.duoc.bicirutaetf.util.Validador;

// CLASE ABSTRACTA PADRE IMPLEMENTA EL CONTRATO TARIFARIO OBLIGANDO A CADA SUBCLASE A IMPLEMENTAR EL METODO calcularCostoArriendo() SEGUN SUS CARACTERISTICAS
public abstract class Bicicleta implements Tarifable {

    private int idBicicleta;
    private String codigo;
    private Cliente cliente;
    private String marca;
    private int diasArriendo;
    private EstadoArriendo estado;

    public Bicicleta() {
    }

    // Sin "ID", porque se genera automáticamente en la BD al insertar un nuevo registro (autoincrementable)
    public Bicicleta(String codigo, Cliente cliente, String marca, int diasArriendo, EstadoArriendo estado) {
        setCodigo(codigo);
        setCliente(cliente);
        setMarca(marca);
        setDiasArriendo(diasArriendo);
        setEstado(estado);
    }

    // Reconstruye un registro leído desde MySQL incluyendo su id_bicicleta en una sola línea, para no tener que llamar a los setters uno por uno desde la clase DAO
    public Bicicleta(int idBicicleta, String codigo, Cliente cliente, String marca, int diasArriendo, EstadoArriendo estado) {
        this(codigo, cliente, marca, diasArriendo, estado);
        this.idBicicleta = idBicicleta;
    }

    // Devuelve el id_tipo para MySQL (1 = Convencional, 2 = Eléctrica)
    public abstract int getIdTipo();

    // Obliga a cada subclase a identificar si es "CONVENCIONAL" o "ELECTRICA" para MySQL y la tabla
    public abstract String getTipoDescripcion();

    public int getIdBicicleta() {
        return idBicicleta;
    }

    public void setIdBicicleta(int idBicicleta) {
        this.idBicicleta = idBicicleta;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = Validador.validarCodigo(codigo);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente válido al arriendo.");
        }
        this.cliente = cliente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = Validador.validarTexto(marca, "Marca");
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        this.diasArriendo = Validador.validarRango(diasArriendo, 1, 30, "Días de arriendo");
    }

    public EstadoArriendo getEstado() {
        return estado;
    }

    public void setEstado(EstadoArriendo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del arriendo es obligatorio.");
        }
        this.estado = estado;
    }

    @Override
    public String toString() {
        return codigo + " - " + marca + " (" + estado + ")";
    }
}