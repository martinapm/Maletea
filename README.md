# Maletea

Repositorio del Proyecto de Fin de Ciclo del Grado Superior de Desarrollo de Aplicaciones Multiplataforma (DAM) en el Instituto Foc.

## Título
Maletea: aplicación de escritorio para planificar el equipaje de tus viajes

## Descripción
Maletea es una aplicación de escritorio multiplataforma, hecha con Java y JavaFX y con una base de datos local, que ayuda a preparar el equipaje de un viaje sin olvidarse de nada. El usuario inicia sesión, indica el destino, cuántos días va a estar fuera, el tipo de viaje (playa, ciudad o montaña), la época del año y cuántas personas viajan, y la aplicación le genera una lista de equipaje adaptada a esos datos.

La lista se organiza por categorías, como ropa, aseo, documentación, electrónica o botiquín, y las cantidades se ajustan a la duración del viaje, por ejemplo el número de mudas.

El usuario puede ir marcando lo que ya ha guardado y ver en una barra cuánto le falta, además de añadir, editar o quitar sus propios elementos.

También puede guardar plantillas para reutilizarlas en otros viajes, consultar un historial de los viajes que ha hecho y exportar la lista a PDF.

La aplicación tiene dos perfiles. El usuario normal gestiona sus viajes y listas, y el administrador puede modificar las reglas de generación, las categorías y los elementos predeterminados, y gestionar las cuentas de usuario.

## Justificación y finalidad
Casi todo el mundo se ha dejado algo importante al hacer una maleta, ya sea un cargador, la documentación o un medicamento. Lo normal es apuntarlo en una nota del móvil o en un papel que luego no se vuelve a usar, y que no cambia según el viaje sea a la playa o a la montaña.

Con Maletea se quiere crear una herramienta sencilla que haga ese trabajo por el usuario y que guarde lo que ya se ha preparado para no empezar de cero cada vez.

La idea es que sirva en el día a día y ahorre tiempo y despistes. Desde el punto de vista del ciclo, nos permite aplicar lo aprendido en programación, diseño de interfaces, acceso a datos y bases de datos en un mismo proyecto, siguiendo el patrón MVC y con control de acceso por roles.

## Objetivos generales
- Desarrollar una aplicación de escritorio multiplataforma, con una interfaz clara y fácil de usar, siguiendo el patrón de arquitectura MVC.
- Programar la generación automática de listas de equipaje a partir de unas reglas sencillas que dependen del destino, la duración, el tipo de viaje y la temporada.
- Diseñar una base de datos relacional donde guardar usuarios, viajes, elementos, categorías y plantillas, y acceder a ella mediante JDBC y el patrón DAO.
- Implementar el registro e inicio de sesión con dos perfiles, usuario y administrador, con permisos distintos.
- Implementar la gestión de elementos, el marcado de progreso, las plantillas, el historial con estadísticas básicas y la exportación a PDF.
- Validar los datos y controlar los errores para que la aplicación sea fiable.
- Trabajar en equipo usando control de versiones y repartiendo las tareas entre los miembros del grupo.
- Probar la aplicación y documentarla con una memoria técnica y un manual de usuario.

## Recursos
- **Desarrollo:** Java, JavaFX con Scene Builder, Maven, IntelliJ IDEA
- **Base de datos:** SQLite (diseño y consulta con DB Browser for SQLite), acceso mediante JDBC
- **PDF:** iText
- **Estadísticas:** gráficos de JavaFX (`javafx.scene.chart`)
- **Bocetos:** Figma
- **Código:** Git y GitHub
- **Tareas:** Trello

## Estructura del proyecto
```
src/main/java/com/maletea/
├── App.java / Launcher.java    # arranque JavaFX (ejecutar Launcher)
├── front/                      # interfaz
│   ├── controller/             #   controladores FXML (C de MVC)
│   │   ├── auth/               #     login y registro
│   │   ├── user/               #     viajes, lista, plantillas, historial
│   │   └── admin/              #     reglas, categorías, elementos, usuarios
│   └── util/                   #   sesión, validaciones, navegación entre vistas
├── back/                       # lógica y datos
│   ├── service/                #   lógica: generación de listas, auth, export PDF, estadísticas
│   └── dao/                    #   interfaces DAO y conexión BD
│       └── sqlite/             #     implementaciones JDBC sobre SQLite
└── model/                      # entidades compartidas (M de MVC): User, Trip, Item, Category, Template...
src/main/resources/com/maletea/
├── front/
│   ├── view/{auth,user,admin}/ # FXML (V de MVC), editados con Scene Builder
│   ├── css/                    # estilos
│   ├── fonts/                  # tipografías
│   └── images/                 # fotos y recursos gráficos
└── back/
    └── db/                     # schema.sql y datos iniciales (reglas, categorías, admin)
src/test/java/com/maletea/      # tests JUnit 5 (back/dao/, back/service/)
docs/                           # memoria técnica y manual de usuario
```

## Cómo ejecutar
- IntelliJ: ejecutar `com.maletea.Launcher`, o en la pestaña Maven → `javafx:run`.
- Terminal (con Maven instalado): `mvn javafx:run`.
