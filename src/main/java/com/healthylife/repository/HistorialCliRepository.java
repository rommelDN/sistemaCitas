package com.healthylife.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.healthylife.model.HistorialCli;


@Repository
public interface HistorialCliRepository extends JpaRepository<HistorialCli, Integer>{
	
	 @Query("SELECT hc FROM HistorialCli hc WHERE hc.tipo_regis = :tipoRegis")
	 List<HistorialCli> findByTipoRegis(@Param("tipoRegis") String tipoRegis);
	 
	 @Query("SELECT hc FROM HistorialCli hc WHERE hc.user.dni = :dni")
	 List<HistorialCli> findByDni(@Param("dni") String dni);
	 
	 @Query("SELECT hc FROM HistorialCli hc " +
	           "WHERE hc.tipo_regis = :tipoRegis " +
	           "AND hc.user.dni = :dni")
	 List<HistorialCli> findByTipoRegisAndDni(@Param("tipoRegis") String tipoRegis, @Param("dni") String dni);

}
