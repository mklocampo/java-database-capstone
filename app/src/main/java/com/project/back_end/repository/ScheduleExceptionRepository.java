package com.project.back_end.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.back_end.models.ScheduleException;

@Repository
public interface ScheduleExceptionRepository extends JpaRepository<ScheduleException, Long> {
    
    public List<ScheduleException> findByDoctorIdAndDate(Long doctorId, LocalDate date);
    
    public List<ScheduleException> findByDoctorId(Long doctorId);
    
}
