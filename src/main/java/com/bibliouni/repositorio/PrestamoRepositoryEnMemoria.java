package com.bibliouni.repositorio;

import com.bibliouni.modelo.Prestamo;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PrestamoRepositoryEnMemoria implements PrestamoRepository {

    private final Map<Long, Prestamo> almacenamiento = new ConcurrentHashMap<>();
    private final AtomicLong secuenciaId = new AtomicLong(0);

    @Override
    public Prestamo save(Prestamo prestamo) {
        if (prestamo.getId() == null) {
            prestamo.setId(secuenciaId.incrementAndGet());
        } else if (prestamo.getId() > secuenciaId.get()) {
            secuenciaId.set(prestamo.getId());
        }
        almacenamiento.put(prestamo.getId(), prestamo);
        return prestamo;
    }

    @Override
    public long countByUsuarioId(Long usuarioId) {
        if (usuarioId == null) {
            return 0L;
        }
        return almacenamiento.values().stream()
                .filter(p -> usuarioId.equals(p.getUsuarioId()))
                .count();
    }
}