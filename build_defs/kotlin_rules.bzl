"""Custom Kotlin build rules and macros"""

load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test", "kt_jvm_library")

def kt_junit5_test(name, srcs, deps = [], **kwargs):
    """Macro for creating JUnit 5 tests with standard dependencies"""
    
    standard_deps = [
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
    ]
    
    kt_jvm_test(
        name = name,
        srcs = srcs,
        deps = deps + standard_deps,
        **kwargs
    )

def kt_service_library(name, srcs, deps = [], **kwargs):
    """Macro for creating service libraries with common dependencies"""
    
    common_deps = [
        "@maven//:org_jetbrains_kotlinx_kotlinx_coroutines_core",
    ]
    
    kt_jvm_library(
        name = name,
        srcs = srcs,
        deps = deps + common_deps,
        **kwargs
    )