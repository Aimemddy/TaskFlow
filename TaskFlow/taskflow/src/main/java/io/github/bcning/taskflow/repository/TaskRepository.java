package io.github.bcning.taskflow.repository;

import io.github.bcning.taskflow.entity.Task;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class TaskRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Task> TASK_ROW_MAPPER = (rs, rowNum) -> {
        Task task = new Task();
        task.setId(rs.getLong("id"));
        task.setTitle(rs.getString("title"));
        task.setNote(rs.getString("note"));
        task.setCompleted(rs.getBoolean("completed"));
        task.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        task.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return task;
    };

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Task> findAll() {
        String sql = """
                SELECT id, title, note, completed, created_at, updated_at
                FROM tasks
                ORDER BY created_at ASC, id ASC
                """;
        return jdbcTemplate.query(sql, TASK_ROW_MAPPER);
    }

    public Optional<Task> findById(long id) {
        String sql = """
                SELECT id, title, note, completed, created_at, updated_at
                FROM tasks
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, TASK_ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    public long insert(String title) {
        String sql = """
                INSERT INTO tasks (title, completed)
                VALUES (?, 0)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, title);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("创建任务失败：未获取到主键");
        }
        return key.longValue();
    }

    public int update(long id, String title) {
        String sql = """
                UPDATE tasks
                SET title = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql, title, id);
    }

    public int updateCompleted(long id, boolean completed) {
        String sql = """
                UPDATE tasks
                SET completed = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql, completed, id);
    }

    public int updateNote(long id, String note) {
        String sql = """
                UPDATE tasks
                SET note = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql, note, id);
    }

    public int deleteById(long id) {
        String sql = """
                DELETE FROM tasks
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql, id);
    }

    public List<Task> findByCompleted(boolean completed) {
        String sql = """
                SELECT id, title, note, completed, created_at, updated_at
                FROM tasks
                WHERE completed = ?
                ORDER BY created_at ASC, id ASC
                """;
        return jdbcTemplate.query(sql, TASK_ROW_MAPPER, completed);
    }
}
