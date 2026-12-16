package com.duoc.bicirutaetf.dao;

import com.duoc.bicirutaetf.model.Cliente;
import java.sql.SQLException;
import java.util.List;

// interfaz que define las operaciones de acceso a datos para la entidad Cliente
public interface IClienteDAO {

    // Guarda un nuevo cliente en la base de datos
    void insertar(Cliente cliente) throws SQLException;

    // Busca un cliente por su llave primaria (RUT); retorna null si no existe
    Cliente buscarPorRut(String rut) throws SQLException;

    // Retorna la lista completa de clientes ordenados alfabéticamente
    List<Cliente> listarTodos() throws SQLException;

    // Modifica los datos de contacto de un cliente existente
    void actualizar(Cliente cliente) throws SQLException;
}