package com.teamsync.TeamSync.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.teamsync.TeamSync.entity.Task;
import com.teamsync.TeamSync.entity.Team;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByTeam(Team team);
}