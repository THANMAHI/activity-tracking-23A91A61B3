#!/bin/sh
echo "Running Producer Service Tests..."

# 1. Test Health Endpoint
HEALTH_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8000/api/v1/events/health)
if [ "$HEALTH_STATUS" -eq 200 ]; then
    echo "[PASS] Producer Health Check is 200 OK"
else
    echo "[FAIL] Producer Health Check failed with status: $HEALTH_STATUS"
    exit 1
fi

# 2. Test API Validation (Missing user_id should return 400)
VALIDATION_STATUS=$(curl -s -o /dev/null -w "%{http_code}" -X POST -H "Content-Type: application/json" \
    -d '{"event_type": "login"}' http://localhost:8000/api/v1/events/track)

if [ "$VALIDATION_STATUS" -eq 400 ]; then
    echo "[PASS] Validation logic correctly returned 400 for invalid payload"
else
    echo "[FAIL] Validation logic failed. Expected 400 but got: $VALIDATION_STATUS"
    exit 1
fi

echo "Producer tests completed successfully!"