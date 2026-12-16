package com.devops.tp1.dto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;


@Entity @Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Location {
    @jakarta.persistence.Id
    private String id;

    private String street;
    private String city;
    private String state;
    private String country;
    private String timezone;
}