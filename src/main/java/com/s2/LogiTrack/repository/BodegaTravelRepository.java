package com.s2.LogiTrack.repository;
import com.s2.LogiTrack.model.BodegaTravel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface BodegaTravelRepository extends JpaRepository<BodegaTravel, Long> {
}

