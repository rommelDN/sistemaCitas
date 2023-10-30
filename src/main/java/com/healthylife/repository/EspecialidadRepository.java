package com.healthylife.repository;


import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.Especialidad;

@Repository
public interface EspecialidadRepository extends JpaRepository<Especialidad,Integer>{
	@Query("SELECT e FROM Especialidad e WHERE e.nom_esp = :esp")
	Optional<Especialidad> findByNomEsp(String esp);

	@Query("SELECT e from Especialidad e")
	Page<Especialidad> PagefindAll(Pageable pageable);
	
	@Query("SELECT e FROM Especialidad e WHERE e.nom_esp LIKE %:searchEsp%")
	Page<Especialidad> searchEspecialidad(@Param("searchEsp")String searchEsp, Pageable pageable);
}
