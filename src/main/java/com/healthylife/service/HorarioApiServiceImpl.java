package com.healthylife.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.healthylife.model.CitaAPI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.HorarioApi;
import com.healthylife.model.ApiIP.API;

@Service
public class HorarioApiServiceImpl implements HorarioApiService{

	//Cambiar ip de Internet si no funiona 
	API api = new API();
	
	@Override
	public List<HorarioApi> ListarAllHorario() {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/horarios/";
		ResponseEntity<HorarioApi[]> responseEntity = restTemplate.getForEntity(url, HorarioApi[].class);
		HorarioApi[] horarios = responseEntity.getBody();
		return Arrays.asList(horarios);
	}

	@Override
	public List<HorarioApi> ListarHorariosById(Integer id_doctor) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/citas/horarios-id-doctor/"+id_doctor+"/";
		try {
			ResponseEntity<HorarioApi[]> responseEntity = restTemplate.getForEntity(url, HorarioApi[].class);
			if(responseEntity.getStatusCode()== HttpStatus.OK) {
				HorarioApi[] ListaHorariosById = responseEntity.getBody();
				if(ListaHorariosById != null) {
					return Arrays.asList(ListaHorariosById);
				}
			}
		} catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Error 404: Recurso no encontrado");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		return Collections.emptyList();
	}


}
