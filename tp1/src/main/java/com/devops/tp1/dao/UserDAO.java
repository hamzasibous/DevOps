package com.devops.tp1.dao;

import java.util.List;
import java.util.Optional;
import com.devops.tp1.model.User;

public interface UserDAO {
    void save(User user);
    Optional<User> findById(Long id);
    List<User> findAll();
    void update(User user);
    void deleteById(Long id);
}
