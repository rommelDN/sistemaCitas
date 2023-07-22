package com.healthylife.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpEntity;

import com.healthylife.model.CitaAPI;
import com.healthylife.model.ApiIP.API;

@Service
public class CitaApiServiceImpl implements CitaApiService {
	
	//Cambiar ip de Internet si no funiona 
	API api = new API();
	
	@Override
	public List<CitaAPI> ListarAllCita() {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/citas/";
		ResponseEntity<CitaAPI[]> responseEntity = restTemplate.getForEntity(url, CitaAPI[].class);
		CitaAPI[] citas = responseEntity.getBody();
		return Arrays.asList(citas);
	}


	@Override
	public CitaAPI create(CitaAPI cita) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/citas"; 
		
		// Configura las cabeceras de la solicitud
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // Crea el objeto de solicitud con los campos requeridos
        HttpEntity<CitaAPI> requestEntity = new HttpEntity<>(cita, headers);
        
        // Realiza la solicitud POST
        ResponseEntity<CitaAPI> responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, CitaAPI.class);
		
     // Obtiene la respuesta del servidor
        if (responseEntity.getStatusCode().is2xxSuccessful()) {
            return responseEntity.getBody();
        } else {
            // Maneja el caso de error en la solicitud
            throw new RuntimeException("Error al crear la cita: " + responseEntity.getStatusCode());
        }
	}

	@Override
	public List<CitaAPI> ListarByidAllcitas(Integer id_paciente) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/citas/by-id-paciente/"+id_paciente+"/";
		try {
			ResponseEntity<CitaAPI[]> responseEntity = restTemplate.getForEntity(url, CitaAPI[].class);
			if(responseEntity.getStatusCode()==HttpStatus.OK) {
				CitaAPI[] citasById_paciente = responseEntity.getBody();
				if(citasById_paciente != null) {
					return Arrays.asList(citasById_paciente);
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
	public List<CitaAPI> ListarCitasByEspecialidad(String especialidad) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/citas/especialidad/"+especialidad+"/";
		try {
			ResponseEntity<CitaAPI[]> responseEntity = restTemplate.getForEntity(url, CitaAPI[].class);
			if(responseEntity.getStatusCode()==HttpStatus.OK) {
				CitaAPI[] citasByEspecialidad = responseEntity.getBody();
				if(citasByEspecialidad != null) {
					return Arrays.asList(citasByEspecialidad);
				}
			}
		} catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Error 404: Citas no encontradas");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		return Collections.emptyList();
	}


	@Override
	public List<CitaAPI> ListarCitasByDoctor(Integer id_doctor) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/citas/id-doctor/"+id_doctor+"/";
		try {
			ResponseEntity<CitaAPI[]> responseEntity = restTemplate.getForEntity(url, CitaAPI[].class);
			if(responseEntity.getStatusCode()==HttpStatus.OK) {
				CitaAPI[] citas = responseEntity.getBody();
				if(citas != null) {
					return Arrays.asList(citas);
				}
			}
		} catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Error 404: Citas no encontradas");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		return Collections.emptyList();
	}


	@Override
	public List<CitaAPI> CitasByEspecialidadAndPaciente(String especialidad, Integer id_paciente) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/citas/especialidad-id_paciente/"+especialidad+"/"+id_paciente+"/"; //Id del paciente que inicia sesion
		try {
			ResponseEntity<CitaAPI[]> responseEntity = restTemplate.getForEntity(url, CitaAPI[].class);
			if(responseEntity.getStatusCode()==HttpStatus.OK) {
				CitaAPI[] citas = responseEntity.getBody();
				if(citas != null) {
					return Arrays.asList(citas);
				}
			}
		}catch (HttpClientErrorException.NotFound ex) {
			System.out.println("Error: No se encontro citas segun los parametros que ingresaste");
		}catch (RestClientException ex) {
			System.out.println("Error en la comunicación con la API: " + ex.getMessage());
		}
		return Collections.emptyList();
	}

	@Override
	public void delete(Integer citaId) {
		RestTemplate restTemplate = new RestTemplate();
		String url = api.getIP()+"/api/citas/" + citaId;
		restTemplate.delete(url);
	}


	@Override
	public CitaAPI FindCitaById(Integer id_cita) {
		RestTemplate restTemplate = new RestTemplate();
		String apiUrl = api.getIP()+"/api/citas/"+id_cita;
		CitaAPI cita = restTemplate.getForObject(apiUrl, CitaAPI.class);
		return cita;
	}

}
