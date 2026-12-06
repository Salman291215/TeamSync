
package com.teamsync.TeamSync.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.teamsync.TeamSync.entity.Team;
import com.teamsync.TeamSync.service.TeamService;

@Controller
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping("/teams")
    public String showTeams(Model model, Principal principal) {

        List<Team> teams = teamService.getMyTeams(principal.getName());

        model.addAttribute("teams", teams);

        return "teams";
    }

    @GetMapping("/teams/create")
    public String showCreateTeamPage() {
        return "create-team";
    }

    @PostMapping("/teams/create")
    public String createTeam(
            @RequestParam String name,
            @RequestParam String description,
            Principal principal) {

        teamService.createTeam(
                name,
                description,
                principal.getName()
        );

        return "redirect:/teams";
    }
}
