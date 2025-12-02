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
}
