package com.healthylife.service;

import java.util.List;

import com.healthylife.model.TipoUser;

public interface TipoUserService {
	
	public List<TipoUser> Listar();
	public TipoUser findByid(Integer id);
	

}
