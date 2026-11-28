#!/bin/zsh
# ParkGrid - Start all microservices
export JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
if [[ -z "${DB_PASSWORD:-}" ]]; then
  echo "DB_PASSWORD must be set in the environment before starting the services." >&2
  exit 1
fi
if [[ -z "${PARKGRID_JWT_SECRET:-}" ]]; then
  export PARKGRID_JWT_SECRET="$(openssl rand -hex 32)"
fi

PROJECT_DIR="/Users/jagadheeshpolisetty/Downloads/soa project"
LOG_DIR="$PROJECT_DIR/logs"
mkdir -p "$LOG_DIR"

echo "🚀 Starting ParkGrid Microservices..."
echo "======================================="

# 1. Eureka Server
echo "▶  [1/6] Starting Eureka Server (port 8761)..."
java -jar "$PROJECT_DIR/eureka-server/target/eureka-server-1.0.0.jar" \
  > "$LOG_DIR/eureka-server.log" 2>&1 &
echo $! > "$LOG_DIR/eureka-server.pid"
sleep 12

# 2. Auth Service
echo "▶  [2/6] Starting Auth Service (port 8081)..."
java -jar "$PROJECT_DIR/auth-service/target/auth-service-1.0.0.jar" \
  > "$LOG_DIR/auth-service.log" 2>&1 &
echo $! > "$LOG_DIR/auth-service.pid"
sleep 5

# 3. Parking Service
echo "▶  [3/6] Starting Parking Service (port 8082)..."
java -jar "$PROJECT_DIR/parking-service/target/parking-service-1.0.0.jar" \
  > "$LOG_DIR/parking-service.log" 2>&1 &
echo $! > "$LOG_DIR/parking-service.pid"
sleep 5

# 4. Billing Service
echo "▶  [4/6] Starting Billing Service (port 8084)..."
java -jar "$PROJECT_DIR/billing-service/target/billing-service-1.0.0.jar" \
  > "$LOG_DIR/billing-service.log" 2>&1 &
echo $! > "$LOG_DIR/billing-service.pid"
sleep 5

# 5. Booking Service
echo "▶  [5/6] Starting Booking Service (port 8083)..."
java -jar "$PROJECT_DIR/booking-service/target/booking-service-1.0.0.jar" \
  > "$LOG_DIR/booking-service.log" 2>&1 &
echo $! > "$LOG_DIR/booking-service.pid"
sleep 5

# 6. API Gateway
echo "▶  [6/6] Starting API Gateway (port 8080)..."
java -jar "$PROJECT_DIR/api-gateway/target/api-gateway-1.0.0.jar" \
  > "$LOG_DIR/api-gateway.log" 2>&1 &
echo $! > "$LOG_DIR/api-gateway.pid"

echo ""
echo "✅ All services started!"
echo "======================================="
echo "📡 Eureka Dashboard : http://localhost:8761"
echo "🌐 API Gateway      : http://localhost:8080"
echo "📁 Logs directory   : $LOG_DIR"
echo ""
echo "To stop all services, run: ./stop-all.sh"
