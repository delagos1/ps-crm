package test;

import service.SesionService;
import model.Sesion;
import java.sql.SQLException;
import java.time.LocalDate;

public class PruebaSesion {

    public static void main(String[] args) {
        SesionService sesionService = new SesionService();

        int idCita = 1; // Reemplazar por el ID de la cita historica.
        int idPaciente = 1;

        System.out.println("=== Prueba de sesion ===");

        boolean iniciada = sesionService.iniciarSesion(idCita);

        System.out.println("Sesion iniciada: " + iniciada);

        if (!iniciada) {
            return;
        }

        boolean finalizada = sesionService.finalizarSesion(
                idCita,
                "Observaciones ficticias de prueba.",
                "Continuar con el plan de atencion.",
                LocalDate.now().plusDays(7)
        );

        System.out.println("Sesion finalizada: " + finalizada);

        if (!finalizada) {
            return;
        }

        try {
            System.out.println("=== Historial de sesiones ===");

            for (Sesion sesion : sesionService.consultarHistorial(idPaciente)) {
                System.out.println(sesion);
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar historial.");
            System.err.println(e.getMessage());
        }
    }
}
