---
# ============================================
# JARVIS: PROJECT TOPPER 2.0
# Pull Request Template
# ============================================

pr_template:
  title_format: "[Phase-X] type: short description"
  examples:
    - "[Phase-1] feat: add cinematic boot sequence screen"
    - "[Phase-1] fix: registration name validation"
    - "[Phase-1] style: apply dark cyberpunk theme to dashboard"
  checklist:
    code_quality:
      - "Code follows Kotlin conventions"
      - "No hardcoded strings (all in strings.xml)"
      - "No unused imports or dead code"
      - "Preview composables added for all new UI"
      - "Error handling implemented"
      - "Loading states handled"
    architecture:
      - "Follows MVVM + Clean Architecture"
      - "ViewModel uses StateFlow for state"
      - "Repository pattern used for data access"
      - "Dependency injection with Hilt"
      - "No direct DB access from UI layer"
    theme_and_ui:
      - "Dark theme colors applied (#0A0E1A bg, #141B2D cards)"
      - "Cyan (#00E5FF) primary, Purple (#BB86FC) secondary"
      - "Gradient buttons used for primary actions"
      - "GlowCard used for card components"
      - "Rounded corners (12-16dp) applied"
      - "Tested on dark background readability"
    safety_and_privacy:
      - "No personal data sent to any server (Phase 1)"
      - "No ads or tracking added"
      - "Guest mode still works after this change"
      - "User can delete their data"
      - "No fake praise or shaming language in UI text"
      - "Age-appropriate content only (11-18 years)"
    testing:
      - "App builds successfully (no errors)"
      - "Tested on emulator (API 26+)"
      - "Tested on physical device (if available)"
      - "Navigation flows work correctly"
      - "Room DB operations verified"
      - "Offline mode works for changed features"
    accessibility:
      - "contentDescription added to all images"
      - "Touch targets minimum 48dp"
      - "Text readable (minimum 14sp body text)"
      - "TalkBack compatible"
      - "High contrast sufficient (WCAG AA)"
    golden_rules_check:
      - "Rule 1: No fake praise in any new text"
      - "Rule 2: No shaming language anywhere"
      - "Rule 3: No free XP without learning evidence"
      - "Rule 4: No addiction-inducing design patterns"
      - "Rule 5: Feature works offline"
---

## Pull Request

### Title

<!-- Format: [Phase-X] type: short description -->

`[Phase-1] feat:`

### Description

<!-- What does this PR do? Why is it needed? -->

### Related Issue

<!-- Link to issue: Fixes #123 -->

### Screenshots / Screen Recording

<!-- Add screenshots of new screens or changes (drag and drop images here) -->

| Before | After |
| ------ | ----- |
|        |       |

### Architecture Changes

<!-- List any new files, modified packages, DB changes -->

**New Files:**
-

**Modified Files:**
-

**Database Changes:**
- [ ] No DB changes
- [ ] New entity added
- [ ] Migration required

### Checklist

**Code Quality:**
- [ ] Kotlin conventions followed
- [ ] No hardcoded strings
- [ ] `@Preview` composables added
- [ ] Error handling implemented
- [ ] Loading states handled

**Theme & UI:**
- [ ] Dark cyberpunk theme applied
- [ ] JARVIS colors used (Cyan / Purple / DarkBg)
- [ ] `GradientButton` / `GlowCard` used where applicable
- [ ] Readable text on dark backgrounds

**Safety & Privacy:**
- [ ] No personal data leaves device
- [ ] No API keys committed
- [ ] No ads or tracking added
- [ ] Guest mode still works
- [ ] User data deletable
- [ ] Age-appropriate content

**Testing:**
- [ ] Builds without errors
- [ ] Tested on emulator (API 26+)
- [ ] Navigation works
- [ ] Offline mode works
- [ ] No unrelated changes

**Accessibility:**
- [ ] `contentDescription` on images
- [ ] 48dp minimum touch targets
- [ ] TalkBack compatible

**Golden Rules:**
- [ ] No fake praise
- [ ] No shaming
- [ ] No free XP without evidence
- [ ] No addiction design
- [ ] Works offline

### How to Test

<!-- Step-by-step instructions for reviewer -->

1.
2.
3.

### Device Info

<!-- What device/emulator was this tested on? -->

- **Device:**
- **Android Version:**
- **Screen Size:**
