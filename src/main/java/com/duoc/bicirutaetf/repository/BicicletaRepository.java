package com.duoc.bicirutaetf.repository;

import com.duoc.bicirutaetf.model.Bicicleta;
import com.duoc.bicirutaetf.model.BicicletaConvencional;
import com.duoc.bicirutaetf.model.BicicletaElectrica;
import com.duoc.bicirutaetf.model.Cliente;
import com.duoc.bicirutaetf.model.EstadoArriendo;
import com.duoc.bicirutaetf.model.TipoTerreno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BicicletaRepository {

    // Guarda una bicicleta nueva (convencional o eléctrica) en la tabla padre y en su tabla hija
    public void insertar(Bicicleta bici) throws SQLException {
        // Consulta para la tabla padre 'bicicleta' (id_tipo: 1 = CONVENCIONAL, 2 = ELECTRICA)
        String sqlPadre = """
                INSERT INTO bicicleta (codigo, rut_cliente, id_tipo, marca, dias_arriendo, estado)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        // Abre la conexión hacia MySQL (se cierra sola al terminar el bloque try)
        try (Connection conn = ConexionBD.getConnection()) {
            // Desactiva el guardado automático para que ambos INSERT sean una sola operación (transacción)
            conn.setAutoCommit(false);

            // Statement.RETURN_GENERATED_KEYS pide a MySQL que nos devuelva el id_bicicleta recién creado
            try (PreparedStatement psPadre = conn.prepareStatement(sqlPadre, Statement.RETURN_GENERATED_KEYS)) {

                // Determina el id_tipo según la subclase real del objeto recibido
                int idTipo;
                if (bici instanceof BicicletaConvencional) {
                    idTipo = 1;
                } else {
                    idTipo = 2;
                }

                // Rellena los 6 parámetros (?) del INSERT padre
                psPadre.setString(1, bici.getCodigo());
                psPadre.setString(2, bici.getCliente().getRut());
                psPadre.setInt(3, idTipo);
                psPadre.setString(4, bici.getMarca());
                psPadre.setInt(5, bici.getDiasArriendo());
                psPadre.setString(6, bici.getEstado().name()); // Convierte el enum a texto ("EN_USO", etc.)
                psPadre.executeUpdate();

                // Recupera el id_bicicleta autoincremental que generó MySQL para guardar en la tabla hija
                int idGenerado;
                try (ResultSet rsKeys = psPadre.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        idGenerado = rsKeys.getInt(1);
                        bici.setIdBicicleta(idGenerado); // También lo guarda dentro del objeto en Java
                    } else {
                        throw new SQLException("No se pudo obtener el ID generado para la bicicleta.");
                    }
                }

                // Inserta en la tabla hija correspondiente usando ese mismo idGenerado
                if (bici instanceof BicicletaConvencional conv) {
                    String sqlConv = "INSERT INTO bicicleta_convencional (id_bicicleta, tipo_terreno, cantidad_cambios) VALUES (?, ?, ?)";
                    try (PreparedStatement psHija = conn.prepareStatement(sqlConv)) {
                        psHija.setInt(1, idGenerado);
                        psHija.setString(2, conv.getTipoTerreno().name());
                        psHija.setInt(3, conv.getCantidadCambios());
                        psHija.executeUpdate();
                    }
                } else if (bici instanceof BicicletaElectrica elec) {
                    String sqlElec = "INSERT INTO bicicleta_electrica (id_bicicleta, autonomia_km, potencia_watts) VALUES (?, ?, ?)";
                    try (PreparedStatement psHija = conn.prepareStatement(sqlElec)) {
                        psHija.setInt(1, idGenerado);
                        psHija.setInt(2, elec.getAutonomiaKm());
                        psHija.setInt(3, elec.getPotenciaWatts());
                        psHija.executeUpdate();
                    }
                }

                // Confirma definitivamente ambos INSERT en MySQL si todo salió bien
                conn.commit();

            } catch (SQLException e) {
                // Si algo falla (código duplicado, RUT inexistente, etc.), deshace todo
                conn.rollback();
                throw e;
            } finally {
                // Vuelve a dejar la conexión en modo normal antes de cerrarla
                conn.setAutoCommit(true);
            }
        }
    }

    // 2. READ (Todos): Obtiene todas las bicicletas registradas uniendo las 4 tablas mediante LEFT JOIN
    public List<Bicicleta> listarTodas() throws SQLException {
        List<Bicicleta> lista = new ArrayList<>();

        // Trae los datos de la bicicleta, su cliente y sus atributos específicos (si es convencional o eléctrica)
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

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Recorre fila por fila y reconstruye cada objeto Java (polimorfismo)
            while (rs.next()) {
                lista.add(mapearBicicleta(rs));
            }
        }
        return lista;
    }

    // 3. READ (Uno): Busca un arriendo específico por su código visible (ej: "BIC-1001")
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

            // Reemplaza el '?' con el código buscado
            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                // Si encontró una fila, la convierte en objeto Bicicleta
                if (rs.next()) {
                    return mapearBicicleta(rs);
                }
            }
        }
        return null; // Retorna null si no existe ese código en MySQL
    }

    // 4. UPDATE: Actualiza un arriendo existente tanto en la tabla padre como en su tabla hija
    public void actualizar(Bicicleta bici) throws SQLException {
        String sqlPadre = "UPDATE bicicleta SET codigo = ?, rut_cliente = ?, marca = ?, dias_arriendo = ?, estado = ? WHERE id_bicicleta = ?";

        try (Connection conn = ConexionBD.getConnection()) {
            // Inicia transacción para asegurar que ambas tablas se actualicen juntas
            conn.setAutoCommit(false);

            try (PreparedStatement psPadre = conn.prepareStatement(sqlPadre)) {
                psPadre.setString(1, bici.getCodigo());
                psPadre.setString(2, bici.getCliente().getRut());
                psPadre.setString(3, bici.getMarca());
                psPadre.setInt(4, bici.getDiasArriendo());
                psPadre.setString(5, bici.getEstado().name());
                psPadre.setInt(6, bici.getIdBicicleta());
                psPadre.executeUpdate();

                if (bici instanceof BicicletaConvencional conv) {
                    String sqlConv = "UPDATE bicicleta_convencional SET tipo_terreno = ?, cantidad_cambios = ? WHERE id_bicicleta = ?";
                    try (PreparedStatement psHija = conn.prepareStatement(sqlConv)) {
                        psHija.setString(1, conv.getTipoTerreno().name());
                        psHija.setInt(2, conv.getCantidadCambios());
                        psHija.setInt(3, bici.getIdBicicleta());
                        psHija.executeUpdate();
                    }
                } else if (bici instanceof BicicletaElectrica elec) {
                    String sqlElec = "UPDATE bicicleta_electrica SET autonomia_km = ?, potencia_watts = ? WHERE id_bicicleta = ?";
                    try (PreparedStatement psHija = conn.prepareStatement(sqlElec)) {
                        psHija.setInt(1, elec.getAutonomiaKm());
                        psHija.setInt(2, elec.getPotenciaWatts());
                        psHija.setInt(3, bici.getIdBicicleta());
                        psHija.executeUpdate();
                    }
                }

                // Confirma ambos UPDATE en MySQL
                conn.commit();

            } catch (SQLException e) {
                // Deshace los cambios si ocurre algún error
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 5. DELETE: Elimina un arriendo por su ID (ON DELETE CASCADE en MySQL borra también en la tabla hija)
    public void eliminar(int idBicicleta) throws SQLException {
        String sql = "DELETE FROM bicicleta WHERE id_bicicleta = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBicicleta);
            ps.executeUpdate();
        }
    }

    //Metodo auxiliar privado: traduce una fila de MySQL (ResultSet) a un objeto BicicletaConvencional o BicicletaElectrica
    private Bicicleta mapearBicicleta(ResultSet rs) throws SQLException {
        // Reconstruye el objeto Cliente asociado a esta fila
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("correo")
        );

        // Lee los datos comunes de la tabla padre 'bicicleta'
        int idBicicleta = rs.getInt("id_bicicleta");
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        int dias = rs.getInt("dias_arriendo");
        EstadoArriendo estado = EstadoArriendo.valueOf(rs.getString("estado"));

        // Si 'tipo_terreno' NO es null, la fila tiene datos de bicicleta_convencional
        String terrenoStr = rs.getString("tipo_terreno");
        if (terrenoStr != null) {
            return new BicicletaConvencional(
                    idBicicleta,
                    codigo,
                    cliente,
                    marca,
                    dias,
                    estado,
                    TipoTerreno.valueOf(terrenoStr),
                    rs.getInt("cantidad_cambios")
            );
        }

        // Si 'tipo_terreno' fue null, entonces es una BicicletaElectrica
        return new BicicletaElectrica(
                idBicicleta,
                codigo,
                cliente,
                marca,
                dias,
                estado,
                rs.getInt("autonomia_km"),
                rs.getInt("potencia_watts")
        );
    }
}