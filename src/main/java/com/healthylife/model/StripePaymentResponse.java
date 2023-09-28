package com.healthylife.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StripePaymentResponse {
    private String intentID;
    private String clientSecret;
    
    
	public StripePaymentResponse(String intentID, String clientSecret) {
		super();
		this.intentID = intentID;
		this.clientSecret = clientSecret;
	}
	public String getIntentID() {
		return intentID;
	}
	public void setIntentID(String intentID) {
		this.intentID = intentID;
	}
	public String getClientSecret() {
		return clientSecret;
	}
	public void setClientSecret(String clientSecret) {
		this.clientSecret = clientSecret;
	}
    
    
}
