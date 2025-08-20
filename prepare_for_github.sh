#!/bin/bash

echo "🚀 Preparing Kotlin Bazel Demo for GitHub publication..."

# Clean up any build artifacts
echo "🧹 Cleaning build artifacts..."
bazel clean --expunge 2>/dev/null || true

# Remove any temporary files
echo "🗑️  Removing temporary files..."
find . -name "*.tmp" -delete 2>/dev/null || true
find . -name "*.temp" -delete 2>/dev/null || true
find . -name ".DS_Store" -delete 2>/dev/null || true

# Verify the project builds
echo "🔨 Verifying project builds..."
if bazel build //...; then
    echo "✅ Build successful!"
else
    echo "❌ Build failed! Please fix build issues before publishing."
    exit 1
fi

# Test the application
echo "🧪 Testing application..."
if ./run_app.sh > /dev/null 2>&1; then
    echo "✅ Application runs successfully!"
else
    echo "❌ Application test failed! Please check run_app.sh"
    exit 1
fi

# Test the test build
echo "🧪 Testing test build..."
if ./run_tests.sh > /dev/null 2>&1; then
    echo "✅ Tests build successfully!"
else
    echo "❌ Test build failed! Please check run_tests.sh"
    exit 1
fi

echo ""
echo "🎉 Project is ready for GitHub publication!"
echo ""
echo "📋 Next steps:"
echo "1. Initialize git repository: git init"
echo "2. Add files: git add ."
echo "3. Commit: git commit -m 'Initial commit: Kotlin Bazel demo project'"
echo "4. Create GitHub repository"
echo "5. Add remote: git remote add origin https://github.com/your-username/kotlin-bazel-demo.git"
echo "6. Push: git push -u origin main"
echo ""
echo "📁 Files ready for publication:"
echo "   ✅ .gitignore (comprehensive)"
echo "   ✅ LICENSE (MIT)"
echo "   ✅ README.md (detailed documentation)"
echo "   ✅ CONTRIBUTING.md (contribution guidelines)"
echo "   ✅ Source code and tests"
echo "   ✅ Build configuration (Bzlmod)"
echo "   ✅ CI/CD pipeline (GitHub Actions)"
echo "   ✅ Docker support"
echo ""
echo "🔍 Repository structure:"
ls -la | grep -v "^d.*bazel-" | grep -v "^total"