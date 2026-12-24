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

The Redstone Gradle plugin downloads them for you. If you wrote your own `paper-plugin.yml`, check that it has the `loader` line.

## Not supported yet

Field injection, prototype scope, reloading configuration at runtime.
