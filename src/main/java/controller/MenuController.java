package controller;

import dao.*;
import model.*;
import service.*;
import view.MenuPrincipal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import javax.swing.*;

public class MenuController {

    private final Usuario usuario;
    private final MenuPrincipal vista;
    private final PacienteDAO pacientes = new PacienteDAO();
    private final ProfesionalDAO profesionales = new ProfesionalDAO();
    private final ServicioDAO servicios = new ServicioDAO();
    private final HorarioProfesionalDAO horarios = new HorarioProfesionalDAO();
    private final BloqueoAgendaDAO bloqueos = new BloqueoAgendaDAO();
    private final CitaDAO citas = new CitaDAO();
    private final CitaService citaService = new CitaService();
    private final SesionService sesionService = new SesionService();
    private final PagoService pagoService = new PagoService();
    private final boolean recepcion;
    private final int org;

    public MenuController(Usuario usuario, Runnable salir) {
        this.usuario = usuario;
        this.org = usuario.getIdOrganizacion();
        this.recepcion = "RECEPCIONISTA".equals(usuario.getNombreRol());
        if (!recepcion && !"PSICOLOGO".equals(usuario.getNombreRol())) {
            throw new IllegalArgumentException("Rol no autorizado.");
        }
        this.vista = new MenuPrincipal(usuario.getUsername(), usuario.getNombreRol());
        vista.menu("Inicio", () -> ejecutar(this::inicio));
        vista.menu("Pacientes", () -> ejecutar(this::verPacientes));
        vista.menu("Profesionales", () -> ejecutar(this::verProfesionales));
        vista.menu("Servicios", () -> ejecutar(this::verServicios));
        if (recepcion) {
            vista.menu("Horarios", () -> ejecutar(this::verHorarios));
            vista.menu("Bloqueos", () -> ejecutar(this::verBloqueos));
        }
        vista.menu("Agenda / Citas", () -> ejecutar(this::verCitas));
        if (recepcion) {
            vista.menu("Pagos / Recibos", () -> ejecutar(this::verPagos));
            vista.menu("Reportes", () -> ejecutar(this::reportes));
        }
        vista.menu("Cerrar sesion", () -> {
            vista.dispose();
            salir.run();
        });
    }

    public void mostrar() {
        vista.setVisible(true);
        ejecutar(this::inicio);
    }

    @FunctionalInterface
    private interface Operacion {

        void ejecutar() throws Exception;
    }

    private void ejecutar(Operacion operacion) {
        try {
            operacion.ejecutar();
        } catch (Exception e) {
            vista.mensaje("No se pudo completar la operacion. " + (e instanceof IllegalArgumentException ? e.getMessage() : "Revise la consola."));
            if (!(e instanceof IllegalArgumentException)) {
                e.printStackTrace();
            }
        }
    }

    private void accion(String nombre, Operacion operacion) {
        vista.accion(nombre, () -> ejecutar(operacion));
    }

    private void resultado(boolean ok) {
        vista.mensaje(ok ? "Operacion realizada correctamente." : "No se pudo realizar la operacion. Revise los datos y la consola.");
    }

    private JTextField campo(Object valor) {
        return new JTextField(valor == null ? "" : valor.toString(), 20);
    }

    private String texto(JTextField campo) {
        return campo.getText().trim();
    }

