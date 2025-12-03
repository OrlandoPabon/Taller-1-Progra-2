plugins {
    // Aplica el plugin de la aplicación Java para crear un ejecutable
    application
    // Plugin estándar para proyectos Java
    java 
}

repositories {
    // Usa Maven Central para obtener dependencias
    mavenCentral()
}

// Configuración global del proyecto
group = "com.comunitel"
version = "1.0-SNAPSHOT"

// Configuración específica del proyecto Java
java {
    // Aseguramos el uso del JDK 17
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

dependencies {
    // Dependencia requerida para la serialización JSON (Gson)
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Dependencias de testing (se mantienen por si las usas)
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

// SOLUCIÓN 1: UTF-8. Forzar la codificación del compilador a UTF-8.
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

// Define la clase principal para la tarea 'run' de Gradle.
application {
    mainClass.set("com.comunitel.ui.MainApp") 
}

// SOLUCIÓN 2: Directorio de Trabajo
// Forzar la tarea 'run' a usar la raíz del proyecto como su directorio de trabajo (Working Directory).
// Esto resuelve el error de "file not found" aunque el archivo exista en la raíz.
tasks.named<JavaExec>("run") {
    // Importante: le dice a Java que busque los archivos (fuentel.txt, forbidden_words.txt) en la raíz.
    workingDir = file(".") 
    
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(17))
    })
}

tasks.test {
    useJUnitPlatform()
}