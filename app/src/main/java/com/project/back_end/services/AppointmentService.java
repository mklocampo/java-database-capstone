package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.enums.AppointmentStatus;
import com.project.back_end.models.Appointment;
import com.project.back_end.repository.AppointmentRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class AppointmentService {
    // 1. **Add @Service Annotation**:
    // - To indicate that this class is a service layer class for handling business
    // logic.
    // - The `@Service` annotation should be added before the class declaration to
    // mark it as a Spring service component.
    // - Instruction: Add `@Service` above the class definition.

    private final AppointmentRepository appointmentRepository;
    private final DoctorService doctorService;

    // 2. **Constructor Injection for Dependencies**:
    // - The `AppointmentService` class requires several dependencies like
    // `AppointmentRepository`, `Service`, `TokenService`, `PatientRepository`, and
    // `DoctorRepository`.
    // - These dependencies should be injected through the constructor.
    // - Instruction: Ensure constructor injection is used for proper dependency
    // management in Spring.
    public AppointmentService(AppointmentRepository appointmentRepository, DoctorService doctorService) {
        this.appointmentRepository = appointmentRepository;
        this.doctorService = doctorService;
    }

    // 3. **Add @Transactional Annotation for Methods that Modify Database**:
    // - The methods that modify or update the database should be annotated with
    // `@Transactional` to ensure atomicity and consistency of the operations.
    // - Instruction: Add the `@Transactional` annotation above methods that
    // interact with the database, especially those modifying data.

    // 4. **Book Appointment Method**:
    // - Responsible for saving the new appointment to the database.
    // - If the save operation fails, it returns `0`; otherwise, it returns `1`.
    // - Instruction: Ensure that the method handles any exceptions and returns an
    // appropriate result code.
    @Transactional
    public int bookAppointment(Appointment paramAppointment) {
        if (paramAppointment == null) {
            return 0;
        }
        try {
            paramAppointment.setId(null); // Ensures insertion of a new record
            paramAppointment.setStatus(AppointmentStatus.SCHEDULED); // 0 = Scheduled
            appointmentRepository.save(paramAppointment);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    // 5. **Update Appointment Method**:
    // - This method is used to update an existing appointment based on its ID.
    // - It validates whether the patient ID matches, checks if the appointment is
    // available for updating, and ensures that the doctor is available at the
    // specified time.
    // - If the update is successful, it saves the appointment; otherwise, it
    // returns an appropriate error message.
    // - Instruction: Ensure proper validation and error handling is included for
    // appointment updates.
    @Transactional
    public Appointment updateAppointment(Appointment updatedAppointment) {
        // Input data validation (400 Bad Request)
        if (updatedAppointment == null || updatedAppointment.getId() == null
                || updatedAppointment.getPatient() == null || updatedAppointment.getPatient().getId() == null
                || updatedAppointment.getDoctor() == null || updatedAppointment.getDoctor().getId() == null
                || updatedAppointment.getAppointmentTime() == null) {
            throw new IllegalArgumentException("The appointment data, ID, patient, doctor, and time cannot be null.");
        }

        // Search for the existing appointment (404 Not Found)
        Appointment existingAppointment = appointmentRepository.findById(updatedAppointment.getId())
                .orElseThrow(() -> new EntityNotFoundException("The appointment with the specified ID was not found."));

        // Verify that the patient is the person to whom the appointment belongs (403
        // Forbidden)
        Long existingPatientId = existingAppointment.getPatient().getId();
        Long incomingPatientId = updatedAppointment.getPatient().getId();
        if (!existingPatientId.equals(incomingPatientId)) {
            throw new SecurityException("The patient ID does not match the appointment owner.");
        }

        // Verify that the appointment is still pending (status == 0) (400 Bad Request)
        if (existingAppointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "The appointment has already been completed or cancelled and cannot be modified.");
        }

        // Check the doctor's availability for the new date/time (409 Conflict)
        Long doctorId = updatedAppointment.getDoctor().getId();
        LocalDateTime newTime = updatedAppointment.getAppointmentTime();

        boolean isSameSlot = existingAppointment.getDoctor().getId().equals(doctorId)
                && existingAppointment.getAppointmentTime().equals(newTime);

        if (!isSameSlot) {
            List<String> availableSlots = doctorService.getDoctorAvailability(doctorId, newTime.toLocalDate());
            String requestedTime = newTime.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));

            boolean isAvailable = availableSlots.stream()
                    .anyMatch(slot -> slot.split("-")[0].trim().equals(requestedTime));

            if (!isAvailable) {
                throw new IllegalStateException("The doctor is not available at the selected date and time.");
            }
        }

        // Update and save
        existingAppointment.setDoctor(updatedAppointment.getDoctor());
        existingAppointment.setPatient(updatedAppointment.getPatient());
        existingAppointment.setAppointmentTime(newTime);
        existingAppointment.setStatus(updatedAppointment.getStatus());

        return appointmentRepository.save(existingAppointment);
    }

    // 6. **Cancel Appointment Method**:
    // - This method cancels an appointment by deleting it from the database.
    // - It ensures the patient who owns the appointment is trying to cancel it and
    // handles possible errors.
    // - Instruction: Make sure that the method checks for the patient ID match
    // before deleting the appointment.
    @Transactional
    public void cancelAppointment(Long appointmentId, Long patientId) {
        if (appointmentId == null || patientId == null) {
            throw new IllegalArgumentException("The appointment ID and the patient ID are mandatory.");
        }

        Optional<Appointment> appointmentOptional = appointmentRepository.findById(appointmentId);
        if (appointmentOptional.isEmpty()) {
            throw new EntityNotFoundException("The appointment with the specified ID was not found.");
        }

        Appointment appointment = appointmentOptional.get();
        Long ownerPatientId = appointment.getPatient().getId();
        if (!ownerPatientId.equals(patientId)) {
            throw new SecurityException(
                    "You do not have permission to cancel this appointment: the patient ID does not match.");
        }

        appointmentRepository.delete(appointment);
    }

    // 7. **Get Appointments Method**:
    // - This method retrieves a list of appointments for a specific doctor on a
    // particular day, optionally filtered by the patient's name.
    // - It uses `@Transactional` to ensure that database operations are consistent
    // and handled in a single transaction.
    // - Instruction: Ensure the correct use of transaction boundaries, especially
    // when querying the database for appointments.
    public List<Appointment> getAppointments(Long doctorId, LocalDate date, String patientName) {
        if (doctorId == null || date == null) {
            return Collections.emptyList();
        }
        try {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
            boolean hasPatientFilter = patientName != null && !patientName.trim().isEmpty()
                    && !"null".equalsIgnoreCase(patientName.trim());
            if (hasPatientFilter) {
                return appointmentRepository
                        .findByDoctorIdAndAppointmentTimeBetweenAndPatientNameContainingIgnoreCase(
                                doctorId, startOfDay, endOfDay, patientName.trim());
            } else {
                return appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);
            }
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    // 8. **Change Status Method**:
    // - This method updates the status of an appointment by changing its value in
    // the database.
    // - It should be annotated with `@Transactional` to ensure the operation is
    // executed in a single transaction.
    // - Instruction: Add `@Transactional` before this method to ensure atomicity
    // when updating appointment status.
    @Transactional
    public void changeStatus(int status, Long id) {
        if (id == null) {
            throw new IllegalArgumentException("The appointment ID cannot be null.");
        }

        AppointmentStatus newStatus = AppointmentStatus.fromCode(status);

        Optional<Appointment> appointmentOptional = appointmentRepository.findById(id);
        if (appointmentOptional.isEmpty()) {
            throw new EntityNotFoundException("The appointment with the specified ID was not found.");
        }

        Appointment appointment = appointmentOptional.get();
        appointment.setStatus(newStatus);
        appointmentRepository.save(appointment);
    }

}
