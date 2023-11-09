package com.healthylife.service;

import java.util.List;
import java.util.Optional;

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
	@Override
	public List<HistorialCli> ListarByTipoAllInfo(String search) {
		return historialCliRepository.findByTipoRegis(search);
	}
	@Override
	public List<HistorialCli> ListarByDNIAllInfo(String dni) {
		return historialCliRepository.findByDni(dni);
	}
	@Override
	public List<HistorialCli> ListarByTipoAndDNI(String search, String dni) {
		return historialCliRepository.findByTipoRegisAndDni(search,dni);
	}
	@Override
	public String obtenerDetallePorId(Integer id) {
		Optional<HistorialCli> historialOptional = historialCliRepository.findById(id);

	    if (historialOptional.isPresent()) {
	        HistorialCli historial = historialOptional.get();
	        return historial.getDetalle();
	    } else {
	        // Si no se encuentra el historial, puedes manejarlo como desees
	        return "Historial no encontrado" + id;
	    }
	}

}
