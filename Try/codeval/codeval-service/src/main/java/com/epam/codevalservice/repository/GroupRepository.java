package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Long> {

    Optional<Group> findByName(String name);

    boolean existsByName(String name);

    List<Group> findByNameContainingIgnoreCase(String partial);
}

