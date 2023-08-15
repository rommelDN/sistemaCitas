package com.healthylife.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Tipouser")
public class TipoUser {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(name = "id_tipouser",nullable = false,length = 50)
	private String id_tipouser;
	
	@Column(name = "tipo_User",nullable = false,length = 50)
	private String tipo_User;
	
	
	public TipoUser() {
	}


	public TipoUser(Integer id, String id_tipouser, String tipo_User) {
		super();
		this.id = id;
		this.id_tipouser = id_tipouser;
		this.tipo_User = tipo_User;
	}


	public Integer getId() {
		return id;
	}


	public void setId(Integer id) {
		this.id = id;
	}


	public String getId_tipouser() {
		return id_tipouser;
	}


	public void setId_tipouser(String id_tipouser) {
		this.id_tipouser = id_tipouser;
	}


	public String getTipo_User() {
		return tipo_User;
	}


	public void setTipo_User(String tipo_User) {
		this.tipo_User = tipo_User;
	}


}
