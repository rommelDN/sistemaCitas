package com.healthylife.service;

import java.util.List;
import java.util.Optional;

import com.healthylife.model.DoctorApi;

public interface DoctorServicio {
	public List<DoctorApi> Listar();
	public List<DoctorApi> findByid(Integer id);
}
