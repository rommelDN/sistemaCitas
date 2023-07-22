package com.healthylife.model;

import java.util.Date;

import org.antlr.v4.runtime.misc.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

public class CitaAPI {
	
	private Integer id_cita;
	@NotNull
	private Integer id_paciente;
	@NotNull
	private Integer id_doctor;
	private boolean estado;
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date fecha_cita_creada;
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date fecha_de_cita;
	private boolean triaje;
	
	public CitaAPI() {
	}

	public CitaAPI(Integer id_cita, Integer id_paciente, Integer id_doctor, boolean estado, Date fecha_cita_creada,
			Date fecha_de_cita, boolean triaje) {
		super();
		this.id_cita = id_cita;
		this.id_paciente = id_paciente;
		this.id_doctor = id_doctor;
		this.estado = estado;
		this.fecha_cita_creada = fecha_cita_creada;
		this.fecha_de_cita = fecha_de_cita;
		this.triaje = triaje;
	}

	public Integer getId_cita() {
		return id_cita;
	}

	public void setId_cita(Integer id_cita) {
		this.id_cita = id_cita;
	}

	public Integer getId_paciente() {
		return id_paciente;
	}

	public void setId_paciente(Integer id_paciente) {
		this.id_paciente = id_paciente;
	}

	public Integer getId_doctor() {
		return id_doctor;
	}

	public void setId_doctor(Integer id_doctor) {
		this.id_doctor = id_doctor;
	}

	public boolean isEstado() {
		return estado;
	}

	public void setEstado(boolean estado) {
		this.estado = estado;
	}

	public Date getFecha_cita_creada() {
		return fecha_cita_creada;
	}

	public void setFecha_cita_creada(Date fecha_cita_creada) {
		this.fecha_cita_creada = fecha_cita_creada;
	}

	public Date getFecha_de_cita() {
		return fecha_de_cita;
	}

	public void setFecha_de_cita(Date fecha_de_cita) {
		this.fecha_de_cita = fecha_de_cita;
	}

	public boolean isTriaje() {
		return triaje;
	}

	public void setTriaje(boolean triaje) {
		this.triaje = triaje;
	}

	

	
	
	
	
	
	
	
}
