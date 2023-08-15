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
import jakarta.persistence.Table;


@Entity
@Table(name = "triajes")
public class Triaje {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne
	@JoinColumn(name = "id_user",referencedColumnName = "id")
	private Users id_user;
	
	@Column(name = "edad",nullable = false,length = 200)
	private Integer edad;
	
	@Column(name = "tipo_sanguineo",nullable = false,length = 10)
	private String tipo_sanguineo;
	
	@Column(name = "talla",nullable = false)
	private double talla;
	
	@Column(name = "talla",nullable = false)
	private double peso;
	
	@Column(name = "imc",nullable = false)
	private double imc;
	
	@Column(name = "presion_arterial",nullable = false)
	private Integer presion_arterial;
	
	@Column(name = "fecha_realizado",nullable = false)
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date fecha;
	
	@Column(name = "nivel_prio",nullable = false)
	private String nivel;
	
	@Column(name = "motivo")
	private String motivo;

	public Triaje() {
	}

	public Triaje(Long id, Users id_user, Integer edad, String tipo_sanguineo, double talla, double peso, double imc,
			Integer presion_arterial, Date fecha, String nivel, String motivo) {
		super();
		this.id = id;
		this.id_user = id_user;
		this.edad = edad;
		this.tipo_sanguineo = tipo_sanguineo;
		this.talla = talla;
		this.peso = peso;
		this.imc = imc;
		this.presion_arterial = presion_arterial;
		this.fecha = fecha;
		this.nivel = nivel;
		this.motivo = motivo;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Users getId_user() {
		return id_user;
	}

	public void setId_user(Users id_user) {
		this.id_user = id_user;
	}

	public Integer getEdad() {
		return edad;
	}

	public void setEdad(Integer edad) {
		this.edad = edad;
	}

	public String getTipo_sanguineo() {
		return tipo_sanguineo;
	}

	public void setTipo_sanguineo(String tipo_sanguineo) {
		this.tipo_sanguineo = tipo_sanguineo;
	}

	public double getTalla() {
		return talla;
	}

	public void setTalla(double talla) {
		this.talla = talla;
	}

	public double getPeso() {
		return peso;
	}

	public void setPeso(double peso) {
		this.peso = peso;
	}

	public double getImc() {
		return imc;
	}

	public void setImc(double imc) {
		this.imc = imc;
	}

	public Integer getPresion_arterial() {
		return presion_arterial;
	}

	public void setPresion_arterial(Integer presion_arterial) {
		this.presion_arterial = presion_arterial;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public String getMotivo() {
		return motivo;
	}

	public void setMotivo(String motivo) {
		this.motivo = motivo;
	}

	
	
	
	
	
	
	
}
