package com.bibliouni.repositorio;

import com.bibliouni.modelo.Material;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class MaterialRepositoryEnMemoria implements MaterialRepository {

    private final Map<Long, Material> almacenamiento = new ConcurrentHashMap<>();
    private final AtomicLong secuenciaId = new AtomicLong(0);

    @Override
    public Material save(Material material) {
        if (material.getId() == null) {
            material.setId(secuenciaId.incrementAndGet());
        } else if (material.getId() > secuenciaId.get()) {
            secuenciaId.set(material.getId());
        }
        almacenamiento.put(material.getId(), material);
        return material;
    }

    @Override
    public Optional<Material> findById(Long id) {
        return Optional.ofNullable(almacenamiento.get(id));
    }
}