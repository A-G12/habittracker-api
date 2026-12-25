# Etapa de compilacion
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Copia el pom.xml y descarga sus dependencias
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia el codigo
COPY src ./src

# Compila el codigo saltando los test
RUN mvn clean package -DskipTest -B

# Imagen base de Java 17
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copia el jar a la imagen Docker
COPY --from=build /build/target/*.jar app.jar

# Documenta que la app escucha el puerto 8081
EXPOSE 8081

# Ejecutar la app al arrancar
ENTRYPOINT ["java", "-jar", "app.jar"]