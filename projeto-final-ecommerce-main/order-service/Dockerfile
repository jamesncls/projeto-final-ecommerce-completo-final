FROM maven:3.9.4-eclipse-temurin-21 as builder
WORKDIR /workspace
# Copy aggregator pom and all module folders required by the multi-module build
# This ensures `mvn -f pom.xml -pl order-service -am` can find sibling modules
COPY pom.xml ./
COPY auth-service ./auth-service
COPY gateway-service ./gateway-service
COPY discovery-service ./discovery-service
COPY product-service ./product-service
COPY cart-service ./cart-service
COPY order-service ./order-service
RUN mvn -f pom.xml -pl order-service -am -B -DskipTests package

FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=builder /workspace/order-service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
