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

## The database table no longer matches the code

Redstone adds missing columns, but it does not change or remove existing ones. When a change cannot be added, such as a new primary key on SQLite, startup stops with this message. Back up the data, then rename or drop the table. On a test server with SQLite you can move the database file.

## Settings do not change after reload

Only `var` properties of `@ConfigurationProperties` beans are updated. See [Configuration](../core/configuration.md#reload).

## Not supported yet

Field injection, prototype scope, Folia.
