package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.conexion.ConexionBD;
import cl.duoc.bicilog.exception.PersistenciaException;
import cl.duoc.bicilog.exception.ValidacionException;
import cl.duoc.bicilog.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenEnvioMySQLDAO implements OrdenEnvioDAO {

    private static final String BASE_SELECT =
            "SELECT o.codigo, o.id_tipo, o.descripcion, o.cantidad_envios, o.estado, " +
            "o.kilometros, o.prioridad, o.tamano, o.proteccion, " +
            "r.codigo AS rem_codigo, r.nombre AS rem_nombre, r.correo AS rem_correo " +
            "FROM orden_envio o INNER JOIN remitente r ON o.codigo_remitente = r.codigo ";

    @Override
    public List<OrdenEnvio> obtenerTodas() throws PersistenciaException {
        List<OrdenEnvio> lista = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY o.codigo";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearOrden(rs));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al obtener las solicitudes desde MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public OrdenEnvio buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = BASE_SELECT + "WHERE o.codigo = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearOrden(rs);
                }
                return null;
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar solicitud por código: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(OrdenEnvio orden) throws PersistenciaException {
        String sql = "INSERT INTO orden_envio (codigo, id_tipo, codigo_remitente, descripcion, cantidad_envios, " +
                     "estado, kilometros, prioridad, tamano, proteccion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, orden.getCodigo());
            cargarParametrosComunesYSubtipo(ps, orden, 2);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se insertó ningún registro en orden_envio.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la solicitud en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(OrdenEnvio orden) throws PersistenciaException {
        String sql = "UPDATE orden_envio SET id_tipo = ?, codigo_remitente = ?, descripcion = ?, " +
                     "cantidad_envios = ?, estado = ?, kilometros = ?, prioridad = ?, tamano = ?, proteccion = ? " +
                     "WHERE codigo = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametrosComunesYSubtipo(ps, orden, 1);
            ps.setString(10, orden.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la solicitud " + orden.getCodigo() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la solicitud en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM orden_envio WHERE codigo = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la solicitud " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud en MySQL: " + e.getMessage(), e);
        }
    }

    private void cargarParametrosComunesYSubtipo(PreparedStatement ps, OrdenEnvio orden, int idxInicio) throws SQLException {
        ps.setString(idxInicio + 1, orden.getRemitente().getCodigo());
        ps.setString(idxInicio + 2, orden.getDescripcion());
        ps.setInt(idxInicio + 3, orden.getCantidadEnvios());
        ps.setString(idxInicio + 4, orden.getEstado());

        if (orden instanceof EnvioDocumentos doc) {
            ps.setInt(idxInicio, 1);
            ps.setInt(idxInicio + 5, doc.getKilometros());
            ps.setString(idxInicio + 6, doc.getPrioridad());
            ps.setNull(idxInicio + 7, Types.VARCHAR);
            ps.setNull(idxInicio + 8, Types.VARCHAR);
        } else if (orden instanceof EnvioPaquete paq) {
            ps.setInt(idxInicio, 2);
            ps.setNull(idxInicio + 5, Types.INTEGER);
            ps.setNull(idxInicio + 6, Types.VARCHAR);
            ps.setString(idxInicio + 7, paq.getTamano());
            ps.setString(idxInicio + 8, paq.getProteccion());
        }
    }

    private OrdenEnvio mapearOrden(ResultSet rs) throws SQLException, ValidacionException {
        Remitente rem = new Remitente(
                rs.getString("rem_codigo"),
                rs.getString("rem_nombre"),
                rs.getString("rem_correo")
        );
        String codigo = rs.getString("codigo");
        int idTipo = rs.getInt("id_tipo");
        String desc = rs.getString("descripcion");
        int cant = rs.getInt("cantidad_envios");
        String estado = rs.getString("estado");

        if (idTipo == 1) {
            return new EnvioDocumentos(codigo, desc, cant, estado, rem,
                    rs.getInt("kilometros"), rs.getString("prioridad"));
        } else {
            return new EnvioPaquete(codigo, desc, cant, estado, rem,
                    rs.getString("tamano"), rs.getString("proteccion"));
        }
    }
}
