package com.s2.LogiTrack.repository;
import com.s2.LogiTrack.model.ProductoTravel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface ProductoTravelRepository extends JpaRepository<ProductoTravel, Long> {
}
