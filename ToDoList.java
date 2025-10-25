import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ToDoList {
    private List<Task> tasks;
    private static final String FILE_NAME = "tasks.dat";
    private int nextId;

    public ToDoList() {
        tasks = new ArrayList<>();
        nextId = 1;
        loadFromFile();
    }

    public void addTask(String title, String description, LocalDate dueDate, String priority) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Название задачи не может быть пустым");
        }

        Task task = new Task(nextId++, title.trim(), description, dueDate, priority);
        tasks.add(task);
        saveToFile();
    }

    private void updateNextId() {
        nextId = tasks.stream()
                .mapToInt(Task::getId)
                .max()
                .orElse(0) + 1;
    }

    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeInt(nextId);
            oos.writeObject(tasks);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // Загрузка задач из файла и обработкой ошибок
    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            nextId = ois.readInt();
            Object readObject = ois.readObject();
            if (readObject instanceof List) {
                tasks = (List<Task>) readObject;
            }
        } catch (Exception e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
            tasks = new ArrayList<>();
            nextId = 1;
        }
    }

    public boolean updateTask(int id, String title, String description, LocalDate dueDate, String priority) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                if (title != null && !title.trim().isEmpty()) {
                    task.setName(title);
                }
                if (description != null) {
                    task.setDetails(description);
                }
                if (dueDate != null) {
                    task.setDeadline(dueDate);
                }
                if (priority != null) {
                    task.setPriority(priority);
                }
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public boolean deleteTask(int id) {
        boolean removed = tasks.removeIf(task -> task.getId() == id);
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    public boolean toggleComplete(int id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                task.setCompleted(!task.isCompleted());
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public boolean addTag(int taskId, String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return false;
        }

        for (Task task : tasks) {
            if (task.getId() == taskId) {
                task.addTag(tag.trim());
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> searchByTitle(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String searchTerm = keyword.toLowerCase().trim();
        return tasks.stream()
                .filter(task -> task.getName().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());
    }

    public List<Task> searchByTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String searchTag = tag.trim();
        return tasks.stream()
                .filter(task -> task.hasTag(searchTag))
                .collect(Collectors.toList());
    }

    public List<Task> getCompleted() {
        return tasks.stream()
                .filter(Task::isCompleted)
                .collect(Collectors.toList());
    }

    public List<Task> getPending() {
        return tasks.stream()
                .filter(task -> !task.isCompleted())
                .collect(Collectors.toList());
    }

    public void sortByDate() {
        tasks.sort(null);
        saveToFile();
    }

    public void sortByPriority() {
        tasks.sort((t1, t2) -> {
            int weight1 = getPriorityWeight(t1.getPriority());
            int weight2 = getPriorityWeight(t2.getPriority());
            return Integer.compare(weight2, weight1);
        });
        saveToFile();
    }

    private int getPriorityWeight(String priority) {
        switch (priority) {
            case "Высокий": return 3;
            case "Средний": return 2;
            case "Низкий": return 1;
            default: return 0;
        }
    }

    public boolean dataFileExists() {
        return new File(FILE_NAME).exists();
    }
}