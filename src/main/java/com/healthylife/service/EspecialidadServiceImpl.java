package com.healthylife.service;

import java.util.List;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.healthylife.model.Especialidad;
import com.healthylife.repository.EspecialidadRepository;

@Service
public class EspecialidadServiceImpl implements EspecialidadService{
	
	@Autowired
	private EspecialidadRepository especialidadRepository;

	@Override
	public List<Especialidad> ListarAllEsp() {
		return especialidadRepository.findAll();
	}

	@Override
	public Especialidad create(Especialidad esp) {
		return especialidadRepository.save(esp);
	}

	@Override
	public Especialidad FindById(Integer id_esp) {
		Optional<Especialidad> espOptional = especialidadRepository.findById(id_esp);
		return espOptional.orElse(null);
	}

	@Override
	public Optional<Especialidad> VerifyNombEsp(String esp) {
		Optional<Especialidad> especialidad = especialidadRepository.findByNomEsp(esp);
		return especialidad;	
	}

	@Override
	public Page<Especialidad> PageEspecialidad(Pageable pageable) {
		return especialidadRepository.PagefindAll(pageable);
	}

	@Override
	public Page<Especialidad> serchEspecialidad(String searchTerm, Pageable pageable) {
		return especialidadRepository.searchEspecialidad(searchTerm,pageable);
	}

	@Override
	public void eliminarEsp(Integer id) {
		especialidadRepository.deleteById(id);
		
	}
	
	

}
