# Frontend

## Service

We are using a service to manage the currently displayed locations (-> LocationsService.ts).

There are several advantages for this approach:

1. Single source of truth.
    - The service always holds the current state.
    - If we want to read the locations we can fetch them from here.
    - If we want to change the locations we change them through the service
        - The service then propagates the changes to its subscribers.
2. We can change the locations (which are set from a parent component) from inside a child-component.
    - For example after adding a spot, we can tell the service to refetch the current locations.
3. With this approach we don't need page reloads if the spots changed.
    - Instead, we can use the react-mechanisms to propagate the spots after fetching them.

If there are other blobs of data in the future, using a service is recommended.

## Calls to backend

### Unauthenticated Calls

For unauthenticated calls, we can just use the generated api (here: SpotsApi)

```typescript
new SpotsApi().getPublicSpots()
    .then(this.writeSpotsToState);
```

### Authenticated Calls

For authenticated calls we have to add the users token to the request.
We can do that by adding the token to a configuration and then handing the configuration over to the generated Api.

```typescript
let config = await authConfiguration(token);
new SpotsApi(config).getAllSpots()
    .then(this.writeSpotsToState);
```

## Icons

The app uses [Phosphor](https://phosphoricons.com) icons via `react-icons/pi`. New icons should come from there as well,
instead of adding SVG files to `src/assets/`.

```typescript jsx
import {PiTrash} from 'react-icons/pi';
import {MswIcon} from '../icon/MswIcon';

<MswIcon icon={PiTrash}/>
```

`MswIcon` is needed because TypeScript 4.9 does not accept the components of `react-icons` directly as JSX elements.

## Privacy policy

The privacy policy (`src/privacy/MswPrivacyPage.tsx`) has to describe what the app actually does. Adapt it, including its
date, whenever a change

- adds or removes a third party (scripts, fonts, APIs called from the browser, ...),
- stores new personal data, in the database or in the browser,
- or changes how long personal data is kept.

New personal data also has to be added to the data export (`ApiUserDataExport` in `user.yaml`), which users can download
in their profile as a complete copy of their data.

## Design

We use Bootstrap (`react-bootstrap`) and adapt it in two places, instead of overriding it in the components:

- `src/theme.scss` defines the colors and the two corner radii as CSS variables, and sets Bootstrap's variables from
  them. Use `--msw-radius-surface` for cards, modals and maps, and `--msw-radius-control` for buttons and inputs.
- `src/index.scss` styles the Bootstrap components. It is loaded once in `index.tsx`, after Bootstrap. Don't import it
  in other stylesheets.

Use these button variants: `msw` for the main action, `msw-outline` for a second important action, `msw-neutral` for
"Cancel" and "Close", `danger` for deleting and `link` for everything less important.

Lists of links and actions in modals, as in the profile and in "About", use the components in `src/menu/`.

White text on `--msw-blue` is hard to read. Use `--msw-on-blue` for text on blue, and `--msw-blue-text` for blue text.
