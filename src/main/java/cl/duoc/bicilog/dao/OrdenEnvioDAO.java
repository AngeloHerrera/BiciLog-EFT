package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.exception.PersistenciaException;
import cl.duoc.bicilog.model.OrdenEnvio;
import java.util.List;

public interface OrdenEnvioDAO {
    List<OrdenEnvio> obtenerTodas() throws PersistenciaException;
    OrdenEnvio buscarPorCodigo(String codigo) throws PersistenciaException;
    void insertar(OrdenEnvio orden) throws PersistenciaException;
    void actualizar(OrdenEnvio orden) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
