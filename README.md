# TongueLens Service

This Java service supports the photo upload and response flow in the [TongueLens Android prototype](https://github.com/BlackDuomu/TongueLens-Android).

## Stack

Java 17, Spring Boot, Maven, MySQL, and OpenFeign.

## Run locally

1. Provision a test MySQL instance and review the application’s configuration and data model.
2. Set local credentials and integration endpoints with environment variables or a local profile.
3. Start with `./mvnw spring-boot:run` on macOS or Linux, or `./mvnw.cmd spring-boot:run` in PowerShell.

Use synthetic data to exercise the application workflow. Use local test doubles for external services when testing the Java layer in isolation.

## Outcome and contribution

This repository contains the companion service for the Android submission. Hanyao Zhang implemented the main Android client workflow.

## Portfolio

[Project case study](https://blackduomu.github.io/portfolio/projects/tonguelens/)
