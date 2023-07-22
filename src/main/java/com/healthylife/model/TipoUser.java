package com.healthylife.model;

public class TipoUser {
	
	private Long id;
	private Integer id_user;
	private String tipo_User;
	
	
	public TipoUser() {
	}


	public TipoUser(Long id, Integer id_user, String tipo_User) {
		super();
		this.id = id;
		this.id_user = id_user;
		this.tipo_User = tipo_User;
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


	public String getTipo_User() {
		return tipo_User;
	}


	public void setTipo_User(String tipo_User) {
		this.tipo_User = tipo_User;
	}
	
	
	

}
