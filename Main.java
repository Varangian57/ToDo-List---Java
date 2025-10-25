import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;


public class Main {
    private static ToDoList manager = new ToDoList();
    private static Scanner scanner = new Scanner(System.in);
    private static String[] priorities = {"Низкий", "Средний", "Высокий"};

    public static void main(String[] args) {
        System.out.println("Добро пожаловать в ToDoList");
        showMainMenu();
    }

    private static void showMainMenu() {
        while (true) {
            printLine();
            System.out.println("1. Показать все задачи");
            System.out.println("2. Добавить задачу");
            System.out.println("3. Редактировать задачу");
            System.out.println("4. Удалить задачу");
            System.out.println("5. Отметить выполнение");
            System.out.println("6. Изменить приоритет задачи");
            System.out.println("7. Сортировка задач");
            System.out.println("8. Поиск задач");
            System.out.println("9. Управление тегами");
            System.out.println("0. Выход");
            printLine();

            System.out.print("Выбор: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> showAllTasks();
                case "2" -> addTask();
                case "3" -> editTask();
                case "4" -> deleteTask();
                case "5" -> changeComplete();
                case "6" -> changePriority();
                case "7" -> sortMenu();
                case "8" -> searchMenu();
                case "9" -> tagManagementMenu();
                case "0" -> {
                    System.out.println("Выход из программы");
                    return;
                }
                default -> System.out.println("Неверный выбор");
            }
        }
    }

