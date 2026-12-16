package com.devops.tp1.model;

import com.devops.tp1.dto.Location;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;


@Entity
@Data @NoArgsConstructor @AllArgsConstructor @ToString
public class User {
    @jakarta.persistence.Id
    private Long id;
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
    // private Location location;

}
