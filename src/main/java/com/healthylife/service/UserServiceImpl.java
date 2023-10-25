package com.healthylife.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.healthylife.model.Cita;
import com.healthylife.model.Users;
import com.healthylife.repository.CitaRepository;
import com.healthylife.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class UserServiceImpl implements UserService{

	@PersistenceContext
    private EntityManager entityManager;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private CitaRepository citaRepository;
	
	@Override
	public List<Users> ListarAllUser() {
		return userRepository.findAll();
	}

	@Override
	public List<Users> ListarUserDoc() {
		return userRepository.findAllDoctors();
	}

	@Override
	public List<Users> findByidIn(List<Integer> doctorIds) {
		
		return userRepository.findAllById(doctorIds);
	}

	@Override
	public Users getUserByEmail(String email) {
		
		return userRepository.findByEmail(email);
	}

	@Override
	public Users findByid(Integer id) {
		Optional<Users> userOptional = userRepository.findById(id);
		return userOptional.orElse(null);
	}

	@Override
	public List<Users> findBydni(String dni) {
		return userRepository.findByDni(dni);
	}

	@Override
	public Set<String> espDoctor(List<Users> listDoctor) {
		Set<String> yourSet = new HashSet<>();
		for (Users doctor : listDoctor) {
			yourSet.add(doctor.getId_esp().getNom_esp());
		}
		return yourSet;
	}

	@Override
	public Set<Integer> espCita(List<Cita> listCitas) {
		Set<Integer> uniqueIds = new HashSet<>();
		for(Cita cita :listCitas) {
			Users doctores = cita.getId_doctor();
			Integer doctoresIDs = doctores.getId();
			uniqueIds.add(doctoresIDs);
		}
		return uniqueIds;
	}

	@Override
	public Optional<Users> getOptional(Integer id) {
		return userRepository.findById(id);
	}

	@Override
	public void Update(Users users) {
		userRepository.save(users);
		
	}

	@Override
	public void Delete(Integer id) {
		userRepository.deleteById(id);
		
	}

	@Override
	public Users create(Users users) {
		return userRepository.save(users);
	}

	@Override
	public List<Users> ListarUserEfr() {
		return userRepository.findAllEnferm();
	}

	@Override
	public Page<Users> serchUsersDoc(String searchTerm, Pageable pageable) {
		return userRepository.searchUsersDoc(searchTerm, pageable);
	}

	@Override
	public Page<Users> serchUsersEfr(String searchTerm, Pageable pageable) {
		return userRepository.searchUsersEfr(searchTerm, pageable);
	}

	@Override
	public Page<Users> serchUsersPac(String searchTerm, Pageable pageable) {
		return userRepository.searchUsersPac(searchTerm, pageable);
	}

	@Override
	public List<Users> ListarUserPac() {
		return userRepository.findAllPac();
	}

	@Override
	public Page<Users> PageUserDoc(Pageable pageable) {
		return userRepository.PagefindAllDoctors(pageable); 
	}

	@Override
	public Page<Users> PageUserEfr(Pageable pageable) {
		return userRepository.PagefindAllEnferm(pageable);
	}

	@Override
	public Page<Users> PageListarUserPac(Pageable pageable) {
		return userRepository.PagefindAllPac(pageable);
	}

	@Override
	public List<String> listarEspecialidadPaciente(Integer id_paciente) {
		List<Cita> citas = citaRepository.findAllByPacienteId(id_paciente);
		List<String> especialidades = new ArrayList<String>();
		//obtener doctores
		for(Cita c : citas){
			//Integer idDoc = c.getId_doctor().getId();
			if(!especialidades.contains(c.getId_doctor().getId_esp().getNom_esp())){
				especialidades.add(c.getId_doctor().getId_esp().getNom_esp());
			}
		}
		
		return especialidades;
	}

	@Override
	public List<Users> findDoctorsIdEsp(Integer id_esp) {
		return userRepository.findDoctorsByEspecialidad(id_esp);
	}


	/*
	@Override
	public Set<Integer> espCita(List<Cita> listCitas) {
		
		Set<Integer> doctorIds = new HashSet<>(); // Almacena los IDs únicos de los doctores
		for (Cita cita : listCitas) {
			doctorIds.add(cita.getId_doctor());
		}
		return doctorIds;
	}*/
	

}
