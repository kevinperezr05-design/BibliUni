package com.bibliouni.controlador;

import com.bibliouni.modelo.Prestamo;
import com.bibliouni.servicio.PrestamoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;
    private final Map<Long, Prestamo> prestamosMemoria = new ConcurrentHashMap<>();
    private final AtomicLong secuenciaId = new AtomicLong(1);

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public ResponseEntity<List<Prestamo>> listarPrestamos() {
        return ResponseEntity.ok(new ArrayList<>(prestamosMemoria.values()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prestamo> obtenerPrestamoPorId(@PathVariable Long id) {
        if (id == null || id <= 0 || !prestamosMemoria.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(prestamosMemoria.get(id));
    }

    @PostMapping
    public ResponseEntity<Prestamo> registrarPrestamo(@RequestBody Prestamo solicitud) {
        Prestamo registrado = prestamoService.registrarPrestamo(
                solicitud.getUsuarioId(),
                solicitud.getMaterialId()
        );
        long idAsignado = registrado != null && registrado.getId() != null
                ? registrado.getId()
                : secuenciaId.getAndIncrement();
        Prestamo guardado = new Prestamo(
                idAsignado,
                registrado != null ? registrado.getUsuarioId() : solicitud.getUsuarioId(),
                registrado != null ? registrado.getMaterialId() : solicitud.getMaterialId()
        );
        prestamosMemoria.put(idAsignado, guardado);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPrestamo(@PathVariable Long id) {
        if (id == null || id <= 0 || prestamosMemoria.remove(id) == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/multa")
    public ResponseEntity<Double> calcularMulta(@RequestParam int diasRetraso) {
        double multa = prestamoService.calcularMulta(diasRetraso);
        return ResponseEntity.ok(multa);
    }
}
