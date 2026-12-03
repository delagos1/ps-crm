package test;

import service.CitaService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class PruebaConcurrencia {

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch preparados = new CountDownLatch(2);
        CountDownLatch inicio = new CountDownLatch(1);

        try {
            Future<Boolean> reserva1 = executor.submit(() -> {
                CitaService citaService = new CitaService();

                preparados.countDown();
                inicio.await();

                boolean resultado = citaService.crearCita(1, 1, 2, 2,
                        LocalDate.of(2026, 12, 14), LocalTime.of(14, 0), 1);

                System.out.println(Thread.currentThread().getName() + " - Reserva 1: " + resultado);

                return resultado;
            });

            Future<Boolean> reserva2 = executor.submit(() -> {
                CitaService citaService = new CitaService();

                preparados.countDown();
                inicio.await();

                boolean resultado = citaService.crearCita(1, 1, 2, 2,
                        LocalDate.of(2026, 12, 14), LocalTime.of(14, 0), 1);

                System.out.println(Thread.currentThread().getName() + " - Reserva 2: " + resultado);

                return resultado;
            });

            preparados.await(10, TimeUnit.SECONDS);

            System.out.println("=== Iniciando prueba de concurrencia ===");

            inicio.countDown();

            boolean resultado1 = reserva1.get(60, TimeUnit.SECONDS);
            boolean resultado2 = reserva2.get(60, TimeUnit.SECONDS);

            System.out.println("=== Resultados ===");
            System.out.println("Reserva 1: " + resultado1);
            System.out.println("Reserva 2: " + resultado2);

            if (resultado1 != resultado2) {
                System.out.println("Prueba de concurrencia exitosa.");
            } else {
                System.err.println("Prueba de concurrencia fallida.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Prueba interrumpida.");
        } catch (Exception e) {
            System.err.println("Error durante la prueba de concurrencia.");
            System.err.println(e.getMessage());
        } finally {
            executor.shutdownNow();
        }
    }
}
