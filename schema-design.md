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





