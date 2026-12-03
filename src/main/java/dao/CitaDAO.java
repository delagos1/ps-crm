package dao;

import database.DatabaseConnection;
import model.Cita;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    public boolean crear(Cita cita) {
        String sql = """
                INSERT INTO Cita (
                    idOrganizacion,
                    idPaciente,
                    idProfesional,
                    idServicio,
                    fecha,
                    horaInicio,
                    horaFin,
                    duracionPactada,
                    precioPactado,
                    estado,
                    idUsuarioCreacion
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            asignarParametrosCrear(statement, cita);

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al crear cita.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean crear(Connection connection, Cita cita) throws SQLException {
        String sql = """
                INSERT INTO Cita (
                    idOrganizacion,
                    idPaciente,
                    idProfesional,
                    idServicio,
                    fecha,
                    horaInicio,
                    horaFin,
                    duracionPactada,
                    precioPactado,
                    estado,
                    idUsuarioCreacion
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            asignarParametrosCrear(statement, cita);

            return statement.executeUpdate() > 0;
        }
    }

    public Cita buscarPorId(int idCita) {
        String sql = """
                SELECT *
                FROM Cita
                WHERE idCita = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idCita);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return convertirCita(resultSet);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar cita.");
            System.err.println(e.getMessage());
        }

        return null;
    }

    public List<Cita> listar() {
        List<Cita> citas = new ArrayList<>();

        String sql = """
                SELECT *
                FROM Cita
                ORDER BY fecha, horaInicio
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                citas.add(convertirCita(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar citas.");
            System.err.println(e.getMessage());
        }

        return citas;
    }

    public List<Cita> listarPorProfesional(int idProfesional) {
        List<Cita> citas = new ArrayList<>();

        String sql = """
                SELECT *
                FROM Cita
                WHERE idProfesional = ?
                ORDER BY fecha, horaInicio
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProfesional);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    citas.add(convertirCita(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar citas del profesional.");
            System.err.println(e.getMessage());
        }

        return citas;
    }

    public List<Cita> listarPorProfesionalYFecha(int idProfesional, LocalDate fecha) {
        List<Cita> citas = new ArrayList<>();

        String sql = """
                SELECT *
                FROM Cita
                WHERE idProfesional = ?
                AND fecha = ?
                ORDER BY horaInicio
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProfesional);
            statement.setDate(2, Date.valueOf(fecha));

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    citas.add(convertirCita(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar citas por fecha.");
            System.err.println(e.getMessage());
        }

        return citas;
    }

    public List<Cita> listarPorPaciente(int idPaciente) {
        List<Cita> citas = new ArrayList<>();

        String sql = """
                SELECT *
                FROM Cita
                WHERE idPaciente = ?
                ORDER BY fecha DESC, horaInicio DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPaciente);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    citas.add(convertirCita(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar citas del paciente.");
            System.err.println(e.getMessage());
        }

        return citas;
    }

    public boolean actualizarEstado(int idCita, String estado) {
        String sql = """
                UPDATE Cita
                SET
                    estado = ?,
                    fechaModificacion = SYSDATETIME()
                WHERE idCita = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, estado);
            statement.setInt(2, idCita);

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado de la cita.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean cancelar(int idCita, String motivoCancelacion) {
        String sql = """
                UPDATE Cita
                SET
                    estado = 'CANCELADA',
                    motivoCancelacion = ?,
                    fechaModificacion = SYSDATETIME()
                WHERE idCita = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            if (motivoCancelacion != null) {
                statement.setString(1, motivoCancelacion);
            } else {
                statement.setNull(1, Types.NVARCHAR);
            }

            statement.setInt(2, idCita);

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al cancelar cita.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean actualizarFechaHora(Cita cita) {
        String sql = """
                UPDATE Cita
                SET
                    fecha = ?,
                    horaInicio = ?,
                    horaFin = ?,
                    fechaModificacion = SYSDATETIME()
                WHERE idCita = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(cita.getFecha()));
            statement.setTime(2, Time.valueOf(cita.getHoraInicio()));
            statement.setTime(3, Time.valueOf(cita.getHoraFin()));
            statement.setInt(4, cita.getIdCita());

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar fecha y hora de la cita.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean reprogramar(int idCita, LocalDate fecha, LocalTime horaInicio,
            LocalTime horaFin) {

        String sql = """
                UPDATE Cita
                SET
                    fecha = ?,
                    horaInicio = ?,
                    horaFin = ?,
                    estado = 'REPROGRAMADA',
                    fechaModificacion = SYSDATETIME()
                WHERE idCita = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(fecha));
            statement.setTime(2, Time.valueOf(horaInicio));
            statement.setTime(3, Time.valueOf(horaFin));
            statement.setInt(4, idCita);

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al reprogramar cita.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean existeConflictoHorario(int idProfesional, LocalDate fecha,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            return existeConflictoHorario(
                    connection,
                    idProfesional,
                    fecha,
                    horaInicio,
                    horaFin
            );
        }
    }

    public boolean existeConflictoHorario(Connection connection, int idProfesional,
            LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) throws SQLException {

        String sql = """
                SELECT TOP 1 idCita
                FROM Cita WITH (UPDLOCK, HOLDLOCK, INDEX(IX_Cita_Profesional_Fecha))
                WHERE idProfesional = ?
                AND fecha = ?
                AND estado IN (
                    'CONFIRMADA',
                    'REPROGRAMADA',
                    'EN_ATENCION'
                )
                AND horaInicio < CAST(? AS TIME)
                AND horaFin > CAST(? AS TIME)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProfesional);
            statement.setDate(2, Date.valueOf(fecha));
            statement.setTime(3, Time.valueOf(horaFin));
            statement.setTime(4, Time.valueOf(horaInicio));

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private void asignarParametrosCrear(PreparedStatement statement, Cita cita)
            throws SQLException {

        statement.setInt(1, cita.getIdOrganizacion());
        statement.setInt(2, cita.getIdPaciente());
        statement.setInt(3, cita.getIdProfesional());
        statement.setInt(4, cita.getIdServicio());
        statement.setDate(5, Date.valueOf(cita.getFecha()));
        statement.setTime(6, Time.valueOf(cita.getHoraInicio()));
        statement.setTime(7, Time.valueOf(cita.getHoraFin()));
        statement.setInt(8, cita.getDuracionPactada());
        statement.setBigDecimal(9, cita.getPrecioPactado());
        statement.setString(10, cita.getEstado());
        statement.setInt(11, cita.getIdUsuarioCreacion());
    }

    private Cita convertirCita(ResultSet resultSet) throws SQLException {
        Cita cita = new Cita();

        cita.setIdCita(resultSet.getInt("idCita"));
        cita.setIdOrganizacion(resultSet.getInt("idOrganizacion"));
        cita.setIdPaciente(resultSet.getInt("idPaciente"));
        cita.setIdProfesional(resultSet.getInt("idProfesional"));
        cita.setIdServicio(resultSet.getInt("idServicio"));
        cita.setFecha(resultSet.getDate("fecha").toLocalDate());
        cita.setHoraInicio(resultSet.getTime("horaInicio").toLocalTime());
        cita.setHoraFin(resultSet.getTime("horaFin").toLocalTime());
        cita.setDuracionPactada(resultSet.getInt("duracionPactada"));
        cita.setPrecioPactado(resultSet.getBigDecimal("precioPactado"));
        cita.setEstado(resultSet.getString("estado"));
        cita.setMotivoCancelacion(resultSet.getString("motivoCancelacion"));
        cita.setIdUsuarioCreacion(resultSet.getInt("idUsuarioCreacion"));

        if (resultSet.getTimestamp("fechaCreacion") != null) {
            cita.setFechaCreacion(
                    resultSet.getTimestamp("fechaCreacion").toLocalDateTime()
            );
        }

        if (resultSet.getTimestamp("fechaModificacion") != null) {
            cita.setFechaModificacion(
                    resultSet.getTimestamp("fechaModificacion").toLocalDateTime()
            );
        }

        return cita;
    }
}
