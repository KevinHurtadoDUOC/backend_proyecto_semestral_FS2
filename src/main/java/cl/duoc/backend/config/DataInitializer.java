package cl.duoc.backend.config;

import cl.duoc.backend.model.Categoria;
import cl.duoc.backend.model.Producto;
import cl.duoc.backend.model.Rol;
import cl.duoc.backend.model.User;
import cl.duoc.backend.repository.CategoriaRepository;
import cl.duoc.backend.repository.ProductoRepository;
import cl.duoc.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarDatosIniciales(
            UserRepository userRepository,
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository,
            PasswordEncoder encoder) {

        return args -> {
            // 1. Carga de Usuarios Semilla (Seed Users de FrontEnd)
            cargarUsuarioSiNoExiste(userRepository, encoder,
                    "Admin", "Principal", "admin@duocuc.cl", "Admin123",
                    Rol.ADMIN, "Av. Central 123", "Metropolitana", "Prefiero no decir", "1990-01-01");

            cargarUsuarioSiNoExiste(userRepository, encoder,
                    "Carlos", "Operador", "operador@duocuc.cl", "Operador123",
                    Rol.OPERADOR, "Planta de Distribución", "Metropolitana", "Masculino", "1992-05-15");

            cargarUsuarioSiNoExiste(userRepository, encoder,
                    "Pedro", "Repartidor", "repartidor@duocuc.cl", "Repartidor123",
                    Rol.REPARTIDOR, "Base de Reparto", "Metropolitana", "Masculino", "1995-08-20");

            cargarUsuarioSiNoExiste(userRepository, encoder,
                    "Juan", "Cliente", "cliente@duocuc.cl", "Cliente123",
                    Rol.CLIENTE, "Pasaje Los Álamos 45", "Metropolitana", "Masculino", "1998-12-10");

            // 2. Carga de Categorías Semilla (Seed Categories de FrontEnd)
            if (categoriaRepository.count() == 0) {
                categoriaRepository.saveAll(List.of(
                        new Categoria(
                                "CAT001",
                                "Cilindros de Gas",
                                "Cilindros de gas licuado de petróleo (GLP) para uso doméstico, comercial e industrial en distintas capacidades."
                        ),
                        new Categoria(
                                "CAT002",
                                "Reguladores",
                                "Reguladores de presión para instalaciones de gas, disponibles en versiones domésticas, industriales y duales."
                        ),
                        new Categoria(
                                "CAT003",
                                "Mangueras y Conexiones",
                                "Mangueras homologadas y kits de conexión para la instalación segura de artefactos a gas."
                        )
                ));
            }

            // 3. Carga de Productos Semilla (Seed Products de FrontEnd)
            List<Producto> seedProductos = List.of(
                    new Producto("CL001", "Cilindro GLP 5 kg", "Cilindros de Gas", 6500, 6000, 80, "Para uso residencial pequeño.", "https://storage.googleapis.com/web-abastible-prod/2025/06/Cilindro_5.png"),
                    new Producto("CL002", "Cilindro GLP 11 kg", "Cilindros de Gas", 12000, 11000, 200, "Cilindro estándar doméstico.", "https://storage.googleapis.com/web-abastible-prod/2025/07/Cilindro-11-kg.png"),
                    new Producto("CL003", "Cilindro GLP 15 kg", "Cilindros de Gas", 16000, 14500, 90, "Mayor capacidad, alto consumo.", "https://storage.googleapis.com/web-abastible-prod/2025/07/Cilindro-15-kg.png"),
                    new Producto("CL004", "Cilindro GLP 45 kg", "Cilindros de Gas", 45000, 40000, 30, "Uso comercial, restaurantes.", "https://storage.googleapis.com/web-abastible-prod/2025/07/Cilindro-45-kg.png"),
                    new Producto("RG001", "Regulador doméstico", "Reguladores", 8990, 8200, 45, "Presión salida 28 mbar.", "https://agas.ec/762-large_default/rbp-reca-634-13-k-h.jpg"),
                    new Producto("RG002", "Regulador alta presión", "Reguladores", 18990, 17000, 12, "Cocinas industriales.", "https://http2.mlstatic.com/D_Q_NP_2X_602247-MLM83361726773_032025-E-regulador-de-gas-una-via-alta-presion-con-maneral.webp"),
                    new Producto("RG003", "Regulador dual", "Reguladores", 14990, 13500, 18, "Permite 2 artefactos simultáneos.", "https://brewhq.com.au/cdn/shop/files/Dual_Gauge_Regulator_1200x1200.png?v=1719637327"),
                    new Producto("MG001", "Manguera gas 1.5 m", "Mangueras y Conexiones", 3990, 3500, 80, "Homologada 9mm.", "https://materialesdeferreteria.com/wp-content/uploads/2023/03/manguera-gas.jpg"),
                    new Producto("MG002", "Manguera reforzada 3.0 m", "Mangueras y Conexiones", 6500, 6000, 30, "Mayor alcance y durabilidad.", "https://tiendagoni.mx/wp-content/uploads/2023/02/GON-175.jpg"),
                    new Producto("KT001", "Kit instalación gas", "Mangueras y Conexiones", 12000, 11000, 25, "Incluye abrazaderas y teflón.", "https://www.easy.cl/_next/image?url=https%3A%2F%2Feasycl.vteximg.com.br%2Farquivos%2Fids%2F5134613%2F1406727-0000-002.jpg%3Fv%3D638987262694200000&w=540&q=75")
            );

            if (productoRepository.count() == 0) {
                productoRepository.saveAll(seedProductos);
            } else {
                // Migra rutas locales heredadas (/src/assets/...) hacia las URLs externas definitivas
                for (Producto seed : seedProductos) {
                    productoRepository.findById(seed.getId()).ifPresent(existente -> {
                        String img = existente.getImagen();
                        if (img == null || img.isBlank() || img.startsWith("/src/assets/")) {
                            existente.setImagen(seed.getImagen());
                            productoRepository.save(existente);
                        }
                    });
                }
            }
        };
    }

    private void cargarUsuarioSiNoExiste(
            UserRepository repository,
            PasswordEncoder encoder,
            String nombre,
            String apellido,
            String email,
            String password,
            Rol rol,
            String direccion,
            String region,
            String genero,
            String fechaNacimiento) {

        if (!repository.existsByEmail(email)) {
            User user = new User();
            user.setNombre(nombre);
            user.setApellido(apellido);
            user.setEmail(email);
            user.setPassword(encoder.encode(password));
            user.setRol(rol);
            user.setDireccion(direccion);
            user.setRegion(region);
            user.setGenero(genero);
            user.setFechaNacimiento(fechaNacimiento);
            user.setTerms(true);
            user.setActivo(true);
            repository.save(user);
        }
    }
}
