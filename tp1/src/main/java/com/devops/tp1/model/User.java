package com.devops.tp1.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;


@Entity
@Data @NoArgsConstructor @AllArgsConstructor @ToString
public class User {
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private String firstName;
    private String lastName;
    private String email;
    private String organization;
    private String dateOfBirth;
    private String registerDate;
    private String phone;
    private String picture;

    public User(long id, String username, String email) {
        
    }
}
