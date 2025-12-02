//package com.example.bpdsl
//
//// --- 2. Тип для пути (List<Int>) ---
//// Пустой список = Root. [0, 1] = Root -> child[0] -> child[1]
//typealias NodePath = List<Int>
//
//// --- 3. Executor ---
//class Executor {
//
//    /**
//     * Основной метод шага.
//     * @param root Корневой узел дерева.
//     * @param currentPath Путь к текущему узлу, который нужно обработать.
//     * @param action Асинхронная функция, которую нужно выполнить над узлом.
//     * @return Путь к СЛЕДУЮЩЕМУ узлу или null, если выполнение завершено.
//     */
//    fun executeStep(
//        root: BaseNode,
//        currentPath: NodePath,
//        action: (BaseNode) -> Unit
//    ): NodePath? {
//        // 1. Находим текущую ноду по пути
//        val currentNode = findNodeByPath(root, currentPath)
//            ?: throw IllegalArgumentException("Node not found at path: $currentPath")
//
//        // 2. Выполняем асинхронное действие (бизнес-логика)
//        action(currentNode)
//
//        // 3. Вычисляем путь к следующему шагу
//        return calculateNextPath(root, currentNode, currentPath)
//    }
//
//    // Вспомогательный метод: найти ноду по списку индексов
//    private fun findNodeByPath(root: BaseNode, path: NodePath): BaseNode? {
//        var current: BaseNode = root
//        for (index in path) {
//            if (current is ExpressionNode && index in current.children.indices) {
//                current = current.children[index]
//            } else {
//                return null // Некорректный путь
//            }
//        }
//        return current
//    }
//
//    // Вспомогательный метод: логика вычисления следующего шага (Pre-Order Traversal)
//    private fun calculateNextPath(root: BaseNode, currentNode: BaseNode, currentPath: NodePath): NodePath? {
//        // ПРАВИЛО 1: Если это ExpressionNode и есть дети -> идем вглубь (к первому ребенку)
//        if (currentNode is ExpressionNode && currentNode.children.isNotEmpty()) {
//            return currentPath + 0 // Добавляем индекс 0 в конец пути
//        }
//
//        // ПРАВИЛО 2: Если детей нет (или это LiteralNode) -> ищем следующего соседа (Sibling)
//        // Если соседа нет -> поднимаемся вверх (Backtrack) и ищем соседа родителя
//        var workingPath = currentPath
//
//        while (workingPath.isNotEmpty()) {
//            val childIndex = workingPath.last() // Индекс текущего узла у родителя
//            val parentPath = workingPath.dropLast(1) // Путь к родителю
//
//            // Находим родителя (если путь пустой, значит родитель - это root, но мы его обрабатываем отдельно)
//            // Но здесь parentPath указывает на реального родителя
//            val parentNode = findNodeByPath(root, parentPath) as? ExpressionNode
//                ?: break // Если родитель не найден или не Expression (странно), выходим
//
//            // Проверяем, есть ли у родителя следующий ребенок (childIndex + 1)
//            if (childIndex + 1 < parentNode.children.size) {
//                return parentPath + (childIndex + 1)
//            }
//
//            // Если соседей справа нет, поднимаемся еще выше
//            workingPath = parentPath
//        }
//
//        // Если мы поднялись до самого верха и не нашли путей -> обход завершен
//        return null
//    }
//}
