package ec.edu.espe.meditrack.service;

import ec.edu.espe.meditrack.model.Appointment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

class AppointmentServiceTest {

    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        appointmentService = new AppointmentService();
    }

    @Test
    @DisplayName("Debe retornar únicamente las citas válidas procesadas")
    void getValidAppointments_ShouldReturnOnlyValidAppointments() {
        StepVerifier.create(appointmentService.getValidAppointments())
                .expectNextMatches(app -> app.getId().equalsIgnoreCase("A1")
                        && app.getCostUsd() > 0
                        && !app.getNotifyEmails().isEmpty())
                .expectNextMatches(app -> app.getId().equalsIgnoreCase("A3")
                        && app.getCostUsd() > 0
                        && !app.getNotifyEmails().isEmpty())
                .expectNextMatches(app -> app.getId().equalsIgnoreCase("A5")
                        && app.getCostUsd() > 0
                        && !app.getNotifyEmails().isEmpty())
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe retornar la cita por ID si existe")
    void findById_WhenExists_ShouldReturnAppointment() {
        StepVerifier.create(appointmentService.findById("A1"))
                .expectNextMatches(app -> app.getId().equalsIgnoreCase("A1")
                        && app.getPatientName().equalsIgnoreCase("Carlos Pérez"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe emitir error cuando el ID no existe")
    void findById_WhenNotExists_ShouldReturnError() {
        StepVerifier.create(appointmentService.findById("A999"))
                .expectError(IllegalArgumentException.class)
                .verify();
    }
}