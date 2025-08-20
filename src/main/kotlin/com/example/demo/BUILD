load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library", "kt_jvm_binary")

kt_jvm_library(
    name = "calculator",
    srcs = ["Calculator.kt"],
    visibility = ["//visibility:public"],
)

kt_jvm_binary(
    name = "main",
    srcs = ["Main.kt"],
    main_class = "com.example.demo.MainKt",
    deps = [":calculator"],
)