package com.healthylife.service;

import java.util.List;

import com.healthylife.model.TriajeAPi;

public interface TriajeApiService {
	
	public List<TriajeAPi>ListarAllTriajes();
	public TriajeAPi create(TriajeAPi traije);
	public List<TriajeAPi>ListarByidAlltriaje(Integer id_user);
	public List<TriajeAPi>ListarByDNIAlltriaje(Integer dni);

}
