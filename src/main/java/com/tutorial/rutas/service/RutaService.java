package com.tutorial.rutas.service;

import java.util.List;
import java.util.Optional;

import com.tutorial.rutas.model.Ruta;

/**
 * Contrato de la capa de SERVICIO (donde vive la lógica de negocio).
 *
 * <p>IMPORTANTE (alumnos): las tres capas y quién llama a quién:
 * <pre>
 *   Controller  ->  Service  ->  Repository  ->  MySQL
 *   (HTTP)          (reglas)     (acceso a datos)
 * </pre>
 * <ul>
 *   <li><b>Controller</b>: traduce HTTP a Java (URLs, JSON, códigos de estado). No decide nada.</li>
 *   <li><b>Service</b> (esta capa): aplica las REGLAS de la aplicación (por ejemplo "el id lo
 *       decide el servidor" o "si no existe, no se actualiza") y define las transacciones.</li>
 *   <li><b>Repository</b>: solo lee y escribe en la base de datos. No conoce HTTP ni reglas.</li>
 * </ul>
 *
 * <p>El controlador depende de ESTA INTERFAZ, no de la implementación. Si mañana la lógica
 * cambia (o en un test usamos un servicio falso), el controlador no se toca. Eso es el
 * desacoplamiento.
 */
public interface RutaService {

    /** Devuelve todas las rutas. */
    List<Ruta> listar();

    /**
     * Devuelve las rutas de esa dificultad (sin distinguir mayúsculas de minúsculas).
     * Si la dificultad es null, devuelve todas.
     */
    List<Ruta> listar(String dificultad);

    /** Busca una ruta por id. Optional evita devolver null: obliga a quien llama a tratar "no existe". */
    Optional<Ruta> buscarPorId(int id);

    /** Crea una ruta nueva. El servicio le asigna el id (lo genera MySQL) y la devuelve. */
    Ruta crear(Ruta ruta);

    /** Actualiza la ruta con ese id. Devuelve vacío si no existe. */
    Optional<Ruta> actualizar(int id, Ruta ruta);

    /** Borra la ruta. Devuelve true si existía y se borró. */
    boolean eliminar(int id);
}
