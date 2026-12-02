/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.github.delagos1.pscrm.ps.crm;

import dao.PacienteDAO;
import dao.ServicioDAO;
import dao.ProfesionalDAO;
import model.Paciente;
import model.Servicio;
import model.Profesional;
import java.time.LocalDate;

/**
 *
 * @author david
 */
public class PSCRM {

    public static void main(String[] args) {

        System.out.println("=== Iniciando PS CRM ===");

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
    }
}
