#!/bin/bash

# Generate 7 days of test data for admin user (userId=1)
# This script uses curl to POST data to the backend API

BASE_URL="http://localhost:8080/api"
USER_ID=1

echo "Generating 7 days of test data for user $USER_ID..."

# Get dates for the last 7 days
for i in {0..6}; do
  DATE=$(date -d "$i days ago" +%Y-%m-%d)
  echo "Creating data for $DATE..."

  # Basic vitals
  HEART_RATE=$((60 + RANDOM % 30))
  WEIGHT=$(echo "65 + $RANDOM % 10 / 10" | bc -l | xargs printf "%.1f")
  SYSTOLIC=$((110 + RANDOM % 30))
  DIASTOLIC=$((70 + RANDOM % 20))
  BLOOD_SUGAR=$(echo "4.5 + $RANDOM % 20 / 10" | bc -l | xargs printf "%.1f")
  TEMPERATURE=$(echo "36.5 + $RANDOM % 10 / 10" | bc -l | xargs printf "%.1f")

  curl -s -X POST "$BASE_URL/vital-signs" \
    -H "Content-Type: application/json" \
    -d "{
      \"userId\": $USER_ID,
      \"category\": \"basic\",
      \"recordDate\": \"$DATE\",
      \"heartRate\": $HEART_RATE,
      \"weight\": $WEIGHT,
      \"systolicPressure\": $SYSTOLIC,
      \"diastolicPressure\": $DIASTOLIC,
      \"bloodSugar\": $BLOOD_SUGAR,
      \"temperature\": $TEMPERATURE
    }" > /dev/null
  echo "  ✓ Basic vitals: HR=$HEART_RATE, Weight=$WEIGHT"

  # Sleep
  SLEEP_HOURS=$(echo "6 + $RANDOM % 40 / 10" | bc -l | xargs printf "%.1f")
  SLEEP_QUALITY=$((3 + RANDOM % 3))
  WAKE_COUNT=$((RANDOM % 3))

  curl -s -X POST "$BASE_URL/vital-signs" \
    -H "Content-Type: application/json" \
    -d "{
      \"userId\": $USER_ID,
      \"category\": \"sleep\",
      \"recordDate\": \"$DATE\",
      \"sleepHours\": $SLEEP_HOURS,
      \"sleepQuality\": $SLEEP_QUALITY,
      \"wakeCount\": $WAKE_COUNT
    }" > /dev/null
  echo "  ✓ Sleep: ${SLEEP_HOURS}h, Quality=$SLEEP_QUALITY★"

  # Diet
  CALORIES=$((1800 + RANDOM % 600))
  WATER=$(echo "1.5 + $RANDOM % 10 / 10" | bc -l | xargs printf "%.1f")
  MEAL_COUNT=$((2 + RANDOM % 2))
  PROTEIN=$((50 + RANDOM % 50))
  CARBS=$((200 + RANDOM % 100))
  FAT=$((50 + RANDOM % 30))

  curl -s -X POST "$BASE_URL/vital-signs" \
    -H "Content-Type: application/json" \
    -d "{
      \"userId\": $USER_ID,
      \"category\": \"diet\",
      \"recordDate\": \"$DATE\",
      \"calories\": $CALORIES,
      \"waterIntake\": $WATER,
      \"mealCount\": $MEAL_COUNT,
      \"protein\": $PROTEIN,
      \"carbs\": $CARBS,
      \"fat\": $FAT
    }" > /dev/null
  echo "  ✓ Diet: ${CALORIES}kcal, Water=${WATER}L"

  # Exercise
  EXERCISE_TYPES=("跑步" "快走" "游泳" "骑行" "力量" "瑜伽" "球类")
  EXERCISE_TYPE=${EXERCISE_TYPES[$((RANDOM % 7))]}
  EXERCISE_DURATION=$((20 + RANDOM % 60))
  INTENSITIES=("低强度" "中等" "高强度")
  EXERCISE_INTENSITY=${INTENSITIES[$((RANDOM % 3))]}
  CALORIES_BURNED=$((200 + RANDOM % 400))

  curl -s -X POST "$BASE_URL/vital-signs" \
    -H "Content-Type: application/json" \
    -d "{
      \"userId\": $USER_ID,
      \"category\": \"exercise\",
      \"recordDate\": \"$DATE\",
      \"exerciseType\": \"$EXERCISE_TYPE\",
      \"exerciseDuration\": $EXERCISE_DURATION,
      \"exerciseIntensity\": \"$EXERCISE_INTENSITY\",
      \"caloriesBurned\": $CALORIES_BURNED
    }" > /dev/null
  echo "  ✓ Exercise: $EXERCISE_TYPE ${EXERCISE_DURATION}min"

  sleep 0.5
done

echo ""
echo "✅ Test data generation complete!"
echo "Generated 28 records (4 categories × 7 days) for user $USER_ID"
