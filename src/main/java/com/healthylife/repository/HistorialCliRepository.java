package com.healthylife.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.healthylife.model.HistorialCli;


@Repository
public interface HistorialCliRepository extends JpaRepository<HistorialCli, Integer>{

}
