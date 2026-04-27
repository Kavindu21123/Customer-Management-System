package com.assignment.backend.repository;

import com.assignment.backend.model.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByCountryId(Long countryId);
    Optional<City> findByNameIgnoreCaseAndCountryId(String name, Long countryId);
}
