/* LLD guide, section 5.15 */
package snake;

import java.util.*;

class SnakeGame {
    enum Direction {
        UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1);
        final int rows, cols;
        Direction(int rows, int cols) { this.rows = rows; this.cols = cols; }
    }
    record Cell(int row, int col) {}

    private final int height, width;
    private final Deque<Cell> body = new ArrayDeque<>();    // the head is first
    private final Set<Cell> taken = new HashSet<>();        // the same cells, to check in O(1)
    private final Queue<Cell> food;
    private int score;
    private boolean over;

    SnakeGame(int height, int width, List<Cell> food) {
        this.height = height;
        this.width = width;
        this.food = new ArrayDeque<>(food);
        body.add(new Cell(0, 0));
        taken.add(new Cell(0, 0));
    }

    /** Moves one cell. Returns the score, or -1 once the game is over. */
    int move(Direction d) {
        if (over) return -1;
        Cell head = body.peekFirst(), next = new Cell(head.row() + d.rows, head.col() + d.cols);
        boolean eats = next.equals(food.peek());
        if (!eats) taken.remove(body.pollLast());           // the tail leaves first
        boolean outside = next.row() < 0 || next.col() < 0
            || next.row() == height || next.col() == width;
        if (outside || !taken.add(next)) { over = true; return -1; }
        body.addFirst(next);
        if (eats) { food.poll(); score++; }
        return score;
    }
}
