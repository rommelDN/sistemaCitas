package com.healthylife.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.healthylife.model.Receta;
import com.healthylife.model.Users;
import com.healthylife.repository.RecetaRepository;
import com.healthylife.repository.UserRepository;

@Service
public class RecetaServiceImpl implements RecetaService{
	
	@Autowired 
	private RecetaRepository  recetaRepository;
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public List<Receta> ListasAllRecetas() {
		return recetaRepository.findAll();
	}

	@Override
	public Receta create(Receta receta) {
		return recetaRepository.save(receta);
	}

	@Override
	public Receta ListarByidCitaAllRecetas(Integer id_cita) {
		return recetaRepository.findByidAllRecetas(id_cita);
	}

	@Override
	public List<Receta> findByidIn(List<Integer> idCitas) {
		return recetaRepository.findAllById(idCitas);
	}

	@Override
	public List<Receta> findByid_paciente(Integer id_paciente) {
		return recetaRepository.findByPacienteId(id_paciente);
	}

	// POR ARREGLAR 
	@Override
	public List<Receta> findByIdPacienteAndEspecialidad(Integer id_paciente, String especialidad) {
		List<Users> usersWithEspecialidad = userRepository.findByEspecialidad(especialidad);
		List<Receta> recetasPorEspecialidadYIdPaciente = new ArrayList<>();
		
		for (Users user : usersWithEspecialidad) {
			if (user.getId().equals(id_paciente)) {
				List<Receta> recetasDeUsuario = recetaRepository.findByPacienteId(id_paciente);
				recetasPorEspecialidadYIdPaciente.addAll(recetasDeUsuario);
			}
		}
		return recetasPorEspecialidadYIdPaciente;
	}

	@Override
	public Page<Receta> PageByIdPaciente(Integer id_paciente, Pageable pageable) {
		return recetaRepository.findAllByIdPaciente(id_paciente, pageable);
	}

	@Override
	public Page<Receta> PageRecetasFilterEsp(Integer id, String esp, Pageable pageable) {
		return recetaRepository.PageRecetaFilterEsp(esp, id, pageable);
	}

	@Override
	public Page<Receta> PageRecetasOrderAsc(Integer id_pac, Pageable pageable){
		return recetaRepository.findAllByIdPacienteAsc(id_pac, pageable);
	}
}
