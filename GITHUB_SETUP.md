# GitHub Setup

Recommended repository name:

```text
echoes-of-the-lost-seas
```

When creating the repository on GitHub:

- do not add a README from GitHub;
- do not add a `.gitignore` from GitHub;
- do not add a license from GitHub;
- create an empty repository, then push this project.

## Push commands

From this folder:

```bash
git init
git branch -M main
git add .
git commit -m "Initial public release"
git remote add origin https://github.com/YOUR_USERNAME/echoes-of-the-lost-seas.git
git push -u origin main
```

Replace `YOUR_USERNAME` with your GitHub username.

## Notes

- `game_save.db` is ignored because it is generated locally when the game runs.
- The MIT license applies to the source code and original documentation.
- Third-party assets remain under their original licenses; see `ASSET_CREDITS.md`.
