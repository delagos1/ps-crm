package service;

import dao.CitaDAO;
import dao.SesionDAO;
import database.DatabaseConnection;
import model.Cita;
import model.Sesion;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class SesionService {

    private CitaDAO citaDAO;
    private SesionDAO sesionDAO;

    public SesionService() {
        this.citaDAO = new CitaDAO();
        this.sesionDAO = new SesionDAO();
    }

    public boolean iniciarSesion(int idCita) {
        Cita cita = citaDAO.buscarPorId(idCita);

        if (cita == null) {
            System.err.println("La cita no existe.");
            return false;
        }

        if (!esCitaPendiente(cita)) {
            System.err.println("La cita no puede iniciar atencion.");
            return false;
        }

        LocalDateTime inicioCita = LocalDateTime.of(cita.getFecha(), cita.getHoraInicio());

        if (inicioCita.isAfter(LocalDateTime.now())) {
            System.err.println("La cita todavia no ha comenzado.");
            return false;
        }

        return cambiarEstado(cita, "EN_ATENCION");
    }

    public boolean finalizarSesion(int idCita, String observaciones, String recomendaciones, LocalDate fechaProximaSugerida) {
        Cita cita = citaDAO.buscarPorId(idCita);

        if (cita == null) {
            System.err.println("La cita no existe.");
            return false;
        }

        if (!"EN_ATENCION".equals(cita.getEstado())) {
            System.err.println("La cita no se encuentra en atencion.");
            return false;
        }

        if (fechaProximaSugerida != null && !fechaProximaSugerida.isAfter(LocalDate.now())) {
            System.err.println("La fecha sugerida debe ser futura.");
            return false;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                boolean actualizada = citaDAO.actualizarEstado(
                        connection,
                        idCita,
                        "EN_ATENCION",
                        "FINALIZADA"
                );

                if (!actualizada) {
                    connection.rollback();
                    return false;
                }

                int numeroSesion = sesionDAO.contarSesionesPacienteServicio(
                        connection,
                        cita.getIdPaciente(),
                        cita.getIdServicio()
                ) + 1;

                Sesion sesion = new Sesion(
                        idCita,
                        numeroSesion,
                        observaciones,
                        recomendaciones,
                        fechaProximaSugerida
                );

                if (!sesionDAO.crear(connection, sesion)) {
                    connection.rollback();
                    return false;
                }

                connection.commit();

                return true;
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                System.err.println("Error al finalizar la sesion.");
                System.err.println(e.getMessage());

                return false;
            }
        } catch (SQLException e) {
            System.err.println("Error en la conexion de la sesion.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean marcarNoAsistio(int idCita) {
        Cita cita = citaDAO.buscarPorId(idCita);

        if (cita == null || !esCitaPendiente(cita)) {
            System.err.println("La cita no puede marcarse como inasistencia.");
            return false;
        }

        LocalDateTime finCita = LocalDateTime.of(cita.getFecha(), cita.getHoraFin());

        if (finCita.isAfter(LocalDateTime.now())) {
            System.err.println("El horario de la cita todavia no ha finalizado.");
            return false;
        }

        return cambiarEstado(cita, "NO_ASISTIO");
    }

    public List<Sesion> consultarHistorial(int idPaciente) throws SQLException {
        if (idPaciente <= 0) {
            return Collections.emptyList();
        }

        return sesionDAO.listarPorPaciente(idPaciente);
    }

    private boolean esCitaPendiente(Cita cita) {
        return "CONFIRMADA".equals(cita.getEstado())
                || "REPROGRAMADA".equals(cita.getEstado());
    }

    private boolean cambiarEstado(Cita cita, String estadoNuevo) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return citaDAO.actualizarEstado(
                    connection,
                    cita.getIdCita(),
                    cita.getEstado(),
                    estadoNuevo
            );
        } catch (SQLException e) {
            System.err.println("Error al cambiar estado de la cita.");
            System.err.println(e.getMessage());

            return false;
        }
    }
}
