package com.wiss.quizbackend.dto;


import jakarta.validation.constraints.NotBlank;

/**
 * DTO für Login Requests.
 *
 * Zweck:
 * - Input von Login-Formular empfangen
 * - Basic Validation durchführen
 * - Flexibel: Username ODER Email akzeptieren
 *
 * Warum "usernameOrEmail"?
 * - User können sich mit beidem einloggen
 * - Einfacher für den User (muss sich nicht merken, was er verwendet hat)
 * - Backend prüft dann, ob es Email oder Username ist
 */
public class LoginRequestDTO {

    @NotBlank(message = "Username oder Email ist erforderlich")
    private String usernameOrEmail;

    @NotBlank(message = "Passwort ist erforderlich")
    private String password;

    //Default KOnstruktor
    public LoginRequestDTO(){}

    //Konstruktor mit allen Feldern
    public LoginRequestDTO(String usernameOrEmail, String password) {
        this.usernameOrEmail = usernameOrEmail;
        this.password = password;
    }

    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }

    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * toString OHNE Passwort (Security!)
     *
     * NIEMALS Passwörter in Logs!
     */
    @Override
    public String toString() {
        return "LoginRequestDTO{" +
                "usernameOrEmail='" + usernameOrEmail + '\'' +
                ", password='[HIDDEN]'" +
                '}';
    }
}
