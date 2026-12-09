# Giai đoạn 1: Build file .war bằng Maven và JDK 24
FROM maven:3.9-eclipse-temurin-24 AS build
WORKDIR /app

# Copy pom.xml trước để tận dụng cache thư viện của Docker
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy toàn bộ mã nguồn và đóng gói thành file .war
COPY src ./src
RUN mvn clean package -DskipTests

# Giai đoạn 2: Chạy ứng dụng trên Apache Tomcat 11 (JDK 21/24)
FROM tomcat:11.0-jdk21-temurin

# Xóa các ứng dụng mặc định của Tomcat để tránh xung đột
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy PostgreSQL JDBC driver từ thư mục build vào lib của Tomcat (bắt buộc cho JNDI context.xml)
COPY --from=build /app/target/*/WEB-INF/lib/postgresql-*.jar /usr/local/tomcat/lib/

# Copy file .war đã build và đổi tên thành ROOT.war để chạy ở đường dẫn gốc (/)
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]