# Diseño del caso: Taller mecánico, gestión de órdenes de servicio

## 1. Problema
Un taller mecánico pequeño registra en papel o planillas los vehículos que recibe y los trabajos que les hace. Se pierden órdenes, no se sabe qué vehículos están pendientes y el cálculo del cobro es manual. La aplicación permite registrar vehículos y órdenes de servicio, seguir su estado y calcular el total a cobrar.

## 2. Actores
- **Recepcionista / jefe de taller** (usuario de la aplicación): registra vehículos, abre órdenes, actualiza su estado y costos, y elimina registros erróneos.
- **Cliente** (actor externo): dueño del vehículo; sus datos de contacto quedan en el registro, pero no usa el sistema.

## 3. Objetivo
Llevar un registro persistente y confiable de las órdenes de servicio del taller, con su estado y costo total.

## 4. Requisitos funcionales
| ID | Nombre | Descripción |
|----|--------|-------------|
| RF1 | Gestionar vehículos | Registrar, listar, editar y eliminar vehículos. |
| RF2 | Registrar orden de servicio | Registrar una orden de servicio asociada a un vehículo existente. |
| RF3 | Listar órdenes | Listar las órdenes en una tabla (TableView) con patente, tipo, fechas, estado y total. |
| RF4 | Editar orden | Editar una orden (estado, fechas, costos, descripción). |
| RF5 | Eliminar orden | Eliminar una orden con confirmación. |
| RF6 | Calcular total de la orden | Calcular el total de la orden según su tipo (polimorfismo). |
| RF7 | Buscar y filtrar órdenes | Buscar órdenes por patente o propietario y filtrar por estado. |
| RF8 | Ver resumen del taller | Mostrar un resumen con la cantidad de órdenes por estado y el total facturado. |
| RF9 | Avanzar estado de la orden | Avanzar el estado de una orden con un clic (Pendiente → En proceso → Terminada → Entregada). |
| RF10 | Exportar órdenes a CSV | Exportar las órdenes visibles a un archivo CSV. |

## 5. Reglas de negocio y validaciones
1. La patente es obligatoria, única y tiene formato chileno: `BBBB12` (4 letras + 2 dígitos) o `AB1234` (2 letras + 4 dígitos).
2. El año del vehículo está entre 1950 y el año actual + 1.
3. Marca, modelo, nombre del propietario y descripción de la orden son obligatorios.
4. El teléfono del propietario tiene 9 dígitos.
5. La fecha de ingreso es obligatoria; la fecha de entrega estimada no puede ser anterior a la de ingreso.
6. Los montos (repuestos, tarifa, valor hora) son numéricos y mayores o iguales a 0.
7. En una reparación, las horas de trabajo son mayores que 0.
8. Una orden en estado **ENTREGADA** ya no se puede editar.
9. No se puede eliminar un vehículo que tiene órdenes (lo controla la clave foránea y se muestra un error amigable).

## 6. Modelo de dominio
```
Vehiculo
  - patente, marca, modelo, anio, propietario, telefono

<<interface>> Cobrable
  + calcularTotal(): double

<<abstract>> OrdenServicio implements Cobrable
  - id, vehiculo, fechaIngreso, fechaEntregaEstimada, descripcion,
    estado: EstadoOrden, costoRepuestos
  + getTipo(): String            (abstracto)
  + calcularTotal(): double      (abstracto)

OrdenMantencion extends OrdenServicio
  - kilometraje, tarifaFija
  total = tarifaFija + costoRepuestos

OrdenReparacion extends OrdenServicio
  - horasTrabajo, valorHora
  total = horasTrabajo * valorHora + costoRepuestos

<<enum>> EstadoOrden: PENDIENTE, EN_PROCESO, TERMINADA, ENTREGADA
```
- **Encapsulamiento:** atributos privados con getters/setters que validan.
- **Herencia y abstracción:** `OrdenServicio` abstracta con dos subclases.
- **Interfaz y polimorfismo:** `Cobrable.calcularTotal()`; la tabla muestra el total sin saber el tipo concreto.
- **Colecciones:** `List<OrdenServicio>` desde el DAO y `ObservableList` en la vista.
- **Excepciones:** los setters del modelo lanzan `IllegalArgumentException` (reglas de negocio) y los DAO lanzan `PersistenciaException`, que envuelve la `SQLException`.

## 7. Modelo relacional
- `vehiculo(patente PK, marca, modelo, anio, propietario, telefono)`
- `orden_servicio(id PK AUTO_INCREMENT, patente FK, tipo, fecha_ingreso, fecha_entrega_estimada, descripcion, estado, costo_repuestos, kilometraje, tarifa_fija, horas_trabajo, valor_hora)`

La herencia se mapea con **una tabla por jerarquía**: la columna `tipo` indica la subclase y las columnas propias de cada tipo admiten NULL. Un `CHECK` asegura que cada tipo tenga sus columnas.

## 8. Arquitectura por paquetes
```
cl.duoc.taller
├── app             App, Launcher (arranque JavaFX)
├── model           Vehiculo, OrdenServicio, OrdenMantencion, OrdenReparacion, EstadoOrden, Cobrable
├── database        DatabaseConnection (lee config.properties, fuera del repo)
├── dao             VehiculoDAO, OrdenServicioDAO (interfaces), VehiculoDaoMySQL, OrdenServicioDaoMySQL,
│                   BaseDAO, PersistenciaException
├── controller      MainController, OrdenFormController, VehiculoController, Mensajes
└── util            ExportadorCsv
resources/cl/duoc/taller/view   main-view.fxml, orden-form.fxml, vehiculo-view.fxml
```
Los controladores solo llaman al DAO; no hay SQL en ellos.

## 9. Vistas
1. **Principal:** TableView de órdenes + botones Nueva, Editar, Eliminar, Vehículos, Refrescar.
2. **Formulario de orden:** ComboBox de vehículo y de tipo; los campos de mantención o reparación se muestran según el tipo.
3. **Vehículos:** TableView + formulario de vehículo con CRUD.
