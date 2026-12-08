# Modelo Entidad-Relación (MER) Normalizado - BiciLog (3FN)

## Diagrama Entidad-Relación

```
+------------------------+          +-----------------------------------+          +------------------------+
|      TIPO_ORDEN        |          |            ORDEN_ENVIO            |          |       REMITENTE        |
+------------------------+          +-----------------------------------+          +------------------------+
| PK id_tipo (INT)       | 1      N | PK codigo (VARCHAR(8))            | N      1 | PK codigo (VARCHAR(8)) |
| UK descripcion (VC30)  |<---------| FK id_tipo (INT)                  |--------->|    nombre (VARCHAR(100)|
+------------------------+          | FK codigo_remitente (VARCHAR(8))  |          | UK correo (VARCHAR(120)|
                                    |    descripcion (VARCHAR(200))     |          +------------------------+
                                    |    cantidad_envios (INT)          |
                                    |    estado (VARCHAR(20))           |
                                    |    kilometros (INT, NULL)         |
                                    |    prioridad (VARCHAR(20), NULL)  |
                                    |    tamano (VARCHAR(20), NULL)     |
                                    |    proteccion (VARCHAR(20), NULL) |
                                    +-----------------------------------+
```

## Justificación de Normalización (3FN)
1. **Primera Forma Normal (1FN):** Todos los atributos son atómicos y cada tabla posee clave primaria definida (`id_tipo`, `codigo`).
2. **Segunda Forma Normal (2FN):** No existen dependencias parciales, ya que las claves primarias son simples y cada atributo depende completamente de su clave primaria.
3. **Tercera Forma Normal (3FN):** Se separan `TIPO_ORDEN` y `REMITENTE` en tablas independientes para evitar transitividad y duplicación de nombre/correo del remitente o descripción del tipo de envío.
