# R.Q.R. Automotriz — Sistema Integrado

Aplicación web desarrollada  para la gestión de un taller automotriz.

---

## 🚀 ¿Qué hace este sistema?
Integra un sitio web público, un portal para clientes y un panel de administración completo:

* **Sitio público:** Páginas de inicio, nosotros, servicios, galería y contacto.
* **Portal de Clientes:** Permite a los usuarios registrarse, agregar sus vehículos y agendar citas.
* **Panel de Administrador:** Control total para gestionar usuarios (con opción de dar de baja/reactivar), clientes, citas y servicios conectados a la base de datos.

---

## 🔑 Credenciales de Prueba
* **Administrador:** `admin` / `admin123` *(Se crea automáticamente al arrancar la app)*
* **Cliente:** Puedes registrar una cuenta nueva directamente desde la opción **"Regístrate aquí"** en la pantalla de login.

---

## 🛠️ Cómo Ejecutarlo
1. Asegúrate de tener tu servidor de **MySQL** encendido.
2. Configura los datos de acceso a tu base de datos en el archivo:  
   `src/main/resources/application.properties`
3. Ejecuta el proyecto en tu terminal con Maven:
   ```bash
   mvn spring-boot:run
## Trabajo final: cobro, comprobante y ventas
Una cita **ATENDIDA** se puede cobrar desde *Citas → Cobrar*. El sistema registra la venta, emite la boleta (serie B001) o la factura (serie F001) y deja la cita en **ENTREGADA**.

| Pieza | Dónde está |
|---|---|
| Tabla `comprobante` (1:1 con `cita`) y estado `ENTREGADA` | `Comprobante.java`, `sql/schema.sql`, `DatosIniciales` |
| Reglas: IGV 18 % (el precio ya lo incluye), DNI de 8 dígitos o RUC de 11 con dirección fiscal, vuelto en efectivo, correlativo por serie | `ComprobanteService` |
| Monto en letras | `MontoEnLetras` |
| Comprobante en PDF (OpenPDF), vista imprimible | `ComprobanteService.generarPdf`, `templates/citas/comprobante.html` |
| Pantallas de cobro y ventas | `templates/citas/cobrar.html`, `templates/admin/comprobantes.html` (`/admin/comprobantes`) |
| Cliente: ve y descarga sus comprobantes | `/portal/citas/{id}/comprobante` |
| Navegación con retorno | ruta de navegación (Inicio › Citas › …), «Volver al panel» en las listas y «Volver a …» en cobro y comprobante |

- Una cita cobrada **no se edita ni se elimina**, y el estado ENTREGADA solo lo asigna el cobro.
- Datos del taller en el comprobante: `rqr.empresa.razon-social`, `rqr.empresa.ruc` y `rqr.empresa.direccion` en `application.properties` (**reemplaza el RUC de ejemplo**).
- Para probar rápido: `sql/datos_demo.sql` trae una cita ATENDIDA lista para cobrar. Si ya tenías la base, cambia el estado de una cita a ATENDIDA desde *Citas → Editar*.
- La primera vez, Maven descarga OpenPDF (`com.github.librepdf:openpdf:1.3.30`); hace falta internet.

### Checklist de prueba del cobro
1. Ingresar como `admin` → *Citas* → cita ATENDIDA → **Cobrar**.
2. Boleta con DNI de 8 dígitos y pago en efectivo: probar un monto menor al total (debe dar error) y uno mayor (muestra el vuelto).
3. Factura: RUC inválido y dirección vacía deben dar error; con datos válidos se emite F001-0000000X.
4. Se abre el comprobante: probar **Descargar PDF**, **Imprimir** y **Volver a citas**.
5. En *Citas*, la cita figura ENTREGADA con su número y sin Editar/Eliminar; en *Ventas* aparece el comprobante y el total vendido.
6. Como cliente: *Mi portal* → **Ver comprobante** de esa cita.
