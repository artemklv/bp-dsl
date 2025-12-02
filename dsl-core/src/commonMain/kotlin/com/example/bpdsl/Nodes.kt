package com.example.bpdsl

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

typealias NodePath = List<Int>

// Visitor interface
@OptIn(ExperimentalJsExport::class)
@JsExport
interface NodeVisitor<T> {
    fun visitExpression(node: ExpressionNode): T
    fun visitLiteral(node: LiteralNode): T
}

@OptIn(ExperimentalJsExport::class) 
@JsExport 
interface BaseNode {
    fun <T> accept(visitor: NodeVisitor<T>): T
}

@OptIn(ExperimentalJsExport::class)
@JsExport
interface ExpressionNode : BaseNode {
    val children: Array<BaseNode>
}

@OptIn(ExperimentalJsExport::class)
@JsExport
interface LiteralNode : BaseNode {
    val value: LiteralValue
}

// Assuming LiteralValue is a wrapper or type alias.
// Since it wasn't fully defined, I'll create a simple data class for it.
@OptIn(ExperimentalJsExport::class) @JsExport data class LiteralValue(val content: String)

@OptIn(ExperimentalJsExport::class)
@JsExport
data class SimpleExpressionNode(override val children: Array<BaseNode>) : ExpressionNode {
    override fun <T> accept(visitor: NodeVisitor<T>): T {
        return visitor.visitExpression(this)
    }
}

@OptIn(ExperimentalJsExport::class)
@JsExport
data class SimpleLiteralNode(override val value: LiteralValue) : LiteralNode {
    override fun <T> accept(visitor: NodeVisitor<T>): T {
        return visitor.visitLiteral(this)
    }
}

// Example interpreter using the Visitor pattern
@OptIn(ExperimentalJsExport::class)
@JsExport
class StringInterpreter : NodeVisitor<String> {
    override fun visitExpression(node: ExpressionNode): String {
        val childResults = node.children.map { it.accept(this) }
        return "(${childResults.joinToString(" ")})"
    }

    override fun visitLiteral(node: LiteralNode): String {
        return node.value.content
    }
}

// Example evaluator for numeric expressions
@OptIn(ExperimentalJsExport::class)
@JsExport
class NumericEvaluator : NodeVisitor<Double> {
    override fun visitExpression(node: ExpressionNode): Double {
        // Example: sum all child values
        return node.children.sumOf { it.accept(this) }
    }

    override fun visitLiteral(node: LiteralNode): Double {
        return node.value.content.toDoubleOrNull() ?: 0.0
    }
}
