package com.example.bpdsl

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AstWalkerTest {

    private val walker = AstWalker()

    /**
     * Helper to create a simple literal node.
     */
    private fun literal(value: String): SimpleLiteralNode {
        return SimpleLiteralNode(LiteralValue(value))
    }

    /**
     * Helper to create an expression node with children.
     */
    private fun expr(vararg children: BaseNode): SimpleExpressionNode {
        return SimpleExpressionNode(arrayOf(*children))
    }

    @Test
    fun `findNodeByPath returns root when path is empty`() {
        val root = literal("root")
        val result = walker.findNodeByPath(root, emptyList())
        assertEquals(root, result)
    }

    @Test
    fun `findNodeByPath returns first child with path 0`() {
        val child0 = literal("child0")
        val child1 = literal("child1")
        val root = expr(child0, child1)

        val result = walker.findNodeByPath(root, listOf(0))
        assertEquals(child0, result)
    }

    @Test
    fun `findNodeByPath returns second child with path 1`() {
        val child0 = literal("child0")
        val child1 = literal("child1")
        val root = expr(child0, child1)

        val result = walker.findNodeByPath(root, listOf(1))
        assertEquals(child1, result)
    }

    @Test
    fun `findNodeByPath navigates nested expressions`() {
        // Tree structure:
        // root
        //   ├─ expr0
        //   │   ├─ literal "a"
        //   │   └─ literal "b"
        //   └─ expr1
        //       └─ literal "c"
        val literalA = literal("a")
        val literalB = literal("b")
        val expr0 = expr(literalA, literalB)
        val literalC = literal("c")
        val expr1 = expr(literalC)
        val root = expr(expr0, expr1)

        // Path [0] should return expr0
        assertEquals(expr0, walker.findNodeByPath(root, listOf(0)))

        // Path [0, 0] should return literalA
        assertEquals(literalA, walker.findNodeByPath(root, listOf(0, 0)))

        // Path [0, 1] should return literalB
        assertEquals(literalB, walker.findNodeByPath(root, listOf(0, 1)))

        // Path [1] should return expr1
        assertEquals(expr1, walker.findNodeByPath(root, listOf(1)))

        // Path [1, 0] should return literalC
        assertEquals(literalC, walker.findNodeByPath(root, listOf(1, 0)))
    }

    @Test
    fun `findNodeByPath returns null for out of bounds index`() {
        val child = literal("child")
        val root = expr(child)

        // Index 1 is out of bounds (only has child at index 0)
        assertNull(walker.findNodeByPath(root, listOf(1)))

        // Negative index should also return null
        assertNull(walker.findNodeByPath(root, listOf(-1)))
    }

    @Test
    fun `findNodeByPath returns null when trying to access child of literal node`() {
        val root = literal("leaf")

        // Literals don't have children, so any path beyond empty should fail
        assertNull(walker.findNodeByPath(root, listOf(0)))
    }

    @Test
    fun `findNodeByPath returns null for invalid path in nested structure`() {
        val literalA = literal("a")
        val expr0 = expr(literalA)
        val root = expr(expr0)

        // Path [0, 0] is valid (returns literalA)
        assertEquals(literalA, walker.findNodeByPath(root, listOf(0, 0)))

        // Path [0, 1] is invalid (expr0 only has one child)
        assertNull(walker.findNodeByPath(root, listOf(0, 1)))

        // Path [0, 0, 0] is invalid (literalA has no children)
        assertNull(walker.findNodeByPath(root, listOf(0, 0, 0)))
    }

    @Test
    fun `findNodeByPath handles deeply nested structure`() {
        // Deep nesting: root -> expr1 -> expr2 -> expr3 -> literal
        val leaf = literal("deep")
        val expr3 = expr(leaf)
        val expr2 = expr(expr3)
        val expr1 = expr(expr2)
        val root = expr(expr1)

        assertEquals(expr1, walker.findNodeByPath(root, listOf(0)))
        assertEquals(expr2, walker.findNodeByPath(root, listOf(0, 0)))
        assertEquals(expr3, walker.findNodeByPath(root, listOf(0, 0, 0)))
        assertEquals(leaf, walker.findNodeByPath(root, listOf(0, 0, 0, 0)))

        // One step too deep should return null
        assertNull(walker.findNodeByPath(root, listOf(0, 0, 0, 0, 0)))
    }

    @Test
    fun `findNodeByPath handles expression with multiple levels and siblings`() {
        // Complex tree:
        //        root
        //       /    \
        //     expr0  expr1
        //     /  \     |
        //    a    b    c
        val a = literal("a")
        val b = literal("b")
        val c = literal("c")
        val expr0 = expr(a, b)
        val expr1 = expr(c)
        val root = expr(expr0, expr1)

        assertEquals(root, walker.findNodeByPath(root, emptyList()))
        assertEquals(expr0, walker.findNodeByPath(root, listOf(0)))
        assertEquals(a, walker.findNodeByPath(root, listOf(0, 0)))
        assertEquals(b, walker.findNodeByPath(root, listOf(0, 1)))
        assertEquals(expr1, walker.findNodeByPath(root, listOf(1)))
        assertEquals(c, walker.findNodeByPath(root, listOf(1, 0)))

        // Invalid paths
        assertNull(walker.findNodeByPath(root, listOf(2))) // no third child at root
        assertNull(walker.findNodeByPath(root, listOf(0, 2))) // expr0 only has 2 children
        assertNull(walker.findNodeByPath(root, listOf(1, 1))) // expr1 only has 1 child
    }

    @Test
    fun `findNodeByPath handles empty expression node`() {
        val emptyExpr = expr() // Expression with no children
        val root = expr(emptyExpr)

        assertEquals(emptyExpr, walker.findNodeByPath(root, listOf(0)))
        assertNull(walker.findNodeByPath(root, listOf(0, 0))) // Can't access children of empty expr
    }

    // ========== Tests for findNextStepPostOrder ==========

    @Test
    fun `findNextStepPostOrder returns empty list for empty path`() {
        val root = literal("root")
        val result = walker.findNextStepPostOrder(root, emptyList())
        assertEquals(emptyList(), result)
    }

    @Test
    fun `findNextStepPostOrder returns parent path for last child`() {
        // Tree: root(child0, child1)
        val child0 = literal("child0")
        val child1 = literal("child1")
        val root = expr(child0, child1)

        // From child1 (last child), next should be root (parent path is empty)
        val result = walker.findNextStepPostOrder(root, listOf(1))
        assertEquals(emptyList(), result)
    }

    @Test
    fun `findNextStepPostOrder moves to next sibling for non-last child`() {
        // Tree: root(literal0, literal1, literal2)
        val literal0 = literal("0")
        val literal1 = literal("1")
        val literal2 = literal("2")
        val root = expr(literal0, literal1, literal2)

        // From literal0 (index 0), next should be literal1 (index 1)
        val result = walker.findNextStepPostOrder(root, listOf(0))
        assertEquals(listOf(1), result)

        // From literal1 (index 1), next should be literal2 (index 2)
        val result2 = walker.findNextStepPostOrder(root, listOf(1))
        assertEquals(listOf(2), result2)
    }

    @Test
    fun `findNextStepPostOrder descends to leftmost leaf of next sibling`() {
        // Tree structure:
        //        root
        //       /    \
        //     lit0   expr1
        //             / \
        //           a   b
        val lit0 = literal("0")
        val a = literal("a")
        val b = literal("b")
        val expr1 = expr(a, b)
        val root = expr(lit0, expr1)

        // From lit0 (index 0), next sibling is expr1 at [1]
        // But we need to descend to leftmost leaf, which is 'a' at [1, 0]
        val result = walker.findNextStepPostOrder(root, listOf(0))
        assertEquals(listOf(1, 0), result)
    }

    @Test
    fun `findNextStepPostOrder handles deeply nested next sibling`() {
        // Tree structure:
        //          root
        //         /    \
        //       lit0   expr1
        //               |
        //              expr2
        //               |
        //              leaf
        val lit0 = literal("0")
        val leaf = literal("leaf")
        val expr2 = expr(leaf)
        val expr1 = expr(expr2)
        val root = expr(lit0, expr1)

        // From lit0 [0], next sibling is expr1 [1]
        // Descend to leftmost leaf: [1] -> [1, 0] -> [1, 0, 0]
        val result = walker.findNextStepPostOrder(root, listOf(0))
        assertEquals(listOf(1, 0, 0), result)
    }

    @Test
    fun `findNextStepPostOrder post-order traversal of simple tree`() {
        // Tree: root(a, b, c)
        // Post-order: a -> b -> c -> root
        val a = literal("a")
        val b = literal("b")
        val c = literal("c")
        val root = expr(a, b, c)

        // From a [0], next is b [1]
        assertEquals(listOf(1), walker.findNextStepPostOrder(root, listOf(0)))

        // From b [1], next is c [2]
        assertEquals(listOf(2), walker.findNextStepPostOrder(root, listOf(1)))

        // From c [2], next is root []
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(2)))

        // From root [], next is empty (end of traversal)
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, emptyList()))
    }

    @Test
    fun `findNextStepPostOrder post-order traversal of nested tree`() {
        // Tree structure:
        //        root
        //       /    \
        //     expr0  d
        //     /  \
        //    a    b
        // Post-order: a -> b -> expr0 -> d -> root
        val a = literal("a")
        val b = literal("b")
        val expr0 = expr(a, b)
        val d = literal("d")
        val root = expr(expr0, d)

        // From a [0, 0], next is b [0, 1]
        assertEquals(listOf(0, 1), walker.findNextStepPostOrder(root, listOf(0, 0)))

        // From b [0, 1] (last child of expr0), next is expr0 [0]
        assertEquals(listOf(0), walker.findNextStepPostOrder(root, listOf(0, 1)))

        // From expr0 [0], next sibling is d [1]
        assertEquals(listOf(1), walker.findNextStepPostOrder(root, listOf(0)))

        // From d [1] (last child of root), next is root []
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(1)))
    }

    @Test
    fun `findNextStepPostOrder handles complex nested tree`() {
        // Tree structure:
        //          root
        //         /    \
        //      expr0   expr1
        //      /  \     / \
        //     a    b   c   d
        // Post-order: a -> b -> expr0 -> c -> d -> expr1 -> root
        val a = literal("a")
        val b = literal("b")
        val expr0 = expr(a, b)
        val c = literal("c")
        val d = literal("d")
        val expr1 = expr(c, d)
        val root = expr(expr0, expr1)

        // From a [0, 0], next is b [0, 1]
        assertEquals(listOf(0, 1), walker.findNextStepPostOrder(root, listOf(0, 0)))

        // From b [0, 1], next is expr0 [0]
        assertEquals(listOf(0), walker.findNextStepPostOrder(root, listOf(0, 1)))

        // From expr0 [0], next sibling is expr1, but descend to leftmost: c [1, 0]
        assertEquals(listOf(1, 0), walker.findNextStepPostOrder(root, listOf(0)))

        // From c [1, 0], next is d [1, 1]
        assertEquals(listOf(1, 1), walker.findNextStepPostOrder(root, listOf(1, 0)))

        // From d [1, 1], next is expr1 [1]
        assertEquals(listOf(1), walker.findNextStepPostOrder(root, listOf(1, 1)))

        // From expr1 [1], next is root []
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(1)))
    }

    @Test
    fun `findNextStepPostOrder returns empty for invalid path`() {
        val root = expr(literal("a"))

        // Invalid index (out of bounds)
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(5)))

        // Negative index
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(-1)))
    }

    @Test
    fun `findNextStepPostOrder handles single literal root`() {
        val root = literal("root")

        // From root [] (which is a literal, not an expression), next should be empty
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, emptyList()))
    }

    @Test
    fun `findNextStepPostOrder handles expression with single child`() {
        // Tree: root(only_child)
        val child = literal("child")
        val root = expr(child)

        // From child [0] (last and only child), next is parent []
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(0)))
    }

    @Test
    fun `findNextStepPostOrder handles empty expression as sibling`() {
        // Tree: root(lit, emptyExpr)
        val lit = literal("lit")
        val emptyExpr = expr() // No children
        val root = expr(lit, emptyExpr)

        // From lit [0], next sibling is emptyExpr [1]
        // Since emptyExpr has no children, we don't descend further
        assertEquals(listOf(1), walker.findNextStepPostOrder(root, listOf(0)))

        // From emptyExpr [1], next is root []
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(1)))
    }

    @Test
    fun `findNextStepPostOrder handles three-level nesting with multiple siblings`() {
        // Tree structure:
        //            root
        //           /    \
        //        expr0   expr1
        //        /  \      |
        //       a  expr2   d
        //           |
        //           c
        // Post-order: a -> c -> expr2 -> expr0 -> d -> expr1 -> root
        val a = literal("a")
        val c = literal("c")
        val expr2 = expr(c)
        val expr0 = expr(a, expr2)
        val d = literal("d")
        val expr1 = expr(d)
        val root = expr(expr0, expr1)

        // From a [0, 0], next sibling is expr2, descend to c [0, 1, 0]
        assertEquals(listOf(0, 1, 0), walker.findNextStepPostOrder(root, listOf(0, 0)))

        // From c [0, 1, 0], next is expr2 [0, 1]
        assertEquals(listOf(0, 1), walker.findNextStepPostOrder(root, listOf(0, 1, 0)))

        // From expr2 [0, 1], next is expr0 [0]
        assertEquals(listOf(0), walker.findNextStepPostOrder(root, listOf(0, 1)))

        // From expr0 [0], next sibling is expr1, descend to d [1, 0]
        assertEquals(listOf(1, 0), walker.findNextStepPostOrder(root, listOf(0)))

        // From d [1, 0], next is expr1 [1]
        assertEquals(listOf(1), walker.findNextStepPostOrder(root, listOf(1, 0)))

        // From expr1 [1], next is root []
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(1)))
    }

    @Test
    fun `findNextStepPostOrder returns empty when parent is not found`() {
        val root = literal("root")
        
        // Path [0] is invalid for a literal node - parent path is [] (root itself)
        // Since root is a literal (not ExpressionNode), it should return parentPath []
        assertEquals(emptyList(), walker.findNextStepPostOrder(root, listOf(0)))
    }

    @Test
    fun `findNextStepPostOrder handles path to non-existent parent`() {
        val root = expr(literal("a"))
        
        // Path [0, 0] is invalid (literal "a" has no children)
        // The parent path [0] points to literal "a", which exists
        // But since "a" is a literal (not ExpressionNode), it returns parentPath [0]
        assertEquals(listOf(0), walker.findNextStepPostOrder(root, listOf(0, 0)))
    }
}
