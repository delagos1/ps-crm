/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.github.delagos1.pscrm.ps.crm;

import dao.PacienteDAO;
import dao.ServicioDAO;
import dao.ProfesionalDAO;
import dao.HorarioProfesionalDAO;
import dao.BloqueoAgendaDAO;
import dao.CitaDAO;
import model.Paciente;
import model.Servicio;
import model.Profesional;
import model.BloqueoAgenda;
import model.HorarioProfesional;
import model.Cita;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import service.AgendaService;
import service.CitaService;

/**
 *
 * @author david
 */
public class PSCRM {

    public static void main(String[] args) {

        CitaService citaService = new CitaService();

        boolean resultado = citaService.crearCita(1, 1, 2, 2, LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 1);

        System.out.println("Resultado: " + resultado);
    }
}
