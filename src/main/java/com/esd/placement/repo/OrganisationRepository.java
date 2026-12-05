package com.esd.placement.repo;
import com.esd.placement.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface OrganisationRepository extends JpaRepository<Organisation,Long> { boolean existsByNameIgnoreCase(String name); }