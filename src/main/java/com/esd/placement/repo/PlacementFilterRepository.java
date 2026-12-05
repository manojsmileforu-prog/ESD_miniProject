package com.esd.placement.repo;
import com.esd.placement.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PlacementFilterRepository extends JpaRepository<PlacementFilter,Long> { List<PlacementFilter> findByPlacementId(Long id); }
