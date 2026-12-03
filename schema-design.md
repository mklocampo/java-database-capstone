## MySQL Database Design

### Table: patients
- id: Long, Primary Key, Auto Increment
- name: String, Not Null

### Table: doctors
- id: Long, Primary Key, Auto Increment
- name: String, Not Null
admin

### Table: administrator
- id: Long, Primary Key, Auto Increment
- name: String, Not Null

### Table: appointments
- id: Long, Primary Key, Auto Increment
- doctor_id: Long, Foreign Key → doctors(id)
- patient_id: Long, Foreign Key → patients(id)
- appointment_time: DATETIME, Not Null
- status: INT (0 = Scheduled, 1 = Completed, 2 = Cancelled)

clinic_locations
payments




## MongoDB Collection Design
