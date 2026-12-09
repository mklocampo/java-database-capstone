package com.project.back_end.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.DTO.Login;
import com.project.back_end.exceptions.InvalidCredentialsException;
import com.project.back_end.models.Administrator;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repository.AdministratorRepository;
import com.project.back_end.repository.DoctorRepository;
import com.project.back_end.repository.PatientRepository;

@Service
@Transactional(readOnly = true)
public class ManageService {

    // 1. **@Service Annotation**
    // The @Service annotation marks this class as a service component in Spring.
    // This allows Spring to automatically detect it through component scanning
    // and manage its lifecycle, enabling it to be injected into controllers or
    // other services using @Autowired or constructor injection.

    // 2. **Constructor Injection for Dependencies**
    // The constructor injects all required dependencies (TokenService,
    // Repositories, and other Services). This approach promotes loose coupling,
    // improves testability,
    // and ensures that all required dependencies are provided at object creation
    // time.
    private final TokenService tokenService;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final AdministratorRepository administratorRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public ManageService(TokenService tokenService,
            DoctorService doctorService, PatientService patientService,
            AdministratorRepository administratorRepository,
            DoctorRepository doctorRepository, PatientRepository patientRepository) {
        this.tokenService = tokenService;
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.administratorRepository = administratorRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // 3. **validateToken Method**
    // This method checks if the provided JWT token is valid for a specific user. It
    // uses the TokenService to perform the validation.
    // If the token is invalid or expired, it returns a 401 Unauthorized response
    // with an appropriate error message. This ensures security by preventing
    // unauthorized access to protected resources.
    public boolean validateToken(String token, String role) {
        if (token == null || token.isBlank()) {
            return false;
        }
        return tokenService.validateToken(token, role);
    }

    // 4. **validateAdmin Method**
    // This method validates the login credentials for an admin user.
    // - It first searches the admin repository using the provided username.
    // - If an admin is found, it checks if the password matches.
    // - If the password is correct, it generates and returns a JWT token (using the
    // admin’s username) with a 200 OK status.
    // - If the password is incorrect, it returns a 401 Unauthorized status with an
    // error message.
    // - If no admin is found, it also returns a 401 Unauthorized.
    // - If any unexpected error occurs during the process, a 500 Internal Server
    // Error response is returned.
    // This method ensures that only valid admin users can access secured parts of
    // the system.
    public String validateAdmin(Administrator receivedAdmin) {
        if (receivedAdmin == null || receivedAdmin.getUsername() == null || receivedAdmin.getPassword() == null) {
            throw new InvalidCredentialsException("Username and password are required");
        }

        Administrator admin = administratorRepository.findByUsername(receivedAdmin.getUsername());
        if (admin == null || !admin.getPassword().equals(receivedAdmin.getPassword())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        return tokenService.generateToken(admin.getUsername());
    }

    // 5. **filterDoctor Method**
    // This method provides filtering functionality for doctors based on name,
    // specialty, and available time slots.
    // - It supports various combinations of the three filters.
    // - If none of the filters are provided, it returns all available doctors.
    // This flexible filtering mechanism allows the frontend or consumers of the API
    // to search and narrow down doctors based on user criteria.
    public List<Doctor> filterDoctor(String name, String specialty, String time) {
        boolean hasName = name != null && !name.trim().isEmpty() && !"null".equalsIgnoreCase(name.trim());
        boolean hasSpecialty = specialty != null && !specialty.trim().isEmpty()
                && !"null".equalsIgnoreCase(specialty.trim());
        boolean hasTime = time != null && !time.trim().isEmpty() && !"null".equalsIgnoreCase(time.trim());

        if (hasName && hasSpecialty && hasTime) {
            return doctorService.filterDoctorsByNameSpecilityandTime(name.trim(), specialty.trim(), time.trim());
        }

        if (hasName && hasSpecialty) {
            return doctorService.filterDoctorByNameAndSpecility(name.trim(), specialty.trim());
        }
        if (hasName && hasTime) {
            return doctorService.filterDoctorByNameAndTime(name.trim(), time.trim());
        }
        if (hasSpecialty && hasTime) {
            return doctorService.filterDoctorByTimeAndSpecility(specialty.trim(), time.trim());
        }

        if (hasName) {
            return doctorService.findDoctorByName(name.trim());
        }
        if (hasSpecialty) {
            return doctorService.filterDoctorBySpecility(specialty.trim());
        }
        if (hasTime) {
            return doctorService.filterDoctorsByTime(time.trim());
        }

        return doctorService.getDoctors();
    }

    // 6. **validateAppointment Method**
    // This method validates if the requested appointment time for a doctor is
    // available.
    // - It first checks if the doctor exists in the repository.
    // - Then, it retrieves the list of available time slots for the doctor on the
    // specified date.
    // - It compares the requested appointment time with the start times of these
    // slots.
    // - If a match is found, it returns 1 (valid appointment time).
    // - If no matching time slot is found, it returns 0 (invalid).
    // - If the doctor doesn’t exist, it returns -1.
    // This logic prevents overlapping or invalid appointment bookings.
    public int validateAppointment(Appointment appointment) {
        if (appointment == null || appointment.getDoctor() == null || appointment.getDoctor().getId() == null
                || appointment.getAppointmentTime() == null) {
            return 0;
        }

        Long doctorId = appointment.getDoctor().getId();

        // Verify whether the doctor exists in the repository
        Optional<Doctor> doctorOpt = doctorRepository.findById(doctorId);
        if (doctorOpt.isEmpty()) {
            return -1; // El doctor no existe
        }

        // Get the doctor's available time slots for the requested date
        LocalDate date = appointment.getAppointmentTime().toLocalDate();
        List<String> availableSlots = doctorService.getDoctorAvailability(doctorId, date);

        // Extract the requested start time ("HH:mm") and compare it with the start of
        // each available block.
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        String requestedTime = appointment.getAppointmentTime().toLocalTime().format(timeFormatter);

        boolean isMatch = availableSlots.stream()
                .anyMatch(slot -> slot.split("-")[0].trim().equals(requestedTime));

        return isMatch ? 1 : 0; // Return 1 if it matches (valid) or 0 if it is not available (invalid)
    }

    // 7. **validatePatient Method**
    // This method checks whether a patient with the same email or phone number
    // already exists in the system.
    // - If a match is found, it returns false (indicating the patient is not valid
    // for new registration).
    // - If no match is found, it returns true.
    // This helps enforce uniqueness constraints on patient records and prevent
    // duplicate entries.
    public boolean validatePatient(Patient patient) {
        if (patient == null) {
            return false;
        }
        // Check the repository to see if a patient with the same email or phone number
        // already exists.
        Patient existingPatient = patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone());
        // If a match is found, it returns false (not valid for a new record);
        // otherwise, true.
        return existingPatient == null;
    }

    // 8. **validatePatientLogin Method**
    // This method handles login validation for patient users.
    // - It looks up the patient by email.
    // - If found, it checks whether the provided password matches the stored one.
    // - On successful validation, it generates a JWT token and returns it with a
    // 200 OK status.
    // - If the password is incorrect or the patient doesn't exist, it returns a 401
    // Unauthorized with a relevant error.
    // - If an exception occurs, it returns a 500 Internal Server Error.
    // This method ensures only legitimate patients can log in and access their data
    // securely.
    public String validatePatientLogin(Login login) {
        if (login == null || login.getEmail() == null || login.getPassword() == null) {
            throw new InvalidCredentialsException("Email and password are required");
        }

        Patient patient = patientRepository.findByEmail(login.getEmail());
        if (patient == null || !patient.getPassword().equals(login.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return tokenService.generateToken(patient.getEmail());
    }

    // 9. **filterPatient Method**
    // This method filters a patient's appointment history based on condition and
    // doctor name.
    // - It extracts the email from the JWT token to identify the patient.
    // - Depending on which filters (condition, doctor name) are provided, it
    // delegates the filtering logic to PatientService.
    // - If no filters are provided, it retrieves all appointments for the patient.
    // This flexible method supports patient-specific querying and enhances user
    // experience on the client side.
    public List<AppointmentDTO> filterPatient(String condition, String name, String token) {
        String email = tokenService.extractEmail(token); // Ajusta el nombre si en TokenService se llama distinto
        Patient patient = patientRepository.findByEmail(email);

        if (patient == null) {
            throw new InvalidCredentialsException("Patient not found or invalid token");
        }

        Long patientId = patient.getId();
        boolean hasCondition = condition != null && !condition.trim().isEmpty()
                && !"null".equalsIgnoreCase(condition.trim());
        boolean hasName = name != null && !name.trim().isEmpty() && !"null".equalsIgnoreCase(name.trim());

        if (hasCondition && hasName) {
            return patientService.filterByDoctorAndCondition(condition.trim(), name.trim(), patientId);
        }
        if (hasCondition) {
            return patientService.filterByCondition(condition.trim(), patientId);
        }
        if (hasName) {
            return patientService.filterByDoctor(name.trim(), patientId);
        }

        return patientService.getPatientAppointment(patientId);
    }

}
