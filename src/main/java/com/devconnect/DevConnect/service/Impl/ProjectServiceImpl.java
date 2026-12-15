package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers, SkillRepository skills) {
        this.projects = projects;
        this.developers = developers;
        this.skills = skills;
    }

    @Override @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projects.findAllWithDetails().stream().map(ProjectResponseDTO::from).toList();
    }

    @Override @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProject(id));
    }

    @Override @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projects.findBySkill(skill.trim()).stream().map(ProjectResponseDTO::from).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developers.existsById(id)) throw new ResourceNotFoundException("Developer", "id", id);
        return projects.findByOwnerId(id).stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Project project = new Project();
        apply(project, request);
        return ProjectResponseDTO.from(projects.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, CreateProjectRequestDTO request) {
        Project project = findProject(id);
        apply(project, request);
        return ProjectResponseDTO.from(projects.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, Map<String, Object> values) {
        Project project = findProject(id);
        Set<String> allowed = Set.of("projectTitle", "description", "ownerId", "techStack", "githubUrl");
        rejectUnknownFields(values, allowed);
        if (values.containsKey("projectTitle")) {
            String title = requiredString(values, "projectTitle");
            if (title.length() > 150) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "projectTitle must not exceed 150 characters");
            project.setProjectTitle(title);
        }
        if (values.containsKey("description")) {
            String description = requiredString(values, "description");
            if (description.length() > 5000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "description must not exceed 5000 characters");
            project.setDescription(description);
        }
        if (values.containsKey("ownerId")) project.setOwner(findDeveloper(idValue(values, "ownerId")));
        if (values.containsKey("techStack")) project.setTechStack(resolveSkills(stringList(values, "techStack")));
        if (values.containsKey("githubUrl")) {
            String url = nullableString(values, "githubUrl");
            if (url != null && !url.matches("(?i)^https?://.+")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "githubUrl must be an HTTP or HTTPS URL");
            project.setGithubUrl(url);
        }
        return ProjectResponseDTO.from(projects.save(project));
    }

    private void apply(Project project, CreateProjectRequestDTO request) {
        project.setProjectTitle(request.getProjectTitle().trim());
        project.setDescription(request.getDescription());
        project.setOwner(findDeveloper(request.getOwnerId()));
        project.setTechStack(resolveSkills(request.getTechStack() == null ? List.of() : request.getTechStack()));
        project.setGithubUrl(request.getGithubUrl());
    }

    private List<Skill> resolveSkills(List<String> names) {
        Map<String, Skill> unique = new LinkedHashMap<>();
        for (String raw : names) {
            String name = raw.trim();
            if (!name.isEmpty()) {
                Skill skill = skills.findByNameIgnoreCase(name).orElseGet(() -> skills.save(new Skill(name, "General")));
                unique.putIfAbsent(skill.getName().toLowerCase(Locale.ROOT), skill);
            }
        }
        return new ArrayList<>(unique.values());
    }

    private Project findProject(Long id) {
        return projects.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }
    private Developer findDeveloper(Long id) {
        return developers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }
    private static void rejectUnknownFields(Map<String, Object> values, Set<String> allowed) {
        if (values == null || values.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PATCH body must contain at least one field");
        Set<String> unknown = new TreeSet<>(values.keySet()); unknown.removeAll(allowed);
        if (!unknown.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported fields: " + unknown);
    }
    private static String requiredString(Map<String, Object> m, String key) {
        Object value = m.get(key);
        if (!(value instanceof String s) || s.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " must be a non-empty string");
        return s.trim();
    }
    private static String nullableString(Map<String, Object> m, String key) {
        Object value = m.get(key);
        if (value == null) return null;
        if (!(value instanceof String s)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " must be a string or null");
        return s.trim().isEmpty() ? null : s.trim();
    }
    private static Long idValue(Map<String, Object> m, String key) {
        Object value = m.get(key);
        if (!(value instanceof Number n) || n.longValue() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " must be a positive integer");
        return n.longValue();
    }
    private static List<String> stringList(Map<String, Object> m, String key) {
        Object value = m.get(key);
        if (value == null) return List.of();
        if (!(value instanceof List<?> list) || list.stream().anyMatch(v -> !(v instanceof String))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " must be an array of strings or null");
        return list.stream().map(String.class::cast).toList();
    }
}
