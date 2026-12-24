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

Add the `libraries` section to `plugin.yml`.

## Not supported yet

Field injection, prototype scope, `@Value`, reloading configuration at runtime.
