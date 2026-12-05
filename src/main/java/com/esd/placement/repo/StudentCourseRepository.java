package com.esd.placement.repo;
import com.esd.placement.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StudentCourseRepository extends JpaRepository<StudentCourse,Long> { List<StudentCourse> findByStudentId(Long id); }
