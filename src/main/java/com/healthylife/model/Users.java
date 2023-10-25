package com.healthylife.model;

import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;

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
    private String dni;
	
	@Column(name = "email",nullable = false,length = 200)
    private String email;
	
	@Column(name = "direccion",nullable = false,length = 200)
    private String direccion;
	
	@Column(name = "telefono",nullable = false,length = 200)
    private Integer telefono;
    
	@Column(name = "password",nullable = false,length = 200)
    private String password;
	
	@ManyToOne
	@JoinColumn(name = "id_esp")
	private Especialidad id_esp;
	
    
	/*@Column(name = "especialidad",nullable = true,length = 200)
    private String especialidad;*/
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private  Date fecha_registro ;
	
	@OneToMany(mappedBy = "id_user")
	private List<Triaje> trijaes;
	
	@OneToMany(mappedBy = "id_paciente")
	private List<Cita> citas;

	public Users() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Users(Integer id, TipoUser id_tipouser, String nombre, String apellido, String dni, String email,
			String direccion, Integer telefono, String password, Especialidad id_esp, Date fecha_registro,
			List<Triaje> trijaes, List<Cita> citas) {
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
		this.id_esp = id_esp;
		this.fecha_registro = fecha_registro;
		this.trijaes = trijaes;
		this.citas = citas;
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

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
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

	public Especialidad getId_esp() {
		return id_esp;
	}

	public void setId_esp(Especialidad id_esp) {
		this.id_esp = id_esp;
	}

	public Date getFecha_registro() {
		return fecha_registro;
	}

	public void setFecha_registro(Date fecha_registro) {
		this.fecha_registro = fecha_registro;
	}

	public List<Triaje> getTrijaes() {
		return trijaes;
	}

	public void setTrijaes(List<Triaje> trijaes) {
		this.trijaes = trijaes;
	}

	public List<Cita> getCitas() {
		return citas;
	}

	public void setCitas(List<Cita> citas) {
		this.citas = citas;
	}
    
    
	

	
	
	


}
