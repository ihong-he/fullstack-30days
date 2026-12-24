package dev.fullstack.lesson;

final class Boxes {
    private Boxes() {}

    static int needed(int count, int capacity) {
        if (count < 0 || capacity <= 0) {
            throw new IllegalArgumentException("数量或容量无效");
        }
        return count / capacity + (count % capacity == 0 ? 0 : 1);
    }
}
