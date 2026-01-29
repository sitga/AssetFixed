FROM maven:3.9.6-eclipse-temurin-21 AS backend-build
WORKDIR /app
COPY deploy/maven-settings.xml /root/.m2/settings.xml
COPY backend/pom.xml ./
COPY backend/src ./src
RUN mvn -q -DskipTests package

FROM node:20-alpine AS frontend-build
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json* ./
RUN npm install
COPY frontend ./
RUN npm run build

FROM eclipse-temurin:21-jre-jammy

ENV LANG=C.UTF-8 \
  LC_ALL=C.UTF-8 \
  JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8"

RUN apt-get update \
  && apt-get install -y postgresql redis-server nginx supervisor \
  && rm -rf /var/lib/apt/lists/* \
  && ln -s /usr/lib/postgresql/*/bin/* /usr/local/bin/ \
  && rm -f /etc/nginx/sites-enabled/default

WORKDIR /app
COPY --from=backend-build /app/target/*.jar /app/backend/app.jar
COPY --from=frontend-build /app/dist /usr/share/nginx/html
COPY deploy/nginx.conf /etc/nginx/conf.d/default.conf
COPY deploy/supervisord.conf /etc/supervisor/supervisord.conf
COPY deploy/entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh

VOLUME ["/var/lib/postgresql/data", "/data/storage"]
EXPOSE 80 8080

ENV SPRING_PROFILES_ACTIVE=docker \
  DB_HOST=127.0.0.1 \
  DB_PORT=5432 \
  DB_USER=asset_user \
  DB_PASSWORD=asset_password \
  REDIS_HOST=127.0.0.1 \
  REDIS_PORT=6379 \
  CACHE_TYPE=redis \
  JWT_SECRET=CHANGE_ME_TO_A_LONG_RANDOM_SECRET_FOR_INTRANET_32CHARS_MINIMUM \
  ASSET_STORAGE_ROOT=/data/storage \
  POSTGRES_USER=asset_user \
  POSTGRES_PASSWORD=asset_password \
  POSTGRES_DB=asset_fixed \
  POSTGRES_INITDB_ARGS="--encoding=UTF8 --locale=C"
ENTRYPOINT ["/entrypoint.sh"]
