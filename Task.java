import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Task implements Serializable, Comparable<Task> {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String details;
    private LocalDate deadline;
    private String priority;
    private boolean completed;
    private List<String> tags;

    public Task(int id, String name, String description, LocalDate deadline, String priority) {
        this.id = id;
        this.name = name;
        this.details = description != null ? description : "";
        this.deadline = deadline;
        this.priority = priority;
        this.completed = false;
        this.tags = new ArrayList<>();
    }


    public int getId() { return id; }
    public String getName() { return name; }
    public String getDetails() { return details; }
    public LocalDate getDeadline() { return deadline; }
    public String getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public List<String> getTags() { return new ArrayList<>(tags); }

    public void setName(String name) {
        this.name = name;
    }

    public void setDetails(String details) {
        this.details = details != null ? details : "";
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty() && !tags.contains(tag)) {
            tags.add(tag.trim());
        }
    }

    public void removeTag(String tag) {
        tags.remove(tag);
    }

    public boolean hasTag(String tagName) {
        return tags.contains(tagName);
    }

    public int compareTo(Task other) {
        return this.deadline.compareTo(other.deadline);
    }

    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Task task = (Task) obj;
        return id == task.id;
    }


    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public String toString() {
        String status = completed ? "[V]" : "[ ]";
        String tagsStr = tags.isEmpty() ? "" : " Теги: " + tags;
        return String.format("%s #%d %s (Приоритет: %s, Срок: %s)%s",
                status, id, name, priority,
                deadline.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                tagsStr);
    }
}