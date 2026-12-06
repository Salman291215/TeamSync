
package com.teamsync.TeamSync.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.teamsync.TeamSync.entity.Team;
import com.teamsync.TeamSync.entity.TeamMember;
import com.teamsync.TeamSync.repository.TeamRepository;
import com.teamsync.TeamSync.service.TeamMemberService;

@Controller
public class TeamMemberController {

    private final TeamMemberService teamMemberService;
    private final TeamRepository teamRepository;

    public TeamMemberController(
            TeamMemberService teamMemberService,
            TeamRepository teamRepository) {

        this.teamMemberService = teamMemberService;
        this.teamRepository = teamRepository;
    }

    // VIEW TEAM MEMBERS
    @GetMapping("/teams/{teamId}/members")
    public String showTeamMembers(
            @PathVariable Long teamId,
            Principal principal,
            Model model) {

        List<TeamMember> members =
                teamMemberService.getTeamMembers(
                        teamId, principal.getName());

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        model.addAttribute("members", members);
        model.addAttribute("teamId", teamId);
        model.addAttribute("owner", team.getOwner());

        return "team-members";
    }

    // ADD TEAM MEMBER
    @PostMapping("/teams/{teamId}/members")
    public String addTeamMember(
            @PathVariable Long teamId,
            @RequestParam String email,
            Principal principal) {

        teamMemberService.addMember(
                teamId, principal.getName(), email);

        return "redirect:/teams/" + teamId + "/members";
    }

    // REMOVE TEAM MEMBER
    @PostMapping("/teams/{teamId}/members/{memberId}/remove")
    public String removeTeamMember(
            @PathVariable Long teamId,
            @PathVariable Long memberId,
            Principal principal) {

        teamMemberService.removeMember(
                teamId,
                memberId,
                principal.getName());

        return "redirect:/teams/" + teamId + "/members";
    }
}
