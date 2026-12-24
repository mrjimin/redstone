# Publishing to Maven Central

`redstone-core`, `redstone-paper` and `redstone-database` are published. The example and the IntelliJ plugin are not.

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

## Every release

1. Set `version` in `build.gradle.kts` and update `CHANGELOG.md`.
2. Push a tag: `git tag v0.1.0 && git push origin v0.1.0`
3. When the `release` workflow has finished, open the deployment on the Central Portal and press **Publish**.

A published version cannot be changed or deleted.
