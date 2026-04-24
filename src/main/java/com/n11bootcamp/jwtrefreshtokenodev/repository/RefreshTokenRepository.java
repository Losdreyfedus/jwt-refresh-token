package com.n11bootcamp.jwtrefreshtokenodev.repository;

import com.n11bootcamp.jwtrefreshtokenodev.entity.RefreshToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RefreshTokenRepository extends CrudRepository<RefreshToken, String> {

    List<RefreshToken> findByUserId(Long userId);
}