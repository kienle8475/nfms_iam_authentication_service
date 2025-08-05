#!/bin/bash

echo "Starting IAM Authentication Service with DEV profile..."
echo

# Set Spring profile to dev
export SPRING_PROFILES_ACTIVE=dev

# Run with Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev 