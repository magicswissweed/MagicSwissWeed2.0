# Backend - From request to Database

You need the mermaid-plugin to see the graphs...

## Structure

```mermaid
---
title: Usual Flow of incoming request all the way to the database.
---
flowchart TD
    Request((Incoming Request)) --> Controller
    Controller(<...>ApiController) -- injects and uses --> ApiService
    ApiService(<...>ApiService) -- injects and uses --> Dao
    Dao(<...>Dao) -->|using SQL - with jooq| D((Database))
    AreaYaml[<...>.yaml - endpoints and schemas of an area] -. is referenced by .-> MswApiYaml
    MswApiYaml[mswApi.yaml] -. generates .-> GeneratedApi
    GeneratedApi[<...>Api - generated class] -. is implemented by .-> Controller
    Repository(<...>Repository) -. implements .-> Dao
```

## Where the API is defined

The API is defined in `src/main/resources/api/`:

- `mswApi.yaml` is the entry point for the generator. It lists all paths and references their definition by a short name,
  e.g. `forecast.yaml#/forecast`.
- Each area (tag) has its own file with its endpoints and schemas: `spots.yaml`, `sample.yaml` (last few days),
  `forecast.yaml`, `historical.yaml`, `user.yaml`, `stations.yaml` and `notifications.yaml`.
- `shared.yaml` contains the schemas used by at least two areas. A schema used by only one area belongs in the file of
  that area.

Rules, because of how the generator resolves references:

- Every new path needs an entry in `mswApi.yaml`, otherwise it is not generated.
- Never reference `mswApi.yaml` from another file. The generator would create duplicates like `ApiSample1`.
- Objects used as query parameters need an explicit `style: form` and `explode: true` (see `stationId` in
  `forecast.yaml`). Otherwise, the generated frontend code sends them differently.
- The generator only reports misspelled keywords (e.g. `requird`) in `mswApi.yaml`, not in the other files. Check the diff
  of the generated code after every change.

## How to change an existing API

1. Make changes in the file of the area (see above)
2. generate backend- and frontend-API
    - using the following gradle tasks:
        - for frontend: `openApiGenerateReact`
        - for backend: `openApiGenerateSpring`
    - Note: Always generate both, otherwise they won't fit together.
3. Check in the generated code and implement your feature :)
4. Deploy backend and frontend together, otherwise the APIs won't fit together.
