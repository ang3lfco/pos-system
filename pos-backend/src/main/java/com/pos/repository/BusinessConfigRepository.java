package com.pos.repository;

import com.pos.model.entity.BusinessConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BusinessConfigRepository extends JpaRepository<BusinessConfig, Long>{
    Optional<BusinessConfig> findByKey(String key);
}