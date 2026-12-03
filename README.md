# Gestor de tareas

Aplicación de consola para gestionar listas de tareas. El proyecto parte de una versión funcional pero llena de
tipos primitivos (`int`, `String`, `Map`, `List`...) y la evoluciona hacia un modelo de dominio explícito mientras
se añaden funcionalidades nuevas.

## Cómo ejecutarlo

```
mvn test            # pruebas de sistema y unitarias
./run               # arranca la aplicación
```

| Comando | Qué hace |
|---|---|
| `add project <proyecto>` | Crea un proyecto. |
| `add task <proyecto> [--id <ID>] <descripción>` | Crea una tarea. Sin `--id`, el ID es el siguiente número libre. |
| `check <ID>` / `uncheck <ID>` | Marca o desmarca una tarea. |
| `deadline <ID> <yyyy-MM-dd>` | Asigna una fecha límite a una tarea. |
| `today` | Muestra las tareas pendientes cuya fecha límite es hoy. |
| `delete <ID>` | Elimina la tarea. |
| `view by project` / `view by date` / `view by deadline` | Lista las tareas agrupadas por proyecto, por fecha de creación o por fecha límite. |

Un ID solo puede tener letras y dígitos (sin espacios ni caracteres especiales) y no puede repetirse.

## Modelo de dominio

Paquete `domain`, sin ninguna dependencia de la consola.

- **Objetos de valor:** `TaskId` (valida su propio formato), `Description`, `ProjectName` y `Date` (sabe si cae
  hoy). `Date` se usa tanto para el plazo como para la fecha de creación. Cada objeto encapsula un primitivo y
  contiene la lógica que depende de él.
- **Entidades:** `Task` (identificada por su `TaskId`) y `Project`.
- **Agregado:** `Projects` es la raíz. Reparte los IDs, localiza tareas y guarda las colecciones, de modo que
  ninguna colección sale al exterior.
- **Error de negocio:** `BusinessError` es la única excepción. Su `Reason` (proyecto no encontrado, tarea no
  encontrada, ID inválido o ID repetido) permite avisar de un fallo sin devolver un `boolean` desde el dominio.

### Frontera de los primitivos

- Los primitivos y las colecciones solo aparecen en constructores, variables locales y campos privados.
- Los métodos del dominio no reciben ni devuelven primitivos. Las consultas devuelven `Optional` (por ejemplo
  `Date.ifDueToday(Clock)` o `Task.isDueToday(Clock)`) en lugar de `boolean`.
- Las únicas excepciones son los métodos que Java exige o que sirven de salida hacia fuera: `equals`, `hashCode`,
  `compareTo` (necesario para ordenar fechas) y `toString`, que usa la infraestructura para mostrar un valor.
- **CQS:** `check`, `uncheck`, `setDeadline` o `delete` son comandos y no devuelven nada. Las consultas no
  modifican el estado.

### Objetos y registros

Los objetos de dominio ocultan su estado y no tienen getters. Para sacar datos hacia fuera se usan registros
(paquete `records`): `TaskRecord` y `GroupRecord`. Son solo datos, sin ninguna lógica de negocio.

## Cómo se ha aislado la infraestructura

`TaskList` es la única clase que conoce la consola: lee los comandos, convierte el texto en objetos de dominio y
convierte los resultados en texto. Es la capa donde sí se usan primitivos.

El dominio depende de abstracciones propias, no de detalles técnicos (inversión de dependencias):

- `GroupsReport`: puerto por el que el dominio entrega grupos de tareas. `TaskList` lo implementa imprimiendo
  por consola.
- `Clock`: puerto que dice qué día es. En producción usa `LocalDate.now()` y en las pruebas se sustituye por un
  día fijo.

## Vistas y extensibilidad

`View` es una interfaz del dominio con tres implementaciones: `ViewByProject`, `ViewByCreationDate` y
`ViewByDeadline`. Añadir una vista nueva consiste en crear otra clase que implemente `View` y registrarla en
`TaskList`, sin tocar `Projects` ni el resto de vistas (Abierto/Cerrado). `ViewByCreationDate` ordena de la
fecha más antigua a la más nueva y `ViewByDeadline` de la más cercana a la más lejana, dejando al final el grupo
`No deadline`.

## Pruebas

- **Sistema** (`ApplicationTest`): entrada y salida por consola, la red de seguridad de los refactors.
- **Unitarias** (`domain/`): objetos de valor, entidades y agregado, rápidas y sin consola.

Los mensajes que escribe la consola se mantienen como en la aplicación original.

## Historial

El repositorio sigue el ciclo pruebas, refactor y funcionalidad. Primero se escribieron las pruebas de sistema.
Antes de cada funcionalidad se refactorizó solo el código que iba a tocar: tareas e IDs, proyectos, el reloj, los
IDs como texto y las vistas. Después, cada comando se añadió en dos commits: uno con sus pruebas de sistema, que
fallan, y otro con el código que las hace pasar.

## Comandos mal formados

Un comando incompleto (`view`, `add task casa`), un subcomando desconocido o una fecha inválida no hacen fallar la
aplicación: `TaskList` avisa con un mensaje y sigue leyendo. Esto vive solo en la infraestructura, el dominio no
se entera.
