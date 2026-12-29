public class LinkedBinaryTree<E> implements BinaryTree<E> {

    private Node<E> root;

    public LinkedBinaryTree(LinkedBinaryTree<E> tree) {
        this.root = Node.copy(tree.root);
    }

    private static class Node<E> {
        private final Node<E> left;
        private E element;   // no final: setRoot y set lo cambian
        private final Node<E> right;
        //private final int size;
        //boolean isRightChild;


        Node(Node<E> left, E element, Node<E> right) {
            this.left = left;
            this.element = element;
            this.right = right;
            //this.size = 1 + size(left) + size(right);
        }

        static <E> Node<E> copy(Node<E> node) {
            if (node == null) {
                return null;
            }
            return new Node<>(copy(node.left), node.element, copy(node.right));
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
        return null;
    }

    @Override
    public E setRoot(E element) {
        return null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return false;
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
