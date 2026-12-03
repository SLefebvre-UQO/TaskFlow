import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskManager {

    private final TaskRepository repository;
    private final List<Task> tasks;
    private int nextId = 1;

    public TaskManager() {
        this(new TaskRepository());
    }

    public TaskManager(TaskRepository repository) {
        this.repository = repository;
        this.tasks = new ArrayList<>();
    }

    public boolean dataFileExists() {
        return repository.fileExists();
    }

    public String getDataFilePath() {
        return repository.getFilePath();
    }

    public void loadTasks() throws IOException {
        List<Task> loaded = repository.loadTasks();
        this.tasks.clear();
        int maxId = 0;

        for (Task task : loaded) {
            if (task != null) {
                this.tasks.add(task);
                if (task.getId() > maxId) {
                    maxId = task.getId();
                }
            }
        }
        this.nextId = maxId + 1;
    }

    public void saveTasks() throws IOException {
        repository.saveTasks(this.tasks);
    }

    public Task addTask(String title, Task.Priority priority, LocalDate dueDate) {
        if (title == null || title.trim().isEmpty()) {
            return null;
        }
        Task newTask = new Task(nextId, title.trim(), priority, dueDate);
        tasks.add(newTask);
        nextId++;
        return newTask;
    }

    public Task addTask(String title, Task.Priority priority) {
        return addTask(title, priority, null);
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public Task findTaskById(int id) {
        for (Task t : tasks) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    public boolean completeTask(int id) {
        Task task = findTaskById(id);
        if (task == null || task.getStatus() == Task.Status.TERMINEE) {
            return false;
        }
        task.setStatus(Task.Status.TERMINEE);
        return true;
    }

    public boolean updateTaskPriority(int id, Task.Priority priority) {
        if (priority == null) {
            return false;
        }
        Task task = findTaskById(id);
        if (task == null) {
            return false;
        }
        task.setPriority(priority);
        return true;
    }

    public boolean updateTaskDueDate(int id, LocalDate dueDate) {
        Task task = findTaskById(id);
        if (task == null) {
            return false;
        }
        task.setDueDate(dueDate);
        return true;
    }
}