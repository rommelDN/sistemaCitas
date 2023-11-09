package com.healthylife.service;

import java.util.List;

import com.healthylife.model.HistorialCli;

public interface HistorialCliService {

	public HistorialCli create(HistorialCli historial);

	public List<HistorialCli> ListarByTipoAllInfo(String search);

	public List<HistorialCli> ListarByDNIAllInfo(String dni);

	public List<HistorialCli> ListarByTipoAndDNI(String search, String dni);

	public String obtenerDetallePorId(Integer id);

}
