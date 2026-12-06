
package com.teamsync.TeamSync.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.teamsync.TeamSync.entity.Team;
import com.teamsync.TeamSync.entity.TeamMember;
import com.teamsync.TeamSync.entity.User;

import com.teamsync.TeamSync.repository.TeamMemberRepository;
import com.teamsync.TeamSync.repository.TeamRepository;
import com.teamsync.TeamSync.repository.UserRepository;

@Service
public class TeamMemberService {

    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public TeamMemberService(
            TeamMemberRepository teamMemberRepository,
            TeamRepository teamRepository,
            UserRepository userRepository) {

        this.teamMemberRepository = teamMemberRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    // ADD TEAM MEMBER
    public TeamMember addMember(
            Long teamId, String ownerEmail, String memberEmail) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new RuntimeException(
                    "Only the team owner can add members");
        }

        User member = userRepository.findByEmail(memberEmail)
                .orElseThrow(() -> new RuntimeException(
                        "No registered user found with that email"));

        if (member.getEmail().equalsIgnoreCase(
                team.getOwner().getEmail())) {
            throw new RuntimeException(
                    "The team owner is already the owner and cannot be added as a member");
        }

        if (teamMemberRepository.existsByTeamAndUser(team, member)) {
            throw new RuntimeException(
                    "This user is already a member of the team");
        }

        TeamMember teamMember = new TeamMember(team, member);

        return teamMemberRepository.save(teamMember);
    }

    // VIEW TEAM MEMBERS
    public List<TeamMember> getTeamMembers(
            Long teamId, String ownerEmail) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new RuntimeException(
                    "Only the team owner can view this member list");
        }

        return teamMemberRepository.findByTeam(team);
    }

    // REMOVE TEAM MEMBER
    public void removeMember(
            Long teamId,
            Long memberId,
            String ownerEmail) {

        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getOwner().getEmail().equalsIgnoreCase(ownerEmail)) {
            throw new RuntimeException(
                    "Only the team owner can remove members");
        }

        TeamMember teamMember = teamMemberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException(
                        "Team member not found"));

        if (!teamMember.getTeam().getId().equals(teamId)) {
            throw new RuntimeException(
                    "This member does not belong to the selected team");
        }

        if (teamMember.getUser().getEmail()
                .equalsIgnoreCase(team.getOwner().getEmail())) {
            throw new RuntimeException(
                    "The team owner cannot be removed");
        }

        teamMemberRepository.delete(teamMember);
    }
}
