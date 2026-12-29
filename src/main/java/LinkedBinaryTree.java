public class LinkedBinaryTree<E> implements BinaryTree<E> {




    public LinkedBinaryTree(LinkedBinaryTree<E> tree) {

        Node.copy(tree.root());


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
