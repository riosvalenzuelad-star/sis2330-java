# empleados-api

API REST de empleados hecha con Spring Boot, JPA y H2, organizada con Clean
Architecture en cuatro capas. Permite crear, listar, consultar, actualizar y
eliminar empleados, y cada capa tiene sus propios tests.

## Diagrama de las cuatro capas

    Presentation   EmployeeController, GlobalExceptionHandler
          |
          v
    Application    EmployeeService, DTOs (EmployeeRequest/Response), EmployeeMapper
          |
          v
    Domain         Employee, Salary, EmployeeRepository (interfaz), excepciones
          ^
          |
    Infrastructure JpaEmployeeRepository (adapter), EmployeeJpaEntity, Spring Data

Las dependencias solo apuntan hacia el dominio. Presentation depende de
Application; Application e Infrastructure dependen de Domain; Domain no depende
de nadie.

## Decision de diseno: el dominio no importa JPA

El dominio contiene las reglas de negocio (por ejemplo, un salario debe ser
mayor a cero). Si importara jakarta.persistence, esas reglas quedarian atadas a
la base de datos y a un framework: cambiar de tecnologia o probar las reglas
exigiria arrastrar JPA. Por eso Employee y Salary son Java puro, la interfaz
EmployeeRepository vive en domain y su implementacion JpaEmployeeRepository en
infrastructure (Dependency Inversion). El adapter traduce entre Employee y
EmployeeJpaEntity.

Se puede comprobar con:

    grep -r "jakarta.persistence" src/main/java/com/example/empleados/domain/

que no debe devolver ningun resultado.

## Endpoints

- POST   /api/employees       crea un empleado (201)
- GET    /api/employees       lista todos
- GET    /api/employees/{id}  consulta uno (404 si no existe)
- PUT    /api/employees/{id}  actualiza (404 si no existe, 409 si el email ya existe)
- DELETE /api/employees/{id}  elimina (204)

## Tests

- Domain: SalaryTest y EmployeeTest (unitarios, sin Spring).
- Application: EmployeeServiceTest (Mockito, sin base de datos).
- Infrastructure: JpaEmployeeRepositoryTest (integracion con H2).

## Como compilar y correr los tests

    mvn clean test

## Como ejecutar

    mvn spring-boot:run

La API queda en http://localhost:8080. Los datos viven en H2 en memoria y se
pierden al detener la aplicacion.
