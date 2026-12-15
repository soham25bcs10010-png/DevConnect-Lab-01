package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public DeveloperServiceImpl(DeveloperRepository developers, SkillRepository skills) {
        this.developers = developers;
        this.skills = skills;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developers.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long id) {
        return DeveloperResponseDTO.from(findDeveloper(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developers.getDeveloperBySkill(skill.trim()).stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        ensureUniqueContact(request.getEmail(), request.getPhoneNumber(), null);
        Developer developer = new Developer();
        apply(developer, request);
        return DeveloperResponseDTO.from(developers.save(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, CreateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        ensureUniqueContact(request.getEmail(), request.getPhoneNumber(), id);
        apply(developer, request);
        return DeveloperResponseDTO.from(developers.save(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, Map<String, Object> changes) {
        Developer developer = findDeveloper(id);
        Set<String> allowed = Set.of("name", "email", "phoneNumber", "bio", "yearsOfExperience",
                "githubUrl", "linkedInUrl", "skills");
        rejectUnknownFields(changes, allowed);

        String email = stringValue(changes, "email", developer.getEmail()).toLowerCase(Locale.ROOT);
        String phone = stringValue(changes, "phoneNumber", developer.getPhoneNumber());
        ensureUniqueContact(email, phone, id);
        if (changes.containsKey("name")) developer.setName(requiredString(changes, "name"));
        if (changes.containsKey("email")) {
            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email must be valid");
            developer.setEmail(email);
        }
        if (changes.containsKey("phoneNumber")) {
            if (!phone.matches("^\\+[1-9]\\d{6,14}$")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phoneNumber must use E.164 format");
            developer.setPhoneNumber(phone);
        }
        if (changes.containsKey("bio")) {
            String bio = requiredString(changes, "bio");
            if (bio.length() > 2000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "bio must not exceed 2000 characters");
            developer.setBio(bio);
        }
        if (changes.containsKey("yearsOfExperience")) developer.setYearsOfExperience(numberValue(changes, "yearsOfExperience"));
        if (changes.containsKey("githubUrl")) developer.setGitHubURL(nullableString(changes, "githubUrl"));
        if (changes.containsKey("linkedInUrl")) developer.setLinkedInURL(nullableString(changes, "linkedInUrl"));
        if (changes.containsKey("skills")) developer.setSkills(resolveSkills(stringList(changes, "skills")));
        return DeveloperResponseDTO.from(developers.save(developer));
    }

    private void apply(Developer d, CreateDeveloperRequestDTO r) {
        d.setName(r.getName().trim());
        d.setEmail(r.getEmail().trim().toLowerCase(Locale.ROOT));
        d.setPhoneNumber(r.getPhoneNumber().trim());
        d.setBio(r.getBio());
        d.setYearsOfExperience(r.getYearsOfExperience());
        d.setGitHubURL(r.getGithubUrl());
        d.setLinkedInURL(r.getLinkedInUrl());
        d.setSkills(resolveSkills(r.getSkills() == null ? List.of() : r.getSkills()));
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

    private Developer findDeveloper(Long id) {
        return developers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private void ensureUniqueContact(String email, String phone, Long currentId) {
        email = email.toLowerCase(Locale.ROOT);
        boolean duplicate = developers.existsByEmailOrPhoneNumber(email, phone);
        if (currentId != null) {
            Developer existing = findDeveloper(currentId);
            duplicate = (developers.findByEmail(email).filter(d -> !d.getDeveloperId().equals(currentId)).isPresent())
                    || (!existing.getPhoneNumber().equals(phone) && developers.existsByPhoneNumber(phone));
        }
        if (duplicate) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number is already registered");
    }

    private static void rejectUnknownFields(Map<String, Object> values, Set<String> allowed) {
        if (values == null || values.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PATCH body must contain at least one field");
        Set<String> unknown = new TreeSet<>(values.keySet());
        unknown.removeAll(allowed);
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
    private static String stringValue(Map<String, Object> m, String key, String fallback) {
        return m.containsKey(key) ? requiredString(m, key) : fallback;
    }
    private static Double numberValue(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (v == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " cannot be null");
        if (!(v instanceof Number n) || n.doubleValue() < 0 || n.doubleValue() > 60) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " must be between 0 and 60");
        return n.doubleValue();
    }
    private static List<String> stringList(Map<String, Object> m, String key) {
        Object value = m.get(key);
        if (value == null) return List.of();
        if (!(value instanceof List<?> list) || list.stream().anyMatch(v -> !(v instanceof String))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " must be an array of strings or null");
        return list.stream().map(String.class::cast).toList();
    }
}
