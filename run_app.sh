#!/bin/bash

# Build the application first
echo "Building application..."
bazel build //src/main/kotlin/com/example/demo:main

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

# Set up classpath with Kotlin stdlib and our application
KOTLIN_STDLIB="bazel-bin/src/main/kotlin/com/example/demo/main.runfiles/rules_kotlin++rules_kotlin_extensions+com_github_jetbrains_kotlin_git/lib/kotlin-stdlib.jar"
APP_JAR="bazel-bin/src/main/kotlin/com/example/demo/main.jar"
CALCULATOR_JAR="bazel-bin/src/main/kotlin/com/example/demo/calculator.jar"

echo "Running application with system Java..."
java -cp "$APP_JAR:$CALCULATOR_JAR:$KOTLIN_STDLIB" com.example.demo.MainKt "$@"