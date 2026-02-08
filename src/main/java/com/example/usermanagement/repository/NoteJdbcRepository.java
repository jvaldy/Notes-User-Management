package com.example.usermanagement.repository;

import com.example.usermanagement.model.Note;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository using prepared statements (raw SQL).
 * This satisfies the lab requirement for at least one raw SQL prepared statement.
 */
@Repository
public class NoteJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public NoteJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Note> noteRowMapper = (rs, rowNum) -> new Note(
            rs.getLong("id"),
            rs.getLong("user_id"),
            rs.getString("title"),
            rs.getString("content"),
            rs.getString("created_at"),
            rs.getString("updated_at")
    );

    public List<Note> findAllByUserId(Long userId) {
        String sql = """
                SELECT id, user_id, title, content, created_at, updated_at
                FROM notes
                WHERE user_id = ?
                ORDER BY id DESC
                """;
        return jdbcTemplate.query(sql, noteRowMapper, userId);
    }

    public Optional<Note> findByIdAndUserId(Long noteId, Long userId) {
        String sql = """
                SELECT id, user_id, title, content, created_at, updated_at
                FROM notes
                WHERE id = ? AND user_id = ?
                """;
        try {
            Note note = jdbcTemplate.queryForObject(sql, noteRowMapper, noteId, userId);
            return Optional.ofNullable(note);
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    public Long insert(Long userId, String title, String content) {
        String sql = """
                INSERT INTO notes (user_id, title, content, created_at, updated_at)
                VALUES (?, ?, ?, datetime('now'), datetime('now'))
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, userId);
            ps.setString(2, title);
            ps.setString(3, content);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return (key == null) ? null : key.longValue();
    }

    public boolean updateByIdAndUserId(Long noteId, Long userId, String title, String content) {
        String sql = """
                UPDATE notes
                SET title = ?, content = ?, updated_at = datetime('now')
                WHERE id = ? AND user_id = ?
                """;
        int updatedRows = jdbcTemplate.update(sql, title, content, noteId, userId);
        return updatedRows > 0;
    }

    public boolean deleteByIdAndUserId(Long noteId, Long userId) {
        String sql = "DELETE FROM notes WHERE id = ? AND user_id = ?";
        int deletedRows = jdbcTemplate.update(sql, noteId, userId);
        return deletedRows > 0;
    }
}
