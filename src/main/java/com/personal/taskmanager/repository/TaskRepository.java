package com.personal.taskmanager.repository;

import com.personal.taskmanager.model.Task;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Integer>{

	@Query("""
		SELECT t
		FROM Task t
		LEFT JOIN FETCH t.user
		WHERE(
			CAST(:title AS String)  IS NULL
			OR LOWER(t.title) LIKE LOWER(
				CONCAT('%', CAST(:title AS String), '%')
			)
		)
		AND(
			:completed IS NULL
			OR t.completed = :completed
		) 
		ORDER BY t.id ASC
	"""	)
	List<Task> searchTasks(
			@Param("title") String title,
			@Param("completed") Boolean completed
	);

	@Query(
		value = """ 
			SELECT t
			FROM Task t
			LEFT JOIN FETCH t.user
			WHERE (
				CAST(:title AS String) IS NULL
				OR LOWER(t.title) LIKE LOWER(
					CONCAT('%', CAST(:title AS String), '%')
				)
			)
			AND(
				:completed IS NULL
				OR t.completed = :completed
			)
			ORDER BY t.id ASC
		""",
		countQuery = """ 
			SELECT COUNT(t)
			FROM Task t
			WHERE (
				CAST(:title AS String) IS NULL
				OR LOWER(t.title) LIKE LOWER(
					CONCAT('%', CAST(:title AS String), '%')
				)
			)
			AND(
				:completed IS NULL
				OR t.completed = :completed
			)
		"""
	)
	Page<Task> searchTasks(
			@Param("title") String title,
			@Param("completed") Boolean completed,
			Pageable pageable
	);
	@Query("""
		SELECT t
		FROM Task t
		LEFT JOIN FETCH t.user
		ORDER BY t.id ASC
	""")
	List<Task> findAllWithUser();
	@Query("""
		SELECT t
		FROM Task t
		LEFT JOIN FETCH t.user
		WHERE t.id = :id
	""")
	Optional<Task> findByIdWithUser(
		@Param("id") int id
	);

	@Query("""
		SELECT t
		FROM Task t
		INNER JOIN FETCH t.user
		ORDER BY t.id ASC
	""")
	List<Task> findAllAssignedWithUser();
}	
