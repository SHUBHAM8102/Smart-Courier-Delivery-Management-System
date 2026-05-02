package com.smartcourier.admin.repository;

import com.smartcourier.admin.entity.Hub;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HubRepository extends JpaRepository<Hub, String> {

    List<Hub> findAllByOrderByCityAsc();

    List<Hub> findAllByActiveTrueOrderByStateAscCityAsc();

    Optional<Hub> findFirstByStateIgnoreCaseAndActiveTrueOrderByCityAsc(String state);
}
