package com.personal.taskmanager.repository;

import com.personal.taskmanager.model.Task;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Integer>{

}
