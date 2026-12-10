package com.project.back_end.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.back_end.exceptions.InvalidCredentialsException;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.DoctorService;
import com.project.back_end.services.ManageService;
import com.project.back_end.services.PatientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("${api.path}appointments")
public class AppointmentController {

    // 1. Set Up the Controller Class:
    // - Annotate the class with `@RestController` to define it as a REST API
    // controller.
    // - Use `@RequestMapping("/appointments")` to set a base path for all
    // appointment-related endpoints.
    // - This centralizes all routes that deal with booking, updating, retrieving,
    // and canceling appointments.

    // 2. Autowire Dependencies:
    // - Inject `AppointmentService` for handling the business logic specific to
    // appointments.
    // - Inject the general `Service` class, which provides shared functionality
    // like token validation and appointment checks.

    private final ManageService manageService;
    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentController(ManageService manageService
        ,AppointmentService appointmentService
            , PatientService patientService,
            DoctorService doctorService) {
        this.manageService = manageService;
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    // 3. Define the `getAppointments` Method:
    // - Handles HTTP GET requests to fetch appointments based on date and patient
    // name.
    // - Takes the appointment date, patient name, and token as path variables.
    // - First validates the token for role `"doctor"` using the `Service`.
    // - If the token is valid, returns appointments for the given patient on the
    // specified date.
    // - If the token is invalid or expired, responds with the appropriate message
    // and status code.
    @GetMapping("/{date}/{patientName}/{token}")
    public ResponseEntity<List<Appointment>> getAppointments(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PathVariable String patientName,
            @PathVariable String token) {

        if (!manageService.validateToken(token, "doctor")) {
            throw new InvalidCredentialsException("Invalid or expired doctor token");
        }

        Doctor doctor = doctorService.getDoctorByToken(token);
        List<Appointment> appointments = appointmentService.getAppointments(doctor.getId(), date, patientName);
        return ResponseEntity.ok(appointments);
    }

    // 4. Define the `bookAppointment` Method:
    // - Handles HTTP POST requests to create a new appointment.
    // - Accepts a validated `Appointment` object in the request body and a token as
    // a path variable.
    // - Validates the token for the `"patient"` role.
    // - Uses service logic to validate the appointment data (e.g., check for doctor
    // availability and time conflicts).
    // - Returns success if booked, or appropriate error messages if the doctor ID
    // is invalid or the slot is already taken.
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> bookAppointment(
            @Valid @RequestBody Appointment appointment,
            @PathVariable String token) {

        if (!manageService.validateToken(token, "patient")) {
            throw new InvalidCredentialsException("Invalid or expired patient token");
        }

        int validationStatus = manageService.validateAppointment(appointment);
        if (validationStatus == -1) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Doctor not found."));
        }
        if (validationStatus == 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "The selected time slot is not available."));
        }

       int result = appointmentService.bookAppointment(appointment);
        if (result == 0) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "An error occurred while booking the appointment."));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Appointment booked successfully."));
    }

    // 5. Define the `updateAppointment` Method:
    // - Handles HTTP PUT requests to modify an existing appointment.
    // - Accepts a validated `Appointment` object and a token as input.
    // - Validates the token for `"patient"` role.
    // - Delegates the update logic to the `AppointmentService`.
    // - Returns an appropriate success or failure response based on the update
    // result.
    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateAppointment(
            @Valid @RequestBody Appointment appointment,
            @PathVariable String token) {

        if (!manageService.validateToken(token, "patient")) {
            throw new InvalidCredentialsException("Invalid or expired patient token");
        }

        appointmentService.updateAppointment(appointment);
        return ResponseEntity.ok(Map.of("message", "Appointment successfully updated."));
    }

    // 6. Define the `cancelAppointment` Method:
    // - Handles HTTP DELETE requests to cancel a specific appointment.
    // - Accepts the appointment ID and a token as path variables.
    // - Validates the token for `"patient"` role to ensure the user is authorized
    // to cancel the appointment.
    // - Calls `AppointmentService` to handle the cancellation process and returns
    // the result.
    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> cancelAppointment(
            @PathVariable Long id,
            @PathVariable String token) {

        if (!manageService.validateToken(token, "patient")) {
            throw new InvalidCredentialsException("Invalid or expired patient token");
        }

        Patient patient = patientService.getPatientDetails(token);
        appointmentService.cancelAppointment(id, patient.getId());
        return ResponseEntity.ok(Map.of("message", "Appointment successfully cancelled."));
    }


    
    @PutMapping("/status/{id}/{status}/{token}")
    public ResponseEntity<Map<String, String>> changeAppointmentStatus(
            @PathVariable Long id,
            @PathVariable int status,
            @PathVariable String token) {

        if (!manageService.validateToken(token, "doctor")) {
            throw new InvalidCredentialsException("Invalid or expired doctor token");
        }

        appointmentService.changeStatus(status, id);
        return ResponseEntity.ok(Map.of("message", "Appointment status updated successfully."));
    }

}
