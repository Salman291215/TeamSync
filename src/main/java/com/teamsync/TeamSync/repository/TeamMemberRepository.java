
package com.teamsync.TeamSync.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.teamsync.TeamSync.entity.Team;
import com.teamsync.TeamSync.entity.TeamMember;
import com.teamsync.TeamSync.entity.User;

public interface TeamMemberRepository
        extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findByTeam(Team team);

    List<TeamMember> findByUser(User user);

    boolean existsByTeamAndUser(Team team, User user);
}
