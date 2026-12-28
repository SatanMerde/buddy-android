# Buddy FS

**Buddy avec les modèles de ton compte [France Student AI](https://francestudent.org).**

Fork de [ghorbelhamdi/buddy-android](https://github.com/ghorbelhamdi/buddy-android) : une bulle de discussion Android qui
fait travailler des agents de code sur ton téléphone. Ce fork ajoute France Student AI comme source de modèles pour
Claude Code, au moyen de [FS-CLI](https://github.com/0xBlxck/fs-cli).

> Projet **non officiel**, non affilié à France Student, à Buddy ni à Anthropic. FS-CLI n'est pas un outil officiel de la
> plateforme : lis et respecte ses conditions d'utilisation.

**[Télécharger buddy.apk](https://github.com/SatanMerde/buddy-android/releases/latest/download/buddy.apk)** ·
Android 11 ou plus récent, téléphone 64 bits (arm64)

## Installation

1. Télécharge `buddy.apk` et ouvre-le. Autorise l'installation depuis le navigateur si Android le demande.
2. L'app s'appelle **Buddy FS** (`app.buddy.francestudent`). Elle s'installe **à côté** de Buddy officiel, sans le
   remplacer. Les discussions et connexions des deux apps sont séparées.
3. Ouvre Buddy FS, choisis **France Student AI** dans « quel abonnement as-tu ? », installe Claude Code puis touche
   **Connecter France Student**.
4. Accessibilité grisée (« Paramètre restreint ») ? **Infos sur l'application → ⋮ → Autoriser les paramètres restreints**.
   Tu peux aussi continuer avec la discussion seule.

## Brancher France Student AI

Si tu ne l'as pas fait au premier lancement :

1. **Réglages → Agents et modèles → Ajouter une connexion → Plans → France Student AI**.
2. Connecte-toi à ton compte (ou colle ta clé).
3. Dans la discussion, choisis le modèle que tu veux dans la liste.
4. Essaie : « crée un fichier test.txt ».

## Limites

- **Claude Code uniquement** : les autres agents de Buddy n'utilisent pas cette source.
- Le modèle agit dans le Linux de Buddy (fichiers et commandes). **Le pilotage du téléphone n'est pas garanti** : il faut
  nommer le serveur MCP (« avec le mcp phone, ouvre les réglages ») et la plateforme peut refuser.
- Les modèles Gemini ne sont pas proposés (texte seul).
- Quota France Student : 50 nouvelles conversations par jour.

## Ce qui a été testé

| Vérifié (émulateur et serveur factice) | Pas encore vérifié |
|---|---|
| Installation à côté de Buddy officiel | Un vrai téléphone |
| Connexion par clé collée et liste des modèles | Un vrai compte France Student de bout en bout |
| Claude Code dans Alpine avec des modèles Claude et GPT | Le pilotage du téléphone avec ces modèles |

L'installation complète de Claude Code échoue sur l'émulateur utilisé, y compris avec l'app officielle. Un problème sur
ton téléphone ? Signale-le à ce fork, pas au projet d'origine.

## Mises à jour

L'app cherche les nouvelles versions dans les [releases de ce fork](https://github.com/SatanMerde/buddy-android/releases).
Installe la nouvelle version par-dessus l'ancienne, sans désinstaller.

## Sécurité

- Ce que tu écris, et ce que l'agent lit pour répondre, est envoyé à France Student AI.
- Buddy demande ton accord avant d'envoyer, publier, acheter ou supprimer. Lis la carte avant d'accepter.
- Un message ou une page web peut tenter de donner des ordres à l'agent : reste attentif.

Le reste de Buddy (bulle, voix, routines, montre, etc.) est décrit dans le
[README d'origine](https://github.com/ghorbelhamdi/buddy-android#readme) et le [guide](docs/GUIDE.md) (en anglais).

## Compiler

```
git clone --recurse-submodules https://github.com/SatanMerde/buddy-android.git
cd buddy-android
./gradlew assembleGithubRelease
```

Il faut le SDK Android et, pour les bibliothèques natives, le NDK (`native/build.sh`). La signature lit
`BUDDY_KEYSTORE` et `BUDDY_KEYSTORE_PASSWORD`. Sous Windows, active les liens symboliques de Git avant de cloner
(`git config --global core.symlinks true`).

## Licences

Buddy : [Apache-2.0](LICENSE), © ses auteurs. FS-CLI : [MIT](linux/fs-cli/LICENSE). proot (GPL-2.0), talloc (LGPL-3.0)
et libandroid-shmem (BSD-3-Clause) : licences et sources dans [third_party](third_party/README.md). Polices Geist :
SIL OFL. Icônes Material Symbols : Apache-2.0.
