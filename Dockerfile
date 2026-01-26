#FROM eclipse-temurin:17-jdk
#
#
#RUN apt-get update && apt-get install -y tzdata && \
#    ln -fs /usr/share/zoneinfo/Asia/Colombo /etc/localtime && \
#    dpkg-reconfigure -f noninteractive tzdata
#
#ENV TZ=Asia/Colombo
#
#EXPOSE 8096
#
#COPY target/email-0.0.1-SNAPSHOT.jar /email-0.0.1-SNAPSHOT.jar
#
#ENTRYPOINT ["java","-jar","/email-0.0.1-SNAPSHOT.jar"]
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/*.jar app.jar

EXPOSE 8096

ENTRYPOINT ["java","-jar","app.jar"]
