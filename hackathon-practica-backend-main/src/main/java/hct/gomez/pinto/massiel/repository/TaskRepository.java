package hct.gomez.pinto.massiel.repository;

import hct.gomez.pinto.massiel.model.Task;
import hct.gomez.pinto.massiel.model.TaskRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TaskRepository {
    private static final RowMapper<Task> TASK_ROW_MAPPER = (resultSet, rowNumber) ->
            new Task(
                    resultSet.getInt("id"),
                    resultSet.getString("title"),
                    resultSet.getString("description"),
                    resultSet.getBoolean("active")
            );

    private final JdbcTemplate jdbc;

    public TaskRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Task> findByActive(boolean active) {
        return jdbc.query("""
                SELECT id, title, description, active
                FROM dbo.Tasks
                WHERE active = ?
                ORDER BY id DESC
                """, TASK_ROW_MAPPER, active);
    }

    public List<Task> findAll() {
        return jdbc.query("""
                SELECT id, title, description, active
                FROM dbo.Tasks
                ORDER BY id DESC
                """, TASK_ROW_MAPPER);
    }

    public Optional<Task> create(TaskRequest request) {
        List<Task> inserted = jdbc.query("""
                INSERT INTO dbo.Tasks (title, description)
                OUTPUT INSERTED.id, INSERTED.title, INSERTED.description, INSERTED.active
                VALUES (?, ?)
                """, TASK_ROW_MAPPER, request.title().trim(), normalizeDescription(request.description()));
        return inserted.stream().findFirst();
    }

    public Optional<Task> update(int id, TaskRequest request) {
        List<Task> updated = jdbc.query("""
                UPDATE dbo.Tasks
                SET title = ?, description = ?, updated_at = SYSUTCDATETIME()
                OUTPUT INSERTED.id, INSERTED.title, INSERTED.description, INSERTED.active
                WHERE id = ?
                """, TASK_ROW_MAPPER,
                request.title().trim(), normalizeDescription(request.description()), id);
        return updated.stream().findFirst();
    }

    public Optional<Task> setActive(int id, boolean active) {
        List<Task> updated = jdbc.query("""
                UPDATE dbo.Tasks
                SET active = ?, updated_at = SYSUTCDATETIME()
                OUTPUT INSERTED.id, INSERTED.title, INSERTED.description, INSERTED.active
                WHERE id = ?
                """, TASK_ROW_MAPPER, active, id);
        return updated.stream().findFirst();
    }

    private static String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        return description.trim();
    }
}
