package com.healthylife.model;



import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "HistorialCli")
public class HistorialCli {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_user")
    private Users user;
    
    /*@ManyToOne
    @JoinColumn(name = "id_cita")
    private Cita cita;*/
    
    @Column(name = "fecha_registro")
    private Date fecha_registro;

    @Column(name = "tipo_regis")
    private String tipo_regis;

    @Column(name = "detalle", columnDefinition = "LONGTEXT")
    private String detalle;

	public HistorialCli() {
		super();
		// TODO Auto-generated constructor stub
	}

	public HistorialCli(Integer id, Users user/*, Cita cita*/, Date fecha_registro, String tipo_regis, String detalle) {
		super();
		this.id = id;
		this.user = user;
		//this.cita = cita;
		this.fecha_registro = fecha_registro;
		this.tipo_regis = tipo_regis;
		this.detalle = detalle;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Users getUser() {
		return user;
	}

	public void setUser(Users user) {
		this.user = user;
	}

	/*public Cita getCita() {
		return cita;
	}

	public void setCita(Cita cita) {
		this.cita = cita;
	}*/

	public Date getFecha_registro() {
		return fecha_registro;
	}

	public void setFecha_registro(Date fecha_registro) {
		this.fecha_registro = fecha_registro;
	}

	public String getTipo_regis() {
		return tipo_regis;
	}

	public void setTipo_regis(String tipo_regis) {
		this.tipo_regis = tipo_regis;
	}

	public String getDetalle() {
		return detalle;
	}

	public void setDetalle(String detalle) {
		this.detalle = detalle;
	}

	


}
