package com.duoc.bicirutaetf.repository;

import com.duoc.bicirutaetf.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {
    //metodo para insertar un cliente en la base de datos que lanza una excepción de tipo SQLException en caso de error
    public void insertar(Cliente cliente) throws SQLException {
        //query para insertar un cliente en la base de datos
        String sql = "INSTERT INTO cliente (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";
        //try-with-resources para asegurar que la conexión y el PreparedStatement se cierren automáticamente luego de usarlos, evitando fugas de recursos
        try (Connection conn = ConexionBD.getConnection();
             //Prepara la sentencia SQL con los signos ? lista para recibir los parámetros de forma segura
             PreparedStatement ps = conn.prepareStatement(sql)) {
            //asigna los valores de los atributos del cliente a los parámetros de la sentencia SQL
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            //ejecuta la sentencia SQL para insertar el cliente en la base de datos
            ps.executeUpdate();

        }
    }

    //metodo para buscar un cliente por su rut en la base de datos que lanza una excepción de tipo SQLException en caso de error
    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre, telefono, correo FROM cliente WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            //asigna el valor del rut al parámetro ? de la sentencia SQL
            ps.setString(1, rut);
            //ejecuta la consulta SQL y obtiene el resultado en un ResultSet
            try (ResultSet rs = ps.executeQuery()) {
                //si se encuentra un registro con el rut especificado, se crea un objeto Cliente con los datos obtenidos de la base de datos y se retorna
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );
                }

            }
        }
        return null;


    }

    //metodo para listar todos los clientes de la base de datos que lanza una excepción de tipo SQLException en caso de error
    public List<Cliente> listarTodos() throws SQLException {
        //crea una lista vacía de clientes para almacenar los resultados de la consulta SQL
        List<Cliente> lista = new ArrayList<>();
        //query para seleccionar todos los clientes de la base de datos ordenados por nombre de forma ascendente
        String sql = "SELECT rut, nombre, telefono, correo FROM cliente ORDER BY nombre ASC";
        //try-with-resources para asegurar que la conexión, el PreparedStatement y el ResultSet se cierren automáticamente luego de usarlos, evitando fugas de recursos
        try (Connection conn = ConexionBD.getConnection();
             //Prepara la sentencia SQL lista para ejecutar
             PreparedStatement ps = conn.prepareStatement(sql);
             //ejecuta la consulta SQL y obtiene el resultado en un ResultSet
             ResultSet rs = ps.executeQuery()) {
            //mientras haya registros en el ResultSet, se crea un objeto Cliente con los datos obtenidos de la base de datos y se agrega a la lista de clientes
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

    //metodo para actualizar los datos de un cliente en la base de datos que lanza una excepción de tipo SQLException en caso de error
    public void actualizar(Cliente cliente) throws SQLException {

        //query para actualizar los datos de un cliente en la base de datos según su rut
        String sql = "UPDATE cliente SET nombre = ?, telefono = ?, correo = ? WHERE rut = ?";
        //try-with-resources para asegurar que la conexión y el PreparedStatement se cierren automáticamente luego de usarlos, evitando fugas de recursos
        try (Connection conn = ConexionBD.getConnection();
             //Prepara la sentencia SQL con los signos ? lista para recibir los parámetros de forma segura
             PreparedStatement ps = conn.prepareStatement(sql)) {
            //asigna los valores de los atributos del cliente a los parámetros de la sentencia SQL{
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getRut());
            ps.executeUpdate();
        }
    }

}

