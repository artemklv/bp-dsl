package com.example.bpdsl

class AstExecutor {
    private val walker = AstWalker()

    fun executeStep(ast: BaseNode, path: NodePath, action: (ast: BaseNode) -> Unit) {
        val node = walker.findNodeByPath(ast, path)
        if (node != null) {
            action(node)
        }
    }
}