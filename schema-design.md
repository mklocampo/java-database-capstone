## MySQL Database Design


### Table: administrator
- id: INT, Primary Key, Auto Increment
- username: String, Not Null
- password: String, Not Null

### Table: patients
- id: INT, Primary Key, Auto Increment
- name: String, Not Null
- email: String, Not Null
- password: String, Not Null
- address: String, Not Null
  
### Table: doctors
- id: INT, Primary Key, Auto Increment
- name: String, Not Null
- speciality: String, Null
- email: String, Null
- password: String, Not Null
- phone: String, Not Null
- availableTimes: List<String> Null

### Table: appointments
- id: BIGINT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id)
- patient_id: INT, Foreign Key → patients(id)
- apoiment_time: DATETIME, Not Null
- status: TINYINT (0 = Scheduled, 1 = Completed, 2 = Cancelled)

-----------------------
### Table: recurring_schedules
- id: BIGINT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id)
- day_of_Week: (TINYINT: 1 = Monday ... 7 = Sunday)
- start_time: TIME, Not Null
- end_time: TIME, Not Null
- appointment_duration_minutes: INT, Null

### Table: schedule_exceptions
- id: BIGINT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id)
- date: DATE, Not Null
- start_time: TIME, Null — if NULL, it applies to the entire day)
- end_time: TIME, Null
- is_available: BOOLEAN: false for vacations/blocks; true if the doctor opened an extra appointment slot on a day they do not normally work
- reason: String, Null

### Table: appointments
- id: BIGINT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id)
- patient_id: INT, Foreign Key → patients(id)
- start_date_time: DATETIME, Not Null
- end_date_time: DATETIME, Not Null
- status: TINYINT (0 = Scheduled, 1 = Completed, 2 = Cancelled)
------------------------------------------------------

clinic_locations
payments




## MongoDB Collection Design
Modelo Receta: Define un modelo de Receta de MongoDB con campos como nombreDelPaciente, medicamento y appointmentId.

### Collection: prescriptions
{
  "_id": "ObjectId('64abc123456')",
  "patientName": "John Smith",
  "appointmentId": 51,
  "medication": "Paracetamol",
  "dosage": "500mg",
  "doctorNotes": "Tome 1 tableta cada 6 horas.",
  "refillCount": 2,
  "pharmacy": {
    "name": "Walgreens SF",
    "location": "Market Street"
  }
}

comentarios
registros
mensajes

{
  "prescriptionId": "12345",
  "patientId": "67890",
  "doctorId": "54321",
  "medications": [
      {
      "name": "Amoxicillin",
      "dosage": "500mg",
      "frequency": "Every 8 hours",
      "duration": "7 days"
    },
    {
      "name": "Ibuprofen",
      "dosage": "200mg",
      "frequency": "Every 6 hours",
      "duration": "3 days"
    }
  ],
  "tags": ["antibiotic", "pain relief"],
  "metadata": {
    "createdAt": "2023-10-01T12:00:00Z",
    "updatedAt": "2023-10-02T12:00:00Z",
    "status": "active"
  },
  "notes": "Patient should take medication with food."
}





