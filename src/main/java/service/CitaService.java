/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import dao.CitaDAO;
import dao.PacienteDAO;
import dao.ProfesionalDAO;
import dao.ServicioDAO;
import model.Cita;
import model.Paciente;
import model.Profesional;
import model.Servicio;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author david
 */
public class CitaService {

    private CitaDAO citaDAO;
    private PacienteDAO pacienteDAO;
    private ProfesionalDAO profesionalDAO;
    private ServicioDAO servicioDAO;
    private AgendaService agendaService;

    public CitaService() {
        this.citaDAO = new CitaDAO();
        this.pacienteDAO = new PacienteDAO();
        this.profesionalDAO = new ProfesionalDAO();
        this.servicioDAO = new ServicioDAO();
        this.agendaService = new AgendaService();
    }

    public boolean crearCita(int idOrganizacion, int idPaciente, int idProfesional,
            int idServicio, LocalDate fecha, LocalTime horaInicio, int idUsuarioCreacion) {

        if (idOrganizacion <= 0 || idPaciente <= 0 || idProfesional <= 0
                || idServicio <= 0 || idUsuarioCreacion <= 0) {
            System.err.println("Los identificadores proporcionados no son validos.");
            return false;
        }

        if (fecha == null || horaInicio == null) {
            System.err.println("La fecha y la hora son obligatorias.");
            return false;
        }

        Paciente paciente = pacienteDAO.buscarPorId(idPaciente);

        if (paciente == null) {
            System.err.println("El paciente no existe.");
            return false;
        }

        if (!"ACTIVO".equals(paciente.getEstado())) {
            System.err.println("El paciente se encuentra inactivo.");
            return false;
        }

        Profesional profesional = profesionalDAO.buscarPorId(idProfesional);

        if (profesional == null) {
            System.err.println("El profesional no existe.");
            return false;
        }

        if (!"ACTIVO".equals(profesional.getEstado())) {
            System.err.println("El profesional se encuentra inactivo.");
            return false;
        }

        Servicio servicio = servicioDAO.buscarPorId(idServicio);

        if (servicio == null) {
            System.err.println("El servicio no existe.");
            return false;
        }

        if (!"ACTIVO".equals(servicio.getEstado())) {
            System.err.println("El servicio se encuentra inactivo.");
            return false;
        }

        if (paciente.getIdOrganizacion() != idOrganizacion
                || profesional.getIdOrganizacion() != idOrganizacion
                || servicio.getIdOrganizacion() != idOrganizacion) {

            System.err.println("Los datos seleccionados no pertenecen a la misma organizacion.");
            return false;
        }

        int duracionMinutos = servicio.getDuracionMinutos();

        if (duracionMinutos <= 0) {
            System.err.println("La duracion del servicio no es valida.");
            return false;
        }

        LocalTime horaFin = horaInicio.plusMinutes(duracionMinutos);

        if (!horaFin.isAfter(horaInicio)) {
            System.err.println("La cita no puede extenderse al siguiente dia.");
            return false;
        }

        boolean disponible = agendaService.estaDisponible(
                idProfesional,
                fecha,
                horaInicio,
                duracionMinutos
        );

        if (!disponible) {
            System.err.println("El horario seleccionado no se encuentra disponible.");
            return false;
        }

        Cita cita = new Cita(
                idOrganizacion,
                idPaciente,
                idProfesional,
                idServicio,
                fecha,
                horaInicio,
                horaFin,
                duracionMinutos,
                servicio.getPrecio(),
                idUsuarioCreacion
        );

        return citaDAO.crear(cita);
    }

    public boolean cancelarCita(int idCita, String motivoCancelacion) {
        if (idCita <= 0) {
            System.err.println("El identificador de la cita no es valido.");
            return false;
        }

        Cita cita = citaDAO.buscarPorId(idCita);

        if (cita == null) {
            System.err.println("La cita no existe.");
            return false;
        }

        if (!"CONFIRMADA".equals(cita.getEstado())) {
            System.err.println("Solo se pueden cancelar citas confirmadas.");
            return false;
        }

        return citaDAO.cancelar(idCita, motivoCancelacion);
    }
}
