package com.project.back_end.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.back_end.models.DoctorAvailableTimes;

@Repository
public interface DoctorAvailableTimesRepository extends JpaRepository<DoctorAvailableTimes, Long> {
    
    public List<DoctorAvailableTimes> findByDoctorIdAndDayOfWeek(Long doctorId, Integer dayOfWeek);
    
    public List<DoctorAvailableTimes> findByDoctorId(Long doctorId);
}
