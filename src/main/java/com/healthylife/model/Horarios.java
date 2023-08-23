package com.healthylife.model;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;


@Entity
@Table(name = "horarios")
public class Horarios {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name = "id_doctor", referencedColumnName = "id")
	private Users id_doctor;
	
	@Column(name="horario_entrada")
	private String horario_entrada;
	
	@Column(name="horario_salida")
	private String horario_salida;
	
	@Column(name="turno")
	private String turno;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name="dia")
	private LocalDate dia;

	public Horarios() {
	}

	public Horarios(Integer id, Users id_doctor, String horario_entrada, String horario_salida, String turno,
			LocalDate dia) {
		super();
		this.id = id;
		this.id_doctor = id_doctor;
		this.horario_entrada = horario_entrada;
		this.horario_salida = horario_salida;
		this.turno = turno;
		this.dia = dia;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Users getId_doctor() {
		return id_doctor;
	}

	public void setId_doctor(Users id_doctor) {
		this.id_doctor = id_doctor;
	}

	public String getHorario_entrada() {
		return horario_entrada;
	}

	public void setHorario_entrada(String horario_entrada) {
		this.horario_entrada = horario_entrada;
	}

	public String getHorario_salida() {
		return horario_salida;
	}

	public void setHorario_salida(String horario_salida) {
		this.horario_salida = horario_salida;
	}

	public String getTurno() {
		return turno;
	}

	public void setTurno(String turno) {
		this.turno = turno;
	}

	public LocalDate getDia() {
		return dia;
	}

	public void setDia(LocalDate dia) {
		this.dia = dia;
	}

	
	
	
}
