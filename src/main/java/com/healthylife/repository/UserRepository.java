package com.healthylife.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.Users; 
@Repository
public interface UserRepository extends JpaRepository<Users, Integer> {
	
	@Query("SELECT u from Users u WHERE u.id_tipouser.id = 1")
	List<Users> findAllDoctors();
	
	@Query("SELECT u from Users u WHERE u.id_tipouser.id = 2")
	List<Users> findAllEnferm();
	
	@Query("SELECT u from Users u WHERE u.id_tipouser.id = 3")
	List<Users> findAllPac();
	
	@Query("SELECT u FROM Users u WHERE u.dni = :dni")
	List<Users> findByDni(@Param("dni") Integer dni);
	
	@Query("SELECT u FROM Users u WHERE u.email = :email")
	Users findByEmail(@Param("email") String email);
	
	@Query("SELECT u FROM Users u WHERE u.especialidad = :especialidad")
	List<Users> findByEspecialidad(@Param("especialidad") String especialidad);
	
	@Query("SELECT u FROM Users u WHERE " +
	           "(u.dni LIKE %:searchTerm% OR " +
	           "u.especialidad LIKE %:searchTerm% OR " +
	           "u.nombre LIKE %:searchTerm% OR " +
	           "u.apellido LIKE %:searchTerm% OR " +
	           "u.telefono LIKE %:searchTerm% OR " +
	           "u.email LIKE %:searchTerm%) AND "+
	           "u.id_tipouser.id = 1")
	Page<Users>searchUsersDoc(@Param("searchTerm")String searchTerm, Pageable pageable);
	
	@Query("SELECT u FROM Users u WHERE " +
	           "(u.dni LIKE %:searchTerm% OR " +
	           "u.nombre LIKE %:searchTerm% OR " +
	           "u.apellido LIKE %:searchTerm% OR " +
	           "u.telefono LIKE %:searchTerm% OR " +
	           "u.email LIKE %:searchTerm%) AND "+
	           "u.id_tipouser.id = 2")
	List<Users>searchUsersEfr(@Param("searchTerm")String searchTerm);
	
	@Query("SELECT u FROM Users u WHERE " +
	           "(u.dni LIKE %:searchTerm% OR " +
	           "u.nombre LIKE %:searchTerm% OR " +
	           "u.apellido LIKE %:searchTerm% OR " +
	           "u.telefono LIKE %:searchTerm% OR " +
	           "u.email LIKE %:searchTerm%) AND "+
	           "u.id_tipouser.id = 3")
	List<Users>searchUsersPac(@Param("searchTerm")String searchTerm);

	
	@Query("SELECT u from Users u WHERE u.id_tipouser.id = 1")
	Page<Users> PagefindAllDoctors(Pageable pageable);
}
