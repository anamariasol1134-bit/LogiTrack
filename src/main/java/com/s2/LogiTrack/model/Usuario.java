package com.s2.LogiTrack.model;

import com.s2.LogiTrack.model.enums.EstadoCuenta;
import com.s2.LogiTrack.model.enums.Rol;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_cuenta", nullable = false)
    private EstadoCuenta estadoCuenta;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprobado_por_id")
    private Usuario aprobadoPor;

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @Column(name = "motivo_rechazo", length = 255)
    private String motivoRechazo;

    @PrePersist
    protected void onCreate() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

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
        this.estadoAnterior.put("username", this.username);
        this.estadoAnterior.put("estado", this.estadoCuenta != null ? this.estadoCuenta.name() : null);
        this.estadoAnterior.put("rol", this.rol != null ? this.rol.name() : null);
    }
}