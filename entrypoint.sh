#!/bin/bash

cp /app/application.properties.example /app/application.properties

sed -i 's|spring.datasource.url=|spring.datasource.url=jdbc:postgresql://db:5432/URLS|' /app/application.properties
sed -i 's|spring.datasource.username=|spring.datasource.username=postgres|' /app/application.properties
sed -i 's|spring.datasource.password=|spring.datasource.password=mimuw|' /app/application.properties

# Start Spring Boot app
exec "$@"
