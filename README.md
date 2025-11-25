# BP DSL Project

This project consists of 3 subprojects:

1.  **dsl-core**: Kotlin Multiplatform library sharing code and types.
2.  **lsp-server**: Spring Boot server (Kotlin) serving the graph.
3.  **ui-editor**: React (TypeScript) application displaying the graph.

## Prerequisites

- Java 21
- Node.js & npm

## Features

- **Graph Visualization**: Displays the node graph fetched from the server.
- **Graph Editing**:
    - Edit literal values.
    - Add new Literal or Expression nodes.
    - Remove nodes.
- **Persistence**: Save changes back to the server (in-memory store).

## Running the Server

```bash
./gradlew :lsp-server:bootRun
```

The server will start at `http://localhost:8080`.

## Running the UI Editor

```bash
cd ui-editor
npm install
npm run dev
```

The UI will be available at `http://localhost:5173`.

## Notes

- The `dsl-core` library is used directly by `lsp-server`.
- For `ui-editor` to use `dsl-core`, you would typically publish the JS artifact or link it. Currently, the types are mirrored in `ui-editor/src/App.tsx` for simplicity.
