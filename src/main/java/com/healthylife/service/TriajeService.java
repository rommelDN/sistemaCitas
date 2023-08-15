package com.healthylife.service;

import java.util.List;

import com.healthylife.model.Triaje;

public interface TriajeService {
	
	public List<Triaje>ListarAllTriajes();
	public Triaje create(Triaje triaje);
	public List<Triaje>ListarByidAlltriaje(Integer id_user);
	public List<Triaje>ListarByDNIAlltriaje(Integer dni);


}
