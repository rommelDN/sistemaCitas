package com.healthylife.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import com.healthylife.model.Triaje;

public interface TriajeService {
	
	public List<Triaje>ListarAllTriajes();
	public Triaje create(Triaje triaje);
	public List<Triaje>ListarByidAlltriaje(Integer id_user);
	public List<Triaje>ListarByDNIAlltriaje(String dni);
	public Page<Triaje> PageAllTriaje(Pageable pageable);

	public Page<Triaje> PageTriajesDNI(String dni,Pageable pageable);
}
