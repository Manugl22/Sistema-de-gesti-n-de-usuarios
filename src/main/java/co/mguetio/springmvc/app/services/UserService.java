package co.mguetio.springmvc.app.services;

import co.mguetio.springmvc.app.models.UserEntity;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<UserEntity> findAll();
    Optional<UserEntity> findById(Long id);
    UserEntity save(UserEntity userEntity);
    void deleteById(Long id);
}
