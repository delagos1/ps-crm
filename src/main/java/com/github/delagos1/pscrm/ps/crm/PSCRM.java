/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.github.delagos1.pscrm.ps.crm;

import dao.PacienteDAO;
import database.DatabaseConnection;
import model.Paciente;
import java.time.LocalDate;

/**
 *
 * @author david
 */
public class PSCRM {

    public static void main(String[] args) {

        System.out.println("=== Iniciando PS CRM ===");

        PacienteDAO pacienteDAO =new PacienteDAO();
        
        for(Paciente paciente : pacienteDAO.listar()) {
            System.out.println(paciente);
        }
        
        DatabaseConnection.closeConnection();
    }
}
