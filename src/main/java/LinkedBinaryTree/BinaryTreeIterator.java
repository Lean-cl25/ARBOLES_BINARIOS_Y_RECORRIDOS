package LinkedBinaryTree;

import java.util.Iterator;

public interface BinaryTreeIterator<E> extends Iterator<E> {
    E set(E element);
}
