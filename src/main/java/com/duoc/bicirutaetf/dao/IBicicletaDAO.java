package com.duoc.bicirutaetf.dao;

import com.duoc.bicirutaetf.model.Bicicleta;
import java.sql.SQLException;
import java.util.List;

// Contrato que define las operaciones CRUD de acceso a datos para Bicicleta y sus subtipos
public interface IBicicletaDAO {

    // Inserta un arriendo en la tabla padre y en su tabla hija correspondiente
    void insertar(Bicicleta bici) throws SQLException;

    // Recupera todos los arriendos reconstruyendo cada subclase (Convencional o Eléctrica)
    List<Bicicleta> listarTodas() throws SQLException;

    // Busca un arriendo específico por su código único (ej: BICI-001)
    Bicicleta buscarPorCodigo(String codigo) throws SQLException;

    // Actualiza los datos de un arriendo tanto en la tabla padre como en su tabla hija
    void actualizar(Bicicleta bici) throws SQLException;

    // Elimina un arriendo por su ID autoincremental en MySQL
    void eliminar(int idBicicleta) throws SQLException;
}