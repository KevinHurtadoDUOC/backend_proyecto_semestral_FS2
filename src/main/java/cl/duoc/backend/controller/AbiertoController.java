package cl.duoc.backend.controller;

import cl.duoc.backend.service.PedidoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/abierto")
public class AbiertoController {

    @GetMapping
    public Map<String, String> obtenerContenido() {
        return Map.of(
                "mensaje", "Acceso libre",
                "contenido",
                "Disponible incluso sin iniciar sesión"
        );
    }

    @GetMapping("/configuracion")
    public Map<String, Object> obtenerConfiguracion() {
        return Map.of(
                "costoEnvio", PedidoService.COSTO_ENVIO_CLP,
                "regiones", List.of("Metropolitana", "Valparaíso", "Biobío", "La Araucanía", "Otra")
        );
    }
}
