/*
Import the overlay function for booking appointments from loggedPatient.js

  Import the deleteDoctor API function to remove doctors (admin role) from docotrServices.js

  Import function to fetch patient details (used during booking) from patientServices.js

  Function to create and return a DOM element for a single doctor card
    Create the main container for the doctor card
    Retrieve the current user role from localStorage
    Create a div to hold doctor information
    Create and set the doctor’s name
    Create and set the doctor's specialization
    Create and set the doctor's email
    Create and list available appointment times
    Append all info elements to the doctor info container
    Create a container for card action buttons
    === ADMIN ROLE ACTIONS ===
      Create a delete button
      Add click handler for delete button
     Get the admin token from localStorage
        Call API to delete the doctor
        Show result and remove card if successful
      Add delete button to actions container
   
    === PATIENT (NOT LOGGED-IN) ROLE ACTIONS ===
      Create a book now button
      Alert patient to log in before booking
      Add button to actions container
  
    === LOGGED-IN PATIENT ROLE ACTIONS === 
      Create a book now button
      Handle booking logic for logged-in patient   
        Redirect if token not available
        Fetch patient data with token
        Show booking overlay UI with doctor and patient info
      Add button to actions container
   
  Append doctor info and action buttons to the car
  Return the complete doctor card element
*/

// doctorCard.js
import { deleteDoctor } from "../services/doctorServices.js";
import { getPatientData } from "../services/patientServices.js";
import { showBookingOverlay } from "../loggedPatient.js";

const DAY_NAMES = {
  1: "Mon",
  2: "Tue",
  3: "Wed",
  4: "Thu",
  5: "Fri",
  6: "Sat",
  7: "Sun"
};

function formatTime(timeStr) {
  if (!timeStr) return "";
  return timeStr.slice(0, 5); 
}

function formatAvailableTimes(availableTimes) {
  if (!Array.isArray(availableTimes) || availableTimes.length === 0) {
    return "Not specified";
  }

  // Sort by day of the week and start time
  const sorted = [...availableTimes].sort((a, b) => {
    if (a.dayOfWeek !== b.dayOfWeek) return a.dayOfWeek - b.dayOfWeek;
    return (a.startTime || "").localeCompare(b.startTime || "");
  });

  // Group blocks by day of the week
  const groupedByDay = {};
  for (const slot of sorted) {
    const dayLabel = DAY_NAMES[slot.dayOfWeek] || `Day ${slot.dayOfWeek}`;
    const range = `${formatTime(slot.startTime)}-${formatTime(slot.endTime)}`;
    if (!groupedByDay[dayLabel]) {
      groupedByDay[dayLabel] = [];
    }
    groupedByDay[dayLabel].push(range);
  }

  return Object.entries(groupedByDay)
    .map(([day, ranges]) => `${day}: ${ranges.join(", ")}`)
    .join(" | ");
}

export function createDoctorCard(doctor) {
  const card = document.createElement("div");
  card.classList.add("doctor-card");
  const role = localStorage.getItem("userRole");

  const infoDiv = document.createElement("div");
  infoDiv.classList.add("doctor-info");

  const name = document.createElement("h3");
  name.textContent = doctor.name;

  const specialization = document.createElement("p");
  specialization.innerHTML  = `<span class="field-label">Specialization: </span>${doctor.specialty || doctor.specialization || "N/A"}`;

  const email = document.createElement("p");
  email.innerHTML  = `<span class="field-label">Email: </span>${doctor.email}`;

  const availability = document.createElement("p");
  const times = formatAvailableTimes(doctor.availableTimes);
  availability.innerHTML  = `<span class="field-label">Available Times: </span>${times}`;

  infoDiv.appendChild(name);
  infoDiv.appendChild(specialization);
  infoDiv.appendChild(email);
  infoDiv.appendChild(availability);

  const actionsDiv = document.createElement("div");
  actionsDiv.classList.add("card-actions");

  if (role === "admin") {
    const removeBtn = document.createElement("button");
    removeBtn.textContent = "Delete";
    removeBtn.addEventListener("click", async () => {
      if (confirm(`Are you sure you want to delete Dr. ${doctor.name}?`)) {
        try {
          const token = localStorage.getItem("token");
          const response = await deleteDoctor(doctor.id, token);
          if (response.success) {
            alert(response.message || "Doctor deleted successfully.");
            card.remove();
          } else {
            alert(response.message || "Failed to delete doctor.");
          }
        } catch (error) {
          console.error("Error deleting doctor:", error);
          alert("An error occurred while deleting the doctor.");
        }
      }
    });
    actionsDiv.appendChild(removeBtn);
  } else if (role === "patient") {
    const bookNow = document.createElement("button");
    bookNow.textContent = "Book Now";
    bookNow.addEventListener("click", () => {
      alert("Patient needs to login first.");
    });
    actionsDiv.appendChild(bookNow);
  } else if (role === "loggedPatient") {
    const bookNow = document.createElement("button");
    bookNow.textContent = "Book Now";
    bookNow.addEventListener("click", async (e) => {
      const token = localStorage.getItem("token");
      const patientData = await getPatientData(token);
      showBookingOverlay(e, doctor, patientData);
    });
    actionsDiv.appendChild(bookNow);
  }

  card.appendChild(infoDiv);
  card.appendChild(actionsDiv);

  return card;
}