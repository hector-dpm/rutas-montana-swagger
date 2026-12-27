package com.tutorial.rutas.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/**
 * Modelo (entidad de dominio): representa una ruta de montaña.
 *
 * <p>IMPORTANTE (alumnos):
 * <ul>
 *   <li>Es un POJO: atributos privados + constructor vacío + getters/setters. Jackson (la
 *       librería que convierte objeto <-> JSON) necesita el constructor vacío y los setters
 *       para construir el objeto a partir del JSON que llega en el @RequestBody.</li>
 *   <li>Los nombres de los atributos son los nombres de las claves del JSON.</li>
 *   <li>Las anotaciones {@code @NotBlank}, {@code @Positive}... son reglas de validación. Solo se
 *       aplican si el controlador usa {@code @Valid} sobre el parámetro.</li>
 *   <li>Esta clase es una {@code @Entity}. Hibernate la asocia a una tabla de MySQL:
 *       cada objeto Ruta = una fila, cada atributo = una columna.</li>
 *   <li>Fíjate en que la validación (jakarta.validation) y la persistencia (jakarta.persistence)
 *       conviven en la misma clase sin molestarse: son dos mundos distintos. La validación
 *       protege lo que ENTRA por la API; las anotaciones JPA definen cómo se GUARDA.</li>
 *   <li>NUEVO: ahora hay un tercer grupo de anotaciones, {@code @Schema} (de Swagger). Solo sirven
 *       para DOCUMENTAR: describen cada campo y ponen un ejemplo en la página de Swagger UI.
 *       No cambian el comportamiento de la aplicación. Swagger además lee por sí mismo las
 *       validaciones (@NotBlank, @Positive...) y las muestra como campos obligatorios.</li>
 * </ul>
 */
// @Entity -> "esta clase representa una tabla". La tabla la creamos nosotros con el script
// sql/rutas_db.sql (ddl-auto=none): Hibernate solo lee y escribe filas, no toca la estructura.
// Por eso los nombres de tabla y columnas de la entidad deben COINCIDIR con los del script.
// @Table(name = "rutas") -> nombre de la tabla en MySQL. Si no lo ponemos, usaría "ruta".
//
// @Schema(description = ...) sobre la clase: texto que Swagger muestra para el modelo "Ruta".
@Entity
@Table(name = "rutas")
@Schema(description = "Ruta de montaña de España")
public class Ruta {

    // @Id -> clave primaria de la tabla.
    // @GeneratedValue(IDENTITY) -> MySQL genera el id solo (AUTO_INCREMENT). Ya no hace falta
    // el contador "siguienteId" que teníamos en memoria: ¡la base de datos se encarga!
    // El id lo genera el servidor, por eso no lleva validación: el cliente no debe enviarlo.
    //
    // @Schema(accessMode = READ_ONLY) -> en Swagger el id aparece solo en las RESPUESTAS, y se
    // quita del ejemplo de JSON de las peticiones POST y PUT, porque el cliente no debe enviarlo.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de la ruta. Lo asigna el servidor; no hay que enviarlo.",
            example = "11", accessMode = Schema.AccessMode.READ_ONLY)
    private int id;

    // @Column(...) -> enlaza el atributo con su columna. OJO: con ddl-auto=none, nullable y
    // length son solo documentación: la que manda es la definición de la tabla en el script SQL
    // (aquí: NOT NULL y VARCHAR(150)). Conviene mantenerlos iguales para no confundirse.
    //
    // @Schema(description, example) -> el texto de ayuda y el valor de ejemplo que verá el alumno
    // en Swagger UI. Al pulsar "Try it out", el JSON de la petición se rellena con estos ejemplos.
    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, length = 150)
    @Schema(description = "Nombre de la ruta", example = "Pico Torres")
    private String nombre;

    @NotBlank(message = "La comunidad autónoma es obligatoria")
    @Column(nullable = false, length = 100)
    @Schema(description = "Comunidad autónoma donde se encuentra", example = "Asturias")
    private String comunidad;

    @NotBlank(message = "La provincia es obligatoria")
    @Column(nullable = false, length = 100)
    @Schema(description = "Provincia donde se encuentra", example = "Asturias")
    private String provincia;

    // Valores de dificultad permitidos: se validan con una expresión regular.
    // OJO: @Pattern por sí solo da por válido un null, por eso añadimos también @NotBlank.
    //
    // allowableValues -> Swagger muestra un desplegable con los 4 valores permitidos.
    @NotBlank(message = "La dificultad es obligatoria")
    @Pattern(regexp = "FACIL|MODERADA|DIFICIL|MUY_DIFICIL",
            message = "La dificultad debe ser FACIL, MODERADA, DIFICIL o MUY_DIFICIL")
    @Column(nullable = false, length = 20)
    @Schema(description = "Dificultad de la ruta", example = "MODERADA",
            allowableValues = {"FACIL", "MODERADA", "DIFICIL", "MUY_DIFICIL"})
    private String dificultad;

    // @Positive (> 0) sí es válido para double; @Min/@Max no están pensados para decimales.
    //
    // IMPORTANTE: ponemos el nombre de la columna EXPLÍCITO con @Column(name = "..."). Spring
    // Boot intenta convertir camelCase a snake_case solo, pero no es fiable: con "desnivelPositivoM"
    // generaba "desnivel_positivom" (sin guion bajo antes de la M final) y fallaba con
    // "Unknown column". Con el nombre explícito, el atributo y la columna quedan enlazados
    // sin depender de ninguna regla automática.
    @Positive(message = "La distancia debe ser mayor que 0 km")
    @Column(name = "distancia_km", nullable = false)
    @Schema(description = "Distancia total del recorrido, en kilómetros", example = "12.5")
    private double distanciaKm;

    @Min(value = 0, message = "El desnivel no puede ser negativo")
    @Column(name = "desnivel_positivo_m", nullable = false)
    @Schema(description = "Desnivel positivo acumulado, en metros", example = "700")
    private int desnivelPositivoM;

    @Positive(message = "La duración debe ser mayor que 0 horas")
    @Column(name = "duracion_horas", nullable = false)
    @Schema(description = "Duración aproximada del recorrido, en horas", example = "5")
    private double duracionHoras;

    // length = 1000 porque una descripción puede ser más larga que los 255 por defecto.
    @Column(length = 1000)
    @Schema(description = "Descripción breve de la ruta (opcional)", example = "Ruta circular de ejemplo.")
    private String descripcion;

    public Ruta() {
    }

    public Ruta(int id, String nombre, String comunidad, String provincia, String dificultad,
                double distanciaKm, int desnivelPositivoM, double duracionHoras, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.comunidad = comunidad;
        this.provincia = provincia;
        this.dificultad = dificultad;
        this.distanciaKm = distanciaKm;
        this.desnivelPositivoM = desnivelPositivoM;
        this.duracionHoras = duracionHoras;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getComunidad() {
        return comunidad;
    }

    public void setComunidad(String comunidad) {
        this.comunidad = comunidad;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    public int getDesnivelPositivoM() {
        return desnivelPositivoM;
    }

    public void setDesnivelPositivoM(int desnivelPositivoM) {
        this.desnivelPositivoM = desnivelPositivoM;
    }

    public double getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(double duracionHoras) {
        this.duracionHoras = duracionHoras;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
