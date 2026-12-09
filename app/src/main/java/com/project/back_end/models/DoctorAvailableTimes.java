package com.project.back_end.models;

import java.sql.Time;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity 
@Table(name = "doctor_available_times")
public class DoctorAvailableTimes {
    @Id 
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    @JsonIgnore
    private Doctor doctor;

    @NotNull(message = "Day of week is required")
    @Column(name = "day_of_week", nullable = false)
    private Integer dayOfWeek;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private Time startTime;   

    @NotNull(message = "End time is required")
    @Column(name = "end_time", nullable = false)
    private Time endTime;
    
    @Column(name = "appointment_duration_minutes")
    private Integer appointmentDurationMinutes;

    public DoctorAvailableTimes() {
    }

    public DoctorAvailableTimes(Doctor doctor, Integer dayOfWeek, Time startTime, Time endTime, Integer appointmentDurationMinutes) {
        this.doctor = doctor;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.appointmentDurationMinutes = appointmentDurationMinutes;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Doctor getDoctor() {
        return doctor;
    }
    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }
    public Integer getDayOfWeek() {
        return dayOfWeek;
    }
    public void setDayOfWeek(Integer dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
    public Time getStartTime() {
        return startTime;
    }
    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }
    public Time getEndTime() {
        return endTime;
    }
    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }
    public Integer getAppointmentDurationMinutes() {
        return appointmentDurationMinutes;
    }
    public void setAppointmentDurationMinutes(Integer appointmentDurationMinutes) {
        this.appointmentDurationMinutes = appointmentDurationMinutes;
    }

    @Override
    public String toString() {
        return "DoctorAvailableTimes [id=" + id + ", dayOfWeek=" + dayOfWeek
                + ", startTime=" + startTime + ", endTime=" + endTime + ", appointmentDurationMinutes="
                + appointmentDurationMinutes + "]";
    }
    
}
