---
# ============================================
# JARVIS Branch Strategy & Protection Rules
# ============================================

branch_strategy:
  main:
    description: "Production-ready code only"
    protected: true
    requires:
      - "Pull request with 1 approval"
      - "CI checks pass (build + lint + test)"
      - "Golden Rules check pass"
      - "No direct pushes"
  develop:
    description: "Integration branch for features"
    protected: true
    requires:
      - "Pull request"
      - "CI checks pass"
      - "Golden Rules check pass"
  feature_branches:
    naming: "feat/screen-name or feat/feature-name"
    example: "feat/boot-sequence, feat/dashboard-ui"
    from: "develop"
    merge_to: "develop"
  bugfix_branches:
    naming: "fix/bug-description"
    example: "fix/registration-validation, fix/theme-colors"
    from: "develop"
    merge_to: "develop"
  hotfix_branches:
    naming: "hotfix/critical-fix"
    example: "hotfix/app-crash-on-launch"
    from: "main"
    merge_to: "main AND develop"

commit_conventions:
  format: "type(scope): description"
  types:
    feat: "New feature or screen"
    fix: "Bug fix"
    style: "UI/Theme/styling changes"
    refactor: "Code restructuring"
    docs: "Documentation changes"
    test: "Adding/updating tests"
    chore: "Build/CI/dependency changes"
  examples:
    - "feat(boot): add cinematic boot sequence animation"
    - "fix(registration): validate empty name field"
    - "style(theme): apply cyan gradient to all buttons"
    - "test(dashboard): add ViewModel unit tests"
    - "chore(ci): add golden rules guardian workflow"
---

# JARVIS Branch Strategy & Protection Rules

## Protected Branches

| Branch | Purpose | Protection Requirements |
| ------ | ------- | ----------------------- |
| `main` | Production-ready code only | PR with 1 approval, CI (`build`, `lint`, `test`) pass, Golden Rules pass, no direct pushes |
| `develop` | Integration branch for features | PR required, CI checks pass, Golden Rules pass |

## Working Branches

- **Features (`feat/*`)**: Branch from `develop`, merge back to `develop` (e.g., `feat/boot-sequence`, `feat/dashboard-ui`).
- **Bug fixes (`fix/*`)**: Branch from `develop`, merge back to `develop` (e.g., `fix/registration-validation`).
- **Hotfixes (`hotfix/*`)**: Branch from `main`, merge back to both `main` and `develop` (e.g., `hotfix/app-crash-on-launch`).

## Commit Convention

Format: `type(scope): description`

- `feat`: New feature or screen
- `fix`: Bug fix
- `style`: UI / Theme / styling changes
- `refactor`: Code restructuring
- `docs`: Documentation changes
- `test`: Adding or updating tests
- `chore`: Build / CI / dependency changes
