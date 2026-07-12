package com.pos.repository;

import com.pos.model.entity.TablePos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TablePosRepository extends JpaRepository<TablePos, Long>{
    
}