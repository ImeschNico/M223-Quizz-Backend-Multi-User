package com.wiss.quizbackend.repository;


import com.wiss.quizbackend.entity.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    /**
     * Findet alle GameSessions eines bestimmten Users
     *
     * @param userId Die ID des Users
     * @return Liste aller GameSessions dieses Users
     */
    List<GameSession> findByUserId(Long userId);

    /**
     * Findet alle GameSessions einer bestimmten Kategorie
     *
     * @param category Die Kategorie (z.B. "sports", "math")
     * @return Liste aller GameSessions dieser Kategorie
     */
    List<GameSession> findByCategory(String category);

    /**
     * Findet alle GameSessions eines Users, sortiert nach Datum (neueste zuerst)
     *
     * @param userId Die ID des Users
     * @return Liste der GameSessions, neueste zuerst
     */
    List<GameSession> findByUserIdOrderByPlayedAtDesc(Long userId);

    /**
     * Findet alle GameSessions eines Users in einer bestimmten Kategorie
     *
     * @param userId Die ID des Users
     * @param category Die Kategorie
     * @return Liste der GameSessions
     */
    List<GameSession> findByUserIdAndCategory(Long userId, String category);




}
