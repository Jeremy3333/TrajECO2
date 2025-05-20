package com.example.trajeco.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.trajeco.Service.VehicleEmissionService;
import com.example.trajeco.entity.VehicleEmission;
import com.example.trajeco.util.JwtTokenProvider;

@RestController
@RequestMapping("/api/emissions")
public class VehicleEmissionController {

    @Autowired
    private VehicleEmissionService service;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @GetMapping
    public List<VehicleEmission> getAll() {
        return service.getAll();
    }

    @PostMapping
    public VehicleEmission create(@RequestBody VehicleEmission vehicleEmission, @RequestHeader("Authorization") String token) {
        String userLogin = jwtTokenProvider.getClaimsFromToken(token.substring(7)).getSubject();
        vehicleEmission.setUserLogin(userLogin);
        return service.create(vehicleEmission);
    }

    @PutMapping("/{vehicleName}")
    public VehicleEmission update(@PathVariable String vehicleName, @RequestBody VehicleEmission updatedEmission, @RequestHeader("Authorization") String token) {
        String userLogin = jwtTokenProvider.getClaimsFromToken(token.substring(7)).getSubject();
        return service.update(vehicleName, updatedEmission, userLogin);
    }

    @DeleteMapping("/{vehicleName}")
    public void delete(@PathVariable String vehicleName, @RequestHeader("Authorization") String token) {
        String userLogin = jwtTokenProvider.getClaimsFromToken(token.substring(7)).getSubject();
        service.delete(vehicleName, userLogin);
    }
}