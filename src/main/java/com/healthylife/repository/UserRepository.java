package com.healthylife.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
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
	List<Users> findByDni(@Param("dni") String dni);
	
	@Query("SELECT u FROM Users u WHERE u.dni = :dni")
	Optional<Users> findByDniUnique(@Param("dni") String dni);
	
	@Query("SELECT u FROM Users u WHERE u.email = :email")
	Users findByEmail(@Param("email") String email);
	
	//POSIBLE ERROR
	@Query("SELECT u FROM Users u WHERE u.id_esp.nom_esp = :especialidad")
	List<Users> findByEspecialidad(@Param("especialidad") String especialidad);
	
	
	@Query("SELECT u FROM Users u WHERE u.id_esp.id = :id_esp AND u.id_tipouser.id = 1 ")
	List<Users> findDoctorsByEspecialidad(@Param("id_esp") Integer id_esp);

	/* Medicos */
	@Query("SELECT u from Users u WHERE u.id_tipouser.id = 1")
	Page<Users> PagefindAllDoctors(Pageable pageable);
	@Query("SELECT u FROM Users u " +
		       "LEFT JOIN u.id_esp e " +
		       "WHERE (u.dni LIKE %:searchTerm% OR " +
		              "e.nom_esp LIKE %:searchTerm% OR " +
		              "u.nombre LIKE %:searchTerm% OR " +
		              "u.apellido LIKE %:searchTerm% OR " +
		              "u.telefono LIKE %:searchTerm% OR " +
		              "u.email LIKE %:searchTerm%) AND " +
		              "u.id_tipouser.id = 1")
		Page<Users> searchUsersDoc(@Param("searchTerm") String searchTerm, Pageable pageable);
	
	/* Enfermeras */
	@Query("SELECT u from Users u WHERE u.id_tipouser.id = 2")
	Page<Users> PagefindAllEnferm(Pageable pageable);
	@Query("SELECT u FROM Users u WHERE " +
	           "(u.dni LIKE %:searchTerm% OR " +
	           "u.nombre LIKE %:searchTerm% OR " +
	           "u.apellido LIKE %:searchTerm% OR " +
	           "u.telefono LIKE %:searchTerm% OR " +
	           "u.id_esp.nom_esp LIKE %:searchTerm% OR " +
	           "u.email LIKE %:searchTerm%) AND "+
	           "u.id_tipouser.id = 2")
	Page<Users>searchUsersEfr(@Param("searchTerm")String searchTerm, Pageable pageable);
	
	/* Pacientes */
	@Query("SELECT u from Users u WHERE u.id_tipouser.id = 3")
	Page<Users> PagefindAllPac(Pageable pageable);
	@Query("SELECT u FROM Users u WHERE " +
	           "(u.dni LIKE %:searchTerm% OR " +
	           "u.nombre LIKE %:searchTerm% OR " +
	           "u.apellido LIKE %:searchTerm% OR " +
	           "u.telefono LIKE %:searchTerm% OR " +
	           "u.email LIKE %:searchTerm%) AND "+
	           "u.id_tipouser.id = 3")
	Page<Users> searchUsersPac(@Param("searchTerm")String searchTerm,Pageable pageable);
	

	
}
