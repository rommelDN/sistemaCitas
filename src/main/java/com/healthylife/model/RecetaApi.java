package com.healthylife.model;

public class RecetaApi {
	private Long id;
	private Integer id_cita;
	private String diagnostico;
	private String indicaciones;
	private String recomendacion;
	
	public RecetaApi() {
		
	}

	public RecetaApi(Long id, Integer id_cita, String diagnostico, String indicaciones, String recomendacion) {
		super();
		this.id = id;
		this.id_cita = id_cita;
		this.diagnostico = diagnostico;
		this.indicaciones = indicaciones;
		this.recomendacion = recomendacion;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getId_cita() {
		return id_cita;
	}

	public void setId_cita(Integer id_cita) {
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
