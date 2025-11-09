package ru.klimov.ormframeworktask.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import ru.klimov.ormframeworktask.dto.UserDto;
import ru.klimov.ormframeworktask.enitty.*;
import ru.klimov.ormframeworktask.payload.UserPayload;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "profileId", source = "profile.id")
    @Mapping(target = "courseIds", source = "courses", qualifiedByName = "mapCoursesToIds")
    @Mapping(target = "enrollmentIds", source = "enrollments", qualifiedByName = "mapEnrollmentsToIds")
    @Mapping(target = "submissionIds", source = "submissions", qualifiedByName = "mapSubmissionsToIds")
    @Mapping(target = "quizSubmissionIds", source = "quizSubmissions", qualifiedByName = "mapQuizSubmissionsToIds")
    @Mapping(target = "courseReviewIds", source = "courseReviews", qualifiedByName = "mapCourseReviewsToIds")
    UserDto toDto(User user);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "name", source = "payload.name")
    @Mapping(target = "email", source = "payload.email")
    @Mapping(target = "role", source = "payload.role")
    @Mapping(target = "profile", source = "profile")
    @Mapping(target = "courses", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "submissions", ignore = true)
    @Mapping(target = "quizSubmissions", ignore = true)
    @Mapping(target = "courseReviews", ignore = true)
    User toEntity(UserPayload payload, Profile profile);

    @Named("mapCoursesToIds")
    default List<UUID> mapCoursesToIds(List<Course> courses) {
        return courses == null ? Collections.emptyList() : courses.stream()
                .map(Course::getId)
                .toList();
    }

    @Named("mapEnrollmentsToIds")
    default List<UUID> mapEnrollmentsToIds(List<Enrollment> enrollments) {
        return enrollments == null ? Collections.emptyList() : enrollments.stream()
                .map(Enrollment::getCourse)
                .map(Course::getId)
                .toList();
    }

    @Named("mapSubmissionsToIds")
    default List<UUID> mapSubmissionsToIds(List<Submission> submissions) {
        return submissions == null ? Collections.emptyList() : submissions.stream()
                .map(Submission::getId)
                .toList();
    }

    @Named("mapQuizSubmissionsToIds")
    default List<UUID> mapQuizSubmissionsToIds(List<QuizSubmission> quizSubmissions) {
        return quizSubmissions == null ? Collections.emptyList() : quizSubmissions.stream()
                .map(QuizSubmission::getId)
                .toList();
    }

    @Named("mapCourseReviewsToIds")
    default List<UUID> mapCourseReviewsToIds(List<CourseReview> courseReviews) {
        return courseReviews == null ? Collections.emptyList() : courseReviews.stream()
                .map(CourseReview::getId)
                .toList();
    }
}
