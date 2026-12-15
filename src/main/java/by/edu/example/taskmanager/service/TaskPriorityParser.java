package by.edu.example.taskmanager.service;

import by.edu.example.taskmanager.exception.InvalidTaskPriorityException;
import by.edu.example.taskmanager.model.TaskPriority;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Разбирает внешнее строковое значение приоритета задачи в перечисление {@link TaskPriority}. */
@Component
public class TaskPriorityParser {

    /**
     * Преобразует строковый приоритет без учёта регистра.
     *
     * @param rawValue исходное значение параметра запроса; {@code null} означает отсутствие фильтра
     * @return приоритет задачи или {@code null}, если параметр не передан
     * @throws InvalidTaskPriorityException если значение не относится к допустимым приоритетам
     */
    public TaskPriority parse(String rawValue) {
        if (rawValue == null) {
            return null;
        }
        try {
            return TaskPriority.valueOf(rawValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException cause) {
            throw new InvalidTaskPriorityException(rawValue, cause);
        }
    }
}
