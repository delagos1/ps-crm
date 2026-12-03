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

        boolean cancelada = citaService.cancelarCita(
                2,
                "Paciente solicito cancelar la cita."
        );

        System.out.println(
                cancelada
                        ? "Cita cancelada correctamente."
                        : "No se pudo cancelar la cita."
        );
    }
}
