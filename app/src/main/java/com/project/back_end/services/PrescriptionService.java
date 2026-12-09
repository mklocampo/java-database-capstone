package com.project.back_end.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.models.Prescription;
import com.project.back_end.repository.PrescriptionRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class PrescriptionService {

    // 1. **Add @Service Annotation**:
    // - The `@Service` annotation marks this class as a Spring service component,
    // allowing Spring's container to manage it.
    // - This class contains the business logic related to managing prescriptions in
    // the healthcare system.
    // - Instruction: Ensure the `@Service` annotation is applied to mark this class
    // as a Spring-managed service.

    // 2. **Constructor Injection for Dependencies**:
    // - The `PrescriptionService` class depends on the `PrescriptionRepository` to
    // interact with the database.
    // - It is injected through the constructor, ensuring proper dependency
    // management and enabling testing.
    // - Instruction: Constructor injection is a good practice, ensuring that all
    // necessary dependencies are available at the time of service initialization.
    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    // 3. **savePrescription Method**:
    // - This method saves a new prescription to the database.
    // - Before saving, it checks if a prescription already exists for the same
    // appointment (using the appointment ID).
    // - If a prescription exists, it returns a `400 Bad Request` with a message
    // stating the prescription already exists.
    // - If no prescription exists, it saves the new prescription and returns a `201
    // Created` status with a success message.
    // - Instruction: Handle errors by providing appropriate status codes and
    // messages, ensuring that multiple prescriptions for the same appointment are
    // not saved.
    @Transactional
    public Prescription savePrescription(Prescription prescription) {
        if (prescription == null || prescription.getAppointmentId() == null) {
            throw new IllegalArgumentException("Prescription and appointment ID must not be null.");
        }

        List<Prescription> existingPrescriptions =
                prescriptionRepository.findByAppointmentId(prescription.getAppointmentId());

        if (!existingPrescriptions.isEmpty()) {
            throw new IllegalStateException("A prescription already exists for this appointment.");
        }

        return prescriptionRepository.save(prescription);
    }

    // 4. **getPrescription Method**:
    // - Retrieves a prescription associated with a specific appointment based on
    // the `appointmentId`.
    // - If a prescription is found, it returns it within a map wrapped in a `200
    // OK` status.
    // - If there is an error while fetching the prescription, it logs the error and
    // returns a `500 Internal Server Error` status with an error message.
    // - Instruction: Ensure that this method handles edge cases, such as no
    // prescriptions found for the given appointment, by returning meaningful
    // responses.
    public List<Prescription> getPrescription(Long appointmentId) {
        if (appointmentId == null) {
            throw new IllegalArgumentException("Appointment ID must not be null.");
        }

        List<Prescription> prescriptions = prescriptionRepository.findByAppointmentId(appointmentId);

        if (prescriptions.isEmpty()) {
            throw new EntityNotFoundException("No prescription found for appointment ID: " + appointmentId);
        }

        return prescriptions;
    }

    // 5. **Exception Handling and Error Responses**:
    // - Both methods (`savePrescription` and `getPrescription`) contain try-catch
    // blocks to handle exceptions that may occur during database interaction.
    // - If an error occurs, the method logs the error and returns an HTTP `500
    // Internal Server Error` response with a corresponding error message.
    // - Instruction: Ensure that all potential exceptions are handled properly, and
    // meaningful responses are returned to the client.

}
