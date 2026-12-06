
package com.teamsync.TeamSync.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.teamsync.TeamSync.entity.Task;
import com.teamsync.TeamSync.service.TaskService;

@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // VIEW, SEARCH AND FILTER TASKS
    @GetMapping("/teams/{teamId}/tasks")
    public String showTasks(
            @PathVariable Long teamId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            Principal principal,
            Model model) {

        List<Task> tasks = taskService.getTeamTasks(
                teamId,
                principal.getName());

        boolean isOwner = taskService.isTeamOwner(
                teamId,
                principal.getName());

        // SEARCH TASKS BY TITLE
        if (keyword != null && !keyword.isBlank()) {

            String search = keyword.trim().toLowerCase();

            tasks = tasks.stream()
                    .filter(task -> task.getTitle() != null
                            && task.getTitle().toLowerCase().contains(search))
                    .toList();
        }

        // FILTER TASKS BY STATUS
        if (status != null && !status.isBlank()
                && List.of("TODO", "IN_PROGRESS", "COMPLETED").contains(status)) {

            tasks = tasks.stream()
                    .filter(task -> status.equals(task.getStatus()))
                    .toList();
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("teamId", teamId);
        model.addAttribute("isOwner", isOwner);
        model.addAttribute("currentUser", principal.getName());

        // PRESERVE SEARCH AND FILTER VALUES
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);

        return "tasks";
    }

    // SHOW CREATE TASK PAGE
    @GetMapping("/teams/{teamId}/tasks/create")
    public String showCreateTaskPage(
            @PathVariable Long teamId,
            Principal principal,
            Model model) {

        if (!taskService.isTeamOwner(teamId, principal.getName())) {
            throw new RuntimeException(
                    "Only the team owner can create tasks");
        }

        model.addAttribute("teamId", teamId);

        return "create-task";
    }

    // CREATE TASK
    @PostMapping("/teams/{teamId}/tasks/create")
    public String createTask(
            @PathVariable Long teamId,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam(required = false) String dueDate,
            @RequestParam(required = false) String assignedToEmail,
            Principal principal,
            Model model) {

        try {

            LocalDate parsedDueDate = null;

            if (dueDate != null && !dueDate.isBlank()) {
                parsedDueDate = LocalDate.parse(dueDate);
            }

            taskService.createTask(
                    teamId,
                    principal.getName(),
                    title,
                    description,
                    parsedDueDate,
                    assignedToEmail);

            return "redirect:/teams/" + teamId + "/tasks";

        } catch (DateTimeParseException e) {

            model.addAttribute("error", "Please enter a valid due date.");
            model.addAttribute("teamId", teamId);

            return "create-task";

        } catch (RuntimeException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("teamId", teamId);

            return "create-task";
        }
    }

    // UPDATE TASK STATUS
    @PostMapping("/teams/{teamId}/tasks/{taskId}/status")
    public String updateTaskStatus(
            @PathVariable Long teamId,
            @PathVariable Long taskId,
            @RequestParam String status,
            Principal principal) {

        taskService.updateTaskStatus(
                teamId,
                taskId,
                principal.getName(),
                status);

        return "redirect:/teams/" + teamId + "/tasks";
    }

    // DELETE TASK - OWNER ONLY
    @PostMapping("/teams/{teamId}/tasks/{taskId}/delete")
    public String deleteTask(
            @PathVariable Long teamId,
            @PathVariable Long taskId,
            Principal principal) {

        taskService.deleteTask(
                teamId,
                taskId,
                principal.getName());

        return "redirect:/teams/" + teamId + "/tasks";
    }

    // SHOW EDIT TASK PAGE - OWNER ONLY
    @GetMapping("/teams/{teamId}/tasks/{taskId}/edit")
    public String showEditTaskPage(
            @PathVariable Long teamId,
            @PathVariable Long taskId,
            Principal principal,
            Model model) {

        Task task = taskService.getTaskForEdit(
                teamId,
                taskId,
                principal.getName());

        model.addAttribute("task", task);
        model.addAttribute("teamId", teamId);

        return "edit-task";
    }

    // SAVE EDITED TASK - OWNER ONLY
    @PostMapping("/teams/{teamId}/tasks/{taskId}/edit")
    public String updateTask(
            @PathVariable Long teamId,
            @PathVariable Long taskId,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam(required = false) String dueDate,
            @RequestParam(required = false) String assignedToEmail,
            Principal principal,
            Model model) {

        try {

            LocalDate parsedDueDate = null;

            if (dueDate != null && !dueDate.isBlank()) {
                parsedDueDate = LocalDate.parse(dueDate);
            }

            taskService.updateTask(
                    teamId,
                    taskId,
                    principal.getName(),
                    title,
                    description,
                    parsedDueDate,
                    assignedToEmail);

            return "redirect:/teams/" + teamId + "/tasks";

        } catch (DateTimeParseException e) {

            model.addAttribute("error", "Please enter a valid due date.");

        } catch (RuntimeException e) {

            model.addAttribute("error", e.getMessage());
        }

        Task task = taskService.getTaskForEdit(
                teamId,
                taskId,
                principal.getName());

        model.addAttribute("task", task);
        model.addAttribute("teamId", teamId);

        return "edit-task";
    }
}
