package com.healthylife.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import com.healthylife.model.Cita;
import com.healthylife.model.Users;
import com.healthylife.repository.CitaRepository;
import com.healthylife.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class CitaServiceImpl implements CitaService{
	
	@PersistenceContext
    private EntityManager entityManager;
	
	@Autowired
	private CitaRepository citaRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	
	@Override
	public List<Cita> ListarAllCita() {
		return citaRepository.findAll();
	}

	@Override
	public Cita create(Cita cita) {
		return citaRepository.save(cita);
	}

	@Override
	public List<Cita> ListarByidAllcitas(Integer id_paciente) {
		return citaRepository.findAllByPacienteId(id_paciente);
	}

	@Override
	public List<Cita> ListarCitasByEspecialidad(String especialidad ) {
		List<Users> usersWithEspecialidad = userRepository.findByEspecialidad(especialidad);
		List<Cita> citasPorEspecialidad = new ArrayList<>();
		
		for (Users user : usersWithEspecialidad) {
            List<Cita> citasDeUsuario = citaRepository.findAllByIdDoctor(user.getId());
            citasPorEspecialidad.addAll(citasDeUsuario);
        }
	

        return citasPorEspecialidad;
	}

	@Override
	public List<Cita> ListarCitasByDoctor(Integer id_doctor) {
		return citaRepository.findAllByIdDoctor(id_doctor);
	}

	@Override
	public List<Cita> CitasByEspecialidadAndPaciente(String especialidad, Integer id_paciente) {
		List<Users> usersWithEspecialidad = userRepository.findByEspecialidad(especialidad);
		List<Cita> citasPorEspecialidadYIdPaciente = new ArrayList<>();
		
		for (Users user : usersWithEspecialidad) {
            if (user.getId().equals(id_paciente)) {
                List<Cita> citasDeUsuario = citaRepository.findAllByPacienteId(id_paciente);
                citasPorEspecialidadYIdPaciente.addAll(citasDeUsuario);
            }
        }
		
		return citasPorEspecialidadYIdPaciente;
	}

	@Override
	public void delete(Integer citaId) {
		citaRepository.deleteById(citaId);
		
	}

	@Override
	public Cita FindCitaById(Integer id_cita) {
		Optional<Cita> citaOptional = citaRepository.findById(id_cita);
		return citaOptional.orElse(null);
	}

	@Override
	public Page<Cita> searchCita(String searchTerm, Pageable pageable) {
		return citaRepository.searchCita(searchTerm, pageable);
	}

	@Override
	public List<Cita> searchCitaFech(Date searchDate) {
		return citaRepository.searchCitaDate(searchDate);
	}

	@Override
	public Page<Cita> ListarByIdPaciente(Integer id_paciente, Pageable pageable) {
		return citaRepository.findByIdPaciente(id_paciente, pageable);
	}

	@Override
	public Page<Cita> ListarByIdDoctor(Integer id_doctor, Pageable pageable){
		return citaRepository.findByIdDoctor(id_doctor, pageable);
	}

	@Override
	public Page<Cita> ListarAllCitas(Pageable pageable) {
		return citaRepository.findAll(pageable);
	}

	@Override
	public Page<Cita> PageListarByEspecialidad(Integer id_doctor, Integer id_paciente, Pageable pageable) {
		return citaRepository.PagefindAllByEspecialidad(id_doctor, id_paciente, pageable);
	}

	@Override
	public Page<Cita> PageCitasByEspecialidadAndUser(String especialidad, Integer id, Pageable pageable) {
		return citaRepository.PageCitasByEspecialidadUser(especialidad, id, pageable);
	}
	 
	
	
}
