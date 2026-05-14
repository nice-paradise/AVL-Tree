package org.example;

public class AVLTree {

    private Node root;          // корень дерева
    private int operations;     // счётчик операций для текущего действия

    /**
     * Возвращает количество операций, выполненных при последнем
     * добавлении, поиске или удалении.
     */
    public int getOperations() {
        return operations;
    }

    public void insert(int data) { // вставка
        operations = 0;                  // сброс перед операцией
        root = insert(root, data);
    }

    private Node insert(Node node, int data) {
        operations++;                    // считаем заход в метод

        // нашли пустое место — создаём новый узел
        if (node == null) {
            return new Node(data);
        }

        // идём в левое или правое поддерево
        if (data < node.data) {
            node.left = insert(node.left, data);
        } else if (data > node.data) {
            node.right = insert(node.right, data);
        } else {
            return node;
        }

        updateHeight(node); // обновляем высоту узла

        return balance(node); // балансируем узел (если понадобится)
    }

    // поиск элемента
    public boolean search(int data) {
        operations = 0;
        return search(root, data);
    }


    private boolean search(Node node, int data) {
        operations++;                    // считаем проверку узла

        if (node == null) {
            return false;
        }
        if (data == node.data) {
            return true;
        }
        if (data < node.data) {
            return search(node.left, data);
        } else {
            return search(node.right, data);
        }
    }

    // удаление
    public boolean delete(int data) {
        operations = 0;
        boolean[] deleted = {false};     // массив, чтобы передавать флаг по ссылке
        root = delete(root, data, deleted);
        return deleted[0];
    }


    private Node delete(Node node, int data, boolean[] deleted) {
        operations++;

        if (node == null) {
            return null;
        }

        // Ищем удаляемый узел
        if (data < node.data) {
            node.left = delete(node.left, data, deleted);
        } else if (data > node.data) {
            node.right = delete(node.right, data, deleted);
        } else {
            deleted[0] = true;

            // Случай 1 и 2: один потомок или ни одного
            if (node.left == null) {
                return node.right;       // правый потомок(или null) занимает место узла
            }
            if (node.right == null) {
                return node.left;        // левый потомок занимает место узла
            }

            // Случай 3: два потомка
            // Находим максимальный элемент в левом поддереве
            node.data = max(node.left);
            // Удаляем этот максимальный элемент из левого поддерева
            node.left = delete(node.left, node.data, new boolean[1]);
        }

        // Обновляем высоту и балансируем
        updateHeight(node);
        return balance(node);
    }

    // максимум в поддереве
    private int max(Node node) {
        while (node.right != null) {
            node = node.right;
        }
        return node.data;
    }

    // высота узла
    private int height(Node node) {
        return node != null ? node.height : 0;
    }

    // обновляет высотку узла после добавления потомков
    private void updateHeight(Node node) {
        operations++;
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    // вычисляет баланс-фактор узла
    private int balanceFactor(Node node) {
        operations++;
        if (node == null) return 0;
        return height(node.left) - height(node.right);
    }

    /**
     * Проверяет баланс узла и вызывает нужный поворот
     * 4 случая дисбаланса:
     *   LL — левый потомок + левый внук перевешивают - rotateLL(правый поворот)
     *   LR — левый потомок + правый внук перевешивают - rotateLR(левый + правый)
     *   RR — правый потомок + правый внук перевешивают - rotateRR(левый поворот)
     *   RL — правый потомок + левый внук перевешивают - rotateRL(правый + левый)
     */
    private Node balance(Node node) {
        operations++;
        int bf = balanceFactor(node);

        // Левое поддерево тяжелее: LL или LR
        if (bf > 1) {
            if (balanceFactor(node.left) < 0) {
                return rotateLR(node);    // LR случай
            } else {
                return rotateLL(node);    // LL случай
            }
        }

        // Правое поддерево тяжелее: RR или RL
        if (bf < -1) {
            if (balanceFactor(node.right) > 0) {
                return rotateRL(node);    // RL случай
            } else {
                return rotateRR(node);    // RR случай
            }
        }

        return node;  // узел сбалансирован
    }


    // LL-поворот (правый поворот).
    private Node rotateLL(Node y) {
        operations++;

        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        updateHeight(y);
        updateHeight(x);

        return x;
    }


    //RR-поворот (левый поворот).
    private Node rotateRR(Node x) {
        operations++;

        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    // LR-поворот (левый + правый).
    private Node rotateLR(Node z) {
        operations++;

        // Сначала левый поворот для левого потомка (y -> x)
        z.left = rotateRR(z.left);
        // Потом правый поворот для самого узла (z -> x)
        return rotateLL(z);
    }

    //RL-поворот (правый + левый).

    private Node rotateRL(Node x) {
        operations++;

        // Сначала правый поворот для правого потомка (z -> y)
        x.right = rotateLL(x.right);
        // Потом левый поворот для самого узла (x -> y)
        return rotateRR(x);
    }
}