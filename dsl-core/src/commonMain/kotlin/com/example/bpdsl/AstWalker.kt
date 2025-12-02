package com.example.bpdsl

/**
 * Stateless utility for navigating and traversing the BP DSL AST.
 *
 * Responsibilities:
 * - Resolve a node by an index path (`NodePath`) starting at the root.
 * - Compute the next path in a post-order traversal.
 *
 * This class performs no mutations and is safe to reuse across threads.
 * Typical operations run in O(depth) relative to the given path.
 */
class AstWalker {

    /**
     * Resolves and returns the node located at the given `path` starting from the AST root `ast`.
     *
     * The `path` is a sequence of child indexes traversed from left to right. At each step the
     * current node must be an `ExpressionNode` and the index must be within its children range.
     * If a step is invalid (non‑`ExpressionNode` or out‑of‑bounds index), this returns `null`.
     *
     * Runs in O(path.size) time and performs no mutations.
     *
     * @param ast the root node to start from.
     * @param path the sequence of child indexes from the root to the target node.
     * @return the node at the specified path, or `null` if the path is invalid.
     */
    fun findNodeByPath(ast: BaseNode, path: NodePath): BaseNode? {
        var current: BaseNode = ast
        for (index in path) {
            if (current is ExpressionNode && index in current.children.indices) {
                current = current.children[index]
            } else {
                return null
            }
        }

        return current
    }


    /**
     * Computes the next path in a post-order traversal from the given `path`.
     *
     * Rules:
     * - If the current node has a right sibling, returns the path to that sibling's leftmost descendant.
     * - Otherwise, returns the parent path (the next node visited after finishing the current subtree).
     * - Returns an empty path for invalid input or when no next node exists.
     *
     * @param ast the root of the AST.
     * @param path the current node path from `ast`.
     * @return the next node path in post-order traversal, parent path, or empty if none.
     */
    fun findNextStepPostOrder(ast: BaseNode, path: NodePath): NodePath {
        if (path.isEmpty()) return emptyList()

        val parentPath = path.dropLast(1)
        val parent = findNodeByPath(ast, parentPath) ?: return emptyList()
        if (parent !is ExpressionNode) return parentPath

        val idx = path.lastOrNull() ?: return emptyList()
        if (idx < 0 || idx >= parent.children.size) return emptyList()

        // If there is a right sibling, go to that sibling and then descend to its leftmost leaf.
        if (idx < parent.children.size - 1) {
            val nextPath = parentPath.toMutableList().apply { add(idx + 1) }
            var node = findNodeByPath(ast, nextPath) ?: return emptyList()
            while (node is ExpressionNode && node.children.isNotEmpty()) {
                nextPath.add(0)
                node = findNodeByPath(ast, nextPath) ?: break
            }
            return nextPath
        }

        // No right sibling -> next is the parent.
        return parentPath
    }
}