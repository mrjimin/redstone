---
sidebar_position: 2
title: Troubleshooting
---

# Troubleshooting

## No configuration file is created

Redstone copies a file only if it is bundled. Put it in `src/main/resources/`.

## "No bean found"

Check that the class has a component annotation and is inside a scanned package.

## `NoClassDefFoundError: kotlin/...`

The Redstone Gradle plugin fills `libraries` for you. Remove your own `plugin.yml` if you wrote one.

## Not supported yet

Field injection, prototype scope, reloading configuration at runtime.
