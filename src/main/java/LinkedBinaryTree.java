public class LinkedBinaryTree<E> implements BinaryTree<E> {

    private Node<E> root;
    private int size = 0;

    public LinkedBinaryTree() {
        this.root = null;
    }

    public LinkedBinaryTree(LinkedBinaryTree<E> left, E element, LinkedBinaryTree<E> right) {
        this.root = new Node<>(left.root, element, right.root);
    }

    public LinkedBinaryTree(LinkedBinaryTree<E> tree) {
        this.root = Node.copy(tree.root);
    }

    private static class Node<E> {
        Node<E> left;
        E element;
        Node<E> rightOrNext;
        int size;
        boolean isRightChild;


        Node(Node<E> left, E element, Node<E> right) {
            this.left = left;
            this.element = element;
            this.rightOrNext = right;
        }

        static <E> Node<E> copy(Node<E> node) {
            if (node == null) {
                return null;
            }

            if (node.isRightChild) {
                return new Node<>(copy(node.left), node.element, copy(node.rightOrNext));
            } else {
                return new Node<>(copy(node.left), node.element, null);
            }
        }
    }

    @Override
    public BinaryTree<E> left() {
        return null;
    }

    @Override
    public BinaryTree<E> right() {
        return null;
    }

    @Override
    public E root() {
        return this.root.element;
    }

    @Override
    public E setRoot(E element) {
        this.root.element = element;
        return this.root.element;
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public boolean isEmpty() {

        if (this.size == 0) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public BinaryTreeIterator<E> preOrderIterator() {
        return null;
    }

    @Override
    public BinaryTreeIterator<E> levelOrderIterator() {
        return null;
    }

    @Override
    public BinaryTreeIterator<E> inOrderIterator() {
        return null;
    }
}
