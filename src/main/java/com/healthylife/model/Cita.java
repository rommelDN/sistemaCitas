package com.healthylife.model;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
@Entity
@Table(name = "Citas")
public class Cita {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name = "id_paciente",referencedColumnName = "id")
	private Users id_paciente;
	
	@ManyToOne
	@JoinColumn(name = "id_doctor",referencedColumnName = "id")
	private Users id_doctor;
	
	@Column(name = "estado")
	private boolean estado;
	
	@Column
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date fecha_cita_creada;
	
	@Column
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date fecha_de_cita;
	
	
	@Column(name = "triaje")
	private boolean triaje;
	
	
	@OneToOne(mappedBy = "id_cita") // Relación uno a uno con Receta
    private Receta receta;
	
	private Long precio;
	
	/*@ManyToOne
	@JoinColumn(name = "id_horario", referencedColumnName = "id")
	private Horarios id_horario;*/

	public Cita() {
	}

	public Cita(Integer id, Users id_paciente, Users id_doctor, boolean estado, Date fecha_cita_creada,
			Date fecha_de_cita, boolean triaje, Receta receta, Long precio) {
		super();
		this.id = id;
		this.id_paciente = id_paciente;
		this.id_doctor = id_doctor;
		this.estado = estado;
		this.fecha_cita_creada = fecha_cita_creada;
		this.fecha_de_cita = fecha_de_cita;
		this.triaje = triaje;
		this.receta = receta;
		this.precio = precio;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Users getId_paciente() {
		return id_paciente;
	}

	public void setId_paciente(Users id_paciente) {
		this.id_paciente = id_paciente;
	}

	public Users getId_doctor() {
		return id_doctor;
	}

	public void setId_doctor(Users id_doctor) {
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

	public Receta getReceta() {
		return receta;
	}

	public void setReceta(Receta receta) {
		this.receta = receta;
	}

	public Long getPrecio() {
		return precio;
	}

	public void setPrecio(Long precio) {
		this.precio = precio;
	}

	

	

	

	
	
}
