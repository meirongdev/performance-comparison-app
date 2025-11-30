# build image
build/app:
	mvn clean package -DskipTests

build/image: build/app
	docker build -t performance-app:latest .

compose/up:
	docker-compose -f docker-compose.yml up -d

compose/down:
	docker-compose -f docker-compose.yml down

k6/install:
	brew install k6

k6/run-mvc:
	K6_WEB_DASHBOARD=true \
	K6_WEB_DASHBOARD_EXPORT=target/mvc-report.html \
	k6 run k6/mvc-test.js

k6/run-mvc-vt:
	K6_WEB_DASHBOARD=true \
	K6_WEB_DASHBOARD_EXPORT=target/mvc-vt-report.html \
	k6 run k6/mvc-vt-test.js

k6/run-webflux:
	K6_WEB_DASHBOARD=true \
	K6_WEB_DASHBOARD_EXPORT=target/webflux-report.html \
	k6 run k6/webflux-test.js

