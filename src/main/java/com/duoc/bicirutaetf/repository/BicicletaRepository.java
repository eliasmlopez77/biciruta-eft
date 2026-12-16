package com.duoc.bicirutaetf.repository;

import com.duoc.bicirutaetf.dao.IBicicletaDAO;
import com.duoc.bicirutaetf.dao.IClienteDAO;
import com.duoc.bicirutaetf.model.Bicicleta;
import com.duoc.bicirutaetf.model.Cliente;
import com.duoc.bicirutaetf.model.EstadoArriendo;

import java.sql.SQLException;
import java.util.List;

// Capa Repository: aplica las reglas de negocio y coordina ClienteDAO + BicicletaDAO sin SQL
public class BicicletaRepository {

    // Se usan las interfaces (desacoplamiento) para no depender directo de MySQL
    private final IBicicletaDAO bicicletaDAO;
    private final IClienteDAO clienteDAO;

    // Constructor: recibe las implementaciones DAO desde el controlador
    public BicicletaRepository(IBicicletaDAO bicicletaDAO, IClienteDAO clienteDAO) {
        this.bicicletaDAO = bicicletaDAO;
        this.clienteDAO = clienteDAO;
    }

    // GUARDAR: Valida que el código no exista, guarda/actualiza el cliente y luego la bicicleta
    public void registrarArriendo(Bicicleta bici) throws SQLException {
        if (bicicletaDAO.buscarPorCodigo(bici.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un arriendo con el código: " + bici.getCodigo());
        }

        Cliente cliente = bici.getCliente();
        if (clienteDAO.buscarPorRut(cliente.getRut()) == null) {
            clienteDAO.insertar(cliente);
        } else {
            clienteDAO.actualizar(cliente);
        }

        bicicletaDAO.insertar(bici);
    }

    // LISTAR: Pide todas las bicicletas al DAO para llenar la tabla
    public List<Bicicleta> listarTodos() throws SQLException {
        return bicicletaDAO.listarTodas();
    }

    // BUSCAR CLIENTE: Busca por RUT para autocompletar el formulario
    public Cliente buscarClientePorRut(String rut) throws SQLException {
        return clienteDAO.buscarPorRut(rut);
    }

    // ACTUALIZAR: Valida que el código no choque con otro arriendo y actualiza cliente + bicicleta
    public void actualizarArriendo(Bicicleta bici) throws SQLException {
        Bicicleta existente = bicicletaDAO.buscarPorCodigo(bici.getCodigo());
        if (existente != null && existente.getIdBicicleta() != bici.getIdBicicleta()) {
            throw new IllegalArgumentException("El código " + bici.getCodigo() + " ya pertenece a otro arriendo.");
        }

        clienteDAO.actualizar(bici.getCliente());
        bicicletaDAO.actualizar(bici);
    }

    // ELIMINAR: Borra la bicicleta en la base de datos por su ID
    public void eliminarArriendo(int idBicicleta) throws SQLException {
        bicicletaDAO.eliminar(idBicicleta);
    }

    // CÁLCULO TOTAL: Suma el costo de cada bicicleta usando polimorfismo
    public int calcularTotalRecaudado(List<Bicicleta> lista) {
        int total = 0;
        for (Bicicleta bici : lista) {
            total += bici.calcularCostoArriendo();
        }
        return total;
    }

    // CONTADOR: Cuenta cuántos arriendos están en un estado (ej: RESERVADA o EN_CURSO)
    public int contarPorEstado(List<Bicicleta> lista, EstadoArriendo estado) {
        int contador = 0;
        for (Bicicleta bici : lista) {
            if (bici.getEstado() == estado) {
                contador++;
            }
        }
        return contador;
    }
}