package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("SELECT DISTINCT p FROM Project p JOIN FETCH p.owner LEFT JOIN FETCH p.techStack")
    List<Project> findAllWithDetails();

    @Query("SELECT DISTINCT p FROM Project p JOIN FETCH p.owner LEFT JOIN FETCH p.techStack WHERE p.projectId = :id")
    java.util.Optional<Project> findWithDetailsById(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack matched JOIN FETCH p.owner LEFT JOIN FETCH p.techStack WHERE LOWER(matched.name) = LOWER(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p JOIN FETCH p.owner LEFT JOIN FETCH p.techStack WHERE p.owner.developerId = :developerId")
    List<Project> findByOwnerId(@Param("developerId") Long developerId);
}
