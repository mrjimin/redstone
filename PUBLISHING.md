# Publishing to Maven Central

`redstone-core`, `redstone-paper`, `redstone-database` and `redstone-test` are published. The example and the IntelliJ plugin are not. The Gradle plugin goes to the Gradle Plugin Portal.

## Once

1. Sign in to https://central.sonatype.com with GitHub and check that the namespace `io.github.mrjimin` is verified.
2. Generate a user token on the account page.
3. Create a GPG key and publish its public part:

   ```bash
   gpg --full-generate-key
   gpg --list-secret-keys --keyid-format short
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   gpg --armor --export-secret-keys <KEY_ID>
   ```

4. Add these GitHub repository secrets:

   | Secret | Value |
   |---|---|
   | `MAVEN_CENTRAL_USERNAME` | token user name |
   | `MAVEN_CENTRAL_PASSWORD` | token password |
   | `SIGNING_KEY` | the whole exported private key |
   | `SIGNING_KEY_PASSWORD` | passphrase of the key |

Never commit the key or the token.

## Gradle Plugin Portal, once

1. Create an account at https://plugins.gradle.org and generate an API key.
2. Add the GitHub secrets `GRADLE_PUBLISH_KEY` and `GRADLE_PUBLISH_SECRET`.

The first release of a new plugin ID waits for a manual review by Gradle. Without the secrets the release skips this step.

## Every release

1. Set `redstoneVersion` in `gradle.properties` and update `CHANGELOG.md`.
2. Push a tag: `git tag v1.0.0 && git push origin v1.0.0`
3. When the `release` workflow has finished, open the deployment on the Central Portal and press **Publish**.

A published version cannot be changed or deleted.

## IntelliJ plugin (JetBrains Marketplace)

The version and the change notes live in `redstone-intellij/build.gradle.kts` and `plugin.xml`.

Create the signing key once, outside the repository:

```bash
mkdir -p ~/redstone-signing && cd ~/redstone-signing
openssl genpkey -aes-256-cbc -algorithm RSA -out private.pem -pkeyopt rsa_keygen_bits:4096
openssl req -key private.pem -new -x509 -days 365 -out chain.crt
```

Build the signed zip (`target/redstone-intellij-signed.zip`):

```bash
export CERTIFICATE_CHAIN="$(cat ~/redstone-signing/chain.crt)"
export PRIVATE_KEY="$(cat ~/redstone-signing/private.pem)"
read -rs "PRIVATE_KEY_PASSWORD?Key password: " && export PRIVATE_KEY_PASSWORD
./gradlew -p redstone-intellij signPlugin
```

The first version must be uploaded on https://plugins.jetbrains.com by hand. Later versions can use a
Marketplace token in the same shell: `export PUBLISH_TOKEN=...` and `./gradlew -p redstone-intellij publishPlugin`.
