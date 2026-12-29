import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.function.Function;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class LinkedBinaryTreeTest {

    // ---------- Construcció d'arbres ----------
    // Si els vostres constructors són diferents, només cal canviar aquests mètodes.

    private static <E> LinkedBinaryTree<E> empty() {
        return new LinkedBinaryTree<>();
    }


    private static <E> LinkedBinaryTree<E> node(
            LinkedBinaryTree<E> left, E element, LinkedBinaryTree<E> right) {
        return new LinkedBinaryTree<>(left, element, right);
    }

    private static <E> LinkedBinaryTree<E> leaf(E element) {
        return node(empty(), element, empty());
    }

    // Arbre de l'enunciat (inordre: 2 4 1 5 3)
    //        1
    //      /   \
    //     2     3
    //      \   /
    //       4 5
    private static LinkedBinaryTree<Integer> sample() {
        return node(
                node(empty(), 2, leaf(4)),
                1,
                node(leaf(5), 3, empty()));
    }

    // Arbre ple de 7 nodes
    private static LinkedBinaryTree<Integer> full() {
        return node(
                node(leaf(4), 2, leaf(5)),
                1,
                node(leaf(6), 3, leaf(7)));
    }

    // ---------- Utilitats ----------

    private static <E> List<E> drain(BinaryTreeIterator<E> it) {
        var result = new ArrayList<E>();
        while (it.hasNext()) {
            result.add(it.next());
            assertTrue(result.size() <= 1000, "L'iterador no acaba");
        }
        return result;
    }

    private static <E> List<E> preOrder(BinaryTree<E> t) {
        return drain(t.preOrderIterator());
    }

    private static <E> List<E> levelOrder(BinaryTree<E> t) {
        return drain(t.levelOrderIterator());
    }

    private static <E> List<E> inOrder(BinaryTree<E> t) {
        return drain(t.inOrderIterator());
    }

    // ---------- Operacions bàsiques ----------

    @Nested
    class BasicOperations {

        @Test
        void emptyTree() {
            LinkedBinaryTree<String> t = empty();
            assertTrue(t.isEmpty());
            assertEquals(0, t.size());
            assertThrows(NoSuchElementException.class, t::root);
            assertThrows(NoSuchElementException.class, () -> t.setRoot("a"));
        }

        @Test
        void leafTree() {
            var t = leaf("a");
            assertFalse(t.isEmpty());
            assertEquals(1, t.size());
            assertEquals("a", t.root());
            assertTrue(t.left().isEmpty());
            assertTrue(t.right().isEmpty());
        }

        @Test
        void structureAndSizes() {
            var t = sample();
            assertEquals(5, t.size());
            assertEquals(2, t.left().size());
            assertEquals(2, t.right().size());
            assertEquals(2, t.left().root());
            assertTrue(t.left().left().isEmpty());
            assertEquals(4, t.left().right().root());
            assertEquals(5, t.right().left().root());
            assertTrue(t.right().right().isEmpty());
        }

        @Test
        void leavesHaveNoRightChild() {
            // Després d'enfilar, l'enllaç al següent no s'ha de veure com a fill
            var t = sample();
            assertTrue(t.left().right().right().isEmpty());
            assertTrue(t.right().left().right().isEmpty());
        }

        @Test
        void setRootReturnsPreviousValue() {
            var t = sample();
            assertEquals(1, t.setRoot(10));
            assertEquals(10, t.root());
            assertEquals(5, t.size());
        }
    }

    // ---------- Tasca 1: constructor de còpia ----------

    @Nested
    class CopyConstructor {

        @Test
        void copyOfEmptyTree() {
            LinkedBinaryTree<String> original = empty();
            var copy = new LinkedBinaryTree<>(original);
            assertTrue(copy.isEmpty());
            assertEquals(0, copy.size());
        }

        @Test
        void copyIsEqualToOriginal() {
            var original = sample();
            var copy = new LinkedBinaryTree<>(original);
            assertNotSame(original, copy);
            assertEquals(original, copy);
            assertEquals(5, copy.size());
            assertEquals(preOrder(original), preOrder(copy));
            assertEquals(inOrder(original), inOrder(copy));
        }

        @Test
        void changingCopyRootDoesNotAffectOriginal() {
            var original = sample();
            var copy = new LinkedBinaryTree<>(original);
            copy.setRoot(100);
            assertEquals(1, original.root());
            assertEquals(100, copy.root());
        }

        @Test
        void changingOriginalRootDoesNotAffectCopy() {
            var original = sample();
            var copy = new LinkedBinaryTree<>(original);
            original.setRoot(100);
            assertEquals(1, copy.root());
        }

        @Test
        void noNodeIsShared() {
            // Modifiquem tots els nodes de la còpia, no només l'arrel
            var original = sample();
            var copy = new LinkedBinaryTree<>(original);
            var it = copy.preOrderIterator();
            while (it.hasNext()) {
                it.set(it.next() * 10);
            }
            assertEquals(List.of(1, 2, 4, 3, 5), preOrder(original));
            assertEquals(List.of(10, 20, 40, 30, 50), preOrder(copy));
        }

        @Test
        void valuesAreShared() {
            var value = new StringBuilder("a");
            var original = leaf(value);
            var copy = new LinkedBinaryTree<>(original);
            assertSame(value, copy.root());
        }

        @Test
        void copyOfLeftSubtree() {
            // El darrer node del subarbre està enfilat cap a fora
            var original = full();
            var copy = new LinkedBinaryTree<>((LinkedBinaryTree<Integer>) original.left());
            assertEquals(3, copy.size());
            assertEquals(List.of(4, 2, 5), inOrder(copy));
        }
    }

    // ---------- Comportament comú als tres iteradors ----------

    abstract static class IteratorContract {

        private final Function<BinaryTree<Integer>, BinaryTreeIterator<Integer>> factory;
        private final List<Integer> expected; // recorregut de sample()

        IteratorContract(
                Function<BinaryTree<Integer>, BinaryTreeIterator<Integer>> factory,
                List<Integer> expected) {
            this.factory = factory;
            this.expected = expected;
        }

        private List<Integer> traverse(BinaryTree<Integer> t) {
            return drain(factory.apply(t));
        }

        @Test
        void emptyTreeHasNoElements() {
            var it = factory.apply(empty());
            assertFalse(it.hasNext());
            assertThrows(NoSuchElementException.class, it::next);
        }

        @Test
        void singleElement() {
            assertEquals(List.of(7), traverse(leaf(7)));
        }

        @Test
        void sampleOrder() {
            assertEquals(expected, traverse(sample()));
        }

        @Test
        void nextAfterEndThrows() {
            var it = factory.apply(sample());
            drain(it);
            assertFalse(it.hasNext());
            assertThrows(NoSuchElementException.class, it::next);
        }

        @Test
        void hasNextDoesNotAdvance() {
            var it = factory.apply(sample());
            assertTrue(it.hasNext());
            assertTrue(it.hasNext());
            assertEquals(expected.get(0), it.next());
        }

        @Test
        void iteratorsAreIndependent() {
            var t = sample();
            var first = factory.apply(t);
            first.next();
            first.next();
            assertEquals(expected, traverse(t));
            assertEquals(expected.get(2), first.next());
        }

        @Test
        void setBeforeNextThrows() {
            var it = factory.apply(sample());
            assertThrows(IllegalStateException.class, () -> it.set(9));
            it.hasNext();
            assertThrows(IllegalStateException.class, () -> it.set(9));
        }

        @Test
        void setReplacesLastReturnedElement() {
            var t = sample();
            var it = factory.apply(t);
            it.next();
            var second = it.next();
            assertEquals(second, it.set(99));
            assertEquals(99, it.set(100));
            assertEquals(expected.get(2), it.next()); // no altera el recorregut
            var changed = new ArrayList<>(expected);
            changed.set(1, 100);
            assertEquals(changed, traverse(t));
            assertEquals(5, t.size());
        }

        @Test
        void setOnLastElement() {
            var t = sample();
            var it = factory.apply(t);
            drain(it);
            assertEquals(expected.get(4), it.set(99));
            assertEquals(99, traverse(t).get(4));
        }

        @Test
        void removeIsNotSupported() {
            var t = sample();
            var it = factory.apply(t);
            it.next();
            assertThrows(UnsupportedOperationException.class, it::remove);
            assertEquals(expected, traverse(t));
        }
    }

    // ---------- Tasca 2: preordre ----------

    @Nested
    class PreOrder extends IteratorContract {

        PreOrder() {
            super(BinaryTree::preOrderIterator, List.of(1, 2, 4, 3, 5));
        }

        @Test
        void fullTree() {
            assertEquals(List.of(1, 2, 4, 5, 3, 6, 7), preOrder(full()));
        }

        @Test
        void subtrees() {
            assertEquals(List.of(2, 4, 5), preOrder(full().left()));
            assertEquals(List.of(3, 6, 7), preOrder(full().right()));
        }
    }

    // ---------- Tasca 3: per nivells ----------

    @Nested
    class LevelOrder extends IteratorContract {

        LevelOrder() {
            super(BinaryTree::levelOrderIterator, List.of(1, 2, 3, 4, 5));
        }

        @Test
        void fullTree() {
            assertEquals(List.of(1, 2, 3, 4, 5, 6, 7), levelOrder(full()));
        }

        @Test
        void subtrees() {
            assertEquals(List.of(2, 4, 5), levelOrder(full().left()));
            assertEquals(List.of(3, 6, 7), levelOrder(full().right()));
        }
    }

    // ---------- Tasques 4 i 5: enfilament i inordre ----------

    @Nested
    class InOrder extends IteratorContract {

        InOrder() {
            super(BinaryTree::inOrderIterator, List.of(2, 4, 1, 5, 3));
        }

        @Test
        void fullTree() {
            assertEquals(List.of(4, 2, 5, 1, 6, 3, 7), inOrder(full()));
        }

        @Test
        void leftSubtreeStopsAtItsLastNode() {
            assertEquals(List.of(4, 2, 5), inOrder(full().left()));
            assertEquals(List.of(2, 4), inOrder(sample().left()));
        }

        @Test
        void rightSubtreeOfLeftSubtreeStops() {
            assertEquals(List.of(5), inOrder(full().left().right()));
            assertEquals(List.of(4), inOrder(sample().left().right()));
        }

        @Test
        void degenerateLeftTree() {
            var t = node(node(leaf(1), 2, empty()), 3, empty());
            assertEquals(List.of(1, 2, 3), inOrder(t));
        }

        @Test
        void degenerateRightTree() {
            var t = node(empty(), 1, node(empty(), 2, leaf(3)));
            assertEquals(List.of(1, 2, 3), inOrder(t));
        }

        @Test
        void zigZagTree() {
            var t = node(node(empty(), 1, node(leaf(2), 3, empty())), 4, empty());
            assertEquals(List.of(1, 2, 3, 4), inOrder(t));
        }

        @Test
        void buildingAParentDoesNotChangeLeftArgument() {
            var left = node(leaf(1), 2, leaf(3));
            node(left, 4, leaf(5));
            assertEquals(List.of(1, 2, 3), inOrder(left));
        }

        @Test
        void sameLeftSubtreeInTwoParents() {
            var left = node(leaf(1), 2, leaf(3));
            var first = node(left, 4, empty());
            var second = node(left, 5, empty());
            assertEquals(List.of(1, 2, 3, 4), inOrder(first));
            assertEquals(List.of(1, 2, 3, 5), inOrder(second));
        }

        @Test
        void sameTreeAsBothChildren() {
            var child = node(leaf(1), 2, leaf(3));
            var t = node(child, 0, child);
            assertEquals(List.of(1, 2, 3, 0, 1, 2, 3), inOrder(t));
        }

        @Test
        void randomTreesMatchRecursiveTraversals() {
            var random = new Random(2026);
            for (int i = 0; i < 200; i++) {
                var t = randomTree(random, random.nextInt(25), new int[1]);
                checkAllSubtrees(t);
                checkAllSubtrees(new LinkedBinaryTree<>(t));
            }
        }

        private LinkedBinaryTree<Integer> randomTree(Random random, int size, int[] next) {
            if (size == 0) {
                return empty();
            }
            int leftSize = random.nextInt(size);
            var left = randomTree(random, leftSize, next);
            int value = next[0]++;
            var right = randomTree(random, size - 1 - leftSize, next);
            return node(left, value, right);
        }

        // Compara els iteradors amb recorreguts de referència fets amb l'API pública
        private void checkAllSubtrees(BinaryTree<Integer> t) {
            var expectedIn = new ArrayList<Integer>();
            var expectedPre = new ArrayList<Integer>();
            recursive(t, expectedPre, expectedIn);
            assertEquals(expectedIn, inOrder(t));
            assertEquals(expectedPre, preOrder(t));
            assertEquals(byLevels(t), levelOrder(t));
            assertEquals(expectedIn.size(), t.size());
            if (!t.isEmpty()) {
                checkAllSubtrees(t.left());
                checkAllSubtrees(t.right());
            }
        }

        private void recursive(BinaryTree<Integer> t, List<Integer> pre, List<Integer> in) {
            if (t.isEmpty()) {
                return;
            }
            pre.add(t.root());
            recursive(t.left(), pre, in);
            in.add(t.root());
            recursive(t.right(), pre, in);
        }

        private List<Integer> byLevels(BinaryTree<Integer> t) {
            var result = new ArrayList<Integer>();
            Deque<BinaryTree<Integer>> queue = new ArrayDeque<>();
            queue.addLast(t);
            while (!queue.isEmpty()) {
                var current = queue.removeFirst();
                if (!current.isEmpty()) {
                    result.add(current.root());
                    queue.addLast(current.left());
                    queue.addLast(current.right());
                }
            }
            return result;
        }
    }
}