package com.tutorial.rutas.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.tutorial.rutas.model.Ruta;
import com.tutorial.rutas.service.RutaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Capa web: recibe las peticiones HTTP, delega el trabajo en el servicio y devuelve la respuesta.
 *
 * <p>IMPORTANTE (alumnos):
 * <ul>
 *   <li>{@code @RestController} = {@code @Controller} + {@code @ResponseBody}: lo que devuelve
 *       cada método se convierte automáticamente a JSON (no hay vistas HTML).</li>
 *   <li>{@code @RequestMapping("/rutas")} pone el prefijo común a todos los métodos. Así no
 *       repetimos "/rutas" en cada uno.</li>
 *   <li>El controlador NO contiene lógica ni acceso a datos: solo traduce HTTP <-> Java. Esa
 *       separación en capas (controller -> service -> repository) es la base de cualquier microservicio mantenible.</li>
 *   <li>NOTA: la LÓGICA de este controlador es idéntica a la de las versiones anteriores. Lo
 *       único nuevo son las anotaciones de Swagger ({@code @Tag}, {@code @Operation},
 *       {@code @Parameter}, {@code @ApiResponse}), que solo sirven para DOCUMENTAR la API.
 *       Si las borráramos, la aplicación funcionaría igual; Swagger seguiría generando la
 *       documentación, pero más pobre (sin descripciones).</li>
 * </ul>
 *
 * <p>Resumen de la API (convención REST: el verbo HTTP indica la acción, la URL el recurso):
 * <pre>
 *   GET    /rutas              -> lista (admite ?dificultad=FACIL)   200
 *   GET    /rutas/{id}         -> detalle                            200 / 404
 *   POST   /rutas              -> crea                               201 / 400
 *   PUT    /rutas/{id}         -> sustituye                          200 / 404 / 400
 *   DELETE /rutas/{id}         -> borra                              204 / 404
 * </pre>
 *
 * <p>FORMAS DE PROBAR LA API:
 * <pre>
 *   1) Swagger UI (sin instalar nada):  http://localhost:8081/swagger-ui.html
 *      Elige una operación > botón "Try it out" > rellena los datos > botón "Execute".
 *      Abajo verás la respuesta, el código HTTP y el comando curl equivalente.
 *   2) Postman, el cliente HTTP del IDE o curl (ver los ejemplos en cada método).
 *   3) Navegador: solo para las peticiones GET, por ejemplo http://localhost:8081/rutas
 * </pre>
 */
// @Tag -> agrupa todas las operaciones de esta clase bajo un título en Swagger UI.
@Tag(name = "Rutas", description = "Operaciones para consultar y gestionar las rutas de montaña")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
@RestController
@RequestMapping("/rutas")
public class RutaController {

    private final RutaService rutaService;

    /**
     * INYECCIÓN POR CONSTRUCTOR (recomendada frente a @Autowired sobre el campo):
     * <ul>
     *   <li>Spring ve que necesitamos un RutaService y le pasa el bean que encuentre (RutaServiceImpl).</li>
     *   <li>El campo puede ser {@code final}: la dependencia es obligatoria e inmutable.</li>
     *   <li>Es fácil de testear: en un test podemos hacer {@code new RutaController(miServicioFalso)}.</li>
     *   <li>Con un único constructor, {@code @Autowired} ya no hace falta.</li>
     * </ul>
     */
    public RutaController(RutaService rutaService) {

        this.rutaService = rutaService;
    }

    /**
     * GET /rutas  o  GET /rutas?dificultad=FACIL
     *
     * {@code @RequestParam} lee parámetros de la query string (lo que va tras el "?").
     * Con required = false el parámetro es opcional: si no llega, vale null y devolvemos todo.
     */
    // @Operation -> título corto (summary) y explicación (description) de esta operación.
    // @ApiResponse -> cada código HTTP que puede devolver y qué significa.
    // @Parameter -> documenta el parámetro. En schema.allowableValues indicamos los valores
    //   válidos, y Swagger UI muestra un desplegable en lugar de un cuadro de texto libre.
    @Operation(summary = "Listar rutas",
            description = "Devuelve todas las rutas. Si se indica una dificultad, devuelve solo las de esa "
                    + "dificultad (sin distinguir mayúsculas de minúsculas).")
    @ApiResponse(responseCode = "200",
            description = "Lista de rutas (vacía si ninguna cumple el filtro; no es un error)")
    @GetMapping
    public List<Ruta> listar(
            @Parameter(description = "Filtro opcional por dificultad", example = "FACIL",
                    schema = @Schema(allowableValues = {"FACIL", "MODERADA", "DIFICIL", "MUY_DIFICIL"}))
            @RequestParam(required = false) String dificultad) {
        // ------------------------------------------------------------------
        // EJEMPLOS DE LLAMADA
        //
        //   Todas las rutas:
        //     GET http://localhost:8081/rutas
        //     curl http://localhost:8081/rutas
        //
        //   Solo las fáciles (no distingue mayúsculas: facil, FACIL, Facil...):
        //     GET http://localhost:8081/rutas?dificultad=FACIL
        //     curl "http://localhost:8081/rutas?dificultad=FACIL"
        //
        //   Respuesta: 200 OK + array JSON, por ejemplo:
        //     [ { "id": 10, "nombre": "Roque Nublo", "comunidad": "Canarias", ... } ]
        //     Si no hay ninguna de esa dificultad, devuelve []  (no es un error).
        //
        //   En Swagger UI: http://localhost:8081/swagger-ui.html > GET /rutas > Try it out
        // ------------------------------------------------------------------

        // El controlador solo llama al servicio; él decide si filtra o no.
        return rutaService.listar(dificultad);
    }

