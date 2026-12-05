package com.esd.placement.repo;
import com.esd.placement.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StudentRepository extends JpaRepository<Student,Long> { Optional<Student> findByEmail(String e); }
