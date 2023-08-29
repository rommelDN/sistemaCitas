package com.healthylife.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.Triaje;
@Repository
public interface TriajeRepository extends JpaRepository<Triaje, Long> {
	
	@Query("SELECT  t FROM Triaje t WHERE t.id_user.id = :id_user")
	List<Triaje> findAllByIdPaciente(@Param("id_user") Integer id_user);

	//@Query("SELECT t FROM Triaje t JOIN Users u ON t.id_user = u.id WHERE u.dni = :dni ORDER BY t.fecha_realizado DESC")
	@Query("SELECT t FROM Triaje t WHERE t.id_user.dni = :dni ORDER BY t.fecha DESC")
	Page<Triaje> findAllTriajesDNI(@Param("dni") Integer dni, Pageable pageable);
}
