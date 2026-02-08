package com.example.usermanagement.service;

import com.example.usermanagement.model.Note;
import com.example.usermanagement.repository.NoteJdbcRepository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Note service enforcing owner-only access:
 * - Users can only list/create/update/delete their own notes.
 * - Ownership is checked by (note_id + user_id) queries.
 */
@Service
public class NoteService {

    private final NoteJdbcRepository noteJdbcRepository;
    private final JdbcTemplate jdbcTemplate;

    public NoteService(NoteJdbcRepository noteJdbcRepository, JdbcTemplate jdbcTemplate) {
        this.noteJdbcRepository = noteJdbcRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Note> listMyNotes() {
        Long userId = resolveCurrentUserId();
        return noteJdbcRepository.findAllByUserId(userId);
    }

    public void createMyNote(String title, String content) {
        Long userId = resolveCurrentUserId();
        noteJdbcRepository.insert(userId, title, content);
    }

    public boolean updateMyNote(Long noteId, String title, String content) {
        Long userId = resolveCurrentUserId();
        // If not owner, update returns false (no row affected).
        return noteJdbcRepository.updateByIdAndUserId(noteId, userId, title, content);
    }

    public boolean deleteMyNote(Long noteId) {
        Long userId = resolveCurrentUserId();
        // If not owner, delete returns false (no row affected).
        return noteJdbcRepository.deleteByIdAndUserId(noteId, userId);
    }

    /**
     * Resolve current user id from the database using the authenticated email.
     * This avoids coupling with the JPA repository and stays consistent with raw SQL usage.
     */
    private Long resolveCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated.");
        }

        String email = authentication.getName();

        try {
            Long userId = jdbcTemplate.queryForObject(
                    "SELECT id FROM users WHERE email = ?",
                    Long.class,
                    email
            );

            if (userId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found.");
            }

            return userId;
        } catch (EmptyResultDataAccessException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found.");
        }
    }
}
