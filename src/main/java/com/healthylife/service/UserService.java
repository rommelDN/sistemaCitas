package com.healthylife.service;


import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.*;

import com.healthylife.model.Cita;
import com.healthylife.model.Users;

public interface UserService {
	public List<Users> ListarAllUser();
	public List<Users> ListarUserDoc();
	public List<Users> ListarUserEfr();
	List<Users> findByidIn(List<Integer> doctorIds);
	public Users getUserByEmail(String email);
	public Users findByid(Integer id);
	public List<Users> findBydni(String dni);
	public Optional<Users> findBydniUnique(String dni);
	public Set<String> espDoctor(List<Users> listDoctor);
	public Set<Integer> espCita(List<Cita> listCitas);
	
	public Optional<Users>getOptional(Integer id);
	public void Update(Users users);
	
	public void Delete(Integer id);
	
	public Users create(Users users);
	
	public List<Users> ListarUserPac();
	
	public List<String> listarEspecialidadPaciente(Integer id_paciente);
	
	public List<Users> findDoctorsIdEsp(Integer id_esp);
	
	/* Pagination */
	public Page<Users> PageUserDoc(Pageable pageable);
	public Page<Users> serchUsersDoc(String searchTerm, Pageable pageable);
	
	public Page<Users> PageUserEfr(Pageable pageable);
	public Page<Users> serchUsersEfr(String searchTerm, Pageable pageable);
	
	public Page<Users> PageListarUserPac(Pageable pageable);
	public Page<Users> serchUsersPac(String searchTerm, Pageable pageable);
	public void eliminarUser(Integer id);
	
}
