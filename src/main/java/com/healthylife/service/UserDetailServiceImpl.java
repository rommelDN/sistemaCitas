package com.healthylife.service;

import com.healthylife.model.ApiIP.API;
import com.healthylife.model.UserApi;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

public class UserDetailServiceImpl  implements UserDetailsService {

    API api = new API();
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        try {
            RestTemplate restTemplate = new RestTemplate();
            String apiUrl = api.getIP() + "/api/users/by-email/{email}/";
            Map<String, String> params = new HashMap<>();
            params.put("email", email);
            UserApi user = restTemplate.getForObject(apiUrl, UserApi.class, params);

            // Codificar la contraseña utilizando BCryptPasswordEncoder
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            String encodedPassword = passwordEncoder.encode(user.getPassword());

            // Obtener el rol del usuario según el valor de getId_user()
            String role;
            switch (user.getId_user()) {
                case 1:
                    role = "DOCTOR";
                    break;
                case 2:
                    role = "ASISTENTE";
                    break;
                case 3:
                default:
                    role = "PACIENTE";
                    break;
            }
            // Construir y devolver el objeto UserDetails
            return User.withUsername(user.getEmail())
                    .password(encodedPassword)
                    // Agregar los roles o autoridades si corresponde
                    .roles(role)
                    .build();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new UsernameNotFoundException("Usuario no encontrado");
        }
    }
}
