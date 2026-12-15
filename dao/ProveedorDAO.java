package cl.duoc.zapatillas.dao;

import cl.duoc.zapatillas.excepciones.PersistenciaException;
import cl.duoc.zapatillas.modelo.Proveedor;
import java.util.List;
import java.util.Optional;

public interface ProveedorDAO {
    List<Proveedor> listarTodos() throws PersistenciaException;
    Optional<Proveedor> buscarPorRut(String rut) throws PersistenciaException;
    boolean guardar(Proveedor proveedor) throws PersistenciaException;
}