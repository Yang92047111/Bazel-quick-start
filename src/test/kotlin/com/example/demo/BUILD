load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

kt_jvm_test(
    name = "calculator_test",
    srcs = ["CalculatorTest.kt"],
    test_class = "com.example.demo.CalculatorTest",
    deps = [
        "//src/main/kotlin/com/example/demo:calculator",
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
    ],
)

kt_jvm_test(
    name = "calculator_service_test",
    srcs = ["CalculatorServiceTest.kt"],
    test_class = "com.example.demo.CalculatorServiceTest",
    deps = [
        "//src/main/kotlin/com/example/demo:calculator",
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
        "@maven//:org_mockito_mockito_core",
        "@maven//:org_mockito_kotlin_mockito_kotlin",
    ],
)

# Test suite to run all tests
test_suite(
    name = "all_tests",
    tests = [
        ":calculator_test",
        ":calculator_service_test",
    ],
)