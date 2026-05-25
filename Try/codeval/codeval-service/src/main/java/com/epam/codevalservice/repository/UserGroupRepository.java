package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UserGroupRepository extends JpaRepository<UserGroup, Long> {

    List<UserGroup> findByGroupId(Long groupId);

    List<UserGroup> findByUserId(Long userId);

    Optional<UserGroup> findByGroupIdAndUserId(Long groupId, Long userId);

    boolean existsByGroupIdAndUserId(Long groupId, Long userId);

    @Transactional
    void deleteByGroupId(Long groupId);

    @Transactional
    void deleteByGroupIdAndUserId(Long groupId, Long userId);
}


