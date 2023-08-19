package com.healthylife.model.applicationRuner;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.healthylife.model.TipoUser;
import com.healthylife.repository.TipoUserRepository;

@Component
public class DataInitializer implements ApplicationRunner {

	private final TipoUserRepository tipoUserRepository;
	
	@Autowired
	public DataInitializer(TipoUserRepository tipoUserRepository) {
		 this.tipoUserRepository = tipoUserRepository;
	}
	 
	
	@Override
	public void run(ApplicationArguments args) throws Exception {
		if (tipoUserRepository.count() == 0) {
            // Insertar los valores iniciales en la tabla Tipouser
            TipoUser doctor = new TipoUser(null, "100", "Doctor");
            TipoUser asistente = new TipoUser(null, "200", "Asistente");
            TipoUser paciente = new TipoUser(null, "300", "Paciente");
            TipoUser administrador = new TipoUser(null, "400", "Administrador");
            tipoUserRepository.saveAll(List.of(doctor, asistente, paciente,administrador));
        }
	}

}
