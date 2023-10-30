package com.healthylife.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name="Especialidad")
public class Especialidad {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(name = "nom_esp")
    private String nom_esp;

	public Especialidad() {
		super();
	}

	public Especialidad(Integer id, String nom_esp) {
		super();
		this.id = id;
		this.nom_esp = nom_esp;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNom_esp() {
		return nom_esp;
	}

	public void setNom_esp(String nom_esp) {
		this.nom_esp = nom_esp;
	}
	
	

}
