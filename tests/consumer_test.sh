#!/bin/sh
echo "Running Consumer Service Tests..."

# 1. Test Health Endpoint
HEALTH_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8001/health)
if [ "$HEALTH_STATUS" -eq 200 ]; then
    echo "[PASS] Consumer Health Check is 200 OK"
else
    echo "[FAIL] Consumer Health Check failed with status: $HEALTH_STATUS"
    exit 1
fi

echo "Consumer tests completed successfully!"