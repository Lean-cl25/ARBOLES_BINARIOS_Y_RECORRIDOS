package LinkedBinaryTree;

public interface BinaryTree<E> {
    BinaryTree<E> left();

    BinaryTree<E> right();

    E root();

    E setRoot(E element);

    int size();

    boolean isEmpty();

    BinaryTreeIterator<E> preOrderIterator();

    BinaryTreeIterator<E> levelOrderIterator();

    BinaryTreeIterator<E> inOrderIterator();
}