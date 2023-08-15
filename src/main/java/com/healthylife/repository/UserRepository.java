package com.healthylife.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.Users;
@Repository
public interface UserRepository extends JpaRepository<Users, Integer> {
	
	@Query("SELECT u from User u WHERE u.id_tipouser.id_tipouser = 100")
	List<Users> findAllDoctors();
	
	@Query("SELECT u FROM User u WHERE u.dni = :dni")
	List<Users> findByDni(@Param("dni") Integer dni);
	
	@Query("SELECT u FROM User u WHERE u.email = :email")
	Users findByEmail(@Param("email") String email);
	
	@Query("SELECT u FROM User u WHERE u.especialidad = :especialidad")
	List<Users> findByEspecialidad(@Param("especialidad") String especialidad);
	

}
