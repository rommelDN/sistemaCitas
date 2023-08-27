package com.healthylife.service;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.healthylife.model.Cita;
import com.healthylife.model.Users;

public interface UserService {
	public List<Users> ListarAllUser();
	public List<Users> ListarUserDoc();
	public List<Users> ListarUserEfr();
	List<Users> findByidIn(List<Integer> doctorIds);
	public Users getUserByEmail(String email);
	public Users findByid(Integer id);
	public List<Users> findBydni(Integer dni);
	public Set<String> espDoctor(List<Users> listDoctor);
	public Set<Integer> espCita(List<Cita> listCitas);
	
	public Optional<Users>getOptional(Integer id);
	public void Update(Users users);
	
	public void Delete(Integer id);
	
	public Users create(Users users);
	
	public List<Users>serchUsersDoc(String searchTerm);
	
	public List<Users>serchUsersEfr(String searchTerm);
	
	public List<Users>serchUsersPac(String searchTerm);
	public List<Users> ListarUserPac();
}
