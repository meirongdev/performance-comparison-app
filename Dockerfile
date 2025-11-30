# Build stage
FROM maven:3.9.11-eclipse-temurin-25-noble AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# 跳过测试以加快构建，确保编译时开启 preview (如果在 pom 中配置了)
RUN mvn clean package -DskipTests

# Run stage
FROM openjdk:26-ea-25-jdk-slim-trixie
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动命令：
# 1. 限制堆内存，留出空间给非堆内存，防止容器 OOM Kill
# 2. 开启预览特性 (--enable-preview)
ENTRYPOINT ["java", "--enable-preview", "-Xmx256m", "-jar", "app.jar"]
