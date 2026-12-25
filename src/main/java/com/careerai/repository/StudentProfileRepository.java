
package com.careerai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.careerai.entity.StudentProfile;

public interface StudentProfileRepository
        extends JpaRepository<StudentProfile, Long> {

    boolean existsByUserId(Long userId);

    StudentProfile findByUserId(Long userId);
}
