// updateAppointment.js
import { updateAppointment } from "../js/services/appointmentRecordService.js";
import { getDoctors } from "../js/services/doctorServices.js";
import { API_BASE_URL } from "../js/config/config.js";

document.addEventListener("DOMContentLoaded", initializePage);

async function initializePage() {
  const token = localStorage.getItem("token");
  const urlParams = new URLSearchParams(window.location.search);
  const appointmentId = urlParams.get("appointmentId");
  const patientId = urlParams.get("patientId");
  const doctorId = urlParams.get("doctorId");
  const patientName = urlParams.get("patientName");
  const doctorName = urlParams.get("doctorName");
  const appointmentDate = urlParams.get("appointmentDate");
  const appointmentTime = urlParams.get("appointmentTime");

  if (!token || !patientId) {
    alert("Missing session data, redirecting to appointments page.");
    window.location.href = "/pages/patientAppointments.html";
    return;
  }

  try {
    const doctors = await getDoctors();
    const doctor = doctors.find(d => d.id == doctorId);
    if (!doctor) {
      alert("Doctor not found.");
      return;
    }

    const dateInput = document.getElementById("appointmentDate");
    const timeSelect = document.getElementById("appointmentTime");

    document.getElementById("patientName").value = patientName || "You";
    document.getElementById("doctorName").value = doctorName || doctor.name;
    if (appointmentDate) {
      dateInput.value = appointmentDate;
    }

    // Minimum date: tomorrow (due to @Future validation on the backend)
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    dateInput.min = tomorrow.toISOString().split("T")[0];

    // Function to load current available time slots for a given date
    async function loadAvailableSlotsForDate(selectedDate, preselectTime = null) {
      timeSelect.innerHTML = `<option value="">Loading available slots...</option>`;
      timeSelect.disabled = true;

      if (!selectedDate) {
        timeSelect.innerHTML = `<option value="">Select a date first</option>`;
        return;
      }

      try {
        const res = await fetch(
          `${API_BASE_URL}/doctor/availability/patient/${doctor.id}/${selectedDate}/${token}`
        );
        const data = await res.json();
        const slots = data.availability || [];

        timeSelect.innerHTML = `<option value="">Select time</option>`;

        // If we are on the same original date, also include the current appointment block.
        const normalizedCurrent = preselectTime ? preselectTime.slice(0, 5) : null;
        if (normalizedCurrent && selectedDate === appointmentDate) {
          const alreadyListed = slots.some(s => s.startsWith(normalizedCurrent));
          if (!alreadyListed) {
            const currentOption = document.createElement("option");
            currentOption.value = normalizedCurrent;
            currentOption.textContent = `${normalizedCurrent} (Current)`;
            timeSelect.appendChild(currentOption);
          }
        }

        slots.forEach(slot => {
          const option = document.createElement("option");
          option.value = slot;
          option.textContent = slot;
          timeSelect.appendChild(option);
        });

        timeSelect.disabled = false;

        if (normalizedCurrent) {
          const matchingOption = Array.from(timeSelect.options).find(
            opt => opt.value === normalizedCurrent || opt.value.startsWith(normalizedCurrent)
          );
          if (matchingOption) {
            timeSelect.value = matchingOption.value;
          }
        }
      } catch (err) {
        console.error("Error fetching availability:", err);
        timeSelect.innerHTML = `<option value="">Error loading slots</option>`;
      }
    }

    // Load initial availability for the current appointment date
    if (appointmentDate) {
      await loadAvailableSlotsForDate(appointmentDate, appointmentTime);
    }

    // Reload availability whenever the date changes
    dateInput.addEventListener("change", () => {
      loadAvailableSlotsForDate(dateInput.value, null);
    });

    // Submission of the update form
    document.getElementById("updateAppointmentForm").addEventListener("submit", async (e) => {
      e.preventDefault();

      const date = dateInput.value;
      const time = timeSelect.value;
      if (!date || !time) {
        alert("Please select both date and time.");
        return;
      }

      const startTime = time.split("-")[0].trim().slice(0, 5);
      const updatedAppointment = {
        id: Number(appointmentId),
        doctor: { id: doctor.id },
        patient: { id: Number(patientId) },
        appointmentTime: `${date}T${startTime}:00`,
        status: 0
      };

      const updateResponse = await updateAppointment(updatedAppointment, token);

      if (updateResponse.success) {
        alert("Appointment updated successfully!");
        window.location.href = "/pages/patientAppointments.html";
      } else {
        alert("❌ Failed to update appointment: " + updateResponse.message);
      }
    });
  } catch (error) {
    console.error("Error fetching doctors:", error);
    alert("❌ Failed to load doctor data.");
  }
}

