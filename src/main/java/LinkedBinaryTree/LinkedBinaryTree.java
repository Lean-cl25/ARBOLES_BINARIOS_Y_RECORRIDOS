package LinkedBinaryTree;

import java.util.NoSuchElementException;
import java.util.Objects;

import java.util.ArrayDeque;
import java.util.Deque;

public class LinkedBinaryTree<E> implements BinaryTree<E> {

    private final Node<E> root;

    public LinkedBinaryTree() {                      // árbol vacío
        this.root = null;
    }

    public LinkedBinaryTree(LinkedBinaryTree<E> left, E element,
                            LinkedBinaryTree<E> right) {
        this.root = new Node<>(left.root, element, right.root);
    }

    public LinkedBinaryTree(LinkedBinaryTree<E> tree) {   // Tasca 1
        this.root = Node.copy(tree.root);
    }

    private LinkedBinaryTree(Node<E> root) {         // para left() y right()
        this.root = root;
    }

    private static class Node<E> {
        private final Node<E> left;
        private E element;              // no es final: setRoot lo cambia
        private final Node<E> right;
        private final int size;

        Node(Node<E> left, E element, Node<E> right) {
            this.left = left;
            this.element = element;
            this.right = right;
            this.size = 1 + size(left) + size(right);
        }

        static int size(Node<?> node) {
            return node == null ? 0 : node.size;
        }

        Node<E> right() {
            return right;
        }

        static <E> Node<E> copy(Node<E> node) {
            if (node == null) {
                return null;
            }
            return new Node<>(copy(node.left), node.element, copy(node.right()));
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Node<?> other)) return false;
            return Objects.equals(left, other.left)
                    && Objects.equals(element, other.element)
                    && Objects.equals(right(), other.right());
        }

        @Override
        public int hashCode() {
            return Objects.hash(left, element, right());
        }
    }

    private Node<E> checkedRoot() {
        if (root == null) {
            throw new NoSuchElementException("Empty tree");
        }
        return root;
    }

    @Override public BinaryTree<E> left()  { return new LinkedBinaryTree<>(checkedRoot().left); }
    @Override public BinaryTree<E> right() { return new LinkedBinaryTree<>(checkedRoot().right()); }
    @Override public E root()              { return checkedRoot().element; }
    @Override public int size()            { return Node.size(root); }
    @Override public boolean isEmpty()     { return root == null; }

    @Override
    public E setRoot(E element) {
        Node<E> node = checkedRoot();
        E old = node.element;
        node.element = element;
        return old;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LinkedBinaryTree<?> other)) return false;
        return Objects.equals(root, other.root);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(root);
    }

    @Override
    public BinaryTreeIterator<E> preOrderIterator() {
        return new PreOrderIterator();
    }

    private class PreOrderIterator implements BinaryTreeIterator<E> {
        private final Deque<Node<E>> stack = new ArrayDeque<>();
        private Node<E> lastReturned;

        PreOrderIterator() {
            if (root != null) {
                stack.push(root);
            }
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public E next() {
            Node<E> node = stack.pop();   // lanza NoSuchElementException si está vacía
            if (node.right() != null) {
                stack.push(node.right());
            }
            if (node.left != null) {
                stack.push(node.left);
            }
            lastReturned = node;
            return node.element;
        }

        @Override
        public E set(E element) {
            if (lastReturned == null) {
                throw new IllegalStateException("next() has not been called");
            }
            E old = lastReturned.element;
            lastReturned.element = element;
            return old;
        }
    }

    @Override
    public BinaryTreeIterator<E> levelOrderIterator() {
        throw new UnsupportedOperationException("Tasca 3");
    }

    @Override
    public BinaryTreeIterator<E> inOrderIterator() {
        throw new UnsupportedOperationException("Tasca 5");
    }
}
