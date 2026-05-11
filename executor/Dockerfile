FROM eclipse-temurin:21-jdk-alpine

# Create a non-root user for running student code
RUN addgroup -g 1000 executor && adduser -u 1000 -G executor -s /bin/sh -D executor

WORKDIR /code

# The container does nothing by default; commands are injected at runtime
ENTRYPOINT ["sh", "-c"]
CMD ["echo", "No command provided"]
