package ec.edu.espe.meditrack.service;

import ec.edu.espe.meditrack.model.Appointment;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class AppointmentService {

    // Simulación de datos en memoria (3 citas válidas y 2 inválidas)
    private final List<Appointment> appointmentsData = Arrays.asList(
            // Válida 1
            new Appointment("A1", "Carlos Pérez", "cardiología", 45.0, List.of("carlos@gmail.com")),
            // Inválida 1: costUsd = 0.0 (violación de regla de negocio)
            new Appointment("A2", "Ana Gómez", "pediatría", 0.0, List.of("ana@gmail.com")),
            // Válida 2
            new Appointment("A3", "Luis Ortiz", "neurología", 60.0, List.of("luis@gmail.com")),
            // Inválida 2: notifyEmails vacía (violación de regla de negocio)
            new Appointment("A4", "María Silva", "dermatología", 35.0, Collections.emptyList()),
            // Válida 3
            new Appointment("A5", "Jorge Vega", "medicina general", 25.0, List.of("jorge@gmail.com"))
    );

    /**
     * Retorna únicamente las citas válidas transformadas reactivamente.
     */
    public Flux<Appointment> getValidAppointments() {
        return Flux.fromIterable(appointmentsData)
                // JUSTIFICACIÓN OPERADOR 1 (filter):
                // Permite filtrar el flujo asíncrono para dejar pasar únicamente las citas válidas
                // (costUsd > 0 y notifyEmails no vacía), descartando elementos inválidos sin bloquear.
                .filter(a -> a.getCostUsd() > 0 && a.getNotifyEmails() != null && !a.getNotifyEmails().isEmpty())

                // JUSTIFICACIÓN OPERADOR 2 (map):
                // Transforma cada elemento que pasa el filtro, convirtiendo la especialidad
                // médica a mayúsculas para mantener consistencia en la respuesta de la API.
                .map(a -> new Appointment(
                        a.getId(),
                        a.getPatientName(),
                        a.getSpecialty().toUpperCase(),
                        a.getCostUsd(),
                        a.getNotifyEmails()
                ))

                // JUSTIFICACIÓN OPERADOR 3 (defaultIfEmpty):
                // Emite una cita genérica predeterminada en caso de que el flujo filtrado quede completamente vacío.
                .defaultIfEmpty(new Appointment("DEF-0", "Paciente Genérico", "GENERAL", 10.0, List.of("contacto@salud.gob.ec")));
    }

    /**
     * Busca una cita por su identificador único dentro del flujo reactivo.
     */
    public Mono<Appointment> findById(String id) {
        return Flux.fromIterable(appointmentsData)
                .filter(a -> a.getId().equalsIgnoreCase(id))
                .next() // Convierte la coincidencia en un Mono<Appointment>

                // JUSTIFICACIÓN OPERADOR (switchIfEmpty):
                // Si la cita no se encuentra (Mono vacío), conmuta reactivamente a un error con Mono.error,
                // evitando completamente llamadas bloqueantes como .block() o condicionales sobre valores nulos.
                .switchIfEmpty(Mono.error(new IllegalArgumentException("No se encontró la cita médica con ID: " + id)));
    }
}