package cl.duoc.zapatillas.repositorio;

import cl.duoc.zapatillas.dao.ProveedorDAO;
import cl.duoc.zapatillas.dao.ZapatillaDAO;
import cl.duoc.zapatillas.excepciones.PersistenciaException;
import cl.duoc.zapatillas.excepciones.ValidacionException;
import cl.duoc.zapatillas.modelo.Proveedor;
import cl.duoc.zapatillas.modelo.Zapatilla;
import java.util.List;

public class ZapatillaRepository {

    private final ZapatillaDAO zapatillaDAO;
    private final ProveedorDAO proveedorDAO;

    public ZapatillaRepository(ZapatillaDAO zapatillaDAO, ProveedorDAO proveedorDAO) {
        this.zapatillaDAO = zapatillaDAO;
        this.proveedorDAO = proveedorDAO;
    }

    public List<Zapatilla> obtenerTodas() throws PersistenciaException {
        return zapatillaDAO.listarTodas();
    }

    public List<Proveedor> obtenerProveedores() throws PersistenciaException {
        return proveedorDAO.listarTodos();
    }

    public void registrarProveedorSiNoExiste(Proveedor proveedor) throws PersistenciaException {
        if (proveedorDAO.buscarPorRut(proveedor.getRut()).isEmpty()) {
            proveedorDAO.guardar(proveedor);
        }
    }

    public void registrar(Zapatilla zapatilla) throws ValidacionException, PersistenciaException {
        if (zapatillaDAO.buscarPorCodigo(zapatilla.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe una zapatilla registrada con el código " + zapatilla.getCodigo() + ".");
        }
        registrarProveedorSiNoExiste(zapatilla.getProveedor());
        if (!zapatillaDAO.guardar(zapatilla)) {
            throw new PersistenciaException("No se pudo insertar la zapatilla en la base de datos.");
        }
    }

    public void actualizar(Zapatilla zapatilla) throws PersistenciaException {
        registrarProveedorSiNoExiste(zapatilla.getProveedor());
        if (!zapatillaDAO.actualizar(zapatilla)) {
            throw new PersistenciaException("No se encontró la zapatilla a actualizar.");
        }
    }

    public void eliminar(String codigo) throws PersistenciaException {
        if (!zapatillaDAO.eliminar(codigo)) {
            throw new PersistenciaException("No se encontró la zapatilla a eliminar.");
        }
    }
}