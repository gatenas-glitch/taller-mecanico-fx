# TallerMecanicoFX

Aplicación de escritorio JavaFX para gestionar las **órdenes de servicio de un taller mecánico**: vehículos, mantenciones y reparaciones, con su estado y el total a cobrar. Persistencia en **MySQL** mediante JDBC y capa DAO.

Examen Final Transversal · DSY1102 Desarrollo Orientado a Objetos.

**Integrantes:** Gonzalo [apellidos] · [nombre completo del compañero]

## Tecnologías
- Java 21, Maven, JavaFX 21 (FXML / Scene Builder)
- MySQL 8 con `mysql-connector-j` (JDBC)

## Cómo ejecutar
1. **Base de datos:** abre MySQL Workbench y ejecuta `sql/taller_db.sql`. Crea la base `taller_db`, las tablas `vehiculo` y `orden_servicio`, y datos de prueba.
2. **Credenciales:** copia `src/main/resources/config.example.properties` como `src/main/resources/config.properties` y completa `db.user` y `db.password`. Ese archivo está en `.gitignore`, así que tus claves no se suben al repositorio.
3. **Ejecutar:** `mvn clean javafx:run`, o ejecuta la clase `cl.duoc.taller.app.Launcher` desde IntelliJ.

## Estructura
```
src/main/java/
├── module-info.java
└── cl/duoc/taller/
    ├── app/         App, Launcher (arranque JavaFX)
    ├── model/       Vehiculo, OrdenServicio (abstracta), OrdenMantencion, OrdenReparacion, EstadoOrden, Cobrable
    ├── database/    DatabaseConnection (conexión centralizada)
    ├── dao/         VehiculoDAO, OrdenServicioDAO (interfaces) + implementaciones MySQL, BaseDAO, PersistenciaException
    ├── controller/  MainController, OrdenFormController, VehiculoController, Mensajes
    └── util/        ExportadorCsv
src/main/resources/cl/duoc/taller/
    ├── view/        main-view.fxml, orden-form.fxml, vehiculo-view.fxml
    └── css/         estilos.css
sql/taller_db.sql    script de creación y datos de prueba
docs/diseno.md       caso de uso, reglas de negocio y modelo
```

## Funcionalidades
- **Órdenes:** registrar, listar, editar y eliminar.
- **Búsqueda** por patente o propietario mientras se escribe, combinable con el filtro por estado.
- **Resumen** con la cantidad de órdenes por estado (`COUNT ... GROUP BY` en MySQL) y el total facturado de las órdenes entregadas.
- **Avanzar estado** con un clic: Pendiente → En proceso → Terminada → Entregada (pide confirmación antes de entregar).
- **Exportar a CSV** las órdenes visibles en la tabla, listo para abrir en Excel.
- El total se calcula por polimorfismo: en una mantención es tarifa fija + repuestos, y en una reparación es horas × valor hora + repuestos.
- **Vehículos:** CRUD completo. No se puede eliminar un vehículo que tiene órdenes asociadas.
- **Validaciones:** campos obligatorios, formato de patente (AB1234 o BBBB12), teléfono de 9 dígitos, año válido, montos no negativos, fechas (la entrega no puede ser anterior al ingreso) y órdenes entregadas que ya no se pueden editar.
- **JDBC:** todas las consultas usan `PreparedStatement` y `try-with-resources`. Los `ResultSet` se mapean a objetos del modelo, y no hay SQL en los controladores.
