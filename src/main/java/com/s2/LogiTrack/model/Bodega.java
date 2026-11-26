package com.s2.LogiTrack.model;

import com.s2.LogiTrack.model.listener.AuditoriaListener;
import jakarta.persistence.*;
import lombok.*;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "bodega")
@EntityListeners(AuditoriaListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String ubicacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "municipio_id", nullable = false)
    private Municipio municipio;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false, length = 100)
    private String encargado;

    // --- CAMPOS PARA AUDITORÍA ---
    @Transient
    private Map<String, Object> estadoAnterior = new HashMap<>();

    public Map<String, Object> getEstadoAnterior() {
        return estadoAnterior;
    }

    @PostLoad
    public void capturarEstadoAnterior() {
        this.estadoAnterior = new HashMap<>();
        this.estadoAnterior.put("nombre", this.nombre);
        this.estadoAnterior.put("capacidad", this.capacidad);
        this.estadoAnterior.put("encargado", this.encargado);
    }
}