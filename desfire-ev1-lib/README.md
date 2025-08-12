# DESFire EV1 Java Library

Una librería Java independiente para interactuar con tarjetas MIFARE DESFire EV1. Esta librería implementa todos los 35 comandos APDU del estándar DESFire EV1 y puede ser utilizada en cualquier plataforma Java (Android, PC/SC, etc.).

## Características

- ✅ **35 comandos APDU completos** implementados
- ✅ **Independiente del framework** (sin dependencias de Android)
- ✅ **Soporte completo de criptografía** (DES, 3DES, AES)
- ✅ **Abstracción de comunicación** para diferentes interfaces (NFC, PC/SC, etc.)
- ✅ **Manejo de autenticación** y llaves de sesión
- ✅ **Chaining automático** de APDUs largos

## Comandos Implementados

### Nivel de Seguridad
- `AUTHENTICATE_DES_2K3DES` (0x0A)
- `AUTHENTICATE_3K3DES` (0x1A) 
- `AUTHENTICATE_AES` (0xAA)
- `CHANGE_KEY_SETTINGS` (0x54)
- `CHANGE_KEY` (0xC4)
- `GET_KEY_VERSION` (0x64)

### Nivel PICC
- `CREATE_APPLICATION` (0xCA)
- `DELETE_APPLICATION` (0xDA)
- `GET_APPLICATIONS_IDS` (0x6A)
- `FREE_MEMORY` (0x6E)
- `SELECT_APPLICATION` (0x5A)
- `FORMAT_PICC` (0xFC)
- `GET_VERSION` (0x60)
- `GET_CARD_UID` (0x51)

### Nivel Aplicación
- `GET_FILE_IDS` (0x6F)
- `CREATE_STD_DATA_FILE` (0xCD)
- `CREATE_BACKUP_DATA_FILE` (0xCB)
- `CREATE_VALUE_FILE` (0xCC)
- `CREATE_LINEAR_RECORD_FILE` (0xC1)
- `DELETE_FILE` (0xDF)

### Nivel Archivo
- `READ_DATA` (0xBD)
- `WRITE_DATA` (0x3D)
- `GET_VALUE` (0x6C)
- `CREDIT` (0x0C)
- `DEBIT` (0xDC)
- `READ_RECORDS` (0xBB)
- `WRITE_RECORDS` (0x3B)

## Instalación

### Gradle
```gradle
dependencies {
    implementation files('path/to/desfire-ev1-lib-1.0.0.jar')
}
```

### Maven
```xml
<dependency>
    <groupId>com.desfire</groupId>
    <artifactId>desfire-ev1-lib</artifactId>
    <version>1.0.0</version>
    <scope>system</scope>
    <systemPath>${project.basedir}/path/to/desfire-ev1-lib-1.0.0.jar</systemPath>
</dependency>
```

## Uso Básico

### 1. Implementar la Interfaz de Comunicación

```java
import com.desfire.ev1.communication.CardCommunication;

public class MyCardCommunication implements CardCommunication {
    
    @Override
    public byte[] transceive(byte[] command) throws IOException {
        // Implementar comunicación específica (NFC, PC/SC, etc.)
        return myCard.transceive(command);
    }
    
    @Override
    public boolean isConnected() {
        return myCard.isConnected();
    }
    
    @Override
    public int getMaxCommandSize() {
        return 55; // Tamaño máximo APDU DESFire
    }
    
    @Override
    public int getMaxResponseSize() {
        return 60; // Tamaño máximo respuesta DESFire
    }
}
```

### 2. Crear Instancia de DESFire

```java
import com.desfire.ev1.core.DESFireEV1;
import com.desfire.ev1.core.KeyType;

// Crear comunicación
CardCommunication communication = new MyCardCommunication();

// Crear instancia DESFire
DESFireEV1 desfire = new DESFireEV1(communication);
desfire.setDebug(true); // Habilitar debug opcional
```

### 3. Autenticación

```java
// Autenticación con llave maestra
byte[] masterKey = {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
boolean authenticated = desfire.authenticate(masterKey, (byte) 0x00, KeyType.DES);

if (authenticated) {
    System.out.println("Autenticación exitosa");
} else {
    System.out.println("Error en autenticación");
}
```

### 4. Operaciones con Aplicaciones

```java
// Crear aplicación
byte[] appId = {0x01, 0x02, 0x03};
boolean created = desfire.createApplication(appId, (byte) 0x0F, KeyType.DES, (byte) 1);

// Seleccionar aplicación
boolean selected = desfire.selectApplication(appId);

// Listar aplicaciones
byte[] dfNames = desfire.getDFNames();
```

### 5. Operaciones con Archivos

