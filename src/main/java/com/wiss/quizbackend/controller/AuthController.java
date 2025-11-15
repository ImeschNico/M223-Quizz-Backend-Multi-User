package com.wiss.quizbackend.controller;


import com.wiss.quizbackend.dto.RegisterRequestDTO;
import com.wiss.quizbackend.dto.RegisterRespondeDTO;
import com.wiss.quizbackend.entity.AppUser;
import com.wiss.quizbackend.entity.Role;
import com.wiss.quizbackend.service.AppUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller für Authentication und Registration.
 *
 * Verantwortlichkeiten des Controllers:
 * - HTTP Request/Response Handling
 * - Status Codes setzen
 * - DTOs zu Service-Calls mappen
 * - Exceptions zu HTTP Responses konvertieren
 *
 * @RestController = @Controller + @ResponseBody
 *                   Alle Methoden returnen automatisch JSON
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {
    private final AppUserService appUserService;

    //Constructur Injection
    public AuthController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    /**
     * POST /api/auth/register
     *
     * Registriert einen neuen User.
     *
     * @Valid triggert die Bean Validation
     * @RequestBody parsed JSON zu Java Object
     *
     * Request Body Example:
     * {
     *   "username": "maxmuster",
     *   "email": "max@example.com",
     *   "password": "secure123"
     * }
     *
     * Success Response (200):
     * {
     *   "id": 1,
     *   "username": "maxmuster",
     *   "email": "max@example.com",
     *   "role": "PLAYER",
     *   "message": "Registrierung erfolgreich! Willkommen maxmuster!"
     * }
     *
     * Error Response (400):
     * {
     *   "error": "Username 'maxmuster' ist bereits vergeben"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDTO request){
        try{
            //Service Layer aufrufen
            AppUser newUser = appUserService.registerUser(
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword(),
                    Role.PLAYER
            );
            //Response DTO erstellen
            RegisterRespondeDTO response = new RegisterRespondeDTO(
            newUser.getId(),
            newUser.getUsername(),
            newUser.getEmail(),
            newUser.getRole().name()
            );
            //Http 200 mit responde Body
            return ResponseEntity.ok(response);

        }catch(IllegalArgumentException e){
            //Http 400 Bad Request bei validation error
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);

        }catch (Exception e){
            //HTTP 500 bei unerwarteten Fehlern
            Map<String, String> error = new HashMap<>();
            error.put("error", "Registrierung fehlgeschlagen");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/auth/check-username/{username}
     * Prüft, ob ein Username verfügbar ist.
     * Nützlich für Live-Validation im Frontend.
     *
     * Response:
     * {
     *   "available": true/false,
     *   "message": "Username ist verfügbar" /
     *              "Username bereits vergeben"
     * }
     */
    @GetMapping("/check-username/{username}")
    public ResponseEntity<Map<String, Object>> checkUsername(@PathVariable String username){
        boolean available = appUserService.isUsernameValid(username);
        Map<String, Object> response = new HashMap<>();
        response.put("available", available);
        response.put("message", available ? "Username ist verfügbar" : "Username ist bereits vergeben");
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/auth/check-email/{email}
     *
     * Prüft ob eine Email verfügbar ist.
     *
     * Response:
     * {
     *   "available": true/false,
     *   "message": "Email ist verfügbar" / "Email bereits registriert"
     * }
     */
    @GetMapping("/check-email/{email}")
    public ResponseEntity<Map<String, Object>> checkEmail(@PathVariable String email){
        boolean available = appUserService.isEmailValid(email);
        Map<String, Object> response = new HashMap<>();
        response.put("available", available);
        response.put("message", available ? "Email ist verfügbar" : "Email ist bereits vergeben");
        return ResponseEntity.ok(response);
    }

/**
 * GET /api/auth/test
 *
 * Simple Test Endpoint.
 * Prüft ob der Controller erreichbar ist.
 */
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> test(){
        Map<String, Object> response = new HashMap<>();
        response.put("message", "test");
        return ResponseEntity.ok(response);
    }
}
