package com.tutorial.rutas.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tutorial.rutas.model.Ruta;
import com.tutorial.rutas.repository.RutaRepository;

/**
 * Implementación del servicio: aquí está la LÓGICA de la aplicación. Para leer y escribir
 * datos delega en {@link RutaRepository} (Spring Data JPA + MySQL).
 *
 * <p>IMPORTANTE (alumnos):
 * <ul>
 *   <li>{@code @Service} registra la clase como bean de Spring y, además, indica su papel:
 *       "aquí hay lógica de negocio". (El repositorio ya no lleva @Repository: Spring Data
 *       genera y registra solo la implementación de {@code RutaRepository}.)</li>
 *   <li>El controlador NO conoce esta clase: solo conoce la interfaz {@code RutaService}.</li>
 *   <li>Los datos son PERSISTENTES: al parar y volver a arrancar la aplicación, los cambios
 *       siguen ahí. Y no hay {@code synchronized}: la base de datos gestiona la concurrencia
 *       (y el id lo asigna AUTO_INCREMENT, así que no pueden repetirse).</li>
 *   <li>El SQL lo genera Hibernate; fíjate en los comentarios "SQL:" de cada método.</li>
 * </ul>
 */
@Service
public class RutaServiceImpl implements RutaService {

    private final RutaRepository repository;

    // Inyección por constructor, igual que en el controlador: Spring nos pasa el
    // RutaRepository que él mismo ha generado.
    public RutaServiceImpl(RutaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Ruta> listar() {
        // SQL: SELECT * FROM rutas
        return repository.findAll();
    }

    @Override
    public List<Ruta> listar(String dificultad) {
        // Regla: sin filtro, devolvemos todas.
        if (dificultad == null) {
            return listar();
        }
        // SQL: SELECT * FROM rutas WHERE UPPER(dificultad) = UPPER(?)
        // IgnoreCase: "facil", "FACIL" y "Facil" cuentan como la misma dificultad.
        return repository.findByDificultadIgnoreCase(dificultad);
    }

    @Override
    public Optional<Ruta> buscarPorId(int id) {
        // SQL: SELECT * FROM rutas WHERE id = ?
        // findById ya devuelve Optional: justo lo que pide nuestro contrato.
        return repository.findById(id);
    }

    @Override
    public Ruta crear(Ruta ruta) {
        // Regla: el id SIEMPRE lo decide el servidor, ignorando el que mande el cliente.
        // Con id = 0, JPA entiende que es una ruta NUEVA y hace un INSERT; MySQL asigna el id
        // (AUTO_INCREMENT) y save() nos devuelve el objeto con el id ya rellenado.
        // Sin esta línea, si el cliente enviara "id": 3 en el JSON, JPA haría un UPDATE de la
        // ruta 3 en vez de crear una nueva (¡sobrescribiría datos!).
        ruta.setId(0);
        // SQL: INSERT INTO rutas (...) VALUES (...)
        return repository.save(ruta);
    }

    // @Transactional: las dos operaciones de dentro (comprobar que existe + guardar) se ejecutan
    // como UNA sola transacción: o se hacen las dos, o ninguna.
    // Las transacciones se definen en el SERVICIO porque es quien agrupa varias operaciones
    // del repositorio en una sola acción de negocio.
    @Override
    @Transactional
    public Optional<Ruta> actualizar(int id, Ruta ruta) {
        // SQL: SELECT COUNT(*) ... WHERE id = ?
        if (!repository.existsById(id)) {
            return Optional.empty();
        }
        // Regla: el id de la URL manda sobre el del cuerpo del JSON.
        // Como ahora el id SÍ existe en la tabla, save() hace un UPDATE en lugar de un INSERT.
        ruta.setId(id);
        // SQL: UPDATE rutas SET nombre=?, comunidad=?, ... WHERE id = ?
        return Optional.of(repository.save(ruta));
    }

    @Override
    @Transactional
    public boolean eliminar(int id) {
        if (!repository.existsById(id)) {
            return false;
        }
        // SQL: DELETE FROM rutas WHERE id = ?
        repository.deleteById(id);
        return true;
    }
}
