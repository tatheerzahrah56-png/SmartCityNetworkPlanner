package smartcity;

import java.util.ArrayList;
import java.util.List;

public class MinHeap {
    private final List<Road> heap = new ArrayList<Road>();

    public boolean isEmpty() { return heap.isEmpty(); }

    public void add(Road road) {
        heap.add(road);
        int i = heap.size() - 1;
        while (i > 0) {
            int p = (i - 1) / 2;
            if (heap.get(p).getDistance() <= heap.get(i).getDistance()) break;
            swap(i, p);
            i = p;
        }
    }

    public Road removeMin() {
        if (heap.isEmpty()) return null;
        Road min = heap.get(0);
        Road last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            int i = 0;
            while (true) {
                int left = 2 * i + 1, right = 2 * i + 2, smallest = i;
                if (left < heap.size() &&
                        heap.get(left).getDistance() < heap.get(smallest).getDistance()) smallest = left;
                if (right < heap.size() &&
                        heap.get(right).getDistance() < heap.get(smallest).getDistance()) smallest = right;
                if (smallest == i) break;
                swap(i, smallest);
                i = smallest;
            }
        }
        return min;
    }

    private void swap(int a, int b) {
        Road temp = heap.get(a);
        heap.set(a, heap.get(b));
        heap.set(b, temp);
    }
}
