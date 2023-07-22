package com.healthylife.model;

import java.util.Objects;

public class UserApi {
	
	private Integer id;
	private Integer id_user;
    private String nombre;
    private String apellido;
    private Integer dni;
    private String email;
    private String direccion;
    private Integer telefono;
    private String password;
    private String especialidad;
    
    
	public UserApi() {
	}

	public UserApi(Integer id, Integer id_user, String nombre, String apellido, Integer dni, String email, String direccion, Integer telefono, String password, String especialidad) {
		this.id = id;
		this.id_user = id_user;
		this.nombre = nombre;
		this.apellido = apellido;
		this.dni = dni;
		this.email = email;
		this.direccion = direccion;
		this.telefono = telefono;
		this.password = password;
		this.especialidad = especialidad;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getId_user() {
		return id_user;
	}

	public void setId_user(Integer id_user) {
		this.id_user = id_user;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellido() {
		return apellido;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido;
	}

	public Integer getDni() {
		return dni;
	}

	public void setDni(Integer dni) {
		this.dni = dni;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public Integer getTelefono() {
		return telefono;
	}

	public void setTelefono(Integer telefono) {
		this.telefono = telefono;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(String especialidad) {
		this.especialidad = especialidad;
	}

	@Override
	public String toString() {
		return "User{" +
				"nombre='" + nombre + '\'' +
				", email='" + email + '\'' +
				", apellido='" + apellido + '\'' +
				", dni='" + dni + '\'' +
				", direccion='" + direccion + '\'' +
				", telefono='" + telefono + '\'' +
				", rol='" + id_user + '\'' +
				'}';
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		UserApi userApi = (UserApi) o;
		return Objects.equals(email, userApi.email);
	}

	@Override
	public int hashCode() {
		return Objects.hash(email);
	}

}
