#!/bin/bash
set -e

echo "Building Java executor Docker image..."
docker build -t java-executor:21 -f Dockerfile .
echo "Done. Image: java-executor:21"
