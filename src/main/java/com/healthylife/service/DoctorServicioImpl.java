package com.healthylife.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.DoctorApi;
import com.healthylife.model.TipoUser;
import com.healthylife.model.ApiIP.API;

@Service
public class DoctorServicioImpl implements DoctorServicio{

	//Cambiar ip de Internet si no funiona 
	API api = new API();
	
	@Override
	public List<DoctorApi> Listar() {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/users";
		ResponseEntity<DoctorApi[]> responseEntity = restTemplate.getForEntity(url, DoctorApi[].class);
		DoctorApi[] doctores = responseEntity.getBody();
		return Arrays.asList(doctores);
	}

	@Override
	public List<DoctorApi> findByid(Integer id) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/users/"+id;
		ResponseEntity<DoctorApi[]> responseEntity = restTemplate.getForEntity(url, DoctorApi[].class);
		DoctorApi[] tipoUsers = responseEntity.getBody();
		return Arrays.asList(tipoUsers);
	}

}
