# CMDNotepad — Terminal Wrapper & Text Editor

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Apache_Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![Windows](https://img.shields.io/badge/Windows-0078D4?style=for-the-badge&logo=windows&logoColor=white)

**CMDNotepad** es un emulador híbrido de consola de comandos desarrollado en **Java (Java SE)** utilizando componentes gráficos de **Swing** y gestionado mediante **Apache Maven**. 

A diferencia de un simulador de texto estático, el proyecto funciona como un **intermediario activo (*wrapper*)** que levanta un proceso real de `cmd.exe` en el sistema operativo, redirige las instrucciones del usuario e intercepta los flujos de datos asíncronos para mostrarlos dinámicamente en una interfaz unificada.

---

## ⚙️ Arquitectura y Mecánica del Sistema

El software implementa un diseño modular desacoplado en dos componentes clave orientados al manejo de procesos a bajo nivel:

1. **Gestor de Procesos (`CMDManager`):** Instancia el intérprete nativo de Windows mediante `ProcessBuilder` y unifica la salida estándar con el flujo de errores (`redirectErrorStream`). Para evitar el bloqueo o congelamiento de la interfaz gráfica (UI Thread), administra un hilo secundario exclusivo (`Thread`) que lee de manera asíncrona las respuestas del buffer en codificación nativa `CP850`.
2. **Controlador Gráfico e Híbrido (`FakeCMDNotepad`):** Administra el ciclo de vida de la ventana y el área de texto interactiva. Intercepta los eventos del teclado (mediante un `KeyAdapter`) para aislar los comandos puros ingresados por el usuario y despacharlos al proceso activo al presionar *Enter*.

### 🔄 Modos de Operación

A través de un menú integrado en la barra superior, el usuario puede alternar la lógica de comportamiento del software en caliente:
* **Modo Intermediario CMD:** Comportamiento estricto de terminal donde las entradas de texto actúan como flujos de datos (`OutputStream`) hacia el subproceso nativo de Windows.
* **Modo Edición Libre:** Pausa las interacciones con la consola y libera el componente de texto, permitiendo un uso genérico estilo Bloc de Notas para manipulación de cadenas de texto plano.

---

## 📁 Estructura del Proyecto

```text
CMDNotepad/
│
├── pom.xml                 # Descriptor de dependencias y especificación de compilación Maven
│
└── src/
    └── main/
        └── java/
            └── com/
                └── x4vier19/
                    └── cmdnotepad/
                        ├── CMDManager.java     # Lógica de concurrencia y flujo de procesos
                        └── FakeCMDNotepad.java # Componentes de interfaz Swing y captura de I/O
```

---

👥 Autores
    Sergio Xavier Fernandez (X4VIER19) - Desarrollador Principal
