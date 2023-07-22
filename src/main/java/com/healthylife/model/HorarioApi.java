package com.healthylife.model;

public class HorarioApi {
	private Integer id_horario;
	private Integer id_doctor;
	private String horario_entrada;
	private String horario_salida;
	private String turno;
	private String dia;
	
	
	public HorarioApi() {
	}


	public HorarioApi(Integer id_horario, Integer id_doctor, String horario_entrada, String horario_salida,
			String turno, String dia) {
		super();
		this.id_horario = id_horario;
		this.id_doctor = id_doctor;
		this.horario_entrada = horario_entrada;
		this.horario_salida = horario_salida;
		this.turno = turno;
		this.dia = dia;
	}


	public Integer getId_horario() {
		return id_horario;
	}


	public void setId_horario(Integer id_horario) {
		this.id_horario = id_horario;
	}


	public Integer getId_doctor() {
		return id_doctor;
	}


	public void setId_doctor(Integer id_doctor) {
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


	public String getDia() {
		return dia;
	}


	public void setDia(String dia) {
		this.dia = dia;
	}
	
	
	
	
}
