package com.s2.LogiTrack.model;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "travel_bodega")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BodegaTravel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String ubicacion;
}
