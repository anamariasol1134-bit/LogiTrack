package com.s2.LogiTrack.model.listener;

import com.s2.LogiTrack.config.ApplicationContextProvider;
import com.s2.LogiTrack.model.BitacoraCambios;
import com.s2.LogiTrack.model.enums.OperacionBitacora;
import com.s2.LogiTrack.repository.BitacoraCambiosRepository;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class AuditoriaListener {

    // Usamos PostPersist para que el ID ya esté asignado
    @PostPersist
    public void prePersist(Object entidad) {
        registrarAuditoria(OperacionBitacora.INSERTAR, entidad, null);
    }

    @PreUpdate
    public void preUpdate(Object entidad) {
        Map<String, Object> valoresAntiguos = null;

        // Intentamos obtener el estado anterior de la entidad (el "antes")
        try {
            java.lang.reflect.Method getEstado = entidad.getClass().getMethod("getEstadoAnterior");
            valoresAntiguos = (Map<String, Object>) getEstado.invoke(entidad);
        } catch (Exception e) {
            // Si la entidad no tiene este método, se deja en null
        }

        // Pasamos el estado anterior al método registrarAuditoria
        registrarAuditoria(OperacionBitacora.ACTUALIZAR, entidad, valoresAntiguos);
    }

    @PreRemove
    public void preRemove(Object entidad) {
        registrarAuditoria(OperacionBitacora.BORRAR, entidad, null);
    }

    private void registrarAuditoria(OperacionBitacora operacion, Object entidad, Map<String, Object> valoresAnteriores) {
        BitacoraCambiosRepository repository = ApplicationContextProvider.getBean(BitacoraCambiosRepository.class);

        BitacoraCambios bitacora = new BitacoraCambios();
        bitacora.setOperacion(operacion);
        bitacora.setFechaHora(LocalDateTime.now());
        bitacora.setEntidad(entidad.getClass().getSimpleName());

        // Obtener el ID
        try {
            Object id = entidad.getClass().getMethod("getId").invoke(entidad);
            if (id != null) {
                bitacora.setEntidadId(Long.valueOf(id.toString()));
            }
        } catch (Exception e) {
            // Ignorar si no tiene ID
        }

        // Obtener usuario del contexto de seguridad
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String usuario = (auth != null && auth.isAuthenticated()) ? auth.getName() : "SISTEMA";
        bitacora.setUsuario(usuario);

        // Mapear valores nuevos (el "después")
        Map<String, Object> valoresNuevos = new HashMap<>();

        // Si es Producto
        if (entidad instanceof com.s2.LogiTrack.model.Producto) {
            com.s2.LogiTrack.model.Producto p = (com.s2.LogiTrack.model.Producto) entidad;
            valoresNuevos.put("sku", p.getSku());
            valoresNuevos.put("nombre", p.getNombre());
            valoresNuevos.put("categoria", p.getCategoria());
            valoresNuevos.put("precio", p.getPrecio());
            valoresNuevos.put("stockMinimo", p.getStockMinimo());
        }
        // Si es Bodega
        else if (entidad instanceof com.s2.LogiTrack.model.Bodega) {
            com.s2.LogiTrack.model.Bodega b = (com.s2.LogiTrack.model.Bodega) entidad;
            valoresNuevos.put("nombre", b.getNombre());
            valoresNuevos.put("capacidad", b.getCapacidad());
            valoresNuevos.put("encargado", b.getEncargado());
        }
        // Si es Movimiento
        else if (entidad instanceof com.s2.LogiTrack.model.Movimiento) {
            com.s2.LogiTrack.model.Movimiento m = (com.s2.LogiTrack.model.Movimiento) entidad;
            valoresNuevos.put("tipo", m.getTipo() != null ? m.getTipo().name() : null);
            valoresNuevos.put("estado", m.getEstado() != null ? m.getEstado().name() : null);
            if (m.getObservacion() != null) valoresNuevos.put("observacion", m.getObservacion());
        }
        // Si es Usuario
        else if (entidad instanceof com.s2.LogiTrack.model.Usuario) {
            com.s2.LogiTrack.model.Usuario u = (com.s2.LogiTrack.model.Usuario) entidad;
            valoresNuevos.put("nombre", u.getNombre());
            valoresNuevos.put("username", u.getUsername());
            valoresNuevos.put("estado", u.getEstadoCuenta() != null ? u.getEstadoCuenta().name() : null);
            valoresNuevos.put("rol", u.getRol() != null ? u.getRol().name() : null);
        }
        // Si es Proveedor
        else if (entidad instanceof com.s2.LogiTrack.model.Proveedor) {
            com.s2.LogiTrack.model.Proveedor prov = (com.s2.LogiTrack.model.Proveedor) entidad;
            valoresNuevos.put("nombre", prov.getNombre());
            valoresNuevos.put("nit", prov.getNit());
            valoresNuevos.put("correo", prov.getCorreo());
        }

        bitacora.setValoresNuevos(valoresNuevos);

        // --- AQUÍ GUARDAMOS EL "ANTES" ---
        // Solo lo guardamos si la operación es ACTUALIZAR y si realmente obtuvimos datos
        if (operacion == OperacionBitacora.ACTUALIZAR && valoresAnteriores != null && !valoresAnteriores.isEmpty()) {
            bitacora.setValoresAnteriores(valoresAnteriores);
        }

        repository.save(bitacora);
    }
}