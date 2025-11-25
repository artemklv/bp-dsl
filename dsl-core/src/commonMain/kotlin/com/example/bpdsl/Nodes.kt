package com.example.bpdsl

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@OptIn(ExperimentalJsExport::class)
@JsExport
interface BaseNode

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
@OptIn(ExperimentalJsExport::class)
@JsExport
data class LiteralValue(val content: String)

@OptIn(ExperimentalJsExport::class)
@JsExport
data class SimpleExpressionNode(
    override val children: Array<BaseNode>
) : ExpressionNode

@OptIn(ExperimentalJsExport::class)
@JsExport
data class SimpleLiteralNode(
    override val value: LiteralValue
) : LiteralNode
