plugins {
    `java-library`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

val regression by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

val verifyGameCore by tasks.registering(JavaExec::class) {
    dependsOn(regression.classesTaskName)
    classpath = regression.runtimeClasspath
    mainClass.set("edu.hitsz.core.GameCoreChecks")
}

tasks.check {
    dependsOn(verifyGameCore)
}
