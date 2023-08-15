package com.healthylife.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="Receta")
public class Receta {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@OneToOne // Relación uno a uno con Cita
    @JoinColumn(name = "id_cita", referencedColumnName = "id")
	private Cita id_cita;
	
	@Column(name = "diagnostico",nullable = false)
	private String diagnostico;
	
	@Column(name = "indicaciones",nullable = false)
	private String indicaciones;
	
	@Column(name = "recomendacion",nullable = false)
	private String recomendacion;

	public Receta() {
	}

	public Receta(Integer id, Cita id_cita, String diagnostico, String indicaciones, String recomendacion) {
		super();
		this.id = id;
		this.id_cita = id_cita;
		this.diagnostico = diagnostico;
		this.indicaciones = indicaciones;
		this.recomendacion = recomendacion;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Cita getId_cita() {
		return id_cita;
	}

	public void setId_cita(Cita id_cita) {
		this.id_cita = id_cita;
	}

	public String getDiagnostico() {
		return diagnostico;
	}

	public void setDiagnostico(String diagnostico) {
		this.diagnostico = diagnostico;
	}

	public String getIndicaciones() {
		return indicaciones;
	}

	public void setIndicaciones(String indicaciones) {
		this.indicaciones = indicaciones;
	}

	public String getRecomendacion() {
		return recomendacion;
	}

	public void setRecomendacion(String recomendacion) {
		this.recomendacion = recomendacion;
	}

	
	
}
