package com.healthylife.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

public class TriajeAPi {

	private Long id;
	private Integer id_user;
	private Integer edad;
	private String tipo_sanguineo;
	private double talla;
	private double peso;
	private double IMC;
	private Integer presion_arterial;
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date fecha;
	private String nivel;
	private String motivo;
	
	public TriajeAPi() {
	}

	public TriajeAPi(Long id, Integer id_user, Integer edad, String tipo_sanguineo, double talla, double peso, double IMC, Integer presion_arterial, Date fecha, String nivel, String motivo) {
		this.id = id;
		this.id_user = id_user;
		this.edad = edad;
		this.tipo_sanguineo = tipo_sanguineo;
		this.talla = talla;
		this.peso = peso;
		this.IMC = IMC;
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

	public Integer getId_user() {
		return id_user;
	}

	public void setId_user(Integer id_user) {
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

	public double getIMC() {
		return IMC;
	}

	public void setIMC(double IMC) {
		this.IMC = IMC;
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

	public double calcularIMC() {
		double imc = peso / (talla * talla);

		BigDecimal imcDecimal = new BigDecimal(imc).setScale(2, RoundingMode.HALF_UP);
		return imcDecimal.doubleValue();
	}

}
