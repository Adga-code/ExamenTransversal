package cl.duoc.armonia.dao;

import cl.duoc.armonia.conexion.ConexionBD;
import cl.duoc.armonia.model.Figura_Anime;
import cl.duoc.armonia.model.Manga;
import cl.duoc.armonia.model.Productos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductosDAOImpl implements ProductosDAO {

        private static final int TIPO_GUITARRA = 1;
        private static final int TIPO_TECLADO = 2;

        @Override
        public List<Productos> obtenerTodos() throws PersistenciaException {
            List<Productos> lista = new ArrayList<>();
            // Verifica en tu script SQL que los nombres de columna coincidan exactamente con estos:
            String sql = "SELECT id, id_tipo, nombre, antiguedad, peso, marca, afinada, disponible_prestamo, incluye_soporte " +
                    "FROM instrumento ORDER BY id ";

            try (Connection conn = ConexionBD.conectar();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int tipoId = rs.getInt("id_tipo");
                    String nombre = rs.getString("nombre");
                    int antiguedad = rs.getInt("antiguedad");
                    double peso = rs.getDouble("peso");

                    if (tipoId == TIPO_GUITARRA) {
                        String marca = rs.getString("marca");
                        boolean afinada = rs.getInt("afinada") == 1;
                        boolean disponiblePrestamo = rs.getInt("disponible_prestamo") == 1;

                        Figura_Anime g = new Figura_Anime(nombre, antiguedad, peso, marca, afinada, disponiblePrestamo);
                        lista.add(g);

                    } else if (tipoId == TIPO_TECLADO) {
                        boolean incluyeSoporte = rs.getInt("incluye_soporte") == 1;

                        Manga t = new Manga(nombre, antiguedad, peso, incluyeSoporte);
                        lista.add(t);
                    }
                }
            } catch (SQLException e) {
                throw new PersistenciaException("Error al obtener el listado de instrumentos desde la base de datos.", e);
            }

            return lista;
        }

        @Override
        public void insertar(Productos productos) throws PersistenciaException {
            String sql = "INSERT INTO instrumento (id_tipo, nombre, antiguedad, peso, marca, afinada, disponible_prestamo, incluye_soporte) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection conn = ConexionBD.conectar();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                cargarParametrosComunes(ps, productos);

                if (productos instanceof Figura_Anime) {
                    Figura_Anime g = (Figura_Anime) productos;
                    ps.setInt(1, TIPO_GUITARRA);
                    ps.setString(5, g.getMarca());
                    ps.setInt(6, g.isAfinada() ? 1 : 0);
                    ps.setInt(7, g.cambioEstado() ? 1 : 0);
                    ps.setNull(8, Types.NUMERIC); // incluye_soporte no aplica a Guitarra

                } else if (productos instanceof Manga) {
                    Manga t = (Manga) productos;
                    ps.setInt(1, TIPO_TECLADO);
                    ps.setNull(5, Types.VARCHAR); // marca no aplica
                    ps.setNull(6, Types.NUMERIC); // afinada no aplica
                    ps.setNull(7, Types.NUMERIC); // disponible_prestamo no aplica
                    ps.setInt(8, t.isIncluyeSoporte() ? 1 : 0);
                }

                ps.executeUpdate();

            } catch (SQLException e) {
                throw new PersistenciaException("Error al registrar el instrumento en la base de datos.", e);
            }
        }

        @Override
        public void actualizar(Productos productos) throws PersistenciaException {
            String sql = "UPDATE instrumento SET id_tipo = ?, nombre = ?, antiguedad = ?, peso = ?, " +
                    "marca = ?, afinada = ?, disponible_prestamo = ?, incluye_soporte = ? " +
                    "WHERE id = ?";

            try (Connection conn = ConexionBD.conectar();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                cargarParametrosComunes(ps, productos);

                if (productos instanceof Figura_Anime) {
                    Figura_Anime g = (Figura_Anime) productos;
                    ps.setInt(1, TIPO_GUITARRA);
                    ps.setString(5, g.getMarca());
                    ps.setInt(6, g.isAfinada() ? 1 : 0);
                    ps.setInt(7, g.cambioEstado() ? 1 : 0);
                    ps.setNull(8, Types.NUMERIC);

                } else if (productos instanceof Manga) {
                    Manga t = (Manga) productos;
                    ps.setInt(1, TIPO_TECLADO);
                    ps.setNull(5, Types.VARCHAR);
                    ps.setNull(6, Types.NUMERIC);
                    ps.setNull(7, Types.NUMERIC);
                    ps.setInt(8, t.isIncluyeSoporte() ? 1 : 0);
                }

                ps.setInt(9, productos.getId());
                ps.executeUpdate();

            } catch (SQLException e) {
                throw new PersistenciaException("Error al actualizar el instrumento (ID: " + productos.getId() + ").", e);
            }
        }

        @Override
        public void eliminar(int id) throws PersistenciaException {
            String sql = "DELETE FROM instrumento WHERE id = ?";

            try (Connection conn = ConexionBD.conectar();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, id);
                ps.executeUpdate();

            } catch (SQLException e) {
                throw new PersistenciaException("Error al eliminar el instrumento (ID: " + id + ").", e);
            }
        }

        private void cargarParametrosComunes(PreparedStatement ps, Productos inst) throws SQLException {
            ps.setString(2, inst.getNombre());
            ps.setInt(3, inst.getAntiguedad());
            ps.setDouble(4, inst.getPeso());
        }
    }

