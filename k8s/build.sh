#!/bin/bash

# Define an array of project directories
projects=("pocketfi")

# Navigate to the root directory
cd ..

# Loop through each project directory
for project in "${projects[@]}"; do
  echo "Building project: $project"

  # Navigate to the project directory
  cd $project-service

  # Check if gradlew exists and has execute permissions
  if [ -f "./gradlew" ]; then
    chmod +x ./gradlew
    ./gradlew clean build -x test
  else
    echo "gradlew not found in $project"
  fi

  #  Run shadowJar task
  ./gradlew shadowJar

  # Build the Docker image
  sudo docker build -t hieplp/$project-bot:latest .

  # Push the Docker image to Docker Hub
  sudo docker push hieplp/$project-bot:latest

  # Navigate back to the root directory
  cd ..
done

echo "All projects built and Docker images created successfully."
