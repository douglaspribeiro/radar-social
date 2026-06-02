# Mobile-First Contract

This contract is mandatory for every RadarSocial screen, including pages, dashboards, tables, reports, public links, onboarding flows, and internal admin views.

## Required Baseline

All new UI work must begin with a mobile viewport. Desktop layouts can add density, columns, and secondary controls, but cannot be the only complete experience.

## Acceptance Criteria

- The page is usable at `360px` width without horizontal scrolling.
- Text remains readable and does not overlap controls, charts, cards, or navigation.
- Primary actions are visible, reachable, and usable with touch input.
- Lists, cards, dashboards, and tables expose their most important information first on mobile.
- Navigation works without hover-only behavior.
- Empty, loading, success, and error states fit on mobile.
- Forms use labels, validation messages, and inputs that remain legible on small screens.
- Any chart or dense table has a mobile-specific presentation, summary, or scroll container with clear affordance.

## Validation Checklist

Before a UI task can be marked complete:

- [ ] Check the screen at `360px` mobile width.
- [ ] Check the screen at a common desktop width.
- [ ] Verify there is no unintended horizontal page scroll.
- [ ] Verify primary actions can be reached and used with touch-sized targets.
- [ ] Verify text and controls do not overlap.
- [ ] Verify loading, empty, and error states keep the layout stable.
- [ ] Note any deliberate exception in the related feature spec.

## Roadmap Binding

All RadarSocial roadmap tasks that create or change UI inherit this contract. A task is incomplete if its UI cannot pass the checklist above or if an exception is not explicitly documented in the task spec.

