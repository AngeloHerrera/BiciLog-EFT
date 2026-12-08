package cl.duoc.bicilog.repository;

import cl.duoc.bicilog.dao.OrdenEnvioDAO;
import cl.duoc.bicilog.dao.RemitenteDAO;
import cl.duoc.bicilog.exception.PersistenciaException;
import cl.duoc.bicilog.exception.ValidacionException;
import cl.duoc.bicilog.model.EnvioDocumentos;
import cl.duoc.bicilog.model.EnvioPaquete;
import cl.duoc.bicilog.model.OrdenEnvio;
import cl.duoc.bicilog.model.Remitente;

import java.util.ArrayList;
import java.util.List;

public class BiciLogRepository {
    private static final int MAX_DOCS_ACTIVOS = 10;
    private static final int MAX_PAQUETES_ACTIVOS = 8;

    private final OrdenEnvioDAO ordenDAO;
    private final RemitenteDAO remitenteDAO;
    private final List<OrdenEnvio> cacheOrdenes;

    public BiciLogRepository(OrdenEnvioDAO ordenDAO, RemitenteDAO remitenteDAO) {
        this.ordenDAO = ordenDAO;
        this.remitenteDAO = remitenteDAO;
        this.cacheOrdenes = new ArrayList<>();
    }

    public List<OrdenEnvio> cargarTodas() throws PersistenciaException {
        List<OrdenEnvio> desdeBD = ordenDAO.obtenerTodas();
        cacheOrdenes.clear();
        cacheOrdenes.addAll(desdeBD);
        return new ArrayList<>(cacheOrdenes);
    }

    public List<Remitente> obtenerRemitentes() throws PersistenciaException {
        return remitenteDAO.obtenerTodos();
    }

    public void registrarRemitenteSiNoExiste(Remitente remitente) throws PersistenciaException {
        Remitente existente = remitenteDAO.buscarPorCodigo(remitente.getCodigo());
        if (existente == null) {
            remitenteDAO.insertar(remitente);
        }
    }

    public void registrarOrden(OrdenEnvio nueva, boolean esRemitenteNuevo)
            throws ValidacionException, PersistenciaException {
        if (ordenDAO.buscarPorCodigo(nueva.getCodigo()) != null) {
            throw new ValidacionException("Ya existe una solicitud con el código " + nueva.getCodigo() + ".");
        }
        validarLimiteActivasR3(nueva, null);

        if (esRemitenteNuevo) {
            if (remitenteDAO.buscarPorCodigo(nueva.getRemitente().getCodigo()) != null) {
                throw new ValidacionException("Ya existe un remitente con código " + nueva.getRemitente().getCodigo() + ".");
            }
            remitenteDAO.insertar(nueva.getRemitente());
        }
        ordenDAO.insertar(nueva);
        cargarTodas();
    }

    public void actualizarOrden(OrdenEnvio editada)
            throws ValidacionException, PersistenciaException {
        OrdenEnvio anterior = ordenDAO.buscarPorCodigo(editada.getCodigo());
        if (anterior == null) {
            throw new ValidacionException("La solicitud " + editada.getCodigo() + " no existe en la base de datos.");
        }
        validarLimiteActivasR3(editada, anterior);
        ordenDAO.actualizar(editada);
        cargarTodas();
    }

    public void eliminarOrden(String codigo) throws PersistenciaException {
        ordenDAO.eliminar(codigo);
        cargarTodas();
    }

    // Variante R3: Máximo 10 EnvioDocumentos y 8 EnvioPaquete activas (excluye Finalizada)
    private void validarLimiteActivasR3(OrdenEnvio candidata, OrdenEnvio anterior)
            throws ValidacionException, PersistenciaException {
        if ("Finalizada".equalsIgnoreCase(candidata.getEstado())) {
            return;
        }
        List<OrdenEnvio> actuales = ordenDAO.obtenerTodas();
        int docsActivos = 0;
        int paqActivos = 0;

        for (OrdenEnvio o : actuales) {
            if (anterior != null && o.getCodigo().equalsIgnoreCase(anterior.getCodigo())) {
                continue;
            }
            if (!"Finalizada".equalsIgnoreCase(o.getEstado())) {
                if (o instanceof EnvioDocumentos) {
                    docsActivos++;
                } else if (o instanceof EnvioPaquete) {
                    paqActivos++;
                }
            }
        }

        if (candidata instanceof EnvioDocumentos && docsActivos >= MAX_DOCS_ACTIVOS) {
            throw new ValidacionException("Regla R3: Se alcanzó el máximo de 10 solicitudes activas de EnvioDocumentos.");
        }
        if (candidata instanceof EnvioPaquete && paqActivos >= MAX_PAQUETES_ACTIVOS) {
            throw new ValidacionException("Regla R3: Se alcanzó el máximo de 8 solicitudes activas de EnvioPaquete.");
        }
    }

    // Sobrecarga de búsqueda (IE 1.2.1): búsqueda por texto (código o nombre remitente)
    public List<OrdenEnvio> buscar(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return new ArrayList<>(cacheOrdenes);
        }
        String filtro = criterio.trim().toLowerCase();
        List<OrdenEnvio> resultado = new ArrayList<>();
        for (OrdenEnvio o : cacheOrdenes) {
            boolean coincideCodigo = o.getCodigo().toLowerCase().contains(filtro);
            boolean coincideRemitente = o.getRemitente().getNombre().toLowerCase().contains(filtro);
            if (coincideCodigo || coincideRemitente) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    // Sobrecarga de búsqueda (IE 1.2.1): búsqueda filtrando además por remitente específico
    public List<OrdenEnvio> buscar(Remitente remitente) {
        if (remitente == null) {
            return new ArrayList<>(cacheOrdenes);
        }
        List<OrdenEnvio> resultado = new ArrayList<>();
        for (OrdenEnvio o : cacheOrdenes) {
            if (o.getRemitente().getCodigo().equalsIgnoreCase(remitente.getCodigo())) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    // Polimorfismo sobre colección tipada (IE 1.5.1 / IE 1.6.1)
    public double calcularTotalGeneral() {
        double total = 0.0;
        for (OrdenEnvio o : cacheOrdenes) {
            total += o.calcularValor();
        }
        return total;
    }
}
