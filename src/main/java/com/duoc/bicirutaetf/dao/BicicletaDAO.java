package com.duoc.bicirutaetf.dao;

import com.duoc.bicirutaetf.model.*;
import com.duoc.bicirutaetf.repository.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Implementación MySQL de IBicicletaDAO: traduce objetos Bicicleta hacia tablas SQL y viceversa
public class BicicletaDAO implements IBicicletaDAO {

    @Override
    public void insertar(Bicicleta bici) throws SQLException {
        String sqlPadre = "INSERT INTO bicicleta (codigo, rut_cliente, id_tipo, marca, dias_arriendo, estado) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection()) {
            // Apagamos autoCommit: nada se graba definitivamente en MySQL hasta ejecutar conn.commit()
            // Esto permite que si falla la inserción en algunma de las tablas (padre o hija), podamos revertir con conn.rollback() y no dejar datos huérfanos.
            conn.setAutoCommit(false);

            // RETURN_GENERATED_KEYS pide a MySQL que nos devuelva el id_bicicleta autoincremental creado
            try (PreparedStatement ps = conn.prepareStatement(sqlPadre, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, bici.getCodigo());
                ps.setString(2, bici.getCliente().getRut());
                ps.setInt(3, bici.getIdTipo());
                ps.setString(4, bici.getMarca());
                ps.setInt(5, bici.getDiasArriendo());
                ps.setString(6, bici.getEstado().name()); // .name() convierte el Enum a texto, por ejemplo EstadoArriendo.DISPONIBLE -> "DISPONIBLE"
                ps.executeUpdate();

                // Leemos la llave primaria generada por MySQL para usarla como PK/FK en la tabla hija
                ResultSet keys = ps.getGeneratedKeys();
                keys.next();
                int id = keys.getInt(1);
                bici.setIdBicicleta(id); // Actualizamos también el ID en el objeto en memoria

                // Detecta la subclase real (instanceof) para guardar sus datos propios en su tabla hija
                if (bici instanceof BicicletaConvencional conv) {
                    try (PreparedStatement psHija = conn.prepareStatement(
                            "INSERT INTO bicicleta_convencional (id_bicicleta, tipo_terreno, cantidad_cambios) VALUES (?, ?, ?)")) {
                        psHija.setInt(1, id);
                        psHija.setString(2, conv.getTipoTerreno().name());
                        psHija.setInt(3, conv.getCantidadCambios());
                        psHija.executeUpdate();
                    }
                } else if (bici instanceof BicicletaElectrica elec) {
                    try (PreparedStatement psHija = conn.prepareStatement(
                            "INSERT INTO bicicleta_electrica (id_bicicleta, autonomia_km, potencia_watts) VALUES (?, ?, ?)")) {
                        psHija.setInt(1, id);
                        psHija.setInt(2, elec.getAutonomiaKm());
                        psHija.setInt(3, elec.getPotenciaWatts());
                        psHija.executeUpdate();
                    }
                }

                // Ambas tablas se guardaron bien
                conn.commit();
            } catch (SQLException e) {
                // Si algo falló en la tabla padre o en la hija, revertimos toda la operación
                conn.rollback();

                throw e;
            }
        }
    }

    //metodo para listar todas las bicicletas de la base de datos que lanza una excepción de tipo SQLException en caso de error
    @Override
    public List<Bicicleta> listarTodas() throws SQLException {
        //lista para almacenar todas las bicicletas obtenidas de la base de datos

        List<Bicicleta> lista = new ArrayList<>();
        //consulta SQL que hace un JOIN entre la tabla padre 'bicicleta' y sus tablas hijas 'bicicleta_convencional' y 'bicicleta_electrica', además de traer los datos del cliente asociado
        String sql = """
                SELECT b.id_bicicleta, b.codigo, b.marca, b.dias_arriendo, b.estado,
                       c.rut, c.nombre, c.telefono, c.correo,
                       bc.tipo_terreno, bc.cantidad_cambios,
                       be.autonomia_km, be.potencia_watts
                FROM bicicleta b
                INNER JOIN cliente c ON b.rut_cliente = c.rut
                LEFT JOIN bicicleta_convencional bc ON b.id_bicicleta = bc.id_bicicleta
                LEFT JOIN bicicleta_electrica be ON b.id_bicicleta = be.id_bicicleta
                ORDER BY b.id_bicicleta DESC
                """;

        // executeQuery() se usa para consultas SELECT y devuelve un ResultSet para recorrer fila por fila
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearBicicleta(rs));
            }
        }
        return lista;
    }


     //Busca un arriendo por su código único (ej: "BICI-001").
     //Retorna el objeto reconstruido si existe, o null si el código está disponible.

    @Override
    public Bicicleta buscarPorCodigo(String codigo) throws SQLException {
        String sql = """
                SELECT b.id_bicicleta, b.codigo, b.marca, b.dias_arriendo, b.estado,
                       c.rut, c.nombre, c.telefono, c.correo,
                       bc.tipo_terreno, bc.cantidad_cambios,
                       be.autonomia_km, be.potencia_watts
                FROM bicicleta b
                INNER JOIN cliente c ON b.rut_cliente = c.rut
                LEFT JOIN bicicleta_convencional bc ON b.id_bicicleta = bc.id_bicicleta
                LEFT JOIN bicicleta_electrica be ON b.id_bicicleta = be.id_bicicleta
                WHERE b.codigo = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            //asigna el valor del código al parámetro ? de la sentencia SQL
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                // si rs.next() devuelve true, significa que se encontró un registro con el código especificado
                // si rs.next() devuelve false, significa que no se encontró ningún registro con el código especificado, y se retorna null.
                return rs.next() ? mapearBicicleta(rs) : null;
            }
        }
    }


     // Actualiza un arriendo existente en la tabla padre y en su tabla hija
     //dentro de una transacción atomica (commit si todo sale bien, rollback si falla).

    @Override
    public void actualizar(Bicicleta bici) throws SQLException {
        // Sentencia UPDATE para la tabla padre 'bicicleta', actualizando todos los campos editables y filtrando por la PK 'id_bicicleta'.
        String sqlPadre = "UPDATE bicicleta SET codigo = ?, rut_cliente = ?, marca = ?, dias_arriendo = ?, estado = ? WHERE id_bicicleta = ?";

        try (Connection conn = ConexionBD.getConnection()) {
            // Apagamos autoCommit: nada se graba definitivamente en MySQL hasta ejecutar conn.commit()
            conn.setAutoCommit(false);

            // Actualiza la tabla padre 'bicicleta'
            try (PreparedStatement ps = conn.prepareStatement(sqlPadre)) {
                ps.setString(1, bici.getCodigo());
                ps.setString(2, bici.getCliente().getRut());
                ps.setString(3, bici.getMarca());
                ps.setInt(4, bici.getDiasArriendo());
                ps.setString(5, bici.getEstado().name());
                ps.setInt(6, bici.getIdBicicleta());
                ps.executeUpdate();
                // Actualiza la tabla hija correspondiente según el tipo de bicicleta
                if (bici instanceof BicicletaConvencional conv) {
                    try (PreparedStatement psHija = conn.prepareStatement(
                            "UPDATE bicicleta_convencional SET tipo_terreno = ?, cantidad_cambios = ? WHERE id_bicicleta = ?")) {
                        psHija.setString(1, conv.getTipoTerreno().name());
                        psHija.setInt(2, conv.getCantidadCambios());
                        psHija.setInt(3, bici.getIdBicicleta());
                        psHija.executeUpdate();
                    }
                } else if (bici instanceof BicicletaElectrica elec) {
                    try (PreparedStatement psHija = conn.prepareStatement(
                            "UPDATE bicicleta_electrica SET autonomia_km = ?, potencia_watts = ? WHERE id_bicicleta = ?")) {
                        psHija.setInt(1, elec.getAutonomiaKm());
                        psHija.setInt(2, elec.getPotenciaWatts());
                        psHija.setInt(3, bici.getIdBicicleta());
                        psHija.executeUpdate();
                    }
                }
                // Si todo sale bien commit.
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }


     // Elimina un arriendo por su ID primario.
      //Como MySQL tiene ON DELETE CASCADE en las tablas hijas, al borrar en 'bicicleta'
     //se borra automáticamente su detalle en la tabla hija.

    @Override
    public void eliminar(int idBicicleta) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             // Prepara la sentencia DELETE para eliminar el registro de la tabla padre 'bicicleta' filtrando por su PK 'id_bicicleta'.
             PreparedStatement ps = conn.prepareStatement("DELETE FROM bicicleta WHERE id_bicicleta = ?")) {
            // Asigna el valor del ID al parámetro '?' de la sentencia SQL
            ps.setInt(1, idBicicleta);
            ps.executeUpdate();

        }

    }



    // Convierte una fila del ResultSet en un objeto BicicletaConvencional o BicicletaElectrica
    private Bicicleta mapearBicicleta(ResultSet rs) throws SQLException {
        // 1. Arma el cliente dueño del arriendo
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("correo")
        );

        // 2. Si tiene 'tipo_terreno', es Convencional; si no, es Eléctrica
        if (rs.getString("tipo_terreno") != null) {
            return new BicicletaConvencional(
                    rs.getInt("id_bicicleta"),
                    rs.getString("codigo"),
                    cliente,
                    rs.getString("marca"),
                    rs.getInt("dias_arriendo"),
                    EstadoArriendo.valueOf(rs.getString("estado")),
                    TipoTerreno.valueOf(rs.getString("tipo_terreno")),
                    rs.getInt("cantidad_cambios")
            );
        } else {
            return new BicicletaElectrica(
                    rs.getInt("id_bicicleta"),
                    rs.getString("codigo"),
                    cliente,
                    rs.getString("marca"),
                    rs.getInt("dias_arriendo"),
                    EstadoArriendo.valueOf(rs.getString("estado")),
                    rs.getInt("autonomia_km"),
                    rs.getInt("potencia_watts")
            );
        }
    }
}