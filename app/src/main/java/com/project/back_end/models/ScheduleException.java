package com.project.back_end.models;

import java.sql.Time;
import java.time.LocalDate;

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
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

@Entity 
@Table(name = "schedule_exceptions")
public class ScheduleException {
    
    @Id 
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    @JsonIgnore
    private Doctor doctor;

    @NotNull(message = "date is required")
    @Future(message = "date must be in the future")
    private LocalDate date;
    
    @Column(name = "start_time", nullable = true)
    private Time startTime;   

    @Column(name = "end_time", nullable = true)
    private Time endTime;

    @Column(name = "is_available", nullable = true)
    private Boolean isAvailable;

    @Column(name = "reason", nullable = true)
    private String reason;

    public ScheduleException() {
    }

    public ScheduleException(Doctor doctor, LocalDate date, Time startTime, Time endTime, Boolean isAvailable, String reason) {
        this.doctor = doctor;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isAvailable = isAvailable;
        this.reason = reason;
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
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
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
    public Boolean getIsAvailable() {
        return isAvailable;
    }
    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
    public String getReason() {
        return reason;
    }
    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override 
    public String toString() {
        return "ScheduleException [id=" + id + ", date=" + date + ", startTime=" + startTime
                + ", endTime=" + endTime + ", isAvailable=" + isAvailable + ", reason=" + reason + "]";
    }

}
