package com.tutorial.rutas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.tutorial.rutas.model.Ruta;

/**
 * Repositorio de Spring Data JPA .
 *
 * <p>IMPORTANTE (alumnos):
 * <ul>
 *   <li>Es una INTERFAZ y no escribimos su implementación: Spring Data la genera en tiempo de
 *       arranque. Solo declaramos "qué queremos" y él construye el SQL.</li>
 *   <li>{@code JpaRepository<Ruta, Integer>}: trabaja con la entidad {@code Ruta} cuya clave
 *       primaria es de tipo {@code Integer}. Gratis nos da: findAll(), findById(), save(),
 *       deleteById(), existsById(), count()...</li>
 *   <li>Los "métodos derivados": Spring lee el NOMBRE del método y deduce la consulta.
 *       {@code findByDificultadIgnoreCase} se traduce a algo como:
 *       <pre>SELECT * FROM rutas WHERE UPPER(dificultad) = UPPER(?)</pre></li>
 * </ul>
 *
 * <p>CAPA REPOSITORY (acceso a datos): es la ÚNICA capa que habla con la base de datos. El
 * controlador nunca la usa directamente: las capas se llaman siempre en cadena,
 * <pre>   Controller  ->  Service  ->  Repository  ->  MySQL</pre>
 * RutaService es NUESTRO contrato (lo que el controlador conoce y donde vive la lógica).
 * RutaRepository es la herramienta que usa el servicio para leer y escribir en MySQL.
 *
 * <p>QUÉ HACE JpaRepository POR NOSOTROS (para entender lo que hay "por debajo"):
 * <br>Este fichero tiene dos partes. La primera es lo que usa la aplicación. La segunda
 * (a partir de "CONSULTAS EXPLÍCITAS") son los MISMOS métodos escritos a mano, para ver qué
 * consulta se ejecutaría si no tuviéramos los métodos que JpaRepository nos regala. Hay tres
 * niveles, de más automático a más manual:
 * <pre>
 *   1) Métodos derivados  -> Spring deduce la consulta del NOMBRE del método (findBy...)
 *   2) JPQL con @Query    -> escribimos la consulta sobre las CLASES y ATRIBUTOS Java
 *   3) SQL nativo @Query  -> escribimos SQL puro sobre las TABLAS y COLUMNAS de MySQL
 * </pre>
 *
 * <p>Y por debajo de todo, sin Spring Data ni JPA, sería JDBC "a pelo". Así sería buscarPorId:
 * <pre>
 *   String sql = "SELECT * FROM rutas WHERE id = ?";
 *   try (Connection con = dataSource.getConnection();
 *        PreparedStatement ps = con.prepareStatement(sql)) {
 *       ps.setInt(1, id);
 *       try (ResultSet rs = ps.executeQuery()) {
 *           if (rs.next()) {
 *               Ruta r = new Ruta();
 *               r.setId(rs.getInt("id"));
 *               r.setNombre(rs.getString("nombre"));
 *               r.setComunidad(rs.getString("comunidad"));
 *               // ... y así con las 9 columnas, una a una
 *               return Optional.of(r);
 *           }
 *       }
 *   }
 *   return Optional.empty();
 * </pre>
 * JPA/Hibernate nos ahorra todo ese código (abrir conexión, preparar la sentencia, recorrer el
 * ResultSet y copiar columna a columna a los atributos del objeto).
 */
public interface RutaRepository extends JpaRepository<Ruta, Integer> {

    // =========================================================================================
    // PARTE 1 - LO QUE USA LA APLICACIÓN (RutaServiceImpl)
    // =========================================================================================

    // Ejemplo de uso: rutaRepository.findByDificultadIgnoreCase("facil")
    // -> devuelve las rutas cuya dificultad sea FACIL, Facil, facil...
    List<Ruta> findByDificultadIgnoreCase(String dificultad);