    private String obligatorio(JTextField campo) {
        String valor = texto(campo);
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Complete los campos obligatorios.");
        }
        return valor;
    }

    private LocalDate fechaOpcional(JTextField campo) {
        return texto(campo).isEmpty() ? null : LocalDate.parse(texto(campo));
    }

    private List<Profesional> listaProfesionales() {
        return profesionales.listar().stream().filter(p -> p.getIdOrganizacion() == org).toList();
    }

    private List<Cita> listaCitas() {
        List<Profesional> lista = listaProfesionales();
        return citas.listar().stream().filter(c -> c.getIdOrganizacion() == org && (recepcion || lista.stream().anyMatch(p -> p.getIdProfesional() == c.getIdProfesional() && p.getIdUsuario() != null && p.getIdUsuario() == usuario.getIdUsuario()))).toList();
    }

    private Cita citaSeleccionada() {
        int id = vista.seleccionado();
        return listaCitas().stream().filter(c -> c.getIdCita() == id).findFirst().orElseThrow(() -> new IllegalArgumentException("Cita no disponible."));
    }

    private String nombrePaciente(int id) {
        Paciente p = pacientes.buscarPorId(id);
        return p == null || p.getIdOrganizacion() != org ? "#" + id : p.getNombres() + " " + p.getApellidos();
    }

    private void inicio() {
        vista.pantalla("Bienvenido, " + usuario.getUsername(), "Indicador", "Cantidad");
        List<Cita> lista = listaCitas();
        vista.fila("Citas de hoy", lista.stream().filter(c -> LocalDate.now().equals(c.getFecha())).count());
        vista.fila("Confirmadas", lista.stream().filter(c -> "CONFIRMADA".equals(c.getEstado())).count());
        vista.fila("En atencion", lista.stream().filter(c -> "EN_ATENCION".equals(c.getEstado())).count());
        vista.fila("Finalizadas", lista.stream().filter(c -> "FINALIZADA".equals(c.getEstado())).count());
        accion("Actualizar", this::inicio);
    }

    private void verPacientes() {
        vista.pantalla("Pacientes", "ID", "Nombres", "Apellidos", "Telefono", "Correo", "Estado");
        List<Cita> propias = recepcion ? List.of() : listaCitas();
        for (Paciente p : pacientes.listar()) {
            if (p.getIdOrganizacion() == org && (recepcion || propias.stream().anyMatch(c -> c.getIdPaciente() == p.getIdPaciente()))) {
                vista.fila(p.getIdPaciente(), p.getNombres(), p.getApellidos(), p.getTelefono(), p.getEmail(), p.getEstado());
            }
        }
        if (recepcion) {
            accion("Nuevo", () -> editarPaciente(new Paciente()));
            accion("Editar", () -> editarPaciente(pacienteSeleccionado()));
            accion("Desactivar", () -> {
                Paciente p = pacienteSeleccionado();
                if (vista.confirmar("Desactivar paciente?")) {
                    resultado(pacientes.desactivar(p.getIdPaciente()));
                    verPacientes();
                }
            });
        }
        accion("Actualizar", this::verPacientes);
    }

    private Paciente pacienteSeleccionado() {
        Paciente p = pacientes.buscarPorId(vista.seleccionado());
        if (p == null || p.getIdOrganizacion() != org) {
            throw new IllegalArgumentException("Paciente no disponible.");
        }
        return p;
    }

    private void editarPaciente(Paciente p) {
        JTextField nombres = campo(p.getNombres()), apellidos = campo(p.getApellidos()), nacimiento = campo(p.getFechaNacimiento());
        JTextField telefono = campo(p.getTelefono()), correo = campo(p.getEmail()), direccion = campo(p.getDireccion());
        JTextField contacto = campo(p.getContactoEmergencia()), emergencia = campo(p.getTelefonoEmergencia());
        if (!vista.formulario("Paciente", "Nombres *", nombres, "Apellidos *", apellidos, "Nacimiento (AAAA-MM-DD)", nacimiento, "Telefono", telefono, "Correo", correo, "Direccion", direccion, "Contacto emergencia", contacto, "Telefono emergencia", emergencia)) {
            return;
        }
        p.setIdOrganizacion(org);
        p.setNombres(obligatorio(nombres));
        p.setApellidos(obligatorio(apellidos));
        p.setFechaNacimiento(fechaOpcional(nacimiento));
        p.setTelefono(texto(telefono));
        p.setEmail(texto(correo));
        p.setDireccion(texto(direccion));
        p.setContactoEmergencia(texto(contacto));
        p.setTelefonoEmergencia(texto(emergencia));
        resultado(p.getIdPaciente() == 0 ? pacientes.crear(p) : pacientes.actualizar(p));
        verPacientes();
    }

    private void verProfesionales() {
        vista.pantalla("Profesionales", "ID", "Nombre", "Especialidad", "Colegiacion", "Estado");
        for (Profesional p : listaProfesionales()) {
            vista.fila(p.getIdProfesional(), p.getNombres() + " " + p.getApellidos(), p.getEspecialidad(), p.getNumeroColegiacion(), p.getEstado());
        }
        if (recepcion) {
            accion("Nuevo", () -> editarProfesional(new Profesional()));
            accion("Editar", () -> editarProfesional(profesionalSeleccionado()));
            accion("Desactivar", () -> {
                if (vista.confirmar("Desactivar profesional?")) {
                    resultado(profesionales.desactivar(profesionalSeleccionado().getIdProfesional()));
                    verProfesionales();
                }
            });
        }
        accion("Actualizar", this::verProfesionales);
    }

    private Profesional profesionalSeleccionado() {
        int id = vista.seleccionado();
        return listaProfesionales().stream().filter(p -> p.getIdProfesional() == id).findFirst().orElseThrow(() -> new IllegalArgumentException("Profesional no disponible."));
    }

    private void editarProfesional(Profesional p) {
        JTextField nombres = campo(p.getNombres()), apellidos = campo(p.getApellidos()), especialidad = campo(p.getEspecialidad());
        JTextField colegiacion = campo(p.getNumeroColegiacion()), telefono = campo(p.getTelefono()), correo = campo(p.getCorreo());
        if (!vista.formulario("Profesional", "Nombres *", nombres, "Apellidos *", apellidos, "Especialidad", especialidad, "Colegiacion", colegiacion, "Telefono", telefono, "Correo", correo)) {
            return;
        }
        p.setIdOrganizacion(org);
        p.setNombres(obligatorio(nombres));
        p.setApellidos(obligatorio(apellidos));
        p.setEspecialidad(texto(especialidad));
        p.setNumeroColegiacion(texto(colegiacion));
        p.setTelefono(texto(telefono));
        p.setCorreo(texto(correo));
        resultado(p.getIdProfesional() == 0 ? profesionales.crear(p) : profesionales.actualizar(p));
        verProfesionales();
    }

    private void verServicios() {
        vista.pantalla("Servicios", "ID", "Nombre", "Duracion (min)", "Precio (L)", "Estado");
        for (Servicio s : servicios.listar()) {
            if (s.getIdOrganizacion() == org) {
                vista.fila(s.getIdServicio(), s.getNombre(), s.getDuracionMinutos(), s.getPrecio(), s.getEstado());
            }
        }
        if (recepcion) {
            accion("Nuevo", () -> editarServicio(new Servicio()));
            accion("Editar", () -> editarServicio(servicioSeleccionado()));
            accion("Desactivar", () -> {
                if (vista.confirmar("Desactivar servicio?")) {
                    resultado(servicios.desactivar(servicioSeleccionado().getIdServicio()));
                    verServicios();
                }
            });
        }
        accion("Actualizar", this::verServicios);
    }

    private Servicio servicioSeleccionado() {
        Servicio s = servicios.buscarPorId(vista.seleccionado());
        if (s == null || s.getIdOrganizacion() != org) {
            throw new IllegalArgumentException("Servicio no disponible.");
        }
        return s;
    }

    private void editarServicio(Servicio s) {
        JTextField nombre = campo(s.getNombre()), descripcion = campo(s.getDescripcion());
        JTextField duracion = campo(s.getDuracionMinutos()), precio = campo(s.getPrecio());
        if (!vista.formulario("Servicio", "Nombre *", nombre, "Descripcion", descripcion, "Duracion en minutos", duracion, "Precio L", precio)) {
            return;
        }
        int minutos = Integer.parseInt(texto(duracion));
        BigDecimal monto = new BigDecimal(texto(precio));
        if (minutos <= 0 || minutos >= 1440 || monto.signum() < 0) {
            throw new IllegalArgumentException("Duracion o precio no validos.");
        }
        s.setIdOrganizacion(org);
        s.setNombre(obligatorio(nombre));
        s.setDescripcion(texto(descripcion));
        s.setDuracionMinutos(minutos);
        s.setPrecio(monto);
        resultado(s.getIdServicio() == 0 ? servicios.crear(s) : servicios.actualizar(s));
        verServicios();
    }

    private record Opcion(int id, String nombre) {

        @Override
        public String toString() {
            return nombre;
        }
    }

    private JComboBox<Opcion> comboProfesionales() {
        JComboBox<Opcion> combo = new JComboBox<>();
        for (Profesional p : listaProfesionales()) {
            if ("ACTIVO".equals(p.getEstado())) {
                combo.addItem(new Opcion(p.getIdProfesional(), p.getNombres() + " " + p.getApellidos()));
            }
        }
        return combo;
    }

    private int id(JComboBox<Opcion> combo) {
        Opcion opcion = (Opcion) combo.getSelectedItem();
        if (opcion == null) {
            throw new IllegalArgumentException("No hay opciones disponibles.");
        }
        return opcion.id();
    }

    private void verHorarios() {
        vista.pantalla("Horarios laborales", "ID", "Profesional", "Dia (1=Lunes)", "Inicio", "Fin", "Estado");
        for (Profesional p : listaProfesionales()) {
            for (HorarioProfesional h : horarios.listarPorProfesional(p.getIdProfesional())) {
                vista.fila(h.getIdHorario(), p.getNombres() + " " + p.getApellidos(), h.getDiaSemana(), h.getHoraInicio(), h.getHoraFin(), h.getEstado());
            }
        }
        accion("Nuevo horario", () -> {
            JComboBox<Opcion> profesional = comboProfesionales();
            JComboBox<String> dia = new JComboBox<>(new String[]{"Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado", "Domingo"});
            JTextField inicio = campo("08:00"), fin = campo("12:00");
            if (vista.formulario("Horario laboral", "Profesional", profesional, "Dia", dia, "Inicio HH:mm", inicio, "Fin HH:mm", fin)) {
                LocalTime a = LocalTime.parse(texto(inicio)), b = LocalTime.parse(texto(fin));
                if (!b.isAfter(a)) {
                    throw new IllegalArgumentException("Intervalo no valido.");
                }
                resultado(horarios.crear(new HorarioProfesional(id(profesional), dia.getSelectedIndex() + 1, a, b)));
                verHorarios();
            }
        });
        accion("Desactivar", () -> {
            if (vista.confirmar("Desactivar horario? Las citas existentes no se modificaran.")) {
                resultado(horarios.desactivar(vista.seleccionado()));
                verHorarios();
            }
        });
        accion("Actualizar", this::verHorarios);
    }

    private void verBloqueos() {
        vista.pantalla("Bloqueos de agenda", "ID", "Profesional", "Desde", "Hasta", "Inicio", "Fin", "Tipo", "Motivo");
        for (Profesional p : listaProfesionales()) {
            for (BloqueoAgenda b : bloqueos.listarPorProfesional(p.getIdProfesional())) {
                vista.fila(b.getIdBloqueo(), p.getNombres(), b.getFechaInicio(), b.getFechaFin(), b.getHoraInicio(), b.getHoraFin(), b.getTipo(), b.getMotivo());
            }
        }
        accion("Nuevo bloqueo", () -> {
            JComboBox<Opcion> profesional = comboProfesionales();
            JTextField desde = campo(LocalDate.now()), hasta = campo(LocalDate.now()), inicio = campo(""), fin = campo("");
            JTextField tipo = campo("REUNION"), motivo = campo("");
            if (vista.formulario("Bloqueo", "Profesional", profesional, "Desde AAAA-MM-DD", desde, "Hasta AAAA-MM-DD", hasta, "Inicio (vacio = dia entero)", inicio, "Fin (vacio = dia entero)", fin, "Tipo", tipo, "Motivo", motivo)) {
                LocalDate d = LocalDate.parse(texto(desde)), h = LocalDate.parse(texto(hasta));
                LocalTime a = texto(inicio).isEmpty() ? null : LocalTime.parse(texto(inicio));
                LocalTime b = texto(fin).isEmpty() ? null : LocalTime.parse(texto(fin));
                if (h.isBefore(d) || (a == null) != (b == null) || (a != null && !b.isAfter(a))) {
                    throw new IllegalArgumentException("Intervalo no valido.");
                }
                resultado(bloqueos.crear(new BloqueoAgenda(id(profesional), d, h, a, b, obligatorio(tipo), texto(motivo))));
                verBloqueos();
            }
        });
        accion("Eliminar bloqueo", () -> {
            if (vista.confirmar("Eliminar bloqueo seleccionado?")) {
                resultado(bloqueos.eliminar(vista.seleccionado()));
                verBloqueos();
            }
        });
        accion("Actualizar", this::verBloqueos);
    }

    private void verCitas() {
        vista.pantalla("Agenda / Citas", "ID", "Paciente", "Profesional", "Servicio", "Fecha", "Inicio", "Fin", "Estado", "Precio L");
        Map<Integer, String> nombresPacientes = new HashMap<>();
        Map<Integer, String> nombresProfesionales = new HashMap<>();
        Map<Integer, String> nombresServicios = new HashMap<>();
        for (Paciente p : pacientes.listar()) {
            if (p.getIdOrganizacion() == org) {
                nombresPacientes.put(p.getIdPaciente(), p.getNombres() + " " + p.getApellidos());
            }
        }
        for (Profesional p : listaProfesionales()) {
            nombresProfesionales.put(p.getIdProfesional(), p.getNombres() + " " + p.getApellidos());
        }
        for (Servicio s : servicios.listar()) {
            if (s.getIdOrganizacion() == org) {
                nombresServicios.put(s.getIdServicio(), s.getNombre());
            }
        }
        for (Cita c : listaCitas()) {
            vista.fila(c.getIdCita(), nombresPacientes.getOrDefault(c.getIdPaciente(), "#" + c.getIdPaciente()), nombresProfesionales.getOrDefault(c.getIdProfesional(), "#" + c.getIdProfesional()), nombresServicios.getOrDefault(c.getIdServicio(), "#" + c.getIdServicio()), c.getFecha(), c.getHoraInicio(), c.getHoraFin(), c.getEstado(), c.getPrecioPactado());
        }
        if (recepcion) {
            accion("Nueva cita", this::nuevaCita);
            accion("Cancelar", () -> {
                Cita c = citaSeleccionada();
                JTextField motivo = campo("");
                if (vista.formulario("Cancelar cita", "Motivo", motivo)) {
                    resultado(citaService.cancelarCita(c.getIdCita(), obligatorio(motivo)));
                    verCitas();
                }
            });
            accion("Reprogramar", () -> {
                Cita c = citaSeleccionada();
                if (!"CONFIRMADA".equals(c.getEstado()) && !"REPROGRAMADA".equals(c.getEstado())) {
                    throw new IllegalArgumentException("Seleccione una cita pendiente.");
                }
                JTextField fecha = campo(c.getFecha()), hora = campo(c.getHoraInicio()), motivo = campo("");
                if (vista.formulario("Reprogramar cita", "Nueva fecha AAAA-MM-DD", fecha, "Nueva hora HH:mm", hora, "Motivo", motivo)) {
                    resultado(citaService.reprogramarCita(c.getIdCita(), LocalDate.parse(texto(fecha)), LocalTime.parse(texto(hora)), obligatorio(motivo), usuario.getIdUsuario()));
                    verCitas();
                }
            });
        } else {
            accion("Iniciar atencion", () -> {
                resultado(sesionService.iniciarSesion(citaSeleccionada().getIdCita()));
                verCitas();
            });
            accion("Finalizar", this::finalizar);
            accion("No asistio", () -> {
                resultado(sesionService.marcarNoAsistio(citaSeleccionada().getIdCita()));
                verCitas();
            });
            accion("Ver sesion", () -> {
                Cita c = citaSeleccionada();
                Sesion s = new SesionDAO().buscarPorCita(c.getIdCita());
                if (s == null) {
                    vista.mensaje("No existe una sesion registrada.");
                    return;
                }
                JTextArea notas = new JTextArea("Sesion #" + s.getNumeroSesion() + "\nObservaciones: " + s.getObservaciones() + "\nRecomendaciones: " + s.getRecomendaciones() + "\nProxima fecha: " + s.getFechaProximaSugerida(), 10, 45);
                notas.setEditable(false);
                notas.setLineWrap(true);
                notas.setWrapStyleWord(true);
                JOptionPane.showMessageDialog(vista, new JScrollPane(notas));
            });
        }
        accion("Actualizar", this::verCitas);
    }

    private void nuevaCita() {
        JComboBox<Opcion> paciente = new JComboBox<>(), profesional = comboProfesionales(), servicio = new JComboBox<>();
        for (Paciente p : pacientes.listar()) {
            if (p.getIdOrganizacion() == org && "ACTIVO".equals(p.getEstado())) {
                paciente.addItem(new Opcion(p.getIdPaciente(), p.getNombres() + " " + p.getApellidos()));
            }
        }
        for (Servicio s : servicios.listarActivos()) {
            if (s.getIdOrganizacion() == org) {
                servicio.addItem(new Opcion(s.getIdServicio(), s.getNombre() + " (" + s.getDuracionMinutos() + " min)"));
            }
        }
        JTextField fecha = campo(LocalDate.now().plusDays(1)), hora = campo("09:00");
        if (vista.formulario("Nueva cita", "Paciente", paciente, "Profesional", profesional, "Servicio", servicio, "Fecha AAAA-MM-DD", fecha, "Hora HH:mm", hora)) {
            resultado(citaService.crearCita(org, id(paciente), id(profesional), id(servicio), LocalDate.parse(texto(fecha)), LocalTime.parse(texto(hora)), usuario.getIdUsuario()));
            verCitas();
        }
    }

    private void finalizar() {
        Cita c = citaSeleccionada();
        JTextArea observaciones = new JTextArea(4, 25), recomendaciones = new JTextArea(4, 25);
        JTextField proxima = campo("");
        if (vista.formulario("Finalizar sesion", "Observaciones", new JScrollPane(observaciones), "Recomendaciones", new JScrollPane(recomendaciones), "Proxima fecha AAAA-MM-DD (opcional)", proxima)) {
            resultado(sesionService.finalizarSesion(c.getIdCita(), observaciones.getText(), recomendaciones.getText(), fechaOpcional(proxima)));
            verCitas();
        }
    }

    private void verPagos() throws Exception {
        vista.pantalla("Pagos y recibos", "ID Cita", "Paciente", "Fecha", "Monto L", "Pago", "Recibo");
        for (Cita c : listaCitas()) {
            if (!"FINALIZADA".equals(c.getEstado())) {
                continue;
            }
            Pago p = pagoService.consultarPago(c.getIdCita());
            Recibo r = p == null ? null : pagoService.consultarRecibo(p.getIdPago());
            vista.fila(c.getIdCita(), nombrePaciente(c.getIdPaciente()), c.getFecha(), c.getPrecioPactado(), p == null ? "PENDIENTE" : p.getEstado(), r == null ? "" : r.getNumeroRecibo());
        }
        accion("Registrar efectivo", () -> {
            Cita c = citaSeleccionada();
            if (vista.confirmar("Registrar pago simulado de L " + c.getPrecioPactado() + "?")) {
                resultado(pagoService.registrarPago(c.getIdCita(), usuario.getIdUsuario()));
                verPagos();
            }
        });
        accion("Ver recibo", () -> {
            Cita c = citaSeleccionada();
            Pago p = pagoService.consultarPago(c.getIdCita());
            Recibo r = p == null ? null : pagoService.consultarRecibo(p.getIdPago());
            if (r == null) {
                vista.mensaje("No existe recibo.");
                return;
            }
            vista.mensaje("PS CRM - RECIBO SIMULADO\n" + r.getNumeroRecibo() + "\nPaciente: " + nombrePaciente(c.getIdPaciente()) + "\nMonto: L " + p.getMonto() + "\nMetodo: " + p.getMetodo() + "\nFecha: " + r.getFechaEmision());
        });
        accion("Actualizar", this::verPagos);
    }

    private void reportes() throws Exception {
        vista.pantalla("Reportes generales", "Indicador", "Valor");
        List<Cita> lista = listaCitas();
        vista.fila("Total citas", lista.size());
        for (String estado : new String[]{"CONFIRMADA", "REPROGRAMADA", "CANCELADA", "EN_ATENCION", "FINALIZADA", "NO_ASISTIO"}) {
            vista.fila(estado, lista.stream().filter(c -> estado.equals(c.getEstado())).count());
        }
        BigDecimal total = BigDecimal.ZERO;
        int cantidad = 0;
        for (Cita c : lista) {
            Pago p = pagoService.consultarPago(c.getIdCita());
            if (p != null && "PAGADO".equals(p.getEstado())) {
                total = total.add(p.getMonto());
                cantidad++;
            }
        }
        vista.fila("Pagos registrados", cantidad);
        vista.fila("Ingresos simulados (L)", total);
        accion("Actualizar", this::reportes);
    }
}
