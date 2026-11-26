package com.s2.LogiTrack.model;

import com.s2.LogiTrack.model.listener.AuditoriaListener;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "producto")
@EntityListeners(AuditoriaListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String sku;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String categoria;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @Column(nullable = false)
    private Boolean activo;

    // --- NUEVO CAMPO: Relación con Proveedor ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    // Variable temporal para guardar cómo estaba el objeto antes de modificarse
    @Transient
    @Getter
    @Setter
    private Map<String, Object> estadoAnterior = new HashMap<>();

    // @PostLoad se ejecuta cuando Hibernate lee la entidad de la base de datos
    @jakarta.persistence.PostLoad
    public void capturarEstadoAnterior() {
        this.estadoAnterior = new HashMap<>();
        this.estadoAnterior.put("sku", this.sku);
        this.estadoAnterior.put("nombre", this.nombre);
        this.estadoAnterior.put("categoria", this.categoria);
        this.estadoAnterior.put("precio", this.precio);
        this.estadoAnterior.put("stockMinimo", this.stockMinimo);
    }
}