package com.devops.tp1.controller;
import com.devops.tp1.dao.UserDAO;
import com.devops.tp1.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.w3c.dom.UserDataHandler;

import java.util.List;
import java.util.Optional;

@RestController
class UserController {

    @Autowired
    UserDAO userDAO;

    @GetMapping
    public List<User> productList() {
        return userDAO.findAll();
    }

    @GetMapping(value="/user/id")
    public Optional<User> getAUser(@PathVariable int id) {

        return userDAO.findById((long) id);
    }
}
