package com.bibliouni.controlador;

import com.bibliouni.modelo.Material;
import com.bibliouni.servicio.MaterialService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    private final MaterialService materialService;
    private final Map<Long, Material> catalogoMemoria = new ConcurrentHashMap<>();
    private final AtomicLong secuenciaId = new AtomicLong(1);

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public ResponseEntity<List<Material>> listarMateriales() {
        return ResponseEntity.ok(new ArrayList<>(catalogoMemoria.values()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Material> obtenerPorId(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return ResponseEntity.notFound().build();
        }
        return materialService.buscarPorId(id)
                .or(() -> catalogoMemoria.values().stream()
                        .filter(m -> id.equals(m.getId()))
                        .findFirst())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Material> crearMaterial(@RequestBody Material material) {
        Material creado = materialService.crearMaterial(material);
        if (creado != null) {
            long idAsignado = creado.getId() != null ? creado.getId() : secuenciaId.getAndIncrement();
            Material guardado = new Material(idAsignado, creado.getTitulo(), creado.isDisponible());
            catalogoMemoria.put(idAsignado, guardado);
            return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMaterial(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return ResponseEntity.notFound().build();
        }
        boolean existeEnMemoria = catalogoMemoria.remove(id) != null;
        boolean existeEnServicio = materialService.buscarPorId(id).isPresent();
        if (!existeEnMemoria && !existeEnServicio) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
