# Security

Spanish version: [SECURITY.es.md](SECURITY.es.md)

Thank you for taking the time to report a security problem in FabiClient. The launcher starts the game, uses the network, unpacks archives from external catalogs and stores account tokens; a bug in these areas can put an account or files at risk.

## Private disclosure status

FabiClient has not published a private vulnerability-disclosure email or security-reporting program. Do not post exploit details, credentials, or other sensitive information in a public issue, pull request, discussion, or chat. Do not send reports to an unrelated project. Until FabiClient publishes a private contact method, there is no verified private reporting route for this project.

## What a report should include

If a private reporting route is published, include:

- the FabiClient version and operating system;
- steps to reproduce the problem or a minimal proof of concept;
- the practical impact: what an attacker can do or access;
- relevant logs or files, after removing secrets. Never send tokens or the contents of `secrets.bin` or `device.key`.

## Scope

This document concerns the FabiClient launcher source and builds published in [Fabi-Apps/FabiClient](https://github.com/Fabi-Apps/FabiClient), including:

- handling content from external catalogs (Modrinth, CurseForge, modpacks, archives, worlds and resource packs);
- path handling during extraction and import, including symbolic links and writes outside the data directory;
- local credential storage and the boundary between the Rust core and webview;
- update-signature verification and artifact handling;
- game startup, JVM arguments, Java selection and `servers.dat`;
- deep links, tray integration, clipboard access, external links and folders;
- security configuration, including CSP, Tauri capabilities and file permissions.

## Out of scope

- FabiClient-operated sites, APIs, CDNs and other online services. No security testing authorization or bug-bounty program is published here; do not scan or probe these services without separate written authorization.
- Vulnerabilities in third-party services and catalogs (Modrinth, CurseForge, Microsoft, `mc-heads.net`); report those to their respective owners.
- Social engineering, phishing, physical access to another person's device, or attacks on employees.
- Automated scanner or linter output without a demonstrated security impact.
- Scenarios that require the attacker to already have administrator rights or access to the user's account on the machine.
- Missing protections that were never promised; for example, FabiClient cannot prevent a user from changing their own game files.

## Supported builds

Security fixes, when published, are included in FabiClient releases. Use the latest version from the [FabiClient Releases page](https://github.com/Fabi-Apps/FabiClient/releases).
