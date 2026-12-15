package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> create(@Valid @RequestBody CreateProjectRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    @GetMapping
    public List<ProjectResponseDTO> list() {
        return projectService.getAllProjects();
    }

    @GetMapping("/{id}")
    public ProjectResponseDTO get(@PathVariable Long id) {
        return projectService.getProjectById(id);
    }

    @GetMapping("/search")
    public List<ProjectResponseDTO> search(@RequestParam String skill) {
        return projectService.getProjectsBySkill(skill);
    }

    @GetMapping("/developers/{id}")
    public List<ProjectResponseDTO> byDeveloper(@PathVariable Long id) {
        return projectService.getProjectsByDeveloperId(id);
    }

    @PutMapping("/{id}")
    public ProjectResponseDTO replace(@PathVariable Long id, @Valid @RequestBody CreateProjectRequestDTO request) {
        return projectService.replaceProject(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponseDTO patch(@PathVariable Long id, @RequestBody Map<String, Object> changes) {
        return projectService.updateProject(id, changes);
    }
}
