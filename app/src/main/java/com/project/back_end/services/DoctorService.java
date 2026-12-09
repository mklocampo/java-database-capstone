package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.enums.AppointmentStatus;
import com.project.back_end.exceptions.InvalidCredentialsException;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.DoctorAvailableTimes;
import com.project.back_end.models.ScheduleException;
import com.project.back_end.repository.AppointmentRepository;
import com.project.back_end.repository.DoctorAvailableTimesRepository;
import com.project.back_end.repository.DoctorRepository;
import com.project.back_end.repository.ScheduleExceptionRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class DoctorService {

    // 1. **Add @Service Annotation**:
    // - This class should be annotated with `@Service` to indicate that it is a
    // service layer class.
    // - The `@Service` annotation marks this class as a Spring-managed bean for
    // business logic.
    // - Instruction: Add `@Service` above the class declaration.
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorAvailableTimesRepository doctorAvailableTimesRepository;
    private final ScheduleExceptionRepository scheduleExceptionRepository;
    private final TokenService tokenService;

    // 2. **Constructor Injection for Dependencies**:
    // - The `DoctorService` class depends on `DoctorRepository`,
    // `AppointmentRepository`, and `TokenService`.
    // - These dependencies should be injected via the constructor for proper
    // dependency management.
    // - Instruction: Ensure constructor injection is used for injecting
    // dependencies into the service.
    public DoctorService(DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository,
            DoctorAvailableTimesRepository doctorAvailableTimesRepository,
            ScheduleExceptionRepository scheduleExceptionRepository,
            TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorAvailableTimesRepository = doctorAvailableTimesRepository;
        this.scheduleExceptionRepository = scheduleExceptionRepository;
        this.tokenService = tokenService;
    }

    // 3. **Add @Transactional Annotation for Methods that Modify or Fetch Database
    // Data**:
    // - Methods like `getDoctorAvailability`, `getDoctors`, `findDoctorByName`,
    // `filterDoctorsBy*` should be annotated with `@Transactional`.
    // - The `@Transactional` annotation ensures that database operations are
    // consistent and wrapped in a single transaction.
    // - Instruction: Add the `@Transactional` annotation above the methods that
    // perform database operations or queries.
    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {
        if (doctorId == null || date == null) {
            return Collections.emptyList();
        }

        // Check for schedule exceptions for that specific date
        List<ScheduleException> exceptions = scheduleExceptionRepository.findByDoctorIdAndDate(doctorId, date);

        // If there is an exception that blocks the entire day (isAvailable == false and
        // no start/end time)
        boolean isFullDayBlocked = exceptions.stream()
                .anyMatch(ex -> Boolean.FALSE.equals(ex.getIsAvailable()) && ex.getStartTime() == null);
        if (isFullDayBlocked) {
            return Collections.emptyList();
        }

        // Retrieve appointments that are already scheduled (and not cancelled) in order
        // to exclude them
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        List<Appointment> appointments = appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        Set<String> bookedSlots = appointments.stream()
                .filter(app -> app.getAppointmentTime() != null && app.getStatus() != AppointmentStatus.CANCELLED)
                .map(app -> app.getAppointmentTime().toLocalTime().format(timeFormatter))
                .collect(Collectors.toSet());

        // Check the base schedule for the day of the week (1 = Monday ... 7 = Sunday)
        int targetDayOfWeek = date.getDayOfWeek().getValue();
        List<DoctorAvailableTimes> weeklySchedules = doctorAvailableTimesRepository.findByDoctorIdAndDayOfWeek(doctorId,
                targetDayOfWeek);

        Set<String> availableSlots = new TreeSet<>();

        for (DoctorAvailableTimes schedule : weeklySchedules) {
            LocalTime current = schedule.getStartTime().toLocalTime();
            LocalTime end = schedule.getEndTime().toLocalTime();
            Integer durationObj = schedule.getAppointmentDurationMinutes();
            int duration = (durationObj != null && durationObj > 0) ? durationObj : 60;

            while (!current.plusMinutes(duration).isAfter(end)) {
                LocalTime slotEnd = current.plusMinutes(duration);
                String formattedStart = current.format(timeFormatter);
                String formattedEnd = slotEnd.format(timeFormatter);

                // Check whether the block falls under a partial block exception
                final LocalTime checkStart = current;
                boolean isBlockedByException = exceptions.stream()
                        .filter(ex -> Boolean.FALSE.equals(ex.getIsAvailable()) && ex.getStartTime() != null
                                && ex.getEndTime() != null)
                        .anyMatch(ex -> !checkStart.isBefore(ex.getStartTime().toLocalTime())
                                && checkStart.isBefore(ex.getEndTime().toLocalTime()));

                if (!bookedSlots.contains(formattedStart) && !isBlockedByException) {
                    availableSlots.add(formattedStart + "-" + formattedEnd);
                }
                current = slotEnd;
            }
        }

        // Add extra shifts enabled by exception (isAvailable == true)
        for (ScheduleException ex : exceptions) {
            if (Boolean.TRUE.equals(ex.getIsAvailable()) && ex.getStartTime() != null && ex.getEndTime() != null) {
                LocalTime current = ex.getStartTime().toLocalTime();
                LocalTime end = ex.getEndTime().toLocalTime();
                int duration = 60; // 60 minutes Or take the doctor's standard duration.

                while (!current.plusMinutes(duration).isAfter(end)) {
                    String formattedStart = current.format(timeFormatter);
                    String formattedEnd = current.plusMinutes(duration).format(timeFormatter);
                    if (!bookedSlots.contains(formattedStart)) {
                        availableSlots.add(formattedStart + "-" + formattedEnd);
                    }
                    current = current.plusMinutes(duration);
                }
            }
        }

        return new ArrayList<>(availableSlots);
    }

    // 5. **saveDoctor Method**:
    // - Used to save a new doctor record in the database after checking if a doctor
    // with the same email already exists.
    // - If a doctor with the same email is found, it returns `-1` to indicate
    // conflict; `1` for success, and `0` for internal errors.
    // - Instruction: Ensure that the method correctly handles conflicts and
    // exceptions when saving a doctor.
    @Transactional
    public int saveDoctor(Doctor doctor) {
        try {
            Doctor existingDoctor = doctorRepository.findByEmail(doctor.getEmail());
            if (existingDoctor != null) {
                return -1;
            }

            if (doctor.getAvailableTimes() != null) {
                doctor.getAvailableTimes().forEach(slot -> slot.setDoctor(doctor));
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    // 6. **updateDoctor Method**:
    // - Updates an existing doctor's details in the database. If the doctor doesn't
    // exist, it returns `-1`.
    // - Instruction: Make sure that the doctor exists before attempting to save the
    // updated record and handle any errors properly.
    @Transactional
    public int updateDoctor(Doctor doctor) {
        try {
            Doctor existingDoctor = doctorRepository.findById(doctor.getId()).orElse(null);
            if (existingDoctor == null) {
                return -1;
            }

            existingDoctor.setName(doctor.getName());
            existingDoctor.setEmail(doctor.getEmail());
            existingDoctor.setSpecialty(doctor.getSpecialty());
            existingDoctor.setPhone(doctor.getPhone());

            if (doctor.getAvailableTimes() != null) {
                existingDoctor.getAvailableTimes().clear();
                for (DoctorAvailableTimes slot : doctor.getAvailableTimes()) {
                    slot.setDoctor(existingDoctor);
                    existingDoctor.getAvailableTimes().add(slot);
                }
            }

            doctorRepository.save(existingDoctor);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    // 7. **getDoctors Method**:
    // - Fetches all doctors from the database. It is marked with `@Transactional`
    // to ensure that the collection is properly loaded.
    // - Instruction: Ensure that the collection is eagerly loaded, especially if
    // dealing with lazy-loaded relationships (e.g., available times).
    public List<Doctor> getDoctors() {
        List<Doctor> doctors = doctorRepository.findAll();
        doctors.forEach(doctor -> {
            if (doctor.getAvailableTimes() != null) {
                doctor.getAvailableTimes().size();
            }
        });
        return doctors;
    }

    // 8. **deleteDoctor Method**:
    // - Deletes a doctor from the system along with all appointments associated
    // with that doctor.
    // - It first checks if the doctor exists. If not, it returns `-1`; otherwise,
    // it deletes the doctor and their appointments.
    // - Instruction: Ensure the doctor and their appointments are deleted properly,
    // with error handling for internal issues.
    @Transactional
    public int deleteDoctor(long id) {
        try {
            Optional<Doctor> doctorOpt = doctorRepository.findById(id);
            if (doctorOpt.isEmpty()) {
                return -1;
            }

            appointmentRepository.deleteAllByDoctorId(id);
            doctorRepository.deleteById(id);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    // 9. **validateDoctor Method**:
    // - Validates a doctor's login by checking if the email and password match an
    // existing doctor record.
    // - It generates a token for the doctor if the login is successful, otherwise
    // returns an error message.
    // - Instruction: Make sure to handle invalid login attempts and password
    // mismatches properly with error responses.
    public String validateDoctor(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new InvalidCredentialsException("Email and password are required");
        }

        Doctor doctor = doctorRepository.findByEmail(email.trim());
        if (doctor == null || !doctor.getPassword().equals(password)) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        // Generate and return the JWT token directly
        return tokenService.generateToken(doctor.getEmail());
    }

    // 10. **findDoctorByName Method**:
    // - Finds doctors based on partial name matching and returns the list of
    // doctors with their available times.
    // - This method is annotated with `@Transactional` to ensure that the database
    // query and data retrieval are properly managed within a transaction.
    // - Instruction: Ensure that available times are eagerly loaded for the
    // doctors.
    public List<Doctor> findDoctorByName(String name) {
        List<Doctor> doctors = doctorRepository.findByNameLike(name);
        doctors.forEach(doctor -> {
            if (doctor.getAvailableTimes() != null) {
                doctor.getAvailableTimes().size();
            }
        });
        return doctors;
    }

    // 11. **filterDoctorsByNameSpecilityandTime Method**:
    // - Filters doctors based on their name, specialty, and availability during a
    // specific time (AM/PM).
    // - The method fetches doctors matching the name and specialty criteria, then
    // filters them based on their availability during the specified time period.
    // - Instruction: Ensure proper filtering based on both the name and specialty
    // as well as the specified time period.
    public List<Doctor> filterDoctorsByNameSpecilityandTime(String name, String specialty, String amOrPm) {
        List<Doctor> doctors = doctorRepository
                .findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty);
        doctors.forEach(doctor -> {
            if (doctor.getAvailableTimes() != null) {
                doctor.getAvailableTimes().size();
            }
        });
        return filterDoctorByTime(doctors, amOrPm);
    }

    // 12. **filterDoctorByTime Method**:
    // - Filters a list of doctors based on whether their available times match the
    // specified time period (AM/PM).
    // - This method processes a list of doctors and their available times to return
    // those that fit the time criteria.
    // - Instruction: Ensure that the time filtering logic correctly handles both AM
    // and PM time slots and edge cases.
    public List<Doctor> filterDoctorByTime(List<Doctor> doctors, String amOrPm) {
        if (doctors == null || doctors.isEmpty()) {
            return Collections.emptyList();
        }
        if (amOrPm == null || amOrPm.trim().isEmpty()) {
            return doctors;
        }

        String period = amOrPm.trim().toUpperCase();

        // invalid value (other than AM or PM)
        if (!"AM".equals(period) && !"PM".equals(period)) {
            return Collections.emptyList();
        }

        // Filter for doctors who have at least one available time slot during the
        // specified period
        return doctors.stream()
                .filter(doctor -> doctor != null && doctor.getAvailableTimes() != null)
                .filter(doctor -> doctor.getAvailableTimes().stream()
                        .anyMatch(slot -> isSlotInPeriod(slot, period)))
                .collect(Collectors.toList());
    }

    private boolean isSlotInPeriod(DoctorAvailableTimes slot, String period) {
        if (slot == null || slot.getStartTime() == null) {
            return false;
        }

        LocalTime start = slot.getStartTime().toLocalTime();
        int startHour = start.getHour();

        if ("AM".equals(period)) {
            return startHour < 12;// From 00:00 to 11:59
        } else {
            // PM: From 12:00 to 23:59, or time blocks that begin in the morning and
            // continue into the afternoon (e.g., 09:00 to 15:00)
            if (startHour >= 12) {
                return true;
            }
            if (slot.getEndTime() != null) {
                LocalTime end = slot.getEndTime().toLocalTime();
                return end.isAfter(LocalTime.NOON);
            }
            return false;
        }
    }

    // 13. **filterDoctorByNameAndTime Method**:
    // - Filters doctors based on their name and the specified time period (AM/PM).
    // - Fetches doctors based on partial name matching and filters the results to
    // include only those available during the specified time period.
    // - Instruction: Ensure that the method correctly filters doctors based on the
    // given name and time of day (AM/PM).
    public List<Doctor> filterDoctorByNameAndTime(String name, String amOrPm) {
        List<Doctor> doctors = doctorRepository.findByNameLike(name);
        doctors.forEach(doctor -> {
            if (doctor.getAvailableTimes() != null) {
                doctor.getAvailableTimes().size();
            }
        });
        return filterDoctorByTime(doctors, amOrPm);
    }

    // 14. **filterDoctorByNameAndSpecility Method**:
    // - Filters doctors by name and specialty.
    // - It ensures that the resulting list of doctors matches both the name
    // (case-insensitive) and the specified specialty.
    // - Instruction: Ensure that both name and specialty are considered when
    // filtering doctors.
    public List<Doctor> filterDoctorByNameAndSpecility(String name, String specialty) {
        List<Doctor> doctors = doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty);
        doctors.forEach(doctor -> {
            if (doctor.getAvailableTimes() != null) {
                doctor.getAvailableTimes().size();
            }
        });
        return doctors;
    }

    // 15. **filterDoctorByTimeAndSpecility Method**:
    // - Filters doctors based on their specialty and availability during a specific
    // time period (AM/PM).
    // - Fetches doctors based on the specified specialty and filters them based on
    // their available time slots for AM/PM.
    // - Instruction: Ensure the time filtering is accurately applied based on the
    // given specialty and time period (AM/PM).
    public List<Doctor> filterDoctorByTimeAndSpecility(String specialty, String amOrPm) {
        List<Doctor> doctors = doctorRepository.findBySpecialtyIgnoreCase(specialty);
        return filterDoctorByTime(doctors, amOrPm);
    }

    // 16. **filterDoctorBySpecility Method**:
    // - Filters doctors based on their specialty.
    // - This method fetches all doctors matching the specified specialty and
    // returns them.
    // - Instruction: Make sure the filtering logic works for case-insensitive
    // specialty matching.
    public List<Doctor> filterDoctorBySpecility(String specialty) {
        List<Doctor> doctors = doctorRepository.findBySpecialtyIgnoreCase(specialty);
        doctors.forEach(doctor -> {
            if (doctor.getAvailableTimes() != null) {
                doctor.getAvailableTimes().size();
            }
        });
        return doctors;
    }

    // 17. **filterDoctorsByTime Method**:
    // - Filters all doctors based on their availability during a specific time
    // period (AM/PM).
    // - The method checks all doctors' available times and returns those available
    // during the specified time period.
    // - Instruction: Ensure proper filtering logic to handle AM/PM time periods.
    public List<Doctor> filterDoctorsByTime(String amOrPm) {
        List<Doctor> doctors = doctorRepository.findAll();
        return filterDoctorByTime(doctors, amOrPm);
    }

    public Doctor getDoctorByToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("The token is required.");
        }

        String email = tokenService.extractEmail(token);
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidCredentialsException("Invalid or expired token.");
        }

        Doctor doctor = doctorRepository.findByEmail(email);
        if (doctor == null) {
            throw new EntityNotFoundException("Doctor not found.");
        }

        return doctor;
    }

}
