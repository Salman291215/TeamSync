
package com.teamsync.TeamSync.controller;

import java.security.Principal;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.teamsync.TeamSync.entity.Team;
import com.teamsync.TeamSync.entity.TeamMember;
import com.teamsync.TeamSync.entity.User;

import com.teamsync.TeamSync.repository.TeamRepository;
import com.teamsync.TeamSync.repository.TeamMemberRepository;
import com.teamsync.TeamSync.repository.TaskRepository;
import com.teamsync.TeamSync.repository.UserRepository;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TaskRepository taskRepository;

    public DashboardController(
            UserRepository userRepository,
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository,
            TaskRepository taskRepository) {

        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.taskRepository = taskRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(
            Principal principal,
            Model model) {

        String email = principal.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // GET TEAMS OWNED BY USER
        Set<Team> userTeams = new LinkedHashSet<>(
                teamRepository.findByOwner(user));

        // GET TEAMS WHERE USER IS A MEMBER
        for (TeamMember member : teamMemberRepository.findByUser(user)) {
            userTeams.add(member.getTeam());
        }

        // TASK STATISTICS
        int totalTasks = 0;
        int todoTasks = 0;
        int inProgressTasks = 0;
        int completedTasks = 0;

        for (Team team : userTeams) {

            var tasks = taskRepository.findByTeam(team);

            for (var task : tasks) {

                totalTasks++;

                if ("TODO".equals(task.getStatus())) {
                    todoTasks++;
                } else if ("IN_PROGRESS".equals(task.getStatus())) {
                    inProgressTasks++;
                } else if ("COMPLETED".equals(task.getStatus())) {
                    completedTasks++;
                }
            }
        }

        model.addAttribute("email", email);
        model.addAttribute("totalTeams", userTeams.size());

        model.addAttribute("totalTasks", totalTasks);
        model.addAttribute("todoTasks", todoTasks);
        model.addAttribute("inProgressTasks", inProgressTasks);
        model.addAttribute("completedTasks", completedTasks);

        return "dashboard";
    }
}
