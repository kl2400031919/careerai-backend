
package com.careerai.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.careerai.dto.AdminStudentResponse;
import com.careerai.dto.ResumeResponse;
import com.careerai.repository.UserRepository;
import com.careerai.repository.ResumeRepository;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;

    public AdminService(
            UserRepository userRepository,
            ResumeRepository resumeRepository) {

        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
    }

    // View all registered students
    public List<AdminStudentResponse> getAllStudents() {

        return userRepository.findAll()
                .stream()
                .map(user -> new AdminStudentResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole()))
                .toList();
    }

    // View all uploaded resumes
    public List<ResumeResponse> getAllResumes() {

        return resumeRepository.findAll()
                .stream()
                .map(resume -> new ResumeResponse(resume))
                .toList();
    }
}
