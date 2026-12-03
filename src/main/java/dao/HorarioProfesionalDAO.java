/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.DatabaseConnection;
import model.HorarioProfesional;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author david
 */
public class HorarioProfesionalDAO {

    public boolean crear(HorarioProfesional horario) {
        String sql = "INSERT INTO HorarioProfesional (idProfesional, diaSemana, horaInicio, horaFin) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, horario.getIdProfesional());
            statement.setInt(2, horario.getDiaSemana());
            statement.setTime(3, Time.valueOf(horario.getHoraInicio()));
            statement.setTime(4, Time.valueOf(horario.getHoraFin()));

            int filas = statement.executeUpdate();

            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al crear horario profesional.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public HorarioProfesional buscarPorId(int idHorario) {
        String sql = "SELECT * FROM HorarioProfesional WHERE idHorario = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idHorario);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return convertirHorario(resultSet);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar horario profesional.");
            System.err.println(e.getMessage());
        }

        return null;
    }

    public List<HorarioProfesional> listarPorProfesional(int idProfesional) {
        List<HorarioProfesional> horarios = new ArrayList<>();

        String sql = "SELECT * FROM HorarioProfesional WHERE idProfesional = ? ORDER BY diaSemana, horaInicio";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProfesional);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    horarios.add(convertirHorario(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar horarios del profesional.");
            System.err.println(e.getMessage());
        }

        return horarios;
    }

    public List<HorarioProfesional> listarActivosPorProfesional(int idProfesional) {
        List<HorarioProfesional> horarios = new ArrayList<>();

        String sql = "SELECT * FROM HorarioProfesional WHERE idProfesional = ? AND estado = 'ACTIVO' ORDER BY diaSemana, horaInicio";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProfesional);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    horarios.add(convertirHorario(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar horarios activos.");
            System.err.println(e.getMessage());
        }

        return horarios;
    }

    public List<HorarioProfesional> listarPorProfesionalYDia(int idProfesional, int diaSemana) {
        List<HorarioProfesional> horarios = new ArrayList<>();

        String sql = "SELECT * FROM HorarioProfesional WHERE idProfesional = ? AND diaSemana = ? AND estado = 'ACTIVO' ORDER BY horaInicio";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProfesional);
            statement.setInt(2, diaSemana);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    horarios.add(convertirHorario(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar horarios por dia.");
            System.err.println(e.getMessage());
        }

        return horarios;
    }

    public boolean actualizar(HorarioProfesional horario) {
        String sql = "UPDATE HorarioProfesional SET diaSemana = ?, horaInicio = ?, horaFin = ? WHERE idHorario = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, horario.getDiaSemana());
            statement.setTime(2, Time.valueOf(horario.getHoraInicio()));
            statement.setTime(3, Time.valueOf(horario.getHoraFin()));
            statement.setInt(4, horario.getIdHorario());

            int filas = statement.executeUpdate();

            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar horario profesional.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean desactivar(int idHorario) {
        String sql = "UPDATE HorarioProfesional SET estado = 'INACTIVO' WHERE idHorario = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idHorario);

            int filas = statement.executeUpdate();

            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al desactivar horario profesional.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    private HorarioProfesional convertirHorario(ResultSet resultSet) throws SQLException {
        HorarioProfesional horario = new HorarioProfesional();

        horario.setIdHorario(resultSet.getInt("idHorario"));
        horario.setIdProfesional(resultSet.getInt("idProfesional"));
        horario.setDiaSemana(resultSet.getInt("diaSemana"));
        horario.setHoraInicio(resultSet.getTime("horaInicio").toLocalTime());
        horario.setHoraFin(resultSet.getTime("horaFin").toLocalTime());
        horario.setEstado(resultSet.getString("estado"));

        return horario;
    }
}