/*import { updateAppointment } from "../js/services/appointmentRecordService.js";
import { getDoctors } from "../js/services/doctorServices.js";
document.addEventListener("DOMContentLoaded", initializePage);

async function initializePage() {
  const token = localStorage.getItem("token"); // Assuming token is stored in localStorage
  // Get appointmentId and patientId from the URL query parameters
  const urlParams = new URLSearchParams(window.location.search);
  const appointmentId = urlParams.get("appointmentId");
  const patientId = urlParams.get("patientId");
  const doctorId = urlParams.get("doctorId");
  const patientName = urlParams.get("patientName");
  const doctorName = urlParams.get("doctorName");
  const appointmentDate = urlParams.get("appointmentDate");
  const appointmentTime = urlParams.get("appointmentTime");

  console.log(doctorId)
  if (!token || !patientId) {
    alert("Missing session data, redirecting to appointments page.");
    window.location.href = "/pages/patientAppointments.html";
    return;
  }

  // get doctor to display only the available time of doctor
  getDoctors()
    .then(doctors => {
      // Find the doctor by the ID from the URL
      const doctor = doctors.find(d => d.id == doctorId);
      if (!doctor) {
        alert("Doctor not found.");
        return;
      }

      // Fill the form with the appointment data passed in the URL
      document.getElementById("patientName").value = patientName || "You";
      document.getElementById("doctorName").value = doctorName;
      document.getElementById("appointmentDate").value = appointmentDate;
      document.getElementById("appointmentTime").value = appointmentTime;

      const timeSelect = document.getElementById("appointmentTime");
      doctor.availableTimes.forEach(time => {
        const option = document.createElement("option");
        option.value = time;
        option.textContent = time;
        timeSelect.appendChild(option);
      });

      if (appointmentTime) {
        const matchingSlot = doctor.availableTimes.find(
          slot => slot === appointmentTime || slot.startsWith(appointmentTime)
        );
        if (matchingSlot) {
          timeSelect.value = matchingSlot;
        }
      }

      // Handle form submission for updating the appointment
      document.getElementById("updateAppointmentForm").addEventListener("submit", async (e) => {
        e.preventDefault(); // Prevent default form submission

        const date = document.getElementById("appointmentDate").value;
        const time = document.getElementById("appointmentTime").value;
        const startTime = time.split('-')[0];
        if (!date || !time) {
          alert("Please select both date and time.");
          return;
        }

        const updatedAppointment = {
          id: appointmentId,
          doctor: { id: doctor.id },
          patient: { id: patientId },
          appointmentTime: `${date}T${startTime}:00`,
          status: 0
        };

        const updateResponse = await updateAppointment(updatedAppointment, token);

        if (updateResponse.success) {
          alert("Appointment updated successfully!");
          window.location.href = "/pages/patientAppointments.html"; // Redirect back to the appointments page
        } else {
          alert("❌ Failed to update appointment: " + updateResponse.message);
        }
      });
    })
    .catch(error => {
      console.error("Error fetching doctors:", error);
      alert("❌ Failed to load doctor data.");
    });
}*/
