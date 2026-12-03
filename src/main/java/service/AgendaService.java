/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import dao.BloqueoAgendaDAO;
import dao.CitaDAO;
import dao.HorarioProfesionalDAO;
import model.BloqueoAgenda;
import model.HorarioProfesional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.sql.SQLException;

/**
 *
 * @author david
 */
public class AgendaService {

    private HorarioProfesionalDAO horarioDAO;
    private BloqueoAgendaDAO bloqueoDAO;
    private CitaDAO citaDAO;

    public AgendaService() {
        this.horarioDAO = new HorarioProfesionalDAO();
        this.bloqueoDAO = new BloqueoAgendaDAO();
        this.citaDAO = new CitaDAO();
    }

    public boolean estaDisponible(int idProfesional, LocalDate fecha,
            LocalTime horaInicio, int duracionMinutos) {

        try {
            if (fecha == null || horaInicio == null || duracionMinutos <= 0) {
                return false;
            }

            LocalTime horaFin = horaInicio.plusMinutes(duracionMinutos);

            if (fecha.isBefore(LocalDate.now())) {
                return false;
            }

            if (fecha.equals(LocalDate.now()) && horaInicio.isBefore(LocalTime.now())) {
                return false;
            }

            int diaSemana = fecha.getDayOfWeek().getValue();

            if (!estaDentroDeHorario(
                    idProfesional,
                    diaSemana,
                    horaInicio,
                    horaFin
            )) {
                return false;
            }

            if (existeBloqueo(
                    idProfesional,
                    fecha,
                    horaInicio,
                    horaFin
            )) {
                return false;
            }

            if (citaDAO.existeConflictoHorario(
                    idProfesional,
                    fecha,
                    horaInicio,
                    horaFin
            )) {
                return false;
            }

            return true;
        } catch (SQLException e) {
            System.err.println("Error al verificar disponibilidad.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    private boolean estaDentroDeHorario(int idProfesional, int diaSemana,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {

        List<HorarioProfesional> horarios
                = horarioDAO.listarPorProfesionalYDia(idProfesional, diaSemana);

        for (HorarioProfesional horario : horarios) {

            boolean inicioValido
                    = !horaInicio.isBefore(horario.getHoraInicio());

            boolean finValido
                    = !horaFin.isAfter(horario.getHoraFin());

            if (inicioValido && finValido) {
                return true;
            }
        }

        return false;
    }

    private boolean existeBloqueo(int idProfesional, LocalDate fecha,
            LocalTime horaInicio, LocalTime horaFin) throws SQLException {

        List<BloqueoAgenda> bloqueos
                = bloqueoDAO.listarPorProfesionalYFecha(
                        idProfesional,
                        fecha
                );

        for (BloqueoAgenda bloqueo : bloqueos) {

            if (bloqueo.getHoraInicio() == null
                    && bloqueo.getHoraFin() == null) {

                return true;
            }

            LocalTime bloqueoInicio = bloqueo.getHoraInicio();
            LocalTime bloqueoFin = bloqueo.getHoraFin();

            boolean haySuperposicion
                    = bloqueoInicio.isBefore(horaFin)
                    && bloqueoFin.isAfter(horaInicio);

            if (haySuperposicion) {
                return true;
            }
        }

        return false;
    }
}
