
package com.teamsync.TeamSync.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.teamsync.TeamSync.entity.Team;
import com.teamsync.TeamSync.entity.User;
import com.teamsync.TeamSync.repository.TeamRepository;
import com.teamsync.TeamSync.repository.UserRepository;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public TeamService(TeamRepository teamRepository,
                       UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    public Team createTeam(String name, String description, String email) {

        User owner = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        Team team = new Team(name, description, owner);

        return teamRepository.save(team);
    }

    public List<Team> getMyTeams(String email) {

        User owner = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        return teamRepository.findByOwner(owner);
    }
}
