package com.project.back_end.services;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.exceptions.InvalidCredentialsException;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Patient;
import com.project.back_end.repository.AppointmentRepository;
import com.project.back_end.repository.PatientRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class PatientService {
    // 1. **Add @Service Annotation**:
    // - The `@Service` annotation is used to mark this class as a Spring service
    // component.
    // - It will be managed by Spring's container and used for business logic
    // related to patients and appointments.
    // - Instruction: Ensure that the `@Service` annotation is applied above the
    // class declaration.

    // 2. **Constructor Injection for Dependencies**:
    // - The `PatientService` class has dependencies on `PatientRepository`,
    // `AppointmentRepository`, and `TokenService`.
    // - These dependencies are injected via the constructor to maintain good
    // practices of dependency injection and testing.
    // - Instruction: Ensure constructor injection is used for all the required
    // dependencies.
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public PatientService(PatientRepository patientRepository,
            AppointmentRepository appointmentRepository,
            TokenService tokenService) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    // 3. **createPatient Method**:
    // - Creates a new patient in the database. It saves the patient object using
    // the `PatientRepository`.
    // - If the patient is successfully saved, the method returns `1`; otherwise, it
    // logs the error and returns `0`.
    // - Instruction: Ensure that error handling is done properly and exceptions are
    // caught and logged appropriately.
    @Transactional
    public int createPatient(Patient patient) {
        try {
            patientRepository.save(patient);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    // 4. **getPatientAppointment Method**:
    // - Retrieves a list of appointments for a specific patient, based on their ID.
    // - The appointments are then converted into `AppointmentDTO` objects for
    // easier consumption by the API client.
    // - This method is marked as `@Transactional` to ensure database consistency
    // during the transaction.
    // - Instruction: Ensure that appointment data is properly converted into DTOs
    // and the method handles errors gracefully.
    public List<AppointmentDTO> getPatientAppointment(Long patientId) {
        try {
            List<Appointment> appointments = appointmentRepository.findByPatientId(patientId);
            return appointments.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private AppointmentDTO convertToDTO(Appointment appointment) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(appointment.getId());
        dto.setStatus(appointment.getStatus().getCode());

        // Mapping of date, time, and derived fields (appointmentDate, appointmentTimeOnly, endTime)
        if (appointment.getAppointmentTime() != null) {
            dto.setAppointmentTime(appointment.getAppointmentTime());
            dto.setAppointmentDate(appointment.getAppointmentTime().toLocalDate());
            dto.setAppointmentTimeOnly(appointment.getAppointmentTime().toLocalTime());
            dto.setendTime(appointment.getAppointmentTime().plusHours(1));
        }

        // Doctor Data Mapping
        if (appointment.getDoctor() != null) {
            dto.setDoctorId(appointment.getDoctor().getId());
            dto.setDoctorName(appointment.getDoctor().getName());
        }

        // Patient Data Mapping
        if (appointment.getPatient() != null) {
            dto.setPatientId(appointment.getPatient().getId());
            dto.setPatientName(appointment.getPatient().getName());
            dto.setpatientEmail(appointment.getPatient().getEmail());
            dto.setPatientPhone(appointment.getPatient().getPhone());
            dto.setPatientAddress(appointment.getPatient().getAddress());
        }

        return dto;
    }

    // 5. **filterByCondition Method**:
    // - Filters appointments for a patient based on the condition (e.g., "past" or
    // "future").
    // - Retrieves appointments with a specific status (0 for future, 1 for past)
    // for the patient.
    // - Converts the appointments into `AppointmentDTO` and returns them in the
    // response.
    // - Instruction: Ensure the method correctly handles "past" and "future"
    // conditions, and that invalid conditions are caught and returned as errors.
    public List<AppointmentDTO> filterByCondition(String condition, Long patientId) {
        if (condition == null || condition.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "The condition cannot be empty. Allowed values: 'past' or 'future'.");
        }

        int status;
        if ("future".equalsIgnoreCase(condition.trim())) {
            status = 0;
        } else if ("past".equalsIgnoreCase(condition.trim())) {
            status = 1;
        } else {
            throw new IllegalArgumentException("Tnvalid condition: '" + condition + "'. Use 'past' o 'future'.");
        }

        List<Appointment> appointments = appointmentRepository
                .findByPatient_IdAndStatusOrderByAppointmentTimeAsc(patientId, status);

        return appointments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 6. **filterByDoctor Method**:
    // - Filters appointments for a patient based on the doctor's name.
    // - It retrieves appointments where the doctor’s name matches the given value,
    // and the patient ID matches the provided ID.
    // - Instruction: Ensure that the method correctly filters by doctor's name and
    // patient ID and handles any errors or invalid cases.
    public List<AppointmentDTO> filterByDoctor(String name, Long patientId) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("The doctor's name cannot be empty.");
        }
        if (patientId == null) {
            throw new IllegalArgumentException("The patient ID is required.");
        }

        List<Appointment> appointments = appointmentRepository
                .filterByDoctorNameAndPatientId(name.trim(), patientId);

        return appointments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 7. **filterByDoctorAndCondition Method**:
    // - Filters appointments based on both the doctor's name and the condition
    // (past or future) for a specific patient.
    // - This method combines filtering by doctor name and appointment status (past
    // or future).
    // - Converts the appointments into `AppointmentDTO` objects and returns them in
    // the response.
    // - Instruction: Ensure that the filter handles both doctor name and condition
    // properly, and catches errors for invalid input.
    public List<AppointmentDTO> filterByDoctorAndCondition(String condition, String name, long patientId) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("The doctor's name cannot be empty.");
        }

        // Validar que la condición no sea nula o vacía
        if (condition == null || condition.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "The condition cannot be empty. Allowed values: 'past' or 'future'.");
        }

        // Map the condition to a numerical state (0 = future, 1 = past)
        int status;
        if ("future".equalsIgnoreCase(condition.trim())) {
            status = 0;
        } else if ("past".equalsIgnoreCase(condition.trim())) {
            status = 1;
        } else {
            throw new IllegalArgumentException("Invalid condition: '" + condition + "'. Use 'past' o 'future'.");
        }

        // View appointments by combining doctor, patient, and status
        List<Appointment> appointments = appointmentRepository
                .filterByDoctorNameAndPatientIdAndStatus(name.trim(), patientId, status);

        // Convert Appointment entities into AppointmentDTOs and return the list
        return appointments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 8. **getPatientDetails Method**:
    // - Retrieves patient details using the `tokenService` to extract the patient's
    // email from the provided token.
    // - Once the email is extracted, it fetches the corresponding patient from the
    // `patientRepository`.
    // - It returns the patient's information in the response body.
    // - Instruction: Make sure that the token extraction process works correctly
    // and patient details are fetched properly based on the extracted email.
    public Patient getPatientDetails(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("The token is required.");
        }

        String email = tokenService.extractEmail(token);
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidCredentialsException("Invalid or expired token.");
        }

        Patient patient = patientRepository.findByEmail(email);
        if (patient == null) {
            throw new EntityNotFoundException("Patient not found.");
        }

        return patient;
    }

    // 9. **Handling Exceptions and Errors**:
    // - The service methods handle exceptions using try-catch blocks and log any
    // issues that occur. If an error occurs during database operations, the service
    // responds with appropriate HTTP status codes (e.g., `500 Internal Server
    // Error`).
    // - Instruction: Ensure that error handling is consistent across the service,
    // with proper logging and meaningful error messages returned to the client.

    // 10. **Use of DTOs (Data Transfer Objects)**:
    // - The service uses `AppointmentDTO` to transfer appointment-related data
    // between layers. This ensures that sensitive or unnecessary data (e.g.,
    // password or private patient information) is not exposed in the response.
    // - Instruction: Ensure that DTOs are used appropriately to limit the exposure
    // of internal data and only send the relevant fields to the client.

}
