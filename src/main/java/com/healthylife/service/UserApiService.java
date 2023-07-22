package com.healthylife.service;

import java.util.List;
import java.util.Set;

import com.healthylife.model.CitaAPI;
import com.healthylife.model.UserApi;


public interface UserApiService{

	public List<UserApi> ListarAllUser();
	public List<UserApi> ListarUserDoc();
	List<UserApi> findByidIn(List<Integer> doctorIds);
	public UserApi getUserByEmail(String email);
	public UserApi findByid(Integer id);
	public List<UserApi> findBydni(Integer dni);
	public Set<String> espDoctor(List<UserApi> listDoctor);
	public Set<Integer> espCita(List<CitaAPI> listCitas);
}
