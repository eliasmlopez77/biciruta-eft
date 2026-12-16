package com.duoc.bicirutaetf.dao;

import com.duoc.bicirutaetf.model.Cliente;
import com.duoc.bicirutaetf.repository.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ClienteDAO implements IClienteDAO {

    /**
     * Inserta un nuevo cliente en la tabla 'cliente' de MySQL.
     * Lanza SQLException hacia el Repository/Controlador si ocurre un fallo de conexión,
     * llave duplicada o si no se logra insertar la fila.
     */
    @Override
    public void insertar(Cliente cliente) throws SQLException {
        // Consulta SQL con marcadores de posición '?' (PreparedStatement).

        String sql = "INSERT INTO cliente (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";

        // Bloque try-with-resources: abre la conexión y prepara la sentencia.
        // Garantiza que 'conn' y 'ps' se cierren automáticamente al salir del bloque,
        // incluso si ocurre un error (cumple con el cierre seguro de recursos en JDBC).
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Vinculación de parámetros (el índice parte en 1, siguiendo el orden de los '?').
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            //executeUpdate() ejecuta la sentencia INSERT y retorna el número de filas afectadas.
           // Si es 0, significa que no se insertó ningún registro, lo cual es un error.
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se pudo insertar el cliente en la base de datos.");
            }
        }
    }

    /**
     * Busca un cliente por su RUT (llave primaria) en la tabla 'cliente'.
     * Retorna un objeto Cliente si se encuentra, o null si no existe.
     */
    @Override
    public Cliente buscarPorRut(String rut) throws SQLException {
        // Consulta SELECT parametrizada filtrando por la llave primaria 'rut'.
        String sql = "SELECT rut, nombre, telefono, correo FROM cliente WHERE rut = ?";

        // Abre conexión y prepara la consulta.
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Reemplaza el '?' por el RUT que se desea consultar.
            ps.setString(1, rut);

            // executeQuery() se usa para consultas de lectura (SELECT) y devuelve un ResultSet, a diferencia de executeUpdate() que se usa para INSERT/UPDATE/DELETE. porque devuelve un integer con el número de filas afectadas.
            //a diferencia de executeUpdate() que se usa para INSERT/UPDATE/DELETE. porque devuelve un integer con el número de filas afectadas.

            try (ResultSet rs = ps.executeQuery()) {
                // rs.next() avanza el cursor a la primera fila. Si devuelve true, hubo coincidencia.
                if (rs.next()) {
                   //si se encuentra un registro con el rut especificado, se crea un objeto Cliente con los datos obtenidos de la base de datos y se retorna
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );
                }
            }
        }
        // Si rs.next() fue false, el cliente no existe en MySQL y se retorna null

        return null;
    }

    /**
     * Recupera todos los clientes registrados en la base de datos ordenados por nombre.
     * Retorna una lista (vacía si aún no hay registros, nunca null).
     */
    @Override
    public List<Cliente> listarTodos() throws SQLException {
        //Colección en memoria donde se irán acumulando los objetos.
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono, correo FROM cliente ORDER BY nombre ASC";

        // Como esta consulta no lleva parámetros '?', se ejecuta directamente con executeQuery().
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Recorre fila por fila todo el ResultSet mientras existan registros pendientes
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
        }
        return lista;
    }

    /**
     * Actualiza los datos de contacto (nombre, teléfono y correo) de un cliente ya existente.
     * El RUT se usa en el WHERE como identificador inmutable del registro.
     */
    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        //Sentencia UPDATE: actualiza los campos editables filtrando por la PK 'rut'.
        String sql = "UPDATE cliente SET nombre = ?, telefono = ?, correo = ? WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            //el mismo orden que la sentencia SQL: primero los campos a actualizar, luego la condición WHERE.
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getRut());

            // Verifica que efectivamente se haya modificado 1 fila. Si retorna 0,
            // significa que el RUT enviado no existía en la tabla 'cliente'.
            //mismo checkeo que en insertar(): si no se afectó ninguna fila, se lanza una excepción para notificar al controlador.
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se encontró el cliente para actualizar (RUT: " + cliente.getRut() + ").");
            }
        }
    }
}