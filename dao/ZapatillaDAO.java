package cl.duoc.zapatillas.dao;

import cl.duoc.zapatillas.excepciones.PersistenciaException;
import cl.duoc.zapatillas.modelo.Zapatilla;
import java.util.List;
import java.util.Optional;

public interface ZapatillaDAO {
    List<Zapatilla> listarTodas() throws PersistenciaException;
    Optional<Zapatilla> buscarPorCodigo(String codigo) throws PersistenciaException;
    boolean guardar(Zapatilla zapatilla) throws PersistenciaException;
    boolean actualizar(Zapatilla zapatilla) throws PersistenciaException;
    boolean eliminar(String codigo) throws PersistenciaException;
}