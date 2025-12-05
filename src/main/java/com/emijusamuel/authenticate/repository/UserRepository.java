package com.emijusamuel.authenticate.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.emijusamuel.authenticate.entity.UserEntity;

public interface UserRepository extends JpaRepository <UserEntity, Long>{

    Optional<UserEntity> findByEmail(String email);

    Boolean existsByEmail(String email);

}
