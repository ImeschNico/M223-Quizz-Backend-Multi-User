package com.wiss.quizbackend.service;


import com.wiss.quizbackend.entity.GameSession;
import com.wiss.quizbackend.repository.AppUserRepository;
import com.wiss.quizbackend.repository.GameSessionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GameSessionService {
    private final GameSessionRepository gameSessionRepository;
    private final AppUserRepository appUserRepository;

    public GameSessionService(GameSessionRepository gameSessionRepository, AppUserRepository appUserRepository) {
        this.gameSessionRepository = gameSessionRepository;
        this.appUserRepository = appUserRepository;
    }

    /**
     * Startet ein neues Quiz-Game für einen User
     *
     * @param userId Welcher User spielt?
     * @param category Welche Kategorie? (sports, math, geography, ...)
     * @param totalQuestions Wie viele Fragen? (z.B. 10)
     * @return Die erstellte GameSession
     * @throws IllegalArgumentException wenn User nicht existiert oder Kategorie ungültig
     */
    @Transactional
    public GameSession startGame(Long userId, String category, Integer totalQuestions) {
        // Schritt 1: Validierung - User existiert?
        if (!appUserRepository.existsById(userId)) {
            throw new IllegalArgumentException("User mit der ID: " + userId + "nicht gefunden");
        }

        // Schritt 2: Validierung - Kategorie gültig?
        if (!isValidCategory(category)){
            throw new IllegalArgumentException("Kategorie: " + category +"konnte nicht gefunden werden");
        }

        // Schritt 3: Validierung - totalQuestions sinnvoll?
        if (totalQuestions < 1 || totalQuestions > 50) {
            throw new IllegalArgumentException("totalQuestions muss zwischen 1 und 50 liegen");
        }

        // Schritt 4: GameSession erstellen (noch ohne Score)
        GameSession session = new GameSession();
        session.setUserId(userId);
        session.setCategory(category);
        session.setTotalQuestions(totalQuestions);
        session.setCorrectAnswer(0);
        session.setTotalScore(0);
        session.setPlayedAt(LocalDateTime.now());

        // Schritt 5: Speichern und zurückgeben
        GameSession saved = gameSessionRepository.save(session);
        System.out.println("Game gestartet= ID: "+ saved.getId() + "user= " + userId + ", Kategorie:" +category);

        return saved;
    }

    /**
     * Prüft ob die Kategorie gültig ist
     */
    private boolean isValidCategory(String category) {
        return List.of("sports", "math", "geography", "sience", "history", "movies")
                .contains(category.toLowerCase());
    }

    /**
     * Beendet ein Game und berechnet den finalen Score
     *
     * @param sessionId Welche GameSession?
     * @param correctAnswers Wie viele richtige Antworten?
     * @return Die aktualisierte GameSession
     * @throws IllegalArgumentException wenn Session nicht existiert
     */
    @Transactional
    public GameSession finishGame(Long sessionId, int correctAnswers) {

        // Schritt 1: GameSession laden
        GameSession session = gameSessionRepository.findById(sessionId).orElseThrow(() ->
                new IllegalArgumentException("GameSession mit ID " + sessionId + "nicht gefunden"));

        // Schritt 2: Validierung - correctAnswers sinnvoll?
        if (correctAnswers < 0 || correctAnswers > session.getTotalQuestions()) {
            throw new IllegalArgumentException("correctAnswers muss zwischen 1 und "+ session.getTotalQuestions() + "liegen");
        }

        // Schritt 3: Score berechnen (10 Punkte pro richtige Antwort)
        int score = calculateScore(correctAnswers);

        // Schritt 4: GameSession aktualisieren
        session.setCorrectAnswer(correctAnswers);
        session.setTotalScore(score);

        // Schritt 5: Speichern und zurückgeben
        GameSession updated = gameSessionRepository.save(session);
        System.out.println("🏆 Game beendet: ID=" + sessionId +
                ", Score=" + score + " (" + correctAnswers + "/" +
                session.getTotalQuestions() + " richtig)");

        return updated;
    }
    /**
     * Berechnet den Score basierend auf richtigen Antworten
     * Formel: 10 Punkte pro richtige Antwort
     */
    private int calculateScore(int correctAnswers) {
        return correctAnswers * 10;
    }

    /**
     * Lädt eine bestimmte GameSession basierend auf deren ID.
     */
    public GameSession getGameById(Long sessionId) {
        return gameSessionRepository.findById(sessionId).orElseThrow(() ->
                new IllegalArgumentException("GameSession mit ID " + sessionId + "nicht gefunden"));
    }

}
