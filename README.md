# Sistema de Gestión de Emergencias Médicas

## Descripción
Sistema de gestión concurrente para el Centro de Emergencias Médicas desarrollado para IUDigital de Antioquia.
Simula la gestión de múltiples llamadas de emergencia simultáneas, asignación de recursos limitados (ambulancias,
personal médico), y monitoreo en tiempo real.

## Características Principales

### 1. Concurrencia y Paralelismo
- **Hilos de Operadores**: Reciben y procesan llamadas de emergencia
- **Hilos de Despachadores**: Asignan recursos a emergencias según prioridad
- **Hilos de Ambulancias**: Simulan el movimiento y atención de emergencias
- **Monitor del Sistema**: Actualiza estadísticas en tiempo real

### 2. Gestión de Recursos
- Ambulancias Básicas y Medicalizadas
- Equipos Paramédicos y Especializados
- Asignación óptima basada en distancia y tipo de emergencia
- Control de estados: Disponible, En Camino, Ocupado, No Disponible

### 3. Priorización de Emergencias
- **Gravedad**: Crítico (100 pts), Grave (75 pts), Moderado (50 pts), Leve (25 pts)
- **Tiempo de Espera**: 2 puntos por minuto (máximo 50 pts)
- **Distancia Geográfica**: Se considera para asignación de recursos

### 4. Estructuras de Datos Concurrentes
- `PriorityBlockingQueue`: Cola de emergencias con priorización automática
- `CopyOnWriteArrayList`: Listas thread-safe para recursos y emergencias
- `AtomicInteger`: Contadores seguros para IDs
- Sincronización con `synchronized` para prevenir race conditions

### 5. Prevención de Problemas Concurrentes
- Locks y sincronización en métodos críticos
- Estructuras thread-safe para evitar condiciones de carrera
- Manejo de interrupciones de hilos
- Timeout en operaciones de bloqueo

## Arquitectura del Sistema

```
com.emergencias/
├── model/
│   ├── Emergencia.java          (Modelo de emergencia con priorización)
│   ├── Gravedad.java             (Enum de niveles de gravedad)
│   ├── EstadoEmergencia.java     (Estados del ciclo de vida)
│   ├── Ubicacion.java            (Coordenadas y cálculo de distancias)
│   ├── Recurso.java              (Ambulancias y equipos médicos)
│   ├── TipoRecurso.java          (Tipos de recursos disponibles)
│   └── EstadoRecurso.java        (Estados de los recursos)
├── service/
│   ├── GestorEmergencias.java    (Gestor principal con hilos)
│   ├── GeneradorEmergencias.java (Simulador de llamadas)
│   └── MonitorSistema.java       (Estadísticas en tiempo real)
├── ui/
│   └── PanelPrincipal.java       (Interfaz gráfica Swing)
└── Main.java                      (Punto de entrada)
```

## Requisitos

- Java 11 o superior
- Maven 3.6 o superior

## Compilación y Ejecución

### Usando Maven

```bash
# Compilar el proyecto
mvn clean compile

# Ejecutar la aplicación
mvn exec:java

# Crear JAR ejecutable
mvn clean package

# Ejecutar el JAR generado
java -jar target/sistema-emergencias-medicas-1.0.0.jar
```

### Usando un IDE

1. Importar el proyecto como proyecto Maven
2. Ejecutar la clase `com.emergencias.Main`

## Uso de la Aplicación

### Panel de Control
- **Iniciar Generador Automático**: Genera emergencias aleatorias con el intervalo configurado
- **Intervalo**: Tiempo en segundos entre emergencias generadas (2-30 segundos)
- **Agregar Emergencia Manual**: Permite crear una emergencia personalizada

### Panel de Emergencias
Muestra todas las emergencias activas con:
- ID y hora de llamada
- Descripción y gravedad
- Ubicación (zona)
- Estado actual
- Recurso asignado
- Prioridad calculada

### Panel de Recursos
Muestra todos los recursos del sistema:
- Tipo de recurso
- Estado actual
- Ubicación
- Emergencia asignada (si aplica)

### Panel de Estadísticas
Estadísticas en tiempo real:
- Total de emergencias procesadas
- Emergencias activas y completadas
- Distribución por estado
- Disponibilidad de recursos
- Tiempo promedio de espera

## Patrones de Diseño Implementados

1. **Producer-Consumer**: Generador de emergencias (productor) y despachadores (consumidores)
2. **Thread Pool**: ExecutorService para gestión eficiente de hilos
3. **Observer**: Actualización automática de UI mediante Timer
4. **Singleton**: Contadores atómicos para IDs únicos
5. **Strategy**: Algoritmo de priorización y asignación de recursos

## Escenarios Manejados

### Race Conditions
- Sincronización en asignación de recursos
- Estructuras de datos thread-safe
- Métodos synchronized para operaciones críticas

### Deadlocks
- No se mantienen locks anidados
- Timeout en operaciones bloqueantes
- Orden consistente de adquisición de locks

### Tolerancia a Fallos
- Manejo de InterruptedException
- Verificación de disponibilidad antes de asignar
- Re-encolamiento de emergencias sin recursos

### Priorización Dinámica
- Recálculo de prioridad considerando tiempo de espera
- Cola de prioridad que se reorganiza automáticamente
- Asignación preferente de recursos especializados a casos críticos

## Detalles Técnicos de Concurrencia

### Hilos Utilizados
- **3 Hilos de Despachadores**: Procesan cola de emergencias
- **N Hilos de Ambulancias**: Uno por cada recurso activo (pool dinámico)
- **1 Hilo Monitor**: Actualiza estadísticas cada 2 segundos
- **1 Hilo Generador**: Crea emergencias según intervalo configurado
- **1 Hilo UI Timer**: Actualiza interfaz cada segundo

### Sincronización
- Métodos `synchronized` en Emergencia y Recurso
- `PriorityBlockingQueue` para cola thread-safe con prioridad
- `CopyOnWriteArrayList` para iteración segura sin locks
- `AtomicInteger` para contadores thread-safe

### Comunicación Entre Hilos
- Cola bloqueante para emergencias pendientes
- Estado compartido con sincronización
- Actualización de UI mediante SwingUtilities.invokeLater()

## Pruebas Recomendadas

1. **Carga Alta**: Configurar intervalo de 2 segundos y observar gestión de cola
2. **Recursos Limitados**: Generar más emergencias que recursos disponibles
3. **Emergencias Críticas**: Verificar priorización y asignación de recursos especializados
4. **Tiempo de Espera**: Observar cómo aumenta la prioridad con el tiempo
5. **Concurrencia**: Agregar múltiples emergencias manuales simultáneamente

## Autores
Sistema desarrollado para IUDigital de Antioquia - Curso de Programación Concurrente

## Licencia
Proyecto académico - IUDigital de Antioquia
