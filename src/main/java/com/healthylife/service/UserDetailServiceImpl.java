package com.healthylife.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.client.HttpClientErrorException;

import com.healthylife.model.TipoUser;
import com.healthylife.model.Users;

public class UserDetailServiceImpl  implements UserDetailsService {

	@Autowired
	private  UserService userService;
	
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        try {
        	
        	Users user = userService.getUserByEmail(email);

            // Codificar la contraseña utilizando BCryptPasswordEncoder
            //BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            //String encodedPassword = passwordEncoder.encode(user.getPassword());

            // Obtener el rol del usuario según el valor de getId_user()
            String role;
            TipoUser idTipo = user.getId_tipouser();
            Integer idTipoUser = idTipo.getId();
            switch (idTipoUser) {
                case 1:
                    role = "DOCTOR";
                    break;
                case 2:
                    role = "ASISTENTE";
                    break;
                case 3:
                    role = "PACIENTE";
                    break;
                case 4:
                default:
                	role = "ADMINISTRADOR";
                    break;
            }
            // Construir y devolver el objeto UserDetails
            return User.withUsername(user.getEmail())
                    .password(user.getPassword())
                    // Agregar los roles o autoridades si corresponde
                    .roles(role)
                    .build();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new UsernameNotFoundException("Usuario no encontrado");
        }
    }
}
