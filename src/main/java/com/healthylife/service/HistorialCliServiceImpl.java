package com.healthylife.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.healthylife.model.HistorialCli;
import com.healthylife.repository.HistorialCliRepository;

@Service
public class HistorialCliServiceImpl implements HistorialCliService {

	@Autowired
	private HistorialCliRepository historialCliRepository;
	@Override
	public HistorialCli create(HistorialCli historial) {
		return historialCliRepository.save(historial);
	}

}