    // =========================================================================================
    // PARTE 2 - CONSULTAS EXPLÍCITAS (solo didácticas: la aplicación NO las llama todavía)
    //
    // Son equivalentes a los métodos que JpaRepository nos da hechos. Para probar una, en
    // RutaServiceImpl cambia la llamada, por ejemplo:
    //     return repository.findAll();   ->   return repository.listarTodasJPQL();
    // y comprueba en la consola (show-sql=true) el SQL que se ejecuta.
    //
    //   Lo que ya nos da JpaRepository      JPQL (sobre clases)            SQL nativo (sobre tablas)
    //   findAll()                           listarTodasJPQL()              listarTodasSQL()
    //   findByDificultadIgnoreCase(d)       listarPorDificultadJPQL(d)     listarPorDificultadSQL(d)
    //   findById(id)                        buscarPorIdJPQL(id)            buscarPorIdSQL(id)
    //   save(ruta)  [id nuevo -> INSERT]    (JPQL no tiene INSERT)         insertarSQL(ruta)
    //   save(ruta)  [id existe -> UPDATE]   actualizarJPQL(...)            actualizarSQL(id, ruta)
    //   deleteById(id)                      eliminarPorIdJPQL(id)          eliminarPorIdSQL(id)
    // =========================================================================================

    // ------------------------------------------------------------------------------------
    // JPQL (Java Persistence Query Language)
    //  - Parece SQL pero se escribe contra las CLASES y ATRIBUTOS Java, no contra tablas:
    //    "Ruta" es la clase (no la tabla "rutas") y "r.dificultad" es el atributo.
    //  - "r" es un alias: "SELECT r FROM Ruta r" = "dame objetos Ruta, a los que llamo r".
    //  - Es independiente de la base de datos: el mismo JPQL sirve para MySQL, PostgreSQL...
    //    Hibernate lo traduce al SQL de cada una.
    //  - Los parámetros se escriben :nombre y se enlazan con @Param("nombre").
    //    (Nunca concatenes el texto del usuario dentro de la consulta: SQL Injection.)
    // ------------------------------------------------------------------------------------

    // Equivale a findAll().   SQL generado: SELECT ... FROM rutas
    @Query("SELECT r FROM Ruta r")
    List<Ruta> listarTodasJPQL();

    // Equivale a findByDificultadIgnoreCase(d).
    // SQL generado: SELECT ... FROM rutas WHERE UPPER(dificultad) = UPPER(?)
    // Ejemplo: rutaRepository.listarPorDificultadJPQL("facil")
    @Query("SELECT r FROM Ruta r WHERE UPPER(r.dificultad) = UPPER(:dificultad)")
    List<Ruta> listarPorDificultadJPQL(@Param("dificultad") String dificultad);

    // Equivale a findById(id).   SQL generado: SELECT ... FROM rutas WHERE id = ?
    // Optional: si no hay ninguna fila con ese id, devuelve Optional.empty() en vez de null.
    @Query("SELECT r FROM Ruta r WHERE r.id = :id")
    Optional<Ruta> buscarPorIdJPQL(@Param("id") int id);

    // ---- JPQL de escritura: UPDATE y DELETE ----
    // Las consultas que MODIFICAN datos necesitan DOS cosas:
    //   @Modifying     -> avisa a Spring de que no es un SELECT. Devuelve cuántas filas cambió.
    //   @Transactional -> las modificaciones deben ejecutarse dentro de una transacción.
    // JPQL no tiene INSERT (para insertar usamos save() o SQL nativo, ver más abajo).

    // Equivale a save(ruta) con un id existente.
    // Ejemplo: rutaRepository.actualizarJPQL(3, "Nuevo nombre", "FACIL")  -> devuelve 1
    @Modifying
    @Transactional
    @Query("UPDATE Ruta r SET r.nombre = :nombre, r.dificultad = :dificultad WHERE r.id = :id")
    int actualizarJPQL(@Param("id") int id,
                       @Param("nombre") String nombre,
                       @Param("dificultad") String dificultad);

    // Equivale a deleteById(id).   Devuelve 1 si borró la ruta, 0 si no existía.
    @Modifying
    @Transactional
    @Query("DELETE FROM Ruta r WHERE r.id = :id")
    int eliminarPorIdJPQL(@Param("id") int id);

