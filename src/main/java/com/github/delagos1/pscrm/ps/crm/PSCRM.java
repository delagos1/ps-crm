/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.github.delagos1.pscrm.ps.crm;

import dao.PacienteDAO;
import dao.ServicioDAO;
import dao.ProfesionalDAO;
import dao.HorarioProfesionalDAO;
import dao.BloqueoAgendaDAO;
import model.Paciente;
import model.Servicio;
import model.Profesional;
import model.BloqueoAgenda;
import model.HorarioProfesional;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author david
 */
public class PSCRM {

    public static void main(String[] args) {

        System.out.println("=== Iniciando PS CRM ===");
        /*
        // Paciente
        PacienteDAO pacienteDAO = new PacienteDAO();

        for (Paciente paciente : pacienteDAO.listar()) {
            System.out.println(paciente);
        }

        // Servicio
        ServicioDAO servicioDAO = new ServicioDAO();
        System.out.println("\n=== Servicios ===");

        for (Servicio servicio : servicioDAO.listar()) {
            System.out.println(servicio);
        }

        // Profesional
        ProfesionalDAO profesionalDAO = new ProfesionalDAO();
        // Profesional profesional = new Profesional(1, null, "Maria Jose", "Funes", "PSI-001", "Psicologia Clinica", "9999-1234", "mjfunes@clinical.local");
        // boolean creado = profesionalDAO.crear(profesional);

        // System.out.println(creado ? "Profesional creado." : "Error al crear profesional.");
        for (Profesional p : profesionalDAO.listarActivos()) {
            System.out.println(p);
        }
         */

        HorarioProfesionalDAO horarioDAO = new HorarioProfesionalDAO();

        //HorarioProfesional horarioManana = new HorarioProfesional(2, 1, LocalTime.of(8, 0), LocalTime.of(12, 0));
        //HorarioProfesional horarioTarde = new HorarioProfesional(2, 1, LocalTime.of(13, 0), LocalTime.of(17, 0));
        //horarioDAO.crear(horarioManana);
        //horarioDAO.crear(horarioTarde);
        for (HorarioProfesional horario : horarioDAO.listarPorProfesionalYDia(2, 1)) {
            System.out.println(horario);
        }

        // Bloqueo Agenda
        BloqueoAgendaDAO bloqueoDAO = new BloqueoAgendaDAO();

        BloqueoAgenda bloqueo = new BloqueoAgenda(
                2,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 10),
                LocalTime.of(14, 0),
                LocalTime.of(16, 0),
                "REUNION",
                "Reunion administrativa"
        );

        boolean creado = bloqueoDAO.crear(bloqueo);

        System.out.println(
                creado
                        ? "Bloqueo creado correctamente."
                        : "No se pudo crear el bloqueo."
        );
    }
}
