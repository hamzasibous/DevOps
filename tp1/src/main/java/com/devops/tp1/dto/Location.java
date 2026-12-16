package com.devops.tp1;
import jakarta.util.Object;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;


@Enstity @Data @NoArgsConstructor @AllArgsConstrycor @ToString
public class Location {
    @Id
    private String id;
    private String street;
    private String city;
    private String state;
    private String country;
    private String timezone;
}