    private static void showAllTasks() {
        List<Task> tasks = manager.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("Нет задач");
            return;
        }
        System.out.println("Все задачи (" + tasks.size() + "):");
        for (Task task : tasks) {
            System.out.println(task);
            if (!task.getDetails().isEmpty()) {
                System.out.println("   Описание: " + task.getDetails());
            }
            System.out.println();
        }
    }


    private static void addTask() {
        System.out.println("Добавление новой задачи");

        String title = getNonEmptyInput("Название задачи: ", "Название не может быть пустым");

        System.out.print("Описание: ");
        String desc = scanner.nextLine();

        LocalDate date = getDateInput();
        String priority = getPriorityInput();

        manager.addTask(title, desc, date, priority);
        System.out.println("Задача добавлена");

        addTagsToNewTask();
    }


    private static void editTask() {
        showAllTasks();
        if (manager.getAllTasks().isEmpty()) return;

        int id = getIntInput("ID задачи для редактирования: ", "Неверный ID");

        System.out.print("Новое название: ");
        String title = scanner.nextLine();
        System.out.print("Новое описание: ");
        String desc = scanner.nextLine();

        Task currentTask = null;
        for (Task task : manager.getAllTasks()) {
            if (task.getId() == id) {
                currentTask = task;
                break;
            }
        }

        if (currentTask != null) {
            if (manager.updateTask(id, title, desc, currentTask.getDeadline(), currentTask.getPriority())) {
                System.out.println("Задача обновлена");
            } else {
                System.out.println("Ошибка при обновлении задачи");
            }
        } else {
            System.out.println("Задача не найдена");
        }
    }

    private static void changePriority() {
        showAllTasks();
        if (manager.getAllTasks().isEmpty()) return;

        int id = getIntInput("ID задачи для изменения приоритета: ", "Неверный ID");
        Task currentTask = null;
        for (Task task : manager.getAllTasks()) {
            if (task.getId() == id) {
                currentTask = task;
                break;
            }
        }

        if (currentTask != null) {
            System.out.println("Текущий приоритет: " + currentTask.getPriority());
            String newPriority = getPriorityInput();

            if (manager.updateTask(id, currentTask.getName(), currentTask.getDetails(),
                    currentTask.getDeadline(), newPriority)) {
                System.out.println("Приоритет успешно изменен");
            } else {
                System.out.println("Ошибка при изменении приоритета");
            }
        } else {
            System.out.println("Задача не найдена");
        }
    }

    private static void deleteTask() {
        showAllTasks();
        if (manager.getAllTasks().isEmpty()) return;

        int id = getIntInput("ID задачи для удаления: ", "Неверный ID");

        if (manager.deleteTask(id)) {
            System.out.println("Задача удалена");
        } else {
            System.out.println("Задача не найдена");
        }
    }

    private static void changeComplete() {
        showAllTasks();
        if (manager.getAllTasks().isEmpty()) return;

        int id = getIntInput("ID задачи для изменения статуса: ", "Неверный ID");

        if (manager.toggleComplete(id)) {
            System.out.println("Статус изменен");
        } else {
            System.out.println("Задача не найдена");
        }
    }

    private static void searchMenu() {
        System.out.println("Поиск задач");
        System.out.println("1. По названию");
        System.out.println("2. По тегу");
        System.out.println("3. Выполненные задачи");
        System.out.println("4. Невыполненные задачи");
        System.out.print("Выбор: ");

        String choice = scanner.nextLine();
        List<Task> results;

        switch (choice) {
            case "1" -> {
                System.out.print("Ключевое слово: ");
                String keyword = scanner.nextLine();
                if (keyword.trim().isEmpty()) {
                    System.out.println("Ключевое слово не может быть пустым");
                    return;
                }
                results = manager.searchByTitle(keyword);
            }
            case "2" -> {
                System.out.print("Тег: ");
                String tag = scanner.nextLine();
                if (tag.trim().isEmpty()) {
                    System.out.println("Тег не может быть пустым");
                    return;
                }
                results = manager.searchByTag(tag);
            }
            case "3" -> results = manager.getCompleted();
            case "4" -> results = manager.getPending();
            default -> {
                System.out.println("Неверный выбор");
                return;
            }
        }

        if (results.isEmpty()) {
            System.out.println("Задачи не найдены");
        } else {
            System.out.println("Найдено задач: " + results.size());
            for (Task task : results) {
                System.out.println(task);
                if (!task.getDetails().isEmpty()) {
                    System.out.println("   Описание: " + task.getDetails());
                }
                System.out.println();
            }
        }
    }

    private static void sortMenu() {
        System.out.println("Сортировка задач");
        System.out.println("1. По дате выполнения");
        System.out.println("2. По приоритету");
        System.out.print("Выбор: ");

        String choice = scanner.nextLine();
        if (choice.equals("1")) {
            manager.sortByDate();
            System.out.println("Задачи отсортированы по дате");
        } else if (choice.equals("2")) {
            manager.sortByPriority();
            System.out.println("Задачи отсортированы по приоритету");
        } else {
            System.out.println("Неверный выбор");
            return;
        }

        showAllTasks();
    }

    // Подменю управления тегами с бесконечным циклом до выбора 'назад'
    private static void tagManagementMenu() {
        while (true) {
            printLine();
            System.out.println("Управление тегами");
            System.out.println("1. Добавить тег к задаче");
            System.out.println("2. Удалить тег из задачи");
            System.out.println("3. Показать все теги задачи");
            System.out.println("0. Назад");
            printLine();

            System.out.print("Выбор: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> addTagToTask();
                case "2" -> removeTagFromTask();
                case "3" -> showTaskTags();
                case "0" -> { return; }
                default -> System.out.println("Неверный выбор");
            }
        }
    }

    private static void addTagToTask() {
        showAllTasks();
        if (manager.getAllTasks().isEmpty()) return;

        int id = getIntInput("ID задачи для добавления тега: ", "Неверный ID");
        String tag = getNonEmptyInput("Тег: ", "Тег не может быть пустым");

        if (manager.addTag(id, tag)) {
            System.out.println("Тег добавлен");
        } else {
            System.out.println("Задача не найдена");
        }
    }

    private static void removeTagFromTask() {
        showAllTasks();
        if (manager.getAllTasks().isEmpty()) return;

        int id = getIntInput("ID задачи для удаления тега: ", "Неверный ID");

        List<Task> tasks = manager.getAllTasks();
        Task foundTask = null;
        for (Task task : tasks) {
            if (task.getId() == id) {
                foundTask = task;
                break;
            }
        }

        if (foundTask == null) {
            System.out.println("Задача не найдена");
            return;
        }

        List<String> tags = foundTask.getTags();
        if (tags.isEmpty()) {
            System.out.println("У задачи нет тегов");
            return;
        }

        System.out.println("Текущие теги задачи: " + tags);
        String tag = getNonEmptyInput("Тег для удаления: ", "Тег не может быть пустым");

        if (tags.contains(tag)) {
            foundTask.removeTag(tag);
            manager.saveToFile();
            System.out.println("Тег удален");
        } else {
            System.out.println("Такой тег не найден у задачи");
        }
    }

    private static void showTaskTags() {
        showAllTasks();
        if (manager.getAllTasks().isEmpty()) return;

        int id = getIntInput("ID задачи для просмотра тегов: ", "Неверный ID");

        List<Task> tasks = manager.getAllTasks();
        for (Task task : tasks) {
            if (task.getId() == id) {
                List<String> tags = task.getTags();
                if (tags.isEmpty()) {
                    System.out.println("У задачи нет тегов");
                } else {
                    System.out.println("Теги задачи: " + tags);
                }
                return;
            }
        }
        System.out.println("Задача не найдена");
    }

    //добавление тегов к новой задаче
    private static void addTagsToNewTask() {
        while (true) {
            System.out.print("Добавить тег к задаче? (да/нет): ");
            String answer = scanner.nextLine();
            if (!answer.equalsIgnoreCase("да")) break;

            String tag = getNonEmptyInput("Тег: ", "Тег не может быть пустым");

            List<Task> tasks = manager.getAllTasks();
            if (!tasks.isEmpty()) {
                Task lastTask = tasks.get(tasks.size() - 1);
                manager.addTag(lastTask.getId(), tag);
                System.out.println("Тег добавлен");
            }
        }
    }
    // Ввод даты с повторением при ошибках
    private static LocalDate getDateInput() {
        while (true) {
            try {
                System.out.print("Дата (дд.мм.гггг): ");
                String dateStr = scanner.nextLine();
                if (dateStr.trim().isEmpty()) {
                    System.out.println("Дата не может быть пустой");
                    continue;
                }
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            } catch (Exception e) {
                System.out.println("Неверный формат даты. Используйте дд.мм.гггг");
            }
        }
    }

    private static String getPriorityInput() {
        while (true) {
            System.out.println("Приоритет:");
            for (int i = 0; i < priorities.length; i++) {
                System.out.println((i + 1) + ". " + priorities[i]);
            }
            System.out.print("Выбор: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice >= 1 && choice <= priorities.length) {
                    return priorities[choice - 1];
                } else {
                    System.out.println("Выберите от 1 до " + priorities.length);
                }
            } catch (NumberFormatException e) {
                System.out.println("Введите число от 1 до " + priorities.length);
            }
        }
    }

    private static int getIntInput(String prompt, String errorMsg) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println(errorMsg);
            }
        }
    }

    private static String getNonEmptyInput(String prompt, String errorMsg) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println(errorMsg);
        }
    }

    private static void printLine() {
        System.out.println("_" .repeat(40));
    }
}