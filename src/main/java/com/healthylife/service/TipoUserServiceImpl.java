package com.healthylife.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.TipoUser;
import com.healthylife.model.ApiIP.API;

@Service
public class TipoUserServiceImpl implements TipoUserService {

	//Cambiar ip de Internet si no funiona 
	API api = new API();
	
	@Override
	public List<TipoUser> Listar() {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/tipoUsuarios";
		ResponseEntity<TipoUser[]> responseEntity = restTemplate.getForEntity(url, TipoUser[].class);
		TipoUser[] tipoUsers = responseEntity.getBody();
		return Arrays.asList(tipoUsers);
	}

	@Override
	public List<TipoUser> findByid(Long id) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/tipoUsuarios/"+id;
		ResponseEntity<TipoUser[]> responseEntity = restTemplate.getForEntity(url, TipoUser[].class);
		TipoUser[] tipoUsers = responseEntity.getBody();
		return Arrays.asList(tipoUsers);
	}
	
	

}
