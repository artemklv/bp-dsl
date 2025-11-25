# Plan for create structure of the project

project should contain 3 subprojects:

1. **lsp-server** - stack Kotlin, Spring boot
2. **ui-editor** - stack React, Typescript, Vite
3. **dsl-core** - stack Kotlin mutiplatform, common library shares code and types between lsp-server and ui-editor

Initial project should contain:

- In dsl-core should contain and export such intefaces and class which base method for working with graph of such interfaces
```kotlin

interface BaseNode {}

interface ExpressionNode: BaseNode {
    val children: Array<BaseNode>;
}

interface LiteralNode: BaseNode {
    val value: LiteralValue
}

```

- **lsp-server** should implement endpoints which allow to work with this graph though api. No database needed. just mock store.

- **ui-editor** should import it library and diplay it tree graph fetched though endpoint from lsp server

