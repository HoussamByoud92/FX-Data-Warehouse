.PHONY: up down test clean build

up:
	docker-compose up --build -d

down:
	docker-compose down

test:
	mvn test

clean:
	mvn clean
	docker-compose down -v

build:
	mvn clean package -DskipTests
