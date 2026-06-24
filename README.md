# Paqueteria Firebase

Aplicacion de consola en Java 17 para importar, consultar, actualizar y eliminar registros de la coleccion `paqueteria` en Cloud Firestore.

## Requisitos

- Java 17
- Maven
- Proyecto Firebase `fundamentos-cloud-camc-aa04f`
- Cloud Firestore habilitado

## Tecnologias

- Firebase Admin SDK
- OpenCSV
- SLF4J Simple

## Estructura

```text
src/main/java/co/edu/poli/
├── Main.java
├── config/FirebaseConfig.java
├── menu/Menu.java
├── model/Paquete.java
├── service/FirestoreService.java
└── util/CsvLoader.java

src/main/resources/
├── firebase-key.json
└── paqueteria.csv
```

## Configuracion Firebase

1. Ingrese a Firebase Console y seleccione el proyecto `fundamentos-cloud-camc-aa04f`.
2. Abra **Configuracion del proyecto**.
3. Vaya a **Cuentas de servicio**.
4. Genere una nueva clave privada.
5. Descargue el archivo JSON.
6. Reemplace `src/main/resources/firebase-key.json` por el JSON real descargado.

El archivo incluido en el proyecto es solamente una plantilla. La aplicacion no podra conectarse a Firestore hasta que se reemplace por una credencial valida.

## Formato del CSV

El archivo debe tener este encabezado:

```csv
remitente,direccion_remitente,destinatario,direccion_destinatario,contenido,largo,ancho,alto,peso,peso_volumetrico
```

Ejemplo:

```csv
Andres Perez,Cl 78 # 45 - 15 Bogota,Laura Gomez,Av 55 # 12 - 30 Cali,libros,60,30,25,1500,45000
```

## Ejecucion

Compile el proyecto:

```bash
mvn clean install
```

Ejecute la aplicacion:

```bash
mvn exec:java
```

## Menu

```text
=================================
SISTEMA DE PAQUETERIA FIREBASE
=================================

1. Importar CSV
2. Listar registros
3. Buscar por ID
4. Buscar por destinatario
5. Actualizar registro
6. Eliminar registro
7. Salir
```

## Notas

- Los IDs de los documentos son generados automaticamente por Firestore.
- La busqueda por destinatario usa coincidencia exacta.
- La importacion CSV ignora filas invalidas e informa el motivo en consola.
- Si no se escribe una ruta al importar, se usa `src/main/resources/paqueteria.csv`.
