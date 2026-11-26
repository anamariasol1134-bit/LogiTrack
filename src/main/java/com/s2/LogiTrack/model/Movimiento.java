package com.s2.LogiTrack.model;

import com.s2.LogiTrack.model.enums.EstadoMovimiento;
import com.s2.LogiTrack.model.enums.TipoMovimiento;
import com.s2.LogiTrack.model.listener.AuditoriaListener;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "movimiento")
@EntityListeners(AuditoriaListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimiento tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_origen_id")
    private Bodega bodegaOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_destino_id")
    private Bodega bodegaDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @Column(length = 255)
    private String observacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoMovimiento estado;

    @Column(name = "fecha_anulacion")
    private LocalDateTime fechaAnulacion;

    @Column(name = "motivo_anulacion", length = 255)
    private String motivoAnulacion;

    @Builder.Default
    @OneToMany(mappedBy = "movimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MovimientoItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
        if (estado == null) {
            estado = EstadoMovimiento.REGISTRADO;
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
        this.estadoAnterior.put("tipo", this.tipo != null ? this.tipo.name() : null);
        this.estadoAnterior.put("estado", this.estado != null ? this.estado.name() : null);
        if (this.observacion != null) {
            this.estadoAnterior.put("observacion", this.observacion);
        }
    }
}