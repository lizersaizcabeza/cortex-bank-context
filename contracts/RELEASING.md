# Releasing Cortex Bank Contracts

This guide covers publishing a new immutable version of `io.github.lizersaizcabeza:cortex-bank-contracts` to Maven Central. The published `1.0.0` release is immutable; never overwrite or reuse a released version.

## Prerequisites

- The `io.github.lizersaizcabeza` namespace is verified in Sonatype Central Portal.
- A Central user token is configured in the local Maven `settings.xml` under server ID `central`, matching `publishingServerId` in `pom.xml`.
- GnuPG is installed and the signing key is available in the local GPG keyring. Publish the **public** key to a keyserver supported by Central; never publish or commit the private key or passphrase.
- The source changes, consumers, and contract compatibility have been reviewed.

## Release

1. Update the Maven version in `pom.xml` to a new, non-`SNAPSHOT` semantic version, and update the SCM tag to the matching `contracts-vX.Y.Z`.
2. Run `mvn -P release-signing clean verify` from this directory. Confirm all tests pass and the main, sources, Javadoc, and POM artifacts are signed.
3. Commit the release source changes and create the matching annotated Git tag at that commit.
4. Push the commit and tag to the context repository.
5. From this directory, run `mvn -P release-signing deploy`. The configured Central Publisher plugin uploads and automatically publishes the validated deployment.
6. Confirm the deployment is published in Central Portal and the artifacts are available from Maven Central before updating consuming applications to the new version.

Do not pass credentials or passphrases on the command line, commit them, or share them in chat or logs. If a deployment fails after upload, inspect its status in Central Portal before retrying; released coordinates cannot be republished.
