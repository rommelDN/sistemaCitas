package com.healthylife.model;

import java.util.List;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="Users")
public class Users {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name = "id_tipouser")
	private TipoUser id_tipouser;
	
	@Column(name = "nombre")
    private String nombre;
	
	@Column(name = "apellido")
    private String apellido;
	
	@Column(name = "dni",nullable = false,unique = true,length = 8)
    private Integer dni;
	
	@Column(name = "email",nullable = false,length = 200)
    private String email;
	
	@Column(name = "direccion",nullable = false,length = 200)
    private String direccion;
	
	@Column(name = "telefono",nullable = false,length = 200)
    private Integer telefono;
    
	@Column(name = "password",nullable = false,length = 200)
    private String password;
    
	@Column(name = "especialidad",nullable = true,length = 200)
    private String especialidad;
	
	@OneToMany(mappedBy = "id_user")
	private List<Triaje> trijaes;
	
	@OneToMany(mappedBy = "id_paciente")
	private List<Cita> citas;
    
    
	public Users() {
	}

	
	
	public Users(Integer id, TipoUser id_tipouser, String nombre, String apellido, Integer dni, String email,
			String direccion, Integer telefono, String password, String especialidad) {
		super();
		this.id = id;
		this.id_tipouser = id_tipouser;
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



	public TipoUser getId_tipouser() {
		return id_tipouser;
	}



	public void setId_tipouser(TipoUser id_tipouser) {
		this.id_tipouser = id_tipouser;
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


}
