package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.exception.PersistenciaException;
import cl.duoc.bicilog.model.Remitente;
import java.util.List;

public interface RemitenteDAO {
    List<Remitente> obtenerTodos() throws PersistenciaException;
    Remitente buscarPorCodigo(String codigo) throws PersistenciaException;
    void insertar(Remitente remitente) throws PersistenciaException;
}
