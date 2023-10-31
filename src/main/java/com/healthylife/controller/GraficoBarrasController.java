package com.healthylife.controller;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.healthylife.model.Cita;
import com.healthylife.model.Users;
import com.healthylife.service.CitaService;
import com.healthylife.service.UserService;

@Controller
@RequestMapping("/api/grafico-barras")
public class GraficoBarrasController {
    @Autowired
    private CitaService citaService;
    
    @Autowired
    private UserService userService;

    @GetMapping("/datos")
    public ResponseEntity<Map<String, Object>> obtenerDatosParaGrafico() {
        List<Cita> citas = citaService.ListarAllCita();

        // Procesa los datos para el gráfico de barras
        Map<String, Integer> datosProcesados = new HashMap<>();
        for (Cita cita : citas) {
            Date fechaCita = cita.getFecha_de_cita();

            // Utiliza Calendar para obtener el mes
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(fechaCita);
            int mes = calendar.get(Calendar.MONTH);

            // Incrementa el contador para el mes correspondiente
            datosProcesados.put(String.valueOf(mes), datosProcesados.getOrDefault(String.valueOf(mes), 0) + 1);
        }

        // Construye una lista de objetos para el gráfico
        List<Map<String, Object>> datosParaGrafico = new ArrayList<>();
        for (String mes : datosProcesados.keySet()) {
            Map<String, Object> puntoDatos = new HashMap<>();
            puntoDatos.put("mes", mes);
            puntoDatos.put("citas", datosProcesados.get(mes));
            datosParaGrafico.add(puntoDatos);
        }

        // Prepara la respuesta JSON
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", datosParaGrafico);

        return ResponseEntity.ok(respuesta);
    }
    
    @GetMapping("/usersPorMes")
    public ResponseEntity<Map<String, Object>> obtenerUsuariosPorMes() {
        List<Users> usuarios = userService.ListarUserPac();

        // Procesa los datos para el gráfico de líneas
        Map<String, Integer> datosProcesados = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Users usuario : usuarios) {
            Date fechaRegistro = usuario.getFecha_registro();

            if (fechaRegistro != null) {
                String mes = sdf.format(fechaRegistro).substring(5, 7); // Obtiene el mes de la fecha

                // Incrementa el contador para el mes correspondiente
                datosProcesados.put(mes, datosProcesados.getOrDefault(mes, 0) + 1);
            }
        }

        // Construye una lista de objetos para el gráfico
        List<Map<String, Object>> datosParaGrafico = new ArrayList<>();
        for (String mes : datosProcesados.keySet()) {
            Map<String, Object> puntoDatos = new HashMap<>();
            puntoDatos.put("mes", mes);
            puntoDatos.put("usuarios", datosProcesados.get(mes));
            datosParaGrafico.add(puntoDatos);
        }

        // Prepara la respuesta JSON
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", datosParaGrafico);

        return ResponseEntity.ok(respuesta);
    }
    
    
}