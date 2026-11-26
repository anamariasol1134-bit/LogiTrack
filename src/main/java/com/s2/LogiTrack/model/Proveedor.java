package com.s2.LogiTrack.model;

import com.s2.LogiTrack.model.listener.AuditoriaListener;
import jakarta.persistence.*;
import lombok.*;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "proveedor")
@EntityListeners(AuditoriaListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 20)
    private String nit;

    @Column(length = 20)
    private String telefono;

    @Column(length = 100)
    private String correo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "municipio_id", nullable = false)
    private Municipio municipio;

    @Column(nullable = false)
    private Boolean activo;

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
        this.estadoAnterior.put("nit", this.nit);
        this.estadoAnterior.put("correo", this.correo);
    }
}