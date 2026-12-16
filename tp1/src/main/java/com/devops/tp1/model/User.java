package com.devops.tp1.model;

import com.devops.tp1.Location;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;


@Entity
@Data @NoArgsConstructor @AllArgsConstructor @ToString
public class User {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String organization;
    private String dateOfBirth;
    private String registerDate;
    private String phone;
    private String picture;
    private Location location;

}
