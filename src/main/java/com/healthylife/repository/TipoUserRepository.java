package com.healthylife.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.healthylife.model.TipoUser;
@Repository
public interface TipoUserRepository extends JpaRepository<TipoUser, Integer>{

}
