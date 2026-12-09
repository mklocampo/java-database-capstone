/*
  Import the base API URL from the config file
  Define a constant DOCTOR_API to hold the full endpoint for doctor-related actions


  Function: getDoctors
  Purpose: Fetch the list of all doctors from the API

   Use fetch() to send a GET request to the DOCTOR_API endpoint
   Convert the response to JSON
   Return the 'doctors' array from the response
   If there's an error (e.g., network issue), log it and return an empty array


  Function: deleteDoctor
  Purpose: Delete a specific doctor using their ID and an authentication token

   Use fetch() with the DELETE method
    - The URL includes the doctor ID and token as path parameters
   Convert the response to JSON
   Return an object with:
    - success: true if deletion was successful
    - message: message from the server
   If an error occurs, log it and return a default failure response


  Function: saveDoctor
  Purpose: Save (create) a new doctor using a POST request

   Use fetch() with the POST method
    - URL includes the token in the path
    - Set headers to specify JSON content type
    - Convert the doctor object to JSON in the request body

   Parse the JSON response and return:
    - success: whether the request succeeded
    - message: from the server

   Catch and log errors
    - Return a failure response if an error occurs


  Function: filterDoctors
  Purpose: Fetch doctors based on filtering criteria (name, time, and specialty)

   Use fetch() with the GET method
    - Include the name, time, and specialty as URL path parameters
   Check if the response is OK
    - If yes, parse and return the doctor data
    - If no, log the error and return an object with an empty 'doctors' array

   Catch any other errors, alert the user, and return a default empty result
*/

//doctorServices.js
import { API_BASE_URL } from "../config/config.js";
const DOCTOR_API = API_BASE_URL + '/doctor';

export async function getDoctors() {
  try {
    const response = await fetch(DOCTOR_API, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    });
    if (!response.ok) {
      throw new Error(`Server error: ${response.status} ${response.statusText}`);
    }
    const data = await response.json();
    return data.doctors || data || [];
  } catch (error) {
    console.error('[doctorService.getDoctors]:', error);
    return [];
  }
}

export async function deleteDoctor(doctorId, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${doctorId}/${token}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
      },
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      throw new Error(data.message || `Server error: ${response.status}`);
    }
    return {
      success: data.success !== undefined ? Boolean(data.success) : true,
      message: data.message || 'Doctor deleted successfully.',
    };
  } catch (error) {
    console.error('[doctorService.deleteDoctor]:', error);
    return {
      success: false,
      message: error.message || 'Error deleting the doctor.',
    };
  }
}

export async function saveDoctor(doctor, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${token}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(doctor),
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      throw new Error(data.message || `Server error: ${response.status}`);
    }
    return {
      success: data.success !== undefined ? Boolean(data.success) : true,
      message: data.message || 'Doctor saved successfully.',
      data: data.doctor || null,
    };
  } catch (error) {
    console.error('[doctorService.saveDoctor]:', error);
    return {
      success: false,
      message: error.message || 'Error saving the doctor.',
      data: null,
    };
  }
}

export async function filterDoctors(name, time, specialty) {
  const encodedName = encodeURIComponent(name || 'null');
  const encodedTime = encodeURIComponent(time || 'null');
  const encodedSpecialty = encodeURIComponent(specialty || 'null');
  try {
    const response = await fetch(`${DOCTOR_API}/filter/${encodedName}/${encodedTime}/${encodedSpecialty}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    });
    if (!response.ok) {
      throw new Error(`Server error: ${response.status} ${response.statusText}`);
    }
    const data = await response.json();
    return {
      doctors: data.doctors || data || [],
    };
  } catch (error) {
    console.error('[doctorService.filterDoctors]:', error);
    return {
      doctors: [],
    };
  }
}

export async function getDoctorAvailability(user, doctorId, date, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/availability/${user}/${doctorId}/${date}/${token}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    });
    if (!response.ok) {
      throw new Error(`Server error: ${response.status} ${response.statusText}`);
    }
    const data = await response.json();
    return data.availability || [];
  } catch (error) {
    console.error('[doctorService.getDoctorAvailability]:', error);
    return [];
  }
}