    // ------------------------------------------------------------------------------------
    // SQL NATIVO (nativeQuery = true)
    //  - Es SQL puro de MySQL: aquí se usan los nombres de TABLAS y COLUMNAS reales
    //    (rutas, distancia_km, desnivel_positivo_m...), no los de la clase Java.
    //  - Es exactamente lo que escribiríamos en MySQL Workbench y lo que Hibernate envía a la BD.
    //  - Ventaja: control total (funciones propias de MySQL, consultas complejas).
    //    Inconveniente: queda atado a MySQL y, si renombras una columna, no te avisa al compilar.
    //  - Aunque sea SQL, el resultado se convierte igualmente en objetos Ruta, porque el nombre
    //    de cada columna coincide con el de @Column en la entidad.
    // ------------------------------------------------------------------------------------

    // Equivale a findAll().
    @Query(value = "SELECT * FROM rutas", nativeQuery = true)
    List<Ruta> listarTodasSQL();

    // Equivale a findByDificultadIgnoreCase(d).
    // Ejemplo: rutaRepository.listarPorDificultadSQL("moderada")
    @Query(value = "SELECT * FROM rutas WHERE UPPER(dificultad) = UPPER(:dificultad)", nativeQuery = true)
    List<Ruta> listarPorDificultadSQL(@Param("dificultad") String dificultad);

    // Equivale a findById(id).
    @Query(value = "SELECT * FROM rutas WHERE id = :id", nativeQuery = true)
    Optional<Ruta> buscarPorIdSQL(@Param("id") int id);

    // ---- SQL nativo de escritura: INSERT, UPDATE y DELETE ----

    // Equivale a save(ruta) con una ruta NUEVA (INSERT).
    // :#{#ruta.nombre} es una expresión de Spring (SpEL): saca el atributo "nombre" del objeto
    // Ruta que le pasamos. No ponemos la columna id: MySQL la genera con AUTO_INCREMENT.
    // DIFERENCIA IMPORTANTE con save(): save() nos devuelve la ruta con su id ya rellenado,
    // pero este método solo devuelve cuántas filas se insertaron (1). El id generado no lo
    // conocemos sin hacer otra consulta. JPA nos ahorra ese trabajo.
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO rutas "
            + "(nombre, comunidad, provincia, dificultad, distancia_km, desnivel_positivo_m, duracion_horas, descripcion) "
            + "VALUES (:#{#ruta.nombre}, :#{#ruta.comunidad}, :#{#ruta.provincia}, :#{#ruta.dificultad}, "
            + ":#{#ruta.distanciaKm}, :#{#ruta.desnivelPositivoM}, :#{#ruta.duracionHoras}, :#{#ruta.descripcion})",
            nativeQuery = true)
    int insertarSQL(@Param("ruta") Ruta ruta);

    // Equivale a save(ruta) con un id que YA existe (UPDATE).
    // Fíjate en el WHERE: sin él, ¡se actualizarían TODAS las filas de la tabla!
    @Modifying
    @Transactional
    @Query(value = "UPDATE rutas SET "
            + "nombre = :#{#ruta.nombre}, comunidad = :#{#ruta.comunidad}, provincia = :#{#ruta.provincia}, "
            + "dificultad = :#{#ruta.dificultad}, distancia_km = :#{#ruta.distanciaKm}, "
            + "desnivel_positivo_m = :#{#ruta.desnivelPositivoM}, duracion_horas = :#{#ruta.duracionHoras}, "
            + "descripcion = :#{#ruta.descripcion} "
            + "WHERE id = :id",
            nativeQuery = true)
    int actualizarSQL(@Param("id") int id, @Param("ruta") Ruta ruta);

    // Equivale a deleteById(id).   Devuelve 1 si borró la fila, 0 si no existía.
    // Igual que en el UPDATE: sin WHERE se borraría la tabla entera.
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM rutas WHERE id = :id", nativeQuery = true)
    int eliminarPorIdSQL(@Param("id") int id);
}
