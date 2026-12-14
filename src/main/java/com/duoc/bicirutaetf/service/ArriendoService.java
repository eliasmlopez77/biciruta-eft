package com.duoc.bicirutaetf.service;

import com.duoc.bicirutaetf.model.Bicicleta;
import com.duoc.bicirutaetf.model.Cliente;
import com.duoc.bicirutaetf.model.EstadoArriendo;
import com.duoc.bicirutaetf.repository.BicicletaRepository;
import com.duoc.bicirutaetf.repository.ClienteRepository;

import java.sql.SQLException;
import java.util.List;

public class ArriendoService {

    // Atributos privados: las instancias de los dos repositorios que esta clase coordina
    private final ClienteRepository clienteRepo;
    private final BicicletaRepository bicicletaRepo;

    // Constructor: crea los dos repositorios listos para comunicarse con MySQL
    public ArriendoService() {
        this.clienteRepo = new ClienteRepository();
        this.bicicletaRepo = new BicicletaRepository();
    }

    // 1. CREATE: Registra un arriendo completo (guardando/actualizando el cliente y luego la bicicleta)
    public void registrarArriendo(Bicicleta bici) throws SQLException {
        // Regla de negocio 1: verifica que el código visible (ej: BIC-1001) no esté repetido
        Bicicleta existente = bicicletaRepo.buscarPorCodigo(bici.getCodigo());
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un arriendo registrado con el código: " + bici.getCodigo());
        }

        // Regla de negocio 2: revisa si el cliente ya existe en MySQL antes de guardar la bicicleta
        Cliente cliente = bici.getCliente();
        Cliente clienteEnBD = clienteRepo.buscarPorRut(cliente.getRut());

        if (clienteEnBD == null) {
            // Si el cliente es nuevo, lo inserta primero para cumplir con la clave foránea (FK)
            clienteRepo.insertar(cliente);
        } else {
            // Si el cliente ya existía, actualiza su nombre, teléfono y correo por si cambiaron
            clienteRepo.actualizar(cliente);
        }

        // Finalmente inserta la bicicleta (tabla padre + tabla hija) en MySQL
        bicicletaRepo.insertar(bici);
    }

    // 2. READ: Obtiene la lista completa de arriendos para llenar la tabla de JavaFX
    public List<Bicicleta> listarArriendos() throws SQLException {
        return bicicletaRepo.listarTodas();
    }

    // 3. READ (Cliente): Busca un cliente por RUT (útil para autocompletar sus datos en el formulario)
    public Cliente buscarClientePorRut(String rut) throws SQLException {
        return clienteRepo.buscarPorRut(rut);
    }

    // 4. UPDATE: Actualiza tanto los datos del cliente como los del arriendo seleccionado
    public void actualizarArriendo(Bicicleta bici) throws SQLException {
        // Verifica que si le cambiaron el código, no choque con otro registro distinto en MySQL
        Bicicleta otraConMismoCodigo = bicicletaRepo.buscarPorCodigo(bici.getCodigo());
        if (otraConMismoCodigo != null && otraConMismoCodigo.getIdBicicleta() != bici.getIdBicicleta()) {
            throw new IllegalArgumentException("El código " + bici.getCodigo() + " ya pertenece a otro arriendo.");
        }

        // Actualiza primero los datos del cliente y luego los de la bicicleta
        clienteRepo.actualizar(bici.getCliente());
        bicicletaRepo.actualizar(bici);
    }

    // 5. DELETE: Elimina un arriendo por su ID interno
    public void eliminarArriendo(int idBicicleta) throws SQLException {
        bicicletaRepo.eliminar(idBicicleta);
    }

    // 6. MÉTRICA DE NEGOCIO: Suma el total recaudado de todos los arriendos usando polimorfismo (Tarifable)
    public int calcularTotalRecaudado(List<Bicicleta> lista) {
        int total = 0;
        for (Bicicleta bici : lista) {
            // Llama dinámicamente al calcularCostoArriendo() de BicicletaConvencional o BicicletaElectrica
            total += bici.calcularCostoArriendo();
        }
        return total;
    }

    // 7. MÉTRICA DE NEGOCIO: Cuenta cuántos arriendos están en un estado específico (ej: EN_USO)
    public long contarPorEstado(List<Bicicleta> lista, EstadoArriendo estado) {
        return lista.stream()
                .filter(b -> b.getEstado() == estado)
                .count();
    }
}