// loggedPatient.js 
import { getDoctors, filterDoctors } from './services/doctorServices.js';
import { createDoctorCard } from './components/doctorCard.js';
import { bookAppointment } from './services/appointmentRecordService.js';
import { API_BASE_URL } from './config/config.js';

let latestRequestId = 0;

function debounce(func, delay = 300) {
  let timeoutId;
  return (...args) => {
    clearTimeout(timeoutId);
    timeoutId = setTimeout(() => func.apply(this, args), delay);
  };
}

if (window.location.pathname.includes("loggedPatientDashboard.html")) {
  document.addEventListener("DOMContentLoaded", () => {
    setupViewToggle();
    loadDoctorCards();
  });

  document.getElementById("searchBar")?.addEventListener("input", debounce(filterDoctorsOnChange, 300));
  document.getElementById("filterTime")?.addEventListener("change", filterDoctorsOnChange);
  document.getElementById("filterSpecialty")?.addEventListener("change", filterDoctorsOnChange);
}

function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");
  contentDiv.innerHTML = "";
  doctors.forEach(doctor => {
    const card = createDoctorCard(doctor);
    contentDiv.appendChild(card);
  });
}

async function loadDoctorCards() {
  showLoading("Loading doctors...", "content");
  try {
    const doctors = await getDoctors();
    const contentDiv = document.getElementById("content");
    contentDiv.innerHTML = "";

    if (doctors && doctors.length > 0) {
       renderDoctorCards(doctors);
    } else {
      contentDiv.innerHTML = "<p>No doctors available.</p>";
    }
  } catch (error) {
    console.error("Failed to load doctors:", error);
  }
}

async function filterDoctorsOnChange() {
  const currentRequestId = ++latestRequestId;
  showLoading("Filtering results...", "content");

  try {
    const searchBar = document.getElementById("searchBar").value.trim();
    const filterTime = document.getElementById("filterTime").value;
    const filterSpecialty = document.getElementById("filterSpecialty").value;

    const name = searchBar.length > 0 ? searchBar : null;
    const time = filterTime.length > 0 ? filterTime : null;
    const specialty = filterSpecialty.length > 0 ? filterSpecialty : null;

    const { doctors } = await filterDoctors(name, time, specialty);

    // If the user has already performed another search by the time this response arrives, we disregard this one.
    if (currentRequestId !== latestRequestId) return;

    const contentDiv = document.getElementById("content");
    contentDiv.innerHTML = "";

    if (doctors && doctors.length > 0) {
      doctors.forEach(doctor => {
        const card = createDoctorCard(doctor);
        contentDiv.appendChild(card);
      });
    } else {
      contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";
    }
  } catch (error) {
    if (currentRequestId !== latestRequestId) return;
    console.error("Failed to filter doctors:", error);
    alert("An error occurred while filtering doctors.");
  }
}

export function showBookingOverlay(e, doctor, patient) {
  const ripple = document.createElement("div");
  ripple.classList.add("ripple-overlay");
  ripple.style.left = `${e.clientX}px`;
  ripple.style.top = `${e.clientY}px`;
  document.body.appendChild(ripple);

  setTimeout(() => ripple.classList.add("active"), 50);

  const modalApp = document.createElement("div");
  modalApp.classList.add("modalApp");

  // Fecha mínima: mañana (ya que Appointment tiene @Future en backend)
  const tomorrow = new Date();
  tomorrow.setDate(tomorrow.getDate() + 1);
  const minDate = tomorrow.toISOString().split("T")[0];

  modalApp.innerHTML = `
    <h2>Book Appointment</h2>
    <input class="input-field" type="text" value="${patient.name}" disabled />
    <input class="input-field" type="text" value="${doctor.name}" disabled />
    <input class="input-field" type="text" value="${doctor.specialty}" disabled/>
    <input class="input-field" type="email" value="${doctor.email}" disabled/>
    <input class="input-field" type="date" id="appointment-date" min="${minDate}" />
    <select class="input-field" id="appointment-time" disabled>
      <option value="">Select a date first</option>
    </select>
    <button class="confirm-booking">Confirm Booking</button>
    <button type="button" class="cancel-booking" >Cancel</button>
  `;

  document.body.appendChild(modalApp);

  setTimeout(() => modalApp.classList.add("active"), 200);

  const dateInput = modalApp.querySelector("#appointment-date");
  const timeSelect = modalApp.querySelector("#appointment-time");

  // Consultar disponibilidad real en el backend cada vez que cambie la fecha
  dateInput.addEventListener("change", async () => {
    const selectedDate = dateInput.value;
    if (!selectedDate) {
      timeSelect.innerHTML = `<option value="">Select a date first</option>`;
      timeSelect.disabled = true;
      return;
    }

    const token = localStorage.getItem("token");
    timeSelect.innerHTML = `<option value="">Loading available slots...</option>`;
    timeSelect.disabled = true;

    try {
      const response = await fetch(
        `${API_BASE_URL}/doctor/availability/patient/${doctor.id}/${selectedDate}/${token}`
      );
      const data = await response.json();
      const slots = data.availability || [];

      if (slots.length === 0) {
        timeSelect.innerHTML = `<option value="">No available slots for this date</option>`;
      } else {
        timeSelect.innerHTML = `<option value="">Select time</option>` +
          slots.map(slot => `<option value="${slot}">${slot}</option>`).join('');
        timeSelect.disabled = false;
      }
    } catch (error) {
      console.error("Error fetching doctor availability:", error);
      timeSelect.innerHTML = `<option value="">Error loading slots</option>`;
    }
  });

  modalApp.querySelector(".cancel-booking").addEventListener("click", () => {
    ripple.remove();
    modalApp.remove();
  });

  modalApp.querySelector(".confirm-booking").addEventListener("click", async () => {
    const date = dateInput.value;
    const time = timeSelect.value;

    if (!date || !time) {
      alert("Please select both a date and an available time slot.");
      return;
    }

    const token = localStorage.getItem("token");
    const startTime = time.split('-')[0].trim();
    const appointment = {
      doctor: { id: doctor.id },
      patient: { id: patient.id },
      appointmentTime: `${date}T${startTime}:00`,
      status: 0
    };

    const { success, message } = await bookAppointment(appointment, token);

    if (success) {
      alert("Appointment Booked successfully");
      ripple.remove();
      modalApp.remove();
    } else {
      alert("❌ Failed to book an appointment :: " + message);
    }
  });
}