```java
// Crear archivo de datos estándar
byte[] fileParams = {
    0x01,                    // File ID
    0x00,                    // Communication settings
    0xEE, 0xEE,             // Access rights
    0x20, 0x00, 0x00        // File size (32 bytes)
};
boolean fileCreated = desfire.createStdDataFile(fileParams);

// Escribir datos
byte[] writeData = {
    0x01,                                           // File ID
    0x00, 0x00, 0x00,                              // Offset
    0x10, 0x00, 0x00,                              // Length
    'H', 'o', 'l', 'a', ' ', 'M', 'u', 'n', 'd', 'o', '!', 0x00, 0x00, 0x00, 0x00, 0x00
};
boolean written = desfire.writeData(writeData);

// Leer datos
byte[] readData = desfire.readData((byte) 0x01, 0, 16);
System.out.println("Datos leídos: " + new String(readData));
```

### 6. Operaciones con Archivos de Valor

```java
// Crear archivo de valor
byte[] valueFileParams = {
    0x02,                           // File ID
    0x00,                           // Communication settings
    0xEE, 0xEE,                    // Access rights
    0x64, 0x00, 0x00, 0x00,        // Lower limit (100)
    0xE8, 0x03, 0x00, 0x00,        // Upper limit (1000)
    0x64, 0x00, 0x00, 0x00,        // Initial value (100)
    0x01                           // Limited credit enabled
};
boolean valueFileCreated = desfire.createValueFile(valueFileParams);

// Operaciones de valor
Integer currentValue = desfire.getValue((byte) 0x02);
boolean credited = desfire.credit((byte) 0x02, 50);
boolean debited = desfire.debit((byte) 0x02, 25);
```

## Arquitectura de la Librería

### Paquetes Principales

```
com.desfire.ev1/
├── core/                    # Clases principales
│   ├── DESFireEV1.java     # Implementación principal
│   ├── Command.java        # Enums de comandos
│   ├── KeyType.java        # Tipos de llaves
│   └── Response.java       # Códigos de respuesta
├── communication/          # Abstracción de comunicación
│   ├── CardCommunication.java
│   └── DESFireAdapter.java
├── util/                   # Utilidades criptográficas
│   ├── AES.java
│   ├── DES.java
│   ├── TripleDES.java
│   ├── CRC16.java
│   ├── CRC32.java
│   ├── CMAC.java
│   └── BitOp.java
└── model/                  # Modelos de datos
    ├── VersionInfo.java
    ├── application/
    └── file/
```

### Tipos de Llaves Soportados

- **DES**: Single DES (56-bit efectivo)
- **TDES**: Triple DES 2-key (112-bit efectivo)  
- **TKTDES**: Triple DES 3-key (168-bit efectivo)
- **AES**: AES-128 (128-bit)

### Configuraciones de Comunicación

- **PLAIN**: Sin cifrado/MAC
- **MACED**: Protección MAC
- **ENCIPHERED**: Cifrado completo

## Ejemplo Completo

```java
public class DESFireExample {
    public static void main(String[] args) {
        try {
            // 1. Conectar a la tarjeta
            CardCommunication comm = new MyCardCommunication();
            DESFireEV1 desfire = new DESFireEV1(comm);
            
            // 2. Obtener versión
            byte[] version = desfire.getVersion();
            System.out.println("Versión: " + BitOp.toHexString(version, true));
            
            // 3. Autenticar
            byte[] key = new byte[8]; // Llave por defecto
            desfire.authenticate(key, (byte) 0, KeyType.DES);
            
            // 4. Crear y seleccionar aplicación
            byte[] appId = {0x12, 0x34, 0x56};
            desfire.createApplication(appId, (byte) 0x0F, KeyType.DES, (byte) 1);
            desfire.selectApplication(appId);
            
            // 5. Crear archivo y escribir datos
            byte[] fileParams = {0x01, 0x00, 0xEE, 0xEE, 0x20, 0x00, 0x00};
            desfire.createStdDataFile(fileParams);
            
            byte[] data = "Hello DESFire!".getBytes();
            byte[] writeCmd = new byte[7 + data.length];
            writeCmd[0] = 0x01; // File ID
            System.arraycopy(data, 0, writeCmd, 7, data.length);
            desfire.writeData(writeCmd);
            
            // 6. Leer datos
            byte[] readData = desfire.readData((byte) 0x01, 0, data.length);
            System.out.println("Datos: " + new String(readData));
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```

## Compilación desde Código Fuente

```bash
# Compilar
javac -d build/classes $(find src/main/java -name "*.java")

# Crear JAR
jar cf desfire-ev1-lib-1.0.0.jar -C build/classes .
```

## Contribuir

Esta librería está basada en el trabajo de Daniel Andrade y ha sido adaptada para ser independiente del framework Android. Para contribuir:

1. Fork del repositorio
2. Crear branch para features
3. Commit de cambios
4. Crear Pull Request

## Licencia

Esta librería mantiene la licencia BSD modificada (3-clause BSD) del proyecto original.

## Casos de Uso

- **Sistemas de control de acceso** físico
- **Aplicaciones de pago** contactless
- **Sistemas de identificación** y autenticación
- **Gestión de tarjetas** en aplicaciones empresariales
- **Integración con lectores** PC/SC en aplicaciones desktop