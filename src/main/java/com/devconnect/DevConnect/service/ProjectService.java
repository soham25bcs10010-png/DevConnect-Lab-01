package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;

import java.util.List;
import java.util.Map;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long id);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);

    ProjectResponseDTO createProject(CreateProjectRequestDTO project);

    ProjectResponseDTO replaceProject(Long id, CreateProjectRequestDTO project);

    ProjectResponseDTO updateProject(Long id, Map<String, Object> updatedValues);

}
