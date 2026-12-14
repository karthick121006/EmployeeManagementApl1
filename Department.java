package com.example.employeemanagementapi.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="departments")
public class Department {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true) private String name;
    @JsonIgnore @OneToMany(mappedBy="department") private List<Employee> employees = new ArrayList<>();
    public Department() {}
    public Department(String name) { this.name=name; }
    public Long getId(){return id;} public String getName(){return name;} public void setName(String name){this.name=name;}
    public List<Employee> getEmployees(){return employees;}
}
