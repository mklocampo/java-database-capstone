package com.project.back_end.repository;

import java.sql.Time;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.back_end.models.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
   // 1. Extend JpaRepository:
   // - The repository extends JpaRepository<Doctor, Long>, which gives it basic
   // CRUD functionality.
   // - This allows the repository to perform operations like save, delete, update,
   // and find without needing to implement these methods manually.
   // - JpaRepository also includes features like pagination and sorting.
   // Example: public interface DoctorRepository extends JpaRepository<Doctor,
   // Long> {}

   // 2. Custom Query Methods:
   // - **findByEmail**:
   // - This method retrieves a Doctor by their email.
   // - Return type: Doctor
   // - Parameters: String email
   public Doctor findByEmail(String email);

   // - **findByNameLike**:
   // - This method retrieves a list of Doctors whose name contains the provided
   // search string (case-sensitive).
   // - The `CONCAT('%', :name, '%')` is used to create a pattern for partial
   // matching.
   // - Return type: List<Doctor>
   // - Parameters: String name
   // public List<Doctor> findByNameLike(String name);
   @Query("SELECT d FROM Doctor d " +
   "WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
   public List<Doctor> findByNameLike(
      @Param("name") String name);

   // - **findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase**:
   // - This method retrieves a list of Doctors where the name contains the search
   // string (case-insensitive) and the specialty matches exactly
   // (case-insensitive).
   // - It combines both fields for a more specific search.
   // - Return type: List<Doctor>
   // - Parameters: String name, String specialty
   public List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(String name, String specialty);

   // - **findBySpecialtyIgnoreCase**:
   // - This method retrieves a list of Doctors with the specified specialty,
   // ignoring case sensitivity.
   // - Return type: List<Doctor>
   // - Parameters: String specialty
   public List<Doctor> findBySpecialtyIgnoreCase(String specialty);

   // 3. @Repository annotation:
   // - The @Repository annotation marks this interface as a Spring Data JPA
   // repository.
   // - Spring Data JPA automatically implements this repository, providing the
   // necessary CRUD functionality and custom queries defined in the interface.


   
   
   @Query("SELECT DISTINCT d FROM Doctor d " +
   "JOIN d.availableTimes t " +
   "WHERE t.startTime >= :start " +
   "AND t.startTime < :end")
   public List<Doctor> findByTimeRange(
      @Param("start") Time start, 
      @Param("end") Time end);

   @Query("SELECT DISTINCT d FROM Doctor d " +
   "JOIN d.availableTimes t " +
   "WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
   "AND t.startTime >= :start " +
   "AND t.startTime < :end")
   public List<Doctor> findByNameAndTimeRange(
      @Param("name") String name, 
      @Param("start") Time start,
      @Param("end") Time end);

   @Query("SELECT DISTINCT d FROM Doctor d " +
   "JOIN d.availableTimes t " +
   "WHERE LOWER(d.specialty) = LOWER(:specialty) " +
   "AND t.startTime >= :start " +
   "AND t.startTime < :end")
   public List<Doctor> findBySpecialtyAndTimeRange(
      @Param("specialty") String specialty, 
      @Param("start") Time start,
      @Param("end") Time end);

   @Query("SELECT DISTINCT d FROM Doctor d " +
   "JOIN d.availableTimes t " +
   "WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
   "AND LOWER(d.specialty) = LOWER(:specialty) " +
   "AND t.startTime >= :start " +
   "AND t.startTime < :end")
   public List<Doctor> findByNameAndSpecialtyAndTimeRange(
      @Param("name") String name,
      @Param("specialty") String specialty, 
      @Param("start") Time start, 
      @Param("end") Time end);

}