    /**
     * GET /rutas/3
     *
     * {@code @PathVariable} extrae el valor de la parte variable de la URL ({id}).
     * Si no existe lanzamos ResponseStatusException: Spring la convierte en un 404 con JSON.
     * Es más limpio que devolver ResponseEntity<?> mezclando String y objeto según el caso.
     */
    // content = @Content (vacío) en un @ApiResponse -> "esta respuesta no documenta un esquema
    // concreto". Lo usamos en los errores para que Swagger no muestre un cuerpo de tipo Ruta.
    @Operation(summary = "Obtener una ruta por id",
            description = "Devuelve el detalle de la ruta con el id indicado en la URL.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ruta encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe ninguna ruta con ese id",
                    content = @Content)
    })
    @GetMapping("/{id}")
    public Ruta obtener(
            @Parameter(description = "Identificador de la ruta", example = "1")
            @PathVariable int id) {
        // ------------------------------------------------------------------
        // EJEMPLOS DE LLAMADA
        //
        //   Ruta que existe:
        //     GET http://localhost:8081/rutas/3
        //     curl http://localhost:8081/rutas/3
        //     -> 200 OK + JSON de "Circo de Soaso y Cola de Caballo"
        //
        //   Ruta que NO existe:
        //     GET http://localhost:8081/rutas/999
        //     -> 404 Not Found + "No existe ninguna ruta con id 999"
        //
        //   Id que no es un número:
        //     GET http://localhost:8081/rutas/abc
        //     -> 400 Bad Request (Spring no puede convertir "abc" a int)
        // ------------------------------------------------------------------
        return rutaService.buscarPorId(id).orElseThrow(() -> noEncontrada(id));
    }

    /**
     * POST /rutas   (cuerpo: JSON de la ruta)
     *
     * <ul>
     *   <li>{@code @RequestBody}: convierte el JSON de la petición en un objeto Ruta.</li>
     *   <li>{@code @Valid}: ejecuta las validaciones del modelo. Si fallan, Spring responde
     *       400 Bad Request automáticamente y ni siquiera entra en este método.</li>
     *   <li>Devolvemos 201 CREATED (no 200) y la cabecera Location con la URL del recurso
     *       nuevo: es lo que dicta REST para una creación.</li>
     * </ul>
     */
    // El cuerpo de ejemplo que Swagger propone en "Try it out" sale de los @Schema(example = ...)
    // de la clase Ruta. No incluye el id porque ahí lo marcamos como READ_ONLY.
    @Operation(summary = "Crear una ruta",
            description = "Crea una ruta nueva. El id lo asigna la base de datos (AUTO_INCREMENT): "
                    + "si se envía uno en el JSON, se ignora.")
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                    description = "Ruta creada. La cabecera Location indica su URL y el cuerpo trae su id"),
            @ApiResponse(responseCode = "400",
                    description = "Datos no válidos (campo vacío, dificultad no permitida, número negativo...)",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<Ruta> crear(@Valid @RequestBody Ruta ruta) {
        // ------------------------------------------------------------------
        // EJEMPLOS DE LLAMADA
        //
        //   Crear una ruta (NO enviamos id: lo asigna MySQL con AUTO_INCREMENT):
        //     POST http://localhost:8081/rutas
        //     Content-Type: application/json
        //
        //     {
        //       "nombre": "Pico Torres",
        //       "comunidad": "Asturias",
        //       "provincia": "Asturias",
        //       "dificultad": "MODERADA",
        //       "distanciaKm": 12.5,
        //       "desnivelPositivoM": 700,
        //       "duracionHoras": 5,
        //       "descripcion": "Ruta circular de ejemplo."
        //     }
        //
        //   Con curl:
        //     curl -X POST http://localhost:8081/rutas \
        //          -H "Content-Type: application/json" \
        //          -d '{"nombre":"Pico Torres","comunidad":"Asturias","provincia":"Asturias",
        //               "dificultad":"MODERADA","distanciaKm":12.5,"desnivelPositivoM":700,
        //               "duracionHoras":5,"descripcion":"Ruta circular de ejemplo."}'
        //
        //   Respuesta OK: 201 Created
        //     Cabecera  Location: /rutas/11
        //     Cuerpo    la ruta creada, ya con "id": 11
        //
        //   Respuesta con datos inválidos (por ejemplo dificultad "EXTREMA" o nombre vacío):
        //     -> 400 Bad Request con el detalle de los errores de validación
        //
        //   En Swagger UI: POST /rutas > Try it out > el JSON ya viene relleno con ejemplos > Execute
        // ------------------------------------------------------------------
        Ruta creada = rutaService.crear(ruta);
        return ResponseEntity
                .created(URI.create("/rutas/" + creada.getId()))
                .body(creada);
    }

    /**
     * PUT /rutas/3   (cuerpo: JSON completo de la ruta)
     *
     * En el ejemplo de empleados, un único POST servía para crear y modificar. Aquí separamos:
     * POST crea (el servidor pone el id) y PUT actualiza un recurso concreto que ya existe.
     * PUT es idempotente: repetir la misma petición 10 veces deja el mismo resultado.
     */
    @Operation(summary = "Actualizar una ruta",
            description = "Sustituye TODOS los datos de la ruta con el id indicado en la URL, por lo que hay "
                    + "que enviar el JSON completo. Si el JSON trae un id distinto, se ignora: manda el de la URL.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ruta actualizada (devuelve la ruta ya modificada)"),
            @ApiResponse(responseCode = "400", description = "Datos no válidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe ninguna ruta con ese id", content = @Content)
    })
    @PutMapping("/{id}")
    public Ruta actualizar(
            @Parameter(description = "Identificador de la ruta a modificar", example = "10")
            @PathVariable int id,
            @Valid @RequestBody Ruta ruta) {
        // ------------------------------------------------------------------
        // EJEMPLOS DE LLAMADA
        //
        //   Sustituir TODOS los datos de la ruta 10 (hay que enviar el JSON completo):
        //     PUT http://localhost:8081/rutas/10
        //     Content-Type: application/json
        //
        //     {
        //       "nombre": "Roque Nublo",
        //       "comunidad": "Canarias",
        //       "provincia": "Las Palmas",
        //       "dificultad": "MODERADA",
        //       "distanciaKm": 4,
        //       "desnivelPositivoM": 250,
        //       "duracionHoras": 2,
        //       "descripcion": "Paseo corto hasta el monolito volcánico."
        //     }
        //
        //   Con curl:
        //     curl -X PUT http://localhost:8081/rutas/10 \
        //          -H "Content-Type: application/json" \
        //          -d '{"nombre":"Roque Nublo","comunidad":"Canarias","provincia":"Las Palmas",
        //               "dificultad":"MODERADA","distanciaKm":4,"desnivelPositivoM":250,
        //               "duracionHoras":2,"descripcion":"Paseo corto hasta el monolito."}'
        //
        //   Respuestas:
        //     200 OK            -> devuelve la ruta ya actualizada
        //     404 Not Found     -> si el id de la URL no existe (PUT /rutas/999)
        //     400 Bad Request   -> si el JSON no pasa las validaciones
        //
        //   OJO: si el JSON trae un "id" distinto al de la URL, se ignora: manda la URL.
        // ------------------------------------------------------------------
        return rutaService.actualizar(id, ruta).orElseThrow(() -> noEncontrada(id));
    }

    /**
     * DELETE /rutas/3
     *
     * Devolvemos 204 No Content: éxito, pero sin cuerpo en la respuesta.
     */
    @Operation(summary = "Borrar una ruta",
            description = "Elimina la ruta con el id indicado. El borrado es definitivo en la base de datos.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Ruta borrada (sin cuerpo en la respuesta)",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe ninguna ruta con ese id",
                    content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador de la ruta a borrar", example = "11")
            @PathVariable int id) {
        // ------------------------------------------------------------------
        // EJEMPLOS DE LLAMADA
        //
        //   Borrar una ruta que existe:
        //     DELETE http://localhost:8081/rutas/3
        //     curl -X DELETE http://localhost:8081/rutas/3
        //     -> 204 No Content (sin cuerpo)
        //
        //   Borrar una que no existe (o que ya borramos antes):
        //     DELETE http://localhost:8081/rutas/999
        //     -> 404 Not Found + "No existe ninguna ruta con id 999"
        //
        //   Comprobación: tras borrar, GET /rutas/3 devuelve 404.
        //   Y como usamos MySQL, el borrado persiste aunque reinicies la aplicación.
        // ------------------------------------------------------------------
        if (!rutaService.eliminar(id)) {
            throw noEncontrada(id);
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseStatusException noEncontrada(int id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ninguna ruta con id " + id);
    }
}
