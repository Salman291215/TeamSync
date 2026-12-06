
package com.teamsync.TeamSync.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.teamsync.TeamSync.entity.Team;
import com.teamsync.TeamSync.entity.User;

public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByOwner(User owner);

}
