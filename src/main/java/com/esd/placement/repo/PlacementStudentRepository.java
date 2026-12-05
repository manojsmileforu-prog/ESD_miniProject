package com.esd.placement.repo;
import com.esd.placement.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PlacementStudentRepository extends JpaRepository<PlacementStudent,Long> { List<PlacementStudent> findByStudentId(Long id); boolean existsByPlacementIdAndStudentId(Long p, Long s); }
