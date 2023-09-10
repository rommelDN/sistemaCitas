package com.healthylife.model.applicationRuner;

import java.util.Date;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.healthylife.model.TipoUser;
import com.healthylife.model.Users;
import com.healthylife.repository.TipoUserRepository;
import com.healthylife.repository.UserRepository;

@Component
public class DataInitializer implements ApplicationRunner {

	private final TipoUserRepository tipoUserRepository;

	private final UserRepository userRepository;
    DataInitializer(TipoUserRepository tipoUserRepository,UserRepository userRepository) {
        this.tipoUserRepository = tipoUserRepository;
		this.userRepository = userRepository;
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
		
		if (userRepository.count() == 0) {
			TipoUser tipoUser = new TipoUser();
			tipoUser.setId(4);
			String password = "123123123";
			// Crear un encriptador BCrypt
			BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
			// Encriptar la contraseña
			String encryptedPassword = passwordEncoder.encode(password);
			Users admin = new Users();
			admin.setApellido("Admin");
			admin.setDireccion("Admin");
			admin.setDni("12312323");
			admin.setEmail("Admin#$2E@gmail.com");
			admin.setNombre("Admin");
			admin.setPassword(encryptedPassword);
			admin.setFecha_registro(new Date());
			admin.setTelefono(232323232);
			admin.setId_tipouser(tipoUser);

			userRepository.save(admin);
		}
	}
	
	


}
