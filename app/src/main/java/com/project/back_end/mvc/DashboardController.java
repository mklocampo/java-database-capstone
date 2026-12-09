package com.project.back_end.mvc;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.project.back_end.services.ManageService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class DashboardController {

    // 1. Set Up the MVC Controller Class:
    // - Annotate the class with `@Controller` to indicate that it serves as an MVC
    // controller returning view names (not JSON).
    // - This class handles routing to admin and doctor dashboard pages based on
    // token validation.

    // 2. Autowire the Shared Service:
    // - Inject the common `Service` class, which provides the token validation
    // logic used to authorize access to dashboards.
    private ManageService manageService;

    @Autowired
    public DashboardController(ManageService manageService) {
        this.manageService = manageService;
    }

    // 3. Define the `adminDashboard` Method:
    // - Handles HTTP GET requests to `/adminDashboard/{token}`.
    // - Accepts an admin's token as a path variable.
    // - Validates the token using the shared service for the `"admin"` role.
    // - If the token is valid (i.e., no errors returned), forwards the user to the
    // `"admin/adminDashboard"` view.
    // - If invalid, redirects to the root URL, likely the login or home page.
    /*
     * @GetMapping("/adminDashboard/{token}")
     * public String adminDashboard(@PathVariable String token) {
     * if (manageService.validateToken(token, "admin") == null) {
     * return "/";
     * }
     * return "admin/adminDashboard";
     * }
     */
    @GetMapping("/adminDashboard")
    public String adminDashboard(@CookieValue(name = "auth_token", required = false) String token) {
        if (token == null) {
            return "redirect:/";
        }
        if (!manageService.validateToken(token, "admin")) {
            return "redirect:/";
        }
        return "admin/adminDashboard";
    }

    @GetMapping("/adminDashboard/{token}")
    public String adminDashboardWithToken(@PathVariable String token, HttpServletResponse response) {
        if (manageService.validateToken(token, "admin")) {
            ResponseCookie cookie = ResponseCookie.from("auth_token", token)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(3600)
                    .sameSite("Lax")
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            return "redirect:/adminDashboard";
        }
        return "redirect:/";
    }

    // 4. Define the `doctorDashboard` Method:
    // - Handles HTTP GET requests to `/doctorDashboard/{token}`.
    // - Accepts a doctor's token as a path variable.
    // - Validates the token using the shared service for the `"doctor"` role.
    // - If the token is valid, forwards the user to the `"doctor/doctorDashboard"`
    // view.
    // - If the token is invalid, redirects to the root URL.
    /*
     * @GetMapping("/doctorDashboard/{token}")
     * public String doctorDashboard(@PathVariable Token token) {
     * if (manageService.validateToken(token, "doctor") == null) {
     * return "/";
     * }
     * return "doctor/doctorDashboard";
     * }
     */
    @GetMapping("/doctorDashboard")
    public String doctorDashboard(@CookieValue(name = "auth_token", required = false) String token) {
        if (token == null) {
            return "redirect:/";
        }
        if (!manageService.validateToken(token, "doctor")) {
            return "redirect:/";
        }
        return "doctor/doctorDashboard";
    }

    @GetMapping("/doctorDashboard/{token}")
    public String doctorDashboardWithToken(@PathVariable String token, HttpServletResponse response) {
        if (manageService.validateToken(token, "doctor")) {
            ResponseCookie cookie = ResponseCookie.from("auth_token", token)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(3600)
                    .sameSite("Lax")
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            return "redirect:/doctorDashboard";
        }
        return "redirect:/";
    }

}
