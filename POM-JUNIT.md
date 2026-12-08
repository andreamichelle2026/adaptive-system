# Cambios en los pom.xml para ejecutar las pruebas

## pom.xml raiz (junto a las demas propiedades / dependencyManagement)

```xml
<properties>
    <junit.version>5.11.4</junit.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.junit</groupId>
            <artifactId>junit-bom</artifactId>
            <version>${junit.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<build>
    <pluginManagement>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.2</version>
            </plugin>
        </plugins>
    </pluginManagement>
</build>
```

## Dependencias de prueba en cada modulo con tests
(adaptive-core, plugins-java, plugins-scala, launcher)

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
```

`junit-jupiter` ya incluye junit-jupiter-params (usado en los tests parametrizados).

## launcher/pom.xml
Los plugins deben estar en el classpath para IntegracionPluginsTest
(`runtime` basta, porque solo se usan por nombre):

```xml
<dependency>
    <groupId>...</groupId><artifactId>plugins-java</artifactId>
    <version>${project.version}</version><scope>runtime</scope>
</dependency>
<dependency>
    <groupId>...</groupId><artifactId>plugins-scala</artifactId>
    <version>${project.version}</version><scope>runtime</scope>
</dependency>
```

## Ejecutar
```
mvn test                      # todos los modulos
mvn -pl adaptive-core test    # solo uno
```
