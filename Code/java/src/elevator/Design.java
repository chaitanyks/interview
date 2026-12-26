/* LLD guide, section 5.7: Elevator */
package elevator;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

class Car {
    enum Direction { UP, DOWN, IDLE }

    private final TreeSet<Integer> stops = new TreeSet<>();         // sorted, no repeats
    private int floor;
    private Direction direction = Direction.IDLE;

    Car(int floor) { this.floor = floor; }
    int floor() { return floor; }
    boolean isIdle() { return stops.isEmpty(); }

    void request(int target) {
        stops.add(target);
        if (direction == Direction.IDLE && target != floor)         // first call sets the way
            direction = target > floor ? Direction.UP : Direction.DOWN;
    }

    /** One tick of the clock: open the doors here, or move one floor. True if the doors open. */
    boolean step() {
        if (stops.remove(floor)) return true;
        boolean above = stops.higher(floor) != null, below = stops.lower(floor) != null;
        direction = switch (direction) {                    // finish one direction, then turn
            case UP -> above ? Direction.UP : below ? Direction.DOWN : Direction.IDLE;
            case DOWN -> below ? Direction.DOWN : above ? Direction.UP : Direction.IDLE;
            case IDLE -> Direction.IDLE;
        };
        if (direction != Direction.IDLE) floor += direction == Direction.UP ? 1 : -1;
        return false;
    }

    int distanceTo(int target) {                            // floors to travel before we get there
        return switch (direction) {
            case IDLE -> Math.abs(target - floor);
            case UP -> target >= floor ? target - floor
                : 2 * Math.max(floor, stops.isEmpty() ? floor : stops.last()) - floor - target;
            case DOWN -> target <= floor ? floor - target
                : target + floor - 2 * Math.min(floor, stops.isEmpty() ? floor : stops.first());
        };
    }
}

interface Dispatch {                                        // a rule you can swap
    Car choose(List<Car> cars, int floor);
    Dispatch NEAREST = (cars, floor) ->
        cars.stream().min(Comparator.comparingInt(car -> car.distanceTo(floor))).orElseThrow();
}
