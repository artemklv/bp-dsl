//package com.example.bpdsl
//
//class TreeWalker {
//
//    /**
//     * Прямой обход (Pre-order):
//     * 1. Обрабатываем текущий узел.
//     * 2. Если узел является ExpressionNode, рекурсивно обходим детей.
//     */
//    fun preOrderTraversal(node: BaseNode, action: (BaseNode) -> Unit) {
//        // 1. Visit (Действие над узлом)
//        action(node)
//
//        // 2. Traverse Children (Если это ветвь)
//        if (node is ExpressionNode) {
//            node.children.forEach { child ->
//                preOrderTraversal(child, action)
//            }
//        }
//        // Если это LiteralNode (или другой BaseNode), детей нет -> рекурсия останавливается
//    }
//
//    /**
//     * Обратный обход (Post-order):
//     * 1. Если узел является ExpressionNode, рекурсивно обходим детей.
//     * 2. Обрабатываем текущий узел.
//     */
//    fun postOrderTraversal(node: BaseNode, action: (BaseNode) -> Unit) {
//        // 1. Traverse Children (Сначала углубляемся)
//        if (node is ExpressionNode) {
//            node.children.forEach { child ->
//                postOrderTraversal(child, action)
//            }
//        }
//
//        // 2. Visit (Действие над узлом после обработки всех потомков)
//        action(node)
//    }
//}