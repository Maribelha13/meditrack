package ec.edu.espe.meditrack.controller;

import ec.edu.espe.meditrack.model.Appointment;
import ec.edu.espe.meditrack.service.AppointmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    // Inyección de dependencias por constructor
    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    /**
     * Endpoint para obtener todas las citas válidas de forma reactiva.
     * Cumple el requisito: NO devuelve tipos bloqueantes (como List).
     */
    @GetMapping
    public Flux<Appointment> getValidAppointments() {
        return appointmentService.getValidAppointments();
    }

    /**
     * Endpoint para obtener una cita específica por ID de forma reactiva.
     * Cumple el requisito: NO devuelve un objeto "pelado" ni usa .block().
     */
    @GetMapping("/{id}")
    public Mono<Appointment> getAppointmentById(@PathVariable String id) {
        return appointmentService.findById(id);
    }
}