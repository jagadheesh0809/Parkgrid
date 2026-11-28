#!/bin/zsh
# ParkGrid - Stop all microservices
PROJECT_DIR="/Users/jagadheeshpolisetty/Downloads/soa project"
LOG_DIR="$PROJECT_DIR/logs"

echo "🛑 Stopping ParkGrid Microservices..."
for svc in eureka-server auth-service parking-service billing-service booking-service api-gateway; do
  pkill -f "${svc}-1.0.0.jar" 2>/dev/null && echo "  Stopped $svc" || echo "  $svc not running"
  rm -f "$LOG_DIR/$svc.pid"
done
sleep 2
echo "✅ All services stopped."
