package com.healthylife.service;

import java.util.*;

import java.util.stream.Collectors;

import com.healthylife.model.CitaAPI;
import org.apache.commons.logging.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.DoctorApi;
import com.healthylife.model.UserApi;
import com.healthylife.model.ApiIP.API;

import jakarta.persistence.Lob;

import org.springframework.util.StringUtils;
@Service
public class UserApiServiceImpl implements UserApiService{
	
	API api = new API();

	@Override
	public List<UserApi> ListarAllUser() {
		
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/users";
		ResponseEntity<UserApi[]> responseEntity = restTemplate.getForEntity(url, UserApi[].class);
		UserApi[] users = responseEntity.getBody();
		return Arrays.asList(users);
	}

	@Override
	public List<UserApi> ListarUserDoc() {
		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP()+"/api/users/by-id-user/1/";
		try {
			ResponseEntity<UserApi[]> responseEntity = restTemplate.getForEntity(apiUrl, UserApi[].class);
			if(responseEntity.getStatusCode() == HttpStatus.OK) {
				UserApi[] users = responseEntity.getBody();
				if(users != null) {
					return Arrays.asList(users);
				}
			}
		} catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Error 404: Doctores no encontrados");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		
		return Collections.emptyList();
		
	}

	@Override
	public List<UserApi> findByidIn(List<Integer> doctorIds) {
		List<UserApi> users = new ArrayList<>();
	    RestTemplate restTemplate = new RestTemplate();

	    for (Integer id : doctorIds) {
	        String apiUrl = api.getIP() + "/api/users/" + id;
	        ResponseEntity<UserApi> responseEntity = restTemplate.getForEntity(apiUrl, UserApi.class);
	        UserApi user = responseEntity.getBody();
	        users.add(user);
	    }

	    return users;
	}

	@Override
	public UserApi getUserByEmail(String email) {
		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP()+"/api/users/by-email/{email}/";
		Map<String, String> params = new HashMap<>();
		params.put("email", email);
		// Verificar si se encontró un usuario con el email especificado
		try {
			UserApi user = restTemplate.getForObject(apiUrl, UserApi.class, params);
			return user;
		} catch (HttpClientErrorException.NotFound ex) {
			return null;
		}
	}


	@Override
	public UserApi findByid(Integer id) {
		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP() + "/api/users/" + id;
		ResponseEntity<UserApi> responseEntity = restTemplate.getForEntity(apiUrl, UserApi.class);
		UserApi user = responseEntity.getBody();
		return user;
	}

	@Override
	public List<UserApi> findBydni(Integer dni) {
		String apiUrl = api.getIP() + "/api/users/dni/" + dni;
    	RestTemplate restTemplate = new RestTemplate();
    	ResponseEntity<UserApi[]> responseEntity = restTemplate.getForEntity(apiUrl, UserApi[].class);
    	UserApi[] users = responseEntity.getBody();
		return Arrays.asList(users);
	}

	@Override
	public Set<String> espDoctor(List<UserApi> listDoctor) {

		Set<String> yourSet = new HashSet<>();
		for (UserApi doctor : listDoctor) {
			yourSet.add(doctor.getEspecialidad());
		}
		return yourSet;
	}

	@Override
	public Set<Integer> espCita(List<CitaAPI> listCitas) {

		Set<Integer> doctorIds = new HashSet<>(); // Almacena los IDs únicos de los doctores
		for (CitaAPI cita : listCitas) {
			doctorIds.add(cita.getId_doctor());
		}
		return doctorIds;
	}


}
