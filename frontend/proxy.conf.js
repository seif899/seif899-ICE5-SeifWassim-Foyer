// Dev-server proxy: the browser talks to http://localhost:4200, no CORS needed.
// Default target: local Spring Boot app (docker compose or mvn spring-boot:run).
// Against EKS:  API_TARGET=http://<load-balancer-dns>/tpFoyer17 npm start
const target = process.env.API_TARGET || 'http://localhost:8082/tpFoyer17';

module.exports = {
  '/api': { target, changeOrigin: true, secure: false },
  '/actuator': { target, changeOrigin: true, secure: false },
};
