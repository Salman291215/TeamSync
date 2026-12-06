
package com.teamsync.TeamSync.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.teamsync.TeamSync.entity.Task;
import com.teamsync.TeamSync.entity.Team;
import com.teamsync.TeamSync.entity.User;

import com.teamsync.TeamSync.repository.TaskRepository;
import com.teamsync.TeamSync.repository.TeamMemberRepository;
import com.teamsync.TeamSync.repository.TeamRepository;
import com.teamsync.TeamSync.repository.UserRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final TeamMemberRepository teamMemberRepository;

    public TaskService(
            TaskRepository taskRepository,
            TeamRepository teamRepository,
            UserRepository userRepository,
            TeamMemberRepository teamMemberRepository) {

        this.taskRepository = taskRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.teamMemberRepository = teamMemberRepository;
    }

    // CHECK TEAM ACCESS
    private boolean isOwnerOrMember(Team team, String email) {

        if (team.getOwner().getEmail().equalsIgnoreCase(email)) {
            return true;
        }

        User user = userRepository.findByEmail(email).orElse(null);

        return user != null &&
                teamMemberRepository.existsByTeamAndUser(team, user);
    }

    // CHECK WHETHER USER IS TEAM OWNER
    public boolean isTeamOwner(Long teamId, String email) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        return team.getOwner().getEmail().equalsIgnoreCase(email);
    }

    // CREATE TASK - OWNER ONLY
    public Task createTask(
            Long teamId,
            String ownerEmail,
            String title,
            String description,
            LocalDate dueDate,
            String assignedToEmail) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new RuntimeException("Only the team owner can create tasks");
        }

        User assignedTo = null;

        if (assignedToEmail != null && !assignedToEmail.isBlank()) {

            assignedTo = userRepository.findByEmail(assignedToEmail)
                    .orElseThrow(() -> new RuntimeException(
                            "No registered user found with that email"));

            boolean isOwner = assignedTo.getEmail()
                    .equalsIgnoreCase(team.getOwner().getEmail());

            boolean isMember = teamMemberRepository
                    .existsByTeamAndUser(team, assignedTo);

            if (!isOwner && !isMember) {
                throw new RuntimeException(
                        "Tasks can only be assigned to this team's owner or members");
            }
        }

        Task task = new Task(
                title, description, dueDate, team, assignedTo,
                team.getOwner());

        return taskRepository.save(task);
    }

    // VIEW TEAM TASKS - OWNER AND MEMBERS
    public List<Task> getTeamTasks(Long teamId, String userEmail) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!isOwnerOrMember(team, userEmail)) {
            throw new RuntimeException(
                    "You are not authorized to view these tasks");
        }

        return taskRepository.findByTeam(team);
    }

    // UPDATE TASK STATUS
    public void updateTaskStatus(
            Long teamId,
            Long taskId,
            String userEmail,
            String status) {

        Set<String> allowedStatuses =
                Set.of("TODO", "IN_PROGRESS", "COMPLETED");

        if (!allowedStatuses.contains(status)) {
            throw new RuntimeException("Invalid task status");
        }

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!isOwnerOrMember(team, userEmail)) {
            throw new RuntimeException(
                    "You are not authorized to update this task");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getTeam().getId().equals(teamId)) {
            throw new RuntimeException(
                    "This task does not belong to the selected team");
        }

        boolean isOwner = team.getOwner().getEmail()
                .equalsIgnoreCase(userEmail);

        boolean isAssignedMember = task.getAssignedTo() != null &&
                task.getAssignedTo().getEmail()
                        .equalsIgnoreCase(userEmail);

        if (!isOwner && !isAssignedMember) {
            throw new RuntimeException(
                    "Members can only update tasks assigned to them");
        }

        task.setStatus(status);
        taskRepository.save(task);
    }

    // DELETE TASK - OWNER ONLY
    public void deleteTask(
            Long teamId,
            Long taskId,
            String ownerEmail) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new RuntimeException("Only the team owner can delete tasks");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getTeam().getId().equals(teamId)) {
            throw new RuntimeException(
                    "This task does not belong to the selected team");
        }

        taskRepository.delete(task);
    }

    // GET TASK FOR EDITING - OWNER ONLY
    public Task getTaskForEdit(
            Long teamId,
            Long taskId,
            String ownerEmail) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new RuntimeException("Only the team owner can edit tasks");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getTeam().getId().equals(teamId)) {
            throw new RuntimeException(
                    "This task does not belong to the selected team");
        }

        return task;
    }

    // EDIT TASK - OWNER ONLY
    public void updateTask(
            Long teamId,
            Long taskId,
            String ownerEmail,
            String title,
            String description,
            LocalDate dueDate,
            String assignedToEmail) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new RuntimeException("Only the team owner can edit tasks");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getTeam().getId().equals(teamId)) {
            throw new RuntimeException(
                    "This task does not belong to the selected team");
        }

        User assignedTo = null;

        if (assignedToEmail != null && !assignedToEmail.isBlank()) {

            assignedTo = userRepository.findByEmail(assignedToEmail)
                    .orElseThrow(() -> new RuntimeException(
                            "No registered user found with that email"));

            boolean isOwner = assignedTo.getEmail()
                    .equalsIgnoreCase(team.getOwner().getEmail());

            boolean isMember = teamMemberRepository
                    .existsByTeamAndUser(team, assignedTo);

            if (!isOwner && !isMember) {
                throw new RuntimeException(
                        "Tasks can only be assigned to this team's owner or members");
            }
        }

        task.setTitle(title);
        task.setDescription(description);
        task.setDueDate(dueDate);
        task.setAssignedTo(assignedTo);

        taskRepository.save(task);
    }
}
