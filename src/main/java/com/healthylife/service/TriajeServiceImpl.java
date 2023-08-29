package com.healthylife.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.healthylife.model.Triaje;
import com.healthylife.model.Users;
import com.healthylife.repository.TriajeRepository;
import com.healthylife.repository.UserRepository;

@Service
public class TriajeServiceImpl implements TriajeService{
	
	@Autowired
	private TriajeRepository triajeRepository;
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public List<Triaje> ListarAllTriajes() {
		return triajeRepository.findAll();
	}

	@Override
	public Triaje create(Triaje triaje) {
		return triajeRepository.save(triaje);
	}

	@Override
	public List<Triaje> ListarByidAlltriaje(Integer id_user) {
		return triajeRepository.findAllByIdPaciente(id_user);
	}

	@Override
	public List<Triaje> ListarByDNIAlltriaje(Integer dni) {
		
		List<Users> userWhitDni = userRepository.findByDni(dni);
		List<Triaje> triajesPorDni = new ArrayList<>();
		
		for(Users user: userWhitDni) {
			List<Triaje> triajesDeUsuario = triajeRepository.findAllByIdPaciente(user.getId());
			triajesPorDni.addAll(triajesDeUsuario);
		}
		return triajesPorDni;
	}

	@Override
	public Page<Triaje> PageAllTriaje(Pageable pageable) {
		return triajeRepository.findAll(pageable);
	}

	@Override
	public Page<Triaje> PageTriajesDNI(Integer dni, Pageable pageable) {
		return triajeRepository.findAllTriajesDNI(dni, pageable);
	}

	
	
}
