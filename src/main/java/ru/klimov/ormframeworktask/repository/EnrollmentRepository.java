package ru.klimov.ormframeworktask.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.klimov.ormframeworktask.enitty.Enrollment;
import ru.klimov.ormframeworktask.enitty.keys.EnrollmentId;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, EnrollmentId> {

    Optional<Enrollment> findByCourseIdAndUserId(UUID courseId, UUID userId);

    void deleteByCourseIdAndUserId(UUID courseId, UUID userId);
}
