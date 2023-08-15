package com.healthylife.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.healthylife.model.TipoUser;
import com.healthylife.repository.TipoUserRepository;

@Service
public class TipoUserServiceImpl implements TipoUserService {
	
	
	@Autowired
	private TipoUserRepository tipoUserRepository;
	
	
	@Override
	public List<TipoUser> Listar() {
		return tipoUserRepository.findAll();
		
	}

	@Override
	public TipoUser findByid(Integer id) {
		Optional<TipoUser> tipoUserOptional = tipoUserRepository.findById(id);
        return tipoUserOptional.orElse(null);
	}
	
	

}
