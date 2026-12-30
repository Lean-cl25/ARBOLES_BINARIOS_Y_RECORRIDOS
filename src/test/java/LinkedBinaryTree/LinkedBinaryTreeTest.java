package LinkedBinaryTree;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class LinkedBinaryTreeTest {

    // Tasca 1
    @Test
    void copyDoesNotShareNodes() {
        var empty = new LinkedBinaryTree<String>();
        var b = new LinkedBinaryTree<>(empty, "b", empty);
        var c = new LinkedBinaryTree<>(empty, "c", empty);
        var tree = new LinkedBinaryTree<>(b, "a", c);

        var copy = new LinkedBinaryTree<>(tree);
        copy.setRoot("x");
        copy.left().setRoot("y");
        copy.right().setRoot("z");

        assertEquals("a", tree.root());
        assertEquals("b", tree.left().root());
        assertEquals("c", tree.right().root());
    }

    @Test
    void copyIsEqualToOriginal() {
        var empty = new LinkedBinaryTree<String>();
        var b = new LinkedBinaryTree<>(empty, "b", empty);
        var tree = new LinkedBinaryTree<>(b, "a", empty);

        var copy = new LinkedBinaryTree<>(tree);

        assertEquals(tree, copy);
        assertEquals(2, copy.size());
    }

    @Test
    void copyOfEmptyTreeIsEmpty() {
        var copy = new LinkedBinaryTree<>(new LinkedBinaryTree<String>());

        assertTrue(copy.isEmpty());
        assertEquals(0, copy.size());
    }

    @Test
    void setRootOnEmptyTreeThrows() {
        var empty = new LinkedBinaryTree<String>();

        assertThrows(NoSuchElementException.class, () -> empty.setRoot("a"));
    }

    // Tasca 2

    private static LinkedBinaryTree<String> sampleTree() {
        var empty = new LinkedBinaryTree<String>();
        var d = new LinkedBinaryTree<>(empty, "d", empty);
        var e = new LinkedBinaryTree<>(empty, "e", empty);
        var f = new LinkedBinaryTree<>(empty, "f", empty);
        var b = new LinkedBinaryTree<>(d, "b", e);
        var c = new LinkedBinaryTree<>(empty, "c", f);
        return new LinkedBinaryTree<>(b, "a", c);
    }

    @Test
    void preOrderVisitsElementsInOrder() {
        var it = sampleTree().preOrderIterator();

        for (var expected : new String[]{"a", "b", "d", "e", "c", "f"}) {
            assertEquals(expected, it.next());
        }
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void preOrderOfEmptyTreeHasNoElements() {
        assertFalse(new LinkedBinaryTree<String>().preOrderIterator().hasNext());
    }

    @Test
    void preOrderSetReplacesLastReturned() {
        var tree = sampleTree();
        var it = tree.preOrderIterator();

        assertThrows(IllegalStateException.class, () -> it.set("x"));
        it.next();
        assertEquals("a", it.set("x"));
        assertEquals("x", tree.root());
    }

    @Test
    void preOrderRemoveIsNotSupported() {
        var it = sampleTree().preOrderIterator();
        it.next();

        assertThrows(UnsupportedOperationException.class, it::remove);
    }
}
