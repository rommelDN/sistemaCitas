package com.healthylife.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.healthylife.model.Horarios;
import com.healthylife.model.Users;
import com.healthylife.repository.HorariosRepository;

@Service
public class HorariosServiceImpl implements HorariosService{

	@Autowired
	private HorariosRepository horariosRepository;
	
	
	@Override 
	public Horarios saveHorariosWithCheck(Horarios horarios) {
		Users doctor = horarios.getId_doctor();
		
		// Verificar que el usuario tenga id_tipouser = 100 ".getId()"
        if (doctor != null && doctor.getId_tipouser() != null && doctor.getId_tipouser().getId().equals(1)) {
            // Lógica adicional si es necesario antes de guardar el horario
            return horariosRepository.save(horarios);
        } else {
            throw new IllegalArgumentException("No se puede asignar horarios a este usuario.");
        }
	}


	@Override
	public List<Horarios> ListarAllHorario() {
		return horariosRepository.findAll();
	}


	@Override
	public List<Horarios> ListarHorariosByIdAndDay(Integer id_doctor, LocalDate dia) {
		return horariosRepository.findAllByDoctorIdAndDay(id_doctor, dia);
	}


	@Override
	public List<Horarios> serchHora(String searchTerm) {
		return horariosRepository.searchHoraDoc(searchTerm);
	}


	@Override
	public List<Horarios> searchFecha(LocalDate searchTerm) {
		return horariosRepository.searchHoraFeh(searchTerm);
	}


	@Override
	public Page<Horarios> PageAllHorarios(Pageable pageable) {
		return horariosRepository.PageFindAll(pageable);
	}


	@Override
	public Page<Horarios> PageserchHora(String searchTerm, Pageable pageable) {
		return horariosRepository.PagesearchHoraDoc(searchTerm, pageable);
	}


	@Override
	public Page<Horarios> PagesearchFecha(LocalDate searchDate, Pageable pageable) {
		return horariosRepository.PagesearchHoraFeh(searchDate, pageable);
	}


	@Override
	public List<Horarios> ListarHorariosById(Integer id_doctor) {
		return horariosRepository.findAllByDoctorId(id_doctor);
	}


	@Override
	public boolean existeHorarioParaFechaYDoctor(LocalDate fecha, Integer idDoctor) {
        List<Horarios> horarios = horariosRepository.findByDiaAndIdDoctor(fecha, idDoctor);
        return !horarios.isEmpty();
    }


	@Override
	public void eliminarHora(Integer id) {
		horariosRepository.deleteById(id);
		
	}
	


}
