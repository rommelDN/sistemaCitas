package com.healthylife.model;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StripePaymentRequest {
	
    @NotNull
    @Min(4)
    private Long amount;

    @Email
    private String email;

    @NotBlank
    @Size(min = 5, max = 200)
    private String productName;
    
    private String id_paciente;
    
    //private Integer id_cita;

	public StripePaymentRequest() {
		super();
		// TODO Auto-generated constructor stub
	}

	public StripePaymentRequest(@NotNull @Min(4) Long amount, @Email String email,
			@NotBlank @Size(min = 5, max = 200) String productName, String id_paciente) {
		super();
		this.amount = amount;
		this.email = email;
		this.productName = productName;
		this.id_paciente = id_paciente;
	}

	public Long getAmount() {
		return amount;
	}

	public void setAmount(Long amount) {
		this.amount = amount;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getId_paciente() {
		return id_paciente;
	}

	public void setId_paciente(String id_paciente) {
		this.id_paciente = id_paciente;
	}

	

	
    
    
}
