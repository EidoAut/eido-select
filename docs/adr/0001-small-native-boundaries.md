# ADR 0001: Two Gradle modules

Accepted 2026-12-02. Use a pure Kotlin domain module and an Android app module with cohesive packages. The proposed many-module tree would add build and DI overhead before independent feature delivery requires it. This keeps domain tests Android-free and makes later extraction possible without placeholder modules.
