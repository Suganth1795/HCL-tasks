package com.hcl.courses.service;

import com.hcl.courses.dto.CourseDto.CourseResponse;
import com.hcl.courses.dto.CourseDto.CreateCourseRequest;
import com.hcl.courses.entity.Course;
import com.hcl.courses.repository.CourseRepository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<CourseResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Optional<CourseResponse> findById(Long id) {
        return repository.findById(id).map(this::toResponse);
    }

    @Transactional
    public CourseResponse create(CreateCourseRequest request) {
        Course saved = repository.save(new Course(request.code(), request.title(), request.fee()));
        return toResponse(saved);
    }

    @Transactional
    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(course.getId(), course.getCode(), course.getTitle(), course.getFee());
    }
}
