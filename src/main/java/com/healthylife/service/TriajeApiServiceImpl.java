package com.healthylife.service;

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
import com.healthylife.model.TriajeAPi;
import com.healthylife.model.ApiIP.API;

@Service
public class TriajeApiServiceImpl implements TriajeApiService {
	// Cambiar ip de Internet si no funiona
	API api = new API();

	@Override
	public List<TriajeAPi> ListarAllTriajes() {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/triajes/";
		ResponseEntity<TriajeAPi[]> responseEntity = restTemplate.getForEntity(url, TriajeAPi[].class);
		TriajeAPi[] triajes = responseEntity.getBody();
		return Arrays.asList(triajes);
	}

	@Override
	public TriajeAPi create(TriajeAPi traije) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<TriajeAPi> ListarByidAlltriaje(Integer id_user) {
		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP()+"/api/triajes/"+id_user;
		try {
			ResponseEntity<TriajeAPi[]> responseEntity = restTemplate.getForEntity(apiUrl, TriajeAPi[].class);
			if(responseEntity.getStatusCode()==HttpStatus.OK) {
				TriajeAPi[] triajes = responseEntity.getBody();
				if(triajes != null) {
					return Arrays.asList(triajes);
				}
			}
		} catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Error 404: Triajes no encontrados");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		return Collections.emptyList();
	}

	@Override
	public List<TriajeAPi> ListarByDNIAlltriaje(Integer dni) {
		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP()+"/api/triajes/dni/"+dni+"/";
		try {
			ResponseEntity<TriajeAPi[]> responseEntity = restTemplate.getForEntity(apiUrl, TriajeAPi[].class);
			if(responseEntity.getStatusCode()==HttpStatus.OK) {
				TriajeAPi[] triajes = responseEntity.getBody();
				if(triajes!=null) {
					return Arrays.asList(triajes);
				}
			}
		} catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Error 404: Triajes no encontrados");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		return Collections.emptyList();
	}

}
