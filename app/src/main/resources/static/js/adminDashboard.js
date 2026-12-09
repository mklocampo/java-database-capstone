/*
  This script handles the admin dashboard functionality for managing doctors:
  - Loads all doctor cards
  - Filters doctors by name, time, or specialty
  - Adds a new doctor via modal form


  Attach a click listener to the "Add Doctor" button
  When clicked, it opens a modal form using openModal('addDoctor')


  When the DOM is fully loaded:
    - Call loadDoctorCards() to fetch and display all doctors


  Function: loadDoctorCards
  Purpose: Fetch all doctors and display them as cards

    Call getDoctors() from the service layer
    Clear the current content area
    For each doctor returned:
    - Create a doctor card using createDoctorCard()
    - Append it to the content div

    Handle any fetch errors by logging them


  Attach 'input' and 'change' event listeners to the search bar and filter dropdowns
  On any input change, call filterDoctorsOnChange()


  Function: filterDoctorsOnChange
  Purpose: Filter doctors based on name, available time, and specialty

    Read values from the search bar and filters
    Normalize empty values to null
    Call filterDoctors(name, time, specialty) from the service

    If doctors are found:
    - Render them using createDoctorCard()
    If no doctors match the filter:
    - Show a message: "No doctors found with the given filters."

    Catch and display any errors with an alert


  Function: renderDoctorCards
  Purpose: A helper function to render a list of doctors passed to it

    Clear the content area
    Loop through the doctors and append each card to the content area


  Function: adminAddDoctor
  Purpose: Collect form data and add a new doctor to the system

    Collect input values from the modal form
    - Includes name, email, phone, password, specialty, and available times

    Retrieve the authentication token from localStorage
    - If no token is found, show an alert and stop execution

    Build a doctor object with the form values

    Call saveDoctor(doctor, token) from the service

    If save is successful:
    - Show a success message
    - Close the modal and reload the page

    If saving fails, show an error message
*/

//adminDashboard.js
import { openModal } from './components/modals.js';
import { getDoctors, filterDoctors, saveDoctor } from './services/doctorServices.js';
import { createDoctorCard } from './components/doctorCard.js';

let latestRequestId = 0;

function debounce(func, delay = 300) {
  let timeoutId;
  return (...args) => {
    clearTimeout(timeoutId);
    timeoutId = setTimeout(() => func.apply(this, args), delay);
  };
}

document.addEventListener('click', (e) => {
  if (e.target && e.target.id === 'addDocBtn') {
    openModal('addDoctor');
  }
});

document.addEventListener("DOMContentLoaded", () => {
  setupViewToggle();
  loadDoctorCards();
});

document.getElementById("searchBar")?.addEventListener("input", debounce(filterDoctorsOnChange, 300));
document.getElementById("filterTime")?.addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty")?.addEventListener("change", filterDoctorsOnChange);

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
    } else if (contentDiv) {
      contentDiv.innerHTML = '<p>Doctors not found.</p>';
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
       renderDoctorCards(doctors);
    } else {
      contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";
    }
  } catch (error) {
    if (currentRequestId !== latestRequestId) return;
    console.error("Failed to filter doctors:", error);
    alert("An error occurred while filtering doctors.");
  }
}

window.adminAddDoctor = async function (event) {
  if (event) event.preventDefault();

  try {
    const name = document.getElementById('doctorName')?.value.trim();
    const email = document.getElementById('doctorEmail')?.value.trim();
    const phone = document.getElementById('doctorPhone')?.value.trim();
    const password = document.getElementById('doctorPassword')?.value;
    const specialty = document.getElementById('specialization')?.value;

    // Build a list of DoctorAvailableTimes from the modal rows
    const scheduleRows = document.querySelectorAll('#scheduleRowsContainer .schedule-row');
    const availableTimes = [];

    for (const row of scheduleRows) {
      const dayOfWeek = parseInt(row.querySelector('.slot-day')?.value, 10);
      const startRaw = row.querySelector('.slot-start')?.value;
      const endRaw = row.querySelector('.slot-end')?.value;
      const appointmentDurationMinutes = parseInt(row.querySelector('.slot-duration')?.value, 10) || 60;

      if (!startRaw || !endRaw) {
        alert('Please complete start and end times for all schedule slots.');
        return;
      }

      if (startRaw >= endRaw) {
        alert('Start time must be earlier than end time in every schedule slot.');
        return;
      }

      availableTimes.push({
        dayOfWeek,
        startTime: startRaw.length === 5 ? `${startRaw}:00` : startRaw,
        endTime: endRaw.length === 5 ? `${endRaw}:00` : endRaw,
        appointmentDurationMinutes
      });
    }

    if (!name || !email || !phone || !password || !specialty) {
      alert('Please fill in all required fields.');
      return;
    }

    if (availableTimes.length === 0) {
      alert('Please add at least one availability time slot.');
      return;
    }

    const token = localStorage.getItem('token');
    if (!token) {
      alert('Authentication token not found. Please log in again.');
      return;
    }

    const doctor = {
      name,
      email,
      phone,
      password,
      specialty,
      availableTimes
    };

    const response = await saveDoctor(doctor, token);

    if (response.success) {
      alert(response.message || 'Doctor added successfully!');
      document.getElementById('modal').style.display = 'none';
      loadDoctorCards();
    } else {
      alert(response.message || 'Failed to add doctor.');
    }
  } catch (error) {
    console.error('Error adding doctor:', error);
    alert('An error occurred while adding the doctor.');
  }
};