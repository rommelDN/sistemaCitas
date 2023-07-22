package com.healthylife.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.CitaAPI;
import com.healthylife.model.RecetaApi;
import com.healthylife.model.TriajeAPi;
import com.healthylife.model.ApiIP.API;

@Service
public class RecetaApiServiceImpl implements RecetaApiService{
	//Cambiar ip de Internet si no funiona 
		API api = new API();
	@Override
	public List<RecetaApi> ListasAllRecetas() {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/recetas/";
		ResponseEntity<RecetaApi[]> responseEntity = restTemplate.getForEntity(url, RecetaApi[].class);
		RecetaApi[] recetas = responseEntity.getBody();
		return Arrays.asList(recetas);
	}

	@Override
	public RecetaApi create(RecetaApi receta) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<RecetaApi> ListarByidAllRecetas(Integer id_cita) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/recetas/by-id-cita/"+id_cita+"/";
		ResponseEntity<RecetaApi[]> responseEntity = restTemplate.getForEntity(url, RecetaApi[].class);
		RecetaApi[] recetas = responseEntity.getBody();
		return Arrays.asList(recetas);
	}
	

	//@Override
	//public RecetaApi findByid_cita(Integer id_cita) {
	//	RestTemplate restTemplate = new RestTemplate();
	//	String url = api.getIP()+"/api/recetas/by-id-cita/"+id_cita+"/";
	//	ResponseEntity<RecetaApi> responseEntity = restTemplate.getForEntity(url, RecetaApi.class);
	//	RecetaApi receta = responseEntity.getBody();
	//	return receta;
	//}

	@Override
	public List<RecetaApi> findByidIn(List<Integer> idCitas) {
		List<RecetaApi> recetas = new ArrayList<>();;
		RestTemplate restTemplate = new RestTemplate();
		for(Integer id : idCitas) {
			String url = api.getIP()+"/api/recetas/by-id-cita/"+id+"/";
			ResponseEntity<RecetaApi> responseEntity = restTemplate.getForEntity(url, RecetaApi.class);
			RecetaApi receta = responseEntity.getBody();
			recetas.add(receta);
		}
		return recetas;
	}

	@Override
	public List<RecetaApi> findByid_paciente(Integer id_paciente) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/recetas/by-id-paciente/"+ id_paciente +"/";
		try {
			ResponseEntity<RecetaApi[]> responseEntity = restTemplate.getForEntity(url, RecetaApi[].class);
			if(responseEntity.getStatusCode() == HttpStatus.OK) {
				RecetaApi[] recetas = responseEntity.getBody();
				if(recetas != null) {
					return Arrays.asList(recetas);
				}
			}
		} catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Error 404: Recurso no encontrado");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		
		return Collections.emptyList();
		
	}

	@Override
	public List<RecetaApi> findByIdPacienteAndEspecialidad(Integer id_paciente, String especialidad) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/recetas/id_paciente/especialidad/"+id_paciente+"/"+especialidad+"/";
		try {
			ResponseEntity<RecetaApi[]> responseEntity = restTemplate.getForEntity(url, RecetaApi[].class);
			if(responseEntity.getStatusCode()==HttpStatus.OK) {
				RecetaApi[] recetas = responseEntity.getBody();
				if(recetas != null) {
					return Arrays.asList(recetas);
				}
			}
		} catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Recetas no encontradas en la url, ingresa parametros validos");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		return Collections.emptyList();
	}
}
