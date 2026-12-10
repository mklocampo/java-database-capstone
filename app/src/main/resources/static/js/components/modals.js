// modals.js
export function openModal(type) {
  let modalContent = '';
  if (type === 'addDoctor') {
    modalContent = `
         <h2>Add Doctor</h2>
         <input type="text" id="doctorName" placeholder="Doctor Name" class="input-field">
         <select id="specialization" class="input-field select-dropdown">
             <option value="">Specialization</option>
             <option value="cardiologist">Cardiologist</option>
             <option value="dermatologist">Dermatologist</option>
             <option value="neurologist">Neurologist</option>
             <option value="pediatrician">Pediatrician</option>
             <option value="orthopedic">Orthopedic</option>
             <option value="gynecologist">Gynecologist</option>
             <option value="psychiatrist">Psychiatrist</option>
             <option value="dentist">Dentist</option>
             <option value="ophthalmologist">Ophthalmologist</option>
             <option value="ent">ENT Specialist</option>
             <option value="urologist">Urologist</option>
             <option value="oncologist">Oncologist</option>
             <option value="gastroenterologist">Gastroenterologist</option>
             <option value="general">General Physician</option>
         </select>
         <input type="email" id="doctorEmail" placeholder="Email" class="input-field">
         <input type="password" id="doctorPassword" placeholder="Password" class="input-field">
         <input type="text" id="doctorPhone" placeholder="Mobile No. (10 digits)" class="input-field">
         
         <div class="availability-container">
           <label class="availabilityLabel">Availability Schedule:</label>
           <div id="scheduleRowsContainer"></div>
           <button type="button" id="addScheduleRowBtn" class="dashboard-btn" style="margin-top: 8px; background-color: #2c7be5;">
             + Add Time Slot
           </button>
         </div>

         <button class="dashboard-btn" id="saveDoctorBtn" style="margin-top: 15px;">Save</button>
      `;
  } else if (type === 'patientLogin') {
    modalContent = `
        <h2>Patient Login</h2>
        <input type="text" id="email" placeholder="Email" class="input-field" autocomplete="off">
        <input type="password" id="password" placeholder="Password" class="input-field">
        <button class="dashboard-btn" id="loginBtn">Login</button>
      `;
  } else if (type === "patientSignup") {
    modalContent = `
      <h2>Patient Signup</h2>
      <input type="text" id="name" placeholder="Name" class="input-field">
      <input type="email" id="email" placeholder="Email" class="input-field">
      <input type="password" id="password" placeholder="Password" class="input-field">
      <input type="text" id="phone" placeholder="Phone" class="input-field">
      <input type="text" id="address" placeholder="Address" class="input-field">
      <button class="dashboard-btn" id="signupBtn">Signup</button>
    `;
  } else if (type === 'adminLogin') {
    modalContent = `
        <h2>Admin Login</h2>
        <input type="text" id="username" name="username" placeholder="Username" class="input-field" autocomplete="off">
        <input type="password" id="password" name="password" placeholder="Password" class="input-field">
        <button class="dashboard-btn" id="adminLoginBtn">Login</button>
      `;
  } else if (type === 'doctorLogin') {
    modalContent = `
        <h2>Doctor Login</h2>
        <input type="text" id="email" placeholder="Email" class="input-field" autocomplete="off">
        <input type="password" id="password" placeholder="Password" class="input-field">
        <button class="dashboard-btn" id="doctorLoginBtn">Login</button>
      `;
  }

  document.getElementById('modal-body').innerHTML = modalContent;
  document.getElementById('modal').style.display = 'block';

  document.getElementById('closeModal').onclick = () => {
    document.getElementById('modal').style.display = 'none';
  };

  if (type === "patientSignup") {
    document.getElementById("signupBtn").addEventListener("click", signupPatient);
  }

  if (type === "patientLogin") {
    document.getElementById("loginBtn").addEventListener("click", loginPatient);
  }

  if (type === 'addDoctor') {
    addScheduleRow(); 
    document.getElementById('addScheduleRowBtn').addEventListener('click', addScheduleRow);
    document.getElementById('saveDoctorBtn').addEventListener('click', adminAddDoctor);
  }

  if (type === 'adminLogin') {
    document.getElementById('adminLoginBtn').addEventListener('click', adminLoginHandler);
  }

  if (type === 'doctorLogin') {
    document.getElementById('doctorLoginBtn').addEventListener('click', doctorLoginHandler);
  }
}

function addScheduleRow() {
  const container = document.getElementById('scheduleRowsContainer');
  if (!container) return;

  const row = document.createElement('div');
  row.classList.add('schedule-row');
  row.style.cssText = 'display: flex; gap: 6px; align-items: center; margin-top: 8px; flex-wrap: wrap;';

  row.innerHTML = `
    <select class="slot-day input-field" style="flex: 1; min-width: 110px; margin: 0;">
      <option value="1">Monday</option>
      <option value="2">Tuesday</option>
      <option value="3">Wednesday</option>
      <option value="4">Thursday</option>
      <option value="5">Friday</option>
      <option value="6">Saturday</option>
      <option value="7">Sunday</option>
    </select>
    <input type="time" class="slot-start input-field" value="09:00" style="width: 105px; margin: 0;" required>
    <span>-</span>
    <input type="time" class="slot-end input-field" value="12:00" style="width: 105px; margin: 0;" required>
    <select class="slot-duration input-field" style="width: 95px; margin: 0;" title="Appointment Duration">
      <option value="30">30 min</option>
      <option value="45">45 min</option>
      <option value="60" selected>60 min</option>
    </select>
    <button type="button" class="remove-slot-btn" style="background: #dc3545; color: #fff; border: none; border-radius: 4px; padding: 6px 10px; cursor: pointer;">✕</button>
  `;

  row.querySelector('.remove-slot-btn').addEventListener('click', () => {
    row.remove();
  });

  container.appendChild(row);
}

window.openModal = openModal;