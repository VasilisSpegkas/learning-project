package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name="AppUsers")
@Entity
@Getter
@Setter
@NoArgsConstructor
public class AppUsers {

    @Id
    @GeneratedValue
    private Long id;
    private String name;
}
