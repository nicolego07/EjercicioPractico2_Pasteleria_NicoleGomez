# Dulce Antojo

Aplicación web para la venta de postres artesanales. Incluye catálogo, consultas,
registro con activación por correo, carrito, pedidos y administración.

## Configuración local

- Paquete base: `com.dulceantojo.pasteleria`
- Java: 21
- Spring Boot: 4.1.1
- Base de datos: MySQL `pasteleria_ventas`
- Puerto: `8087`

1. Ejecutar el script actualizado del profesor en MySQL. El script recrea la base de datos.
2. Configurar `MAIL_USUARIO` y `MAIL_CLAVE` como variables de entorno para probar el envío de correo.
3. Desde la carpeta del proyecto, ejecutar `.\mvnw.cmd spring-boot:run` en PowerShell.
4. Abrir [Dulce Antojo](http://localhost:8087/).

## Cuentas de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `Admin123*` | `ADMIN` |
| `cliente` | `Cliente123*` | `CLIENTE` |

## Evidencia de activación por correo

![Correo de activación recibido](docs/correo-activacion